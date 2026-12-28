import { Injectable } from '@nestjs/common';
import { BookingStatus, Prisma, Role, type Conversation } from '@prisma/client';
import { forbidden, validationError } from '../auth/auth.errors.js';
import { PrismaService } from '../prisma/prisma.service.js';
import { objectInput, uuid } from '../request-input.js';
import {
    allowedPair,
    assertMember,
    assertParticipants,
    assertWritable,
    closedStay,
    lockBooking,
    lockConversation,
    memberIds,
    missing,
    reusedKey,
} from './messaging-access.js';
import { MessageGateway } from './message.gateway.js';

const readCommitted = {
    isolationLevel: Prisma.TransactionIsolationLevel.ReadCommitted,
};
const participantFields = {
    id: true,
    role: true,
    active: true,
    fullName: true,
} as const;
const attachmentFields = { id: true, mimeType: true, byteSize: true } as const;
const messageInclude = { attachment: { select: attachmentFields } } as const;

function conversationJson(row: Conversation) {
    return {
        id: row.id,
        memberIds: memberIds(row),
        bookingId: row.bookingId,
        lastSeq: row.lastSeq,
    };
}

function messageJson(
    row: Prisma.MessageGetPayload<{ include: typeof messageInclude }>,
) {
    return {
        id: row.id,
        conversationId: row.conversationId,
        seq: row.seq,
        senderId: row.senderId,
        body: row.body,
        attachments: row.attachment ? [row.attachment] : [],
        createdAt: row.createdAt.toISOString(),
    };
}

function cursor(value: unknown, min: number) {
    if (typeof value !== 'string' || !/^[0-9]+$/.test(value))
        throw validationError();
    const number = Number(value);
    if (!Number.isInteger(number) || number < min || number > 2_147_483_647)
        throw validationError();
    return number;
}

function messageInput(input: unknown) {
    const data = objectInput(input, ['body', 'attachmentIds']);
    if (data.body !== undefined && typeof data.body !== 'string')
        throw validationError();
    const body =
        typeof data.body === 'string' ? data.body.trim() || null : null;
    const attachments =
        data.attachmentIds === undefined ? [] : data.attachmentIds;
    if (!Array.isArray(attachments) || attachments.length > 1)
        throw validationError();
    const attachmentId = attachments.length ? uuid(attachments[0]) : null;
    if (
        (!body && !attachmentId) ||
        (body && Array.from(body).length > 500) ||
        body?.includes('\0')
    )
        throw validationError();
    return { body, attachmentId };
}

@Injectable()
export class MessagingService {
    constructor(
        private readonly prisma: PrismaService,
        private readonly live: MessageGateway,
    ) {}

    async contacts(userId: string, rawBookingId: unknown) {
        const bookingId =
            rawBookingId === undefined ? undefined : uuid(rawBookingId);
        const user = await this.prisma.user.findUnique({
            where: { id: userId },
            select: participantFields,
        });
        if (!user?.active) throw forbidden();
        const booking = bookingId
            ? await this.prisma.booking.findUnique({
                  where: { id: bookingId },
                  select: { guestId: true, status: true },
              })
            : undefined;
        if (bookingId && !booking) throw missing();
        if (
            booking &&
            user.role !== Role.STAFF &&
            (user.role !== Role.GUEST || user.id !== booking.guestId)
        )
            throw forbidden();
        if (booking && booking.status !== BookingStatus.CHECKED_IN)
            throw closedStay();

        const where: Prisma.UserWhereInput = {
            active: true,
            id: { not: userId },
        };
        if (booking && user.role === Role.STAFF) where.id = booking.guestId;
        else
            where.role = {
                in:
                    !booking && user.role === Role.STAFF
                        ? [Role.STAFF, Role.ADMIN]
                        : [Role.STAFF],
            };
        if (!booking && user.role === Role.GUEST) return { items: [] };
        const candidates = await this.prisma.user.findMany({
            where,
            select: participantFields,
            orderBy: [{ fullName: 'asc' }, { id: 'asc' }],
        });
        return {
            items: candidates
                .filter((peer) => allowedPair(user, peer, booking ?? undefined))
                .map(({ id, fullName, role }) => ({ id, fullName, role })),
        };
    }

    async open(userId: string, input: unknown) {
        const data = objectInput(input, ['peerId', 'bookingId']);
        const peerId = uuid(data.peerId);
        const bookingId =
            data.bookingId === undefined ? null : uuid(data.bookingId);
        const ids: [string, string] =
            userId < peerId ? [userId, peerId] : [peerId, userId];
        const where = { memberAId: ids[0], memberBId: ids[1], bookingId };
        try {
            return await this.prisma.$transaction(async (tx) => {
                const booking = bookingId
                    ? await lockBooking(tx, bookingId)
                    : undefined;
                await assertParticipants(tx, ids, booking);
                const existing = await tx.conversation.findFirst({ where });
                if (existing)
                    return {
                        created: false,
                        conversation: conversationJson(existing),
                    };
                if (booking && booking.status !== BookingStatus.CHECKED_IN)
                    throw closedStay();
                const row = await tx.conversation.create({ data: where });
                return { created: true, conversation: conversationJson(row) };
            }, readCommitted);
        } catch (error) {
            if (
                error instanceof Prisma.PrismaClientKnownRequestError &&
                error.code === 'P2002'
            ) {
                const existing = await this.prisma.conversation.findFirst({
                    where,
                });
                if (existing)
                    return {
                        created: false,
                        conversation: conversationJson(existing),
                    };
            }
            throw error;
        }
    }

    async list(userId: string) {
        const rows = await this.prisma.conversation.findMany({
            where: { OR: [{ memberAId: userId }, { memberBId: userId }] },
            orderBy: { id: 'asc' },
        });
        return { items: rows.map(conversationJson) };
    }

    async history(
        userId: string,
        rawId: string,
        rawBefore: unknown,
        rawAfter: unknown,
    ) {
        const id = uuid(rawId);
        if (rawBefore !== undefined && rawAfter !== undefined)
            throw validationError();
        const before =
            rawBefore === undefined ? undefined : cursor(rawBefore, 1);
        const after = rawAfter === undefined ? undefined : cursor(rawAfter, 0);
        const conversation = await this.prisma.conversation.findUnique({
            where: { id },
        });
        if (!conversation) throw missing();
        assertMember(conversation, userId);

        const rows = await this.prisma.message.findMany({
            where: { conversationId: id, seq: { gt: after, lt: before } },
            orderBy: { seq: after === undefined ? 'desc' : 'asc' },
            take: 50,
            include: messageInclude,
        });
        if (after === undefined) rows.reverse();
        return { items: rows.map(messageJson) };
    }

    async send(userId: string, rawId: string, rawKey: unknown, input: unknown) {
        const id = uuid(rawId);
        const key = uuid(rawKey);
        const { body, attachmentId } = messageInput(input);
        const result = await this.prisma.$transaction(async (tx) => {
            const { conversation, booking } = await lockConversation(
                tx,
                id,
                userId,
            );
            const previous = await tx.message.findUnique({
                where: {
                    conversationId_senderId_idempotencyKey: {
                        conversationId: id,
                        senderId: userId,
                        idempotencyKey: key,
                    },
                },
                include: messageInclude,
            });
            const members = memberIds(conversation);
            if (previous) {
                if (
                    previous.body !== body ||
                    (previous.attachment?.id ?? null) !== attachmentId
                )
                    throw reusedKey();
                return {
                    created: false,
                    message: messageJson(previous),
                    members,
                };
            }
            await assertWritable(tx, conversation, booking);
            const pending = attachmentId && {
                id: attachmentId,
                conversationId: id,
                uploaderId: userId,
                messageId: null,
            };
            if (
                pending &&
                !(await tx.attachment.findFirst({
                    where: pending,
                    select: { id: true },
                }))
            )
                throw forbidden();

            const updated = await tx.conversation.update({
                where: { id },
                data: { lastSeq: { increment: 1 } },
            });
            const row = await tx.message.create({
                data: {
                    conversationId: id,
                    senderId: userId,
                    idempotencyKey: key,
                    seq: updated.lastSeq,
                    body,
                },
            });
            let attachment: Prisma.AttachmentGetPayload<{
                select: typeof attachmentFields;
            }> | null = null;
            if (pending) {
                const bound = await tx.attachment.updateMany({
                    where: pending,
                    data: { messageId: row.id },
                });
                if (bound.count !== 1) throw forbidden();
                attachment = await tx.attachment.findUniqueOrThrow({
                    where: { id: pending.id },
                    select: attachmentFields,
                });
            }
            const recipientId = members[0] === userId ? members[1] : members[0];
            // Lock current registrations before queueing. Ownership changes and deletes serialize with this read.
            const devices = await tx.$queryRaw<
                Array<{ installation_id: string }>
            >`
        SELECT installation_id FROM push_devices WHERE user_id = ${recipientId}::uuid
        ORDER BY installation_id FOR UPDATE
      `;
            if (devices.length) {
                await tx.pushJob.createMany({
                    data: devices.map(({ installation_id }) => ({
                        installationId: installation_id,
                        messageId: row.id,
                        recipientId,
                    })),
                });
            }
            return {
                created: true,
                message: messageJson({ ...row, attachment }),
                members,
            };
        }, readCommitted);
        if (result.created) this.live.publish(result.members, result.message);
        return result.message;
    }
}
