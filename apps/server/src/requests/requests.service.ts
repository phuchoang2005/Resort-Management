import {
    ConflictException,
    Injectable,
    NotFoundException,
} from '@nestjs/common';
import { Prisma, RequestStatus, Role } from '@prisma/client';
import { createHash } from 'node:crypto';
import { forbidden, validationError } from '../auth/auth.errors.js';
import { assertBookingAccess } from '../auth/auth.guard.js';
import type { SafeUser } from '../auth/auth.service.js';
import { PrismaService } from '../prisma/prisma.service.js';
import { objectInput, uuid } from '../request-input.js';
import {
    createRequestInput,
    requestStatus,
    requestText,
} from './requests.input.js';
import { requestFields, staffFields, staffResult } from './requests.view.js';

function notFound() {
    return new NotFoundException({
        error: {
            code: 'NOT_FOUND',
            message: 'Không tìm thấy kỳ ở hoặc yêu cầu',
            details: {},
        },
    });
}

function conflict(code: string, message: string, status?: RequestStatus) {
    return new ConflictException({
        error: { code, message, details: status ? { status } : {} },
    });
}

type RequestAction = 'cancel' | 'claim' | 'complete' | 'decline';
const targetStatus = {
    cancel: 'CANCELLED',
    claim: 'IN_PROGRESS',
    complete: 'DONE',
    decline: 'DECLINED',
} as const;

@Injectable()
export class RequestsService {
    constructor(private readonly prisma: PrismaService) {}

    async create(
        rawBookingId: string,
        user: SafeUser,
        rawKey: unknown,
        body: unknown,
    ) {
        const bookingId = uuid(rawBookingId);
        const key = uuid(rawKey);
        const input = createRequestInput(body);
        const bodyHash = createHash('sha256')
            .update(JSON.stringify({ bookingId, ...input }))
            .digest('hex');
        return this.prisma.$transaction(async (tx) => {
            // A key spans bookings, including when its first request is still being created.
            await tx.$queryRaw`SELECT 1::int FROM pg_advisory_xact_lock(
        hashtextextended(${`support-request:${user.id}:${key}`}, 0))`;
            await tx.$queryRaw`SELECT id FROM bookings WHERE id = ${bookingId}::uuid FOR SHARE`;
            const booking = await this.booking(bookingId, user, tx);
            const previous = await tx.requestKey.findUnique({
                where: { guestId_key: { guestId: user.id, key } },
                select: { bodyHash: true, request: { select: requestFields } },
            });
            if (previous) {
                if (previous.bodyHash !== bodyHash) {
                    throw conflict(
                        'IDEMPOTENCY_KEY_REUSED',
                        'Khóa gửi lại đã được dùng với dữ liệu khác',
                    );
                }
                return previous.request;
            }
            if (booking.status !== 'CHECKED_IN')
                throw conflict(
                    'INVALID_STATE',
                    'Kỳ ở chưa hoặc không còn lưu trú',
                );

            const { transfer, type, description } = input;
            if (transfer) {
                const { fromPlaceId, toPlaceId, requestedAt } = transfer;
                const places = await tx.$queryRaw<{ id: string }[]>`
          SELECT id FROM resort_places WHERE id IN (${fromPlaceId}::uuid, ${toPlaceId}::uuid)
          AND active ORDER BY id FOR SHARE
        `;
                if (places.length !== 2 || requestedAt.getTime() <= Date.now())
                    throw validationError();
            }
            const createdAt = new Date();
            return tx.supportRequest.create({
                data: {
                    bookingId,
                    roomId: booking.roomId,
                    createdBy: user.id,
                    source: 'GUEST',
                    createdAt,
                    updatedAt: createdAt,
                    type,
                    description,
                    transfer: transfer ? { create: transfer } : undefined,
                    history: {
                        create: {
                            toStatus: 'NEW',
                            actorId: user.id,
                            changedAt: createdAt,
                        },
                    },
                    key: { create: { key, guestId: user.id, bodyHash } },
                },
                select: requestFields,
            });
        });
    }

    async list(rawBookingId: string, user: SafeUser) {
        const bookingId = uuid(rawBookingId);
        await this.booking(bookingId, user, this.prisma);
        return {
            items: await this.prisma.supportRequest.findMany({
                where: { bookingId },
                orderBy: [{ createdAt: 'desc' }, { id: 'asc' }],
                select: requestFields,
            }),
        };
    }

    async queue(rawStatus: unknown) {
        const status =
            rawStatus === undefined
                ? { in: [RequestStatus.NEW, RequestStatus.IN_PROGRESS] }
                : requestStatus(rawStatus);
        const items = await this.prisma.supportRequest.findMany({
            where: { status },
            orderBy: [{ createdAt: 'asc' }, { id: 'asc' }],
            select: staffFields,
        });
        return { items: items.map(staffResult) };
    }

    complete(id: string, user: SafeUser, body: unknown) {
        const { resolutionNote } = objectInput(body === undefined ? {} : body, [
            'resolutionNote',
        ]);
        return this.transition(
            id,
            user,
            'complete',
            requestText(resolutionNote, 'resolutionNote', 500),
        );
    }

    decline(id: string, user: SafeUser, body: unknown) {
        const { reason } = objectInput(body, ['reason']);
        return this.transition(
            id,
            user,
            'decline',
            requestText(reason, 'reason', 500, true),
        );
    }

    async transition(
        rawId: string,
        user: SafeUser,
        action: RequestAction,
        note: string | null = null,
    ) {
        const id = uuid(rawId);
        return this.prisma.$transaction(async (tx) => {
            const current = await tx.supportRequest.findUnique({
                where: { id },
            });
            if (!current) throw notFound();

            const { status, source, assignedTo, createdBy } = current;
            const cancel = action === 'cancel';
            const claim = action === 'claim';
            const decline = action === 'decline';
            const invalid = (state: RequestStatus) =>
                conflict(
                    'INVALID_STATE',
                    'Không thể thực hiện thao tác ở trạng thái hiện tại',
                    state,
                );
            const alreadyClaimed = () =>
                conflict(
                    'REQUEST_ALREADY_CLAIMED',
                    'Yêu cầu đã được nhân viên khác nhận',
                );
            if (cancel && (createdBy !== user.id || source !== 'GUEST'))
                throw forbidden();
            if (decline && source === 'CHECKOUT') throw invalid(status);
            if (claim && status === 'IN_PROGRESS') throw alreadyClaimed();

            const canStart =
                status === 'NEW' &&
                assignedTo === null &&
                (cancel || claim || decline);
            const canFinish =
                status === 'IN_PROGRESS' && (action === 'complete' || decline);
            if (!canStart && !canFinish) throw invalid(status);
            if (canFinish && assignedTo !== user.id) throw forbidden();

            const next = targetStatus[action];
            const changedAt = new Date(
                Math.max(Date.now(), current.updatedAt.getTime() + 1),
            );
            const changed = await tx.supportRequest.updateMany({
                where: {
                    id,
                    status,
                    source,
                    assignedTo,
                    ...(cancel && { createdBy: user.id }),
                },
                data: {
                    status: next,
                    updatedAt: changedAt,
                    assignedTo: claim ? user.id : assignedTo,
                    ...(action === 'complete' && { resolutionNote: note }),
                    ...(decline && { declineReason: note }),
                },
            });
            if (!changed.count) {
                const latest = await tx.supportRequest.findUnique({
                    where: { id },
                    select: { status: true },
                });
                if (!latest) throw notFound();
                if (claim && latest.status === 'IN_PROGRESS')
                    throw alreadyClaimed();
                throw invalid(latest.status);
            }

            if (
                action === 'complete' &&
                source === 'CHECKOUT' &&
                current.type === 'HOUSEKEEPING'
            ) {
                const room = await tx.room.updateMany({
                    where: { id: current.roomId, status: 'DIRTY' },
                    data: { status: 'AVAILABLE' },
                });
                if (!room.count)
                    throw conflict(
                        'INVALID_STATE',
                        'Phòng không ở trạng thái DIRTY',
                    );
            }
            await tx.requestHistory.create({
                data: {
                    requestId: id,
                    fromStatus: status,
                    toStatus: next,
                    actorId: user.id,
                    changedAt,
                },
            });
            if (user.role === Role.STAFF) {
                return staffResult(
                    await tx.supportRequest.findUniqueOrThrow({
                        where: { id },
                        select: staffFields,
                    }),
                );
            }
            return tx.supportRequest.findUniqueOrThrow({
                where: { id },
                select: requestFields,
            });
        });
    }

    private async booking(
        id: string,
        user: SafeUser,
        tx: Prisma.TransactionClient,
    ) {
        const booking = await tx.booking.findUnique({
            where: { id },
            select: { guestId: true, roomId: true, status: true },
        });
        if (!booking) throw notFound();
        assertBookingAccess(user, booking.guestId);
        return booking;
    }
}
