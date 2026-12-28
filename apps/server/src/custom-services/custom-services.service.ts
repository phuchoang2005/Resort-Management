import { Injectable } from '@nestjs/common';
import {
    CustomServiceStatus,
    type CustomServiceRequest,
    type Prisma,
} from '@prisma/client';
import { randomUUID } from 'node:crypto';
import { validationError } from '../auth/auth.errors.js';
import { once } from '../idempotency.js';
import { PrismaService } from '../prisma/prisma.service.js';
import { enumValue, uuid } from '../request-input.js';
import {
    createInput,
    guestDeclineReason,
    offerInput,
    staffDeclineReason,
} from './custom-services.input.js';
import {
    expireOffers,
    forbidden,
    invalidState,
    lockBooking,
    notFound,
    openInvoice,
    requireLiveOffer,
} from './custom-services.rules.js';
import {
    requestFields,
    staffFields,
    staffView,
    view,
} from './custom-services.view.js';

type Booking = NonNullable<Awaited<ReturnType<typeof lockBooking>>>;
type Command<T> = (
    tx: Prisma.TransactionClient,
    row: CustomServiceRequest,
    booking: Booking,
) => Promise<T>;

@Injectable()
export class CustomServicesService {
    constructor(private readonly prisma: PrismaService) {}

    async create(
        rawBookingId: string,
        guestId: string,
        rawKey: unknown,
        body: unknown,
    ) {
        const bookingId = uuid(rawBookingId);
        const key = uuid(rawKey);
        const input = createInput(body);
        return this.prisma.$transaction(async (tx) => {
            const booking = await lockBooking(tx, bookingId);
            if (!booking) throw notFound();
            if (booking.guestId !== guestId) throw forbidden();
            const intent = {
                actorId: guestId,
                operation: 'custom-service.create',
                key,
                body: { bookingId, ...input },
            };
            return once(tx, intent, async () => {
                if (
                    input.participants > booking.guests ||
                    input.preferredAt <= new Date()
                ) {
                    throw validationError();
                }
                await openInvoice(tx, booking);
                if (input.serviceId) {
                    const service = await tx.service.findUnique({
                        where: { id: input.serviceId },
                    });
                    if (!service) throw notFound();
                    if (!service.active)
                        throw invalidState('Dịch vụ đã ngừng cung cấp.');
                }
                return view(
                    await tx.customServiceRequest.create({
                        data: { bookingId, ...input },
                        select: requestFields,
                    }),
                );
            });
        });
    }

    async list(rawBookingId: string, guestId: string) {
        const bookingId = uuid(rawBookingId);
        const booking = await this.prisma.booking.findUnique({
            where: { id: bookingId },
        });
        if (!booking) throw notFound();
        if (booking.guestId !== guestId) throw forbidden();
        await expireOffers(this.prisma, { bookingId });
        const rows = await this.prisma.customServiceRequest.findMany({
            where: { bookingId },
            orderBy: [{ createdAt: 'desc' }, { id: 'asc' }],
            select: requestFields,
        });
        return { items: rows.map(view) };
    }

    async queue(rawStatus: unknown) {
        const status =
            rawStatus === undefined
                ? {
                      in: [
                          CustomServiceStatus.PENDING_REVIEW,
                          CustomServiceStatus.OFFERED,
                      ],
                  }
                : enumValue(rawStatus, Object.values(CustomServiceStatus));
        await expireOffers(this.prisma, {});
        const rows = await this.prisma.customServiceRequest.findMany({
            where: { status },
            orderBy: [{ createdAt: 'asc' }, { id: 'asc' }],
            select: staffFields,
        });
        return { items: rows.map(staffView) };
    }

    offer(rawId: string, staffId: string, rawKey: unknown, body: unknown) {
        const key = uuid(rawKey);
        const input = offerInput(body);
        return this.command(rawId, null, (tx, { id, status }, booking) => {
            const intent = {
                actorId: staffId,
                operation: 'custom-service.offer',
                key,
                body: { id, ...input },
            };
            return once(tx, intent, async () => {
                const now = new Date();
                if (input.startsAt <= now || input.expiresAt <= now)
                    throw validationError();
                if (status !== 'PENDING_REVIEW') throw invalidState();
                await openInvoice(tx, booking);
                return this.save(tx, id, {
                    status: 'OFFERED',
                    offerDescription: input.description,
                    offerStartsAt: input.startsAt,
                    offerPriceVnd: BigInt(input.priceVnd),
                    offerExpiresAt: input.expiresAt,
                    offeredBy: staffId,
                });
            });
        });
    }

    staffDecline(rawId: string, body: unknown) {
        const declineReason = staffDeclineReason(body);
        return this.command(rawId, null, (tx, { id, status }) => {
            if (status !== 'PENDING_REVIEW' && status !== 'OFFERED')
                throw invalidState();
            return this.save(tx, id, { status: 'DECLINED', declineReason });
        });
    }

    guestDecline(rawId: string, guestId: string, body: unknown) {
        const declineReason = guestDeclineReason(body);
        return this.command(rawId, guestId, (tx, { id, status }) => {
            requireLiveOffer(status);
            return this.save(tx, id, { status: 'DECLINED', declineReason });
        });
    }

    accept(rawId: string, guestId: string, rawKey: unknown) {
        const key = uuid(rawKey);
        return this.command(rawId, guestId, (tx, row, booking) => {
            const { id } = row;
            const intent = {
                actorId: guestId,
                operation: 'custom-service.accept',
                key,
                body: { id },
            };
            return once(tx, intent, async () => {
                if (row.status === 'ACCEPTED')
                    throw invalidState('Yêu cầu đã được chấp nhận.');
                requireLiveOffer(row.status);
                const invoiceId = await openInvoice(tx, booking);
                const serviceBookingId = randomUUID();
                const priceVnd = row.offerPriceVnd!;
                await tx.serviceBooking.create({
                    data: {
                        id: serviceBookingId,
                        bookingId: row.bookingId,
                        source: 'CUSTOM',
                        startsAt: row.offerStartsAt!,
                        participants: row.participants,
                        specialInstructions: row.offerDescription,
                        priceSnapshotVnd: priceVnd,
                        invoiceItem: {
                            create: {
                                invoiceId,
                                type: 'SERVICE',
                                referenceId: serviceBookingId,
                                amountVnd: priceVnd,
                            },
                        },
                    },
                });
                return this.save(tx, id, {
                    status: 'ACCEPTED',
                    serviceBookingId,
                });
            });
        });
    }

    private async save(
        tx: Prisma.TransactionClient,
        id: string,
        data: Prisma.CustomServiceRequestUncheckedUpdateInput,
    ) {
        return view(
            await tx.customServiceRequest.update({
                where: { id },
                data,
                select: requestFields,
            }),
        );
    }

    // Locks booking then request. ownerId is null for staff.
    private async command<T>(
        rawId: string,
        ownerId: string | null,
        run: Command<T>,
    ) {
        const id = uuid(rawId);
        try {
            return await this.prisma.$transaction(async (tx) => {
                const found = await tx.customServiceRequest.findUnique({
                    where: { id },
                    select: {
                        bookingId: true,
                        booking: { select: { guestId: true } },
                    },
                });
                if (!found) throw notFound();
                if (ownerId && found.booking.guestId !== ownerId)
                    throw forbidden();
                const booking = (await lockBooking(tx, found.bookingId))!;
                await tx.$queryRaw`SELECT id FROM custom_service_requests WHERE id = ${id}::uuid FOR UPDATE`;
                const row = await tx.customServiceRequest.findUniqueOrThrow({
                    where: { id },
                });
                const lapsed =
                    row.status === 'OFFERED' &&
                    row.offerExpiresAt! <= new Date();
                return run(
                    tx,
                    lapsed ? { ...row, status: 'EXPIRED' } : row,
                    booking,
                );
            });
        } finally {
            // Outside the transaction so a rollback cannot undo the expiry.
            await expireOffers(this.prisma, { id });
        }
    }
}
