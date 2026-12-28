import {
    ConflictException,
    Injectable,
    NotFoundException,
} from '@nestjs/common';
import { Prisma, ServiceBookingStatus } from '@prisma/client';
import { randomUUID } from 'node:crypto';
import { validationError } from '../auth/auth.errors.js';
import { assertBookingAccess } from '../auth/auth.guard.js';
import type { SafeUser } from '../auth/auth.service.js';
import { readInvoice } from '../bookings/bookings.service.js';
import { slotUsage } from '../catalog/catalog.service.js';
import { once } from '../idempotency.js';
import { PrismaService } from '../prisma/prisma.service.js';
import { enumValue, objectInput, offsetTime, uuid } from '../request-input.js';
import { requestText } from '../requests/requests.input.js';

const include = {
    slot: { include: { service: true } },
    customRequest: { include: { service: true } },
    booking: { include: { guest: { select: { fullName: true } }, room: true } },
} satisfies Prisma.ServiceBookingInclude;

function item(
    row: Prisma.ServiceBookingGetPayload<{ include: typeof include }>,
) {
    const {
        id,
        bookingId,
        slotId,
        startsAt,
        status,
        source,
        participants,
        specialInstructions,
        cancelReason,
    } = row;
    const service = row.slot?.service ?? row.customRequest?.service;
    return {
        id,
        bookingId,
        slotId,
        startsAt,
        status,
        source,
        participants,
        specialInstructions,
        cancelReason,
        priceSnapshotVnd: Number(row.priceSnapshotVnd),
        serviceId: service?.id ?? null,
        serviceName: service?.name ?? 'Dịch vụ riêng',
    };
}

const body = (code: string, message: string) => ({
    error: { code, message, details: {} },
});
const notFound = () =>
    new NotFoundException(body('NOT_FOUND', 'Không tìm thấy dữ liệu'));
const conflict = (code: string, message: string) =>
    new ConflictException(body(code, message));
const invalidState = () =>
    conflict(
        'INVALID_STATE',
        'Không thể thực hiện thao tác ở trạng thái hiện tại',
    );
const started = () => conflict('SERVICE_ALREADY_STARTED', 'Dịch vụ đã bắt đầu');

// Midnight at the resort (UTC+7, no daylight saving).
function resortDay(date: unknown) {
    const from = offsetTime(
        typeof date === 'string' ? `${date}T00:00:00+07:00` : date,
    );
    return { gte: from, lt: new Date(from.getTime() + 86_400_000) };
}

@Injectable()
export class ServiceBookingsService {
    constructor(private readonly prisma: PrismaService) {}

    async slots(rawId: string, date: unknown) {
        const serviceId = uuid(rawId);
        const day = resortDay(date);
        if (
            !(await this.prisma.service.findFirst({
                where: { id: serviceId, active: true },
            }))
        )
            throw notFound();
        const slots = await this.prisma.serviceSlot.findMany({
            where: {
                serviceId,
                active: true,
                startsAt: { ...day, gt: new Date() },
            },
            orderBy: { startsAt: 'asc' },
        });
        const usage = await slotUsage(
            this.prisma,
            slots.map((slot) => slot.id),
        );
        return {
            items: slots.map((slot) => ({
                ...slot,
                remaining: slot.capacity - (usage.get(slot.id) ?? 0),
            })),
        };
    }

    create(
        rawBookingId: string,
        user: SafeUser,
        rawKey: unknown,
        input: unknown,
    ) {
        const bookingId = uuid(rawBookingId);
        const key = uuid(rawKey);
        const data = objectInput(input, [
            'slotId',
            'participants',
            'specialInstructions',
        ]);
        const slotId = uuid(data.slotId);
        const { participants = 1 } = data;
        if (
            typeof participants !== 'number' ||
            !Number.isInteger(participants) ||
            participants < 1
        )
            throw validationError();
        const specialInstructions = requestText(
            data.specialInstructions,
            'specialInstructions',
            500,
        );
        const intent = { bookingId, slotId, participants, specialInstructions };

        return this.prisma.$transaction(async (tx) => {
            await this.booking(tx, bookingId, user);
            return once(
                tx,
                {
                    actorId: user.id,
                    operation: 'service-booking',
                    key,
                    body: intent,
                },
                async () => {
                    await tx.$queryRaw`SELECT id FROM bookings WHERE id = ${bookingId}::uuid FOR UPDATE`;
                    await tx.$queryRaw`SELECT id FROM service_slots WHERE id = ${slotId}::uuid FOR UPDATE`;
                    const booking = await this.booking(tx, bookingId, user);
                    if (booking.status !== 'CHECKED_IN') throw invalidState();
                    const { invoiceId, result } = await readInvoice(
                        tx,
                        bookingId,
                    );
                    if (result.paidVnd) throw invalidState();

                    const slot = await tx.serviceSlot.findUnique({
                        where: { id: slotId },
                        include: { service: true },
                    });
                    if (!slot) throw notFound();
                    if (!slot.active || !slot.service.active)
                        throw invalidState();
                    if (slot.startsAt <= new Date()) throw started();
                    if (
                        participants > slot.service.maxParticipants ||
                        participants > booking.guests
                    )
                        throw validationError();
                    const used =
                        (await slotUsage(tx, [slotId])).get(slotId) ?? 0;
                    if (used + participants > slot.capacity)
                        throw conflict(
                            'SERVICE_FULL',
                            'Khung giờ không còn đủ chỗ',
                        );

                    const id = randomUUID();
                    const amountVnd = slot.service.priceVnd;
                    return item(
                        await tx.serviceBooking.create({
                            data: {
                                id,
                                bookingId,
                                slotId,
                                participants,
                                specialInstructions,
                                source: 'CATALOG',
                                startsAt: slot.startsAt,
                                priceSnapshotVnd: amountVnd,
                                invoiceItem: {
                                    create: {
                                        invoiceId,
                                        type: 'SERVICE',
                                        referenceId: id,
                                        amountVnd,
                                    },
                                },
                            },
                            include,
                        }),
                    );
                },
            );
        });
    }

    async list(rawBookingId: string, user: SafeUser) {
        const bookingId = uuid(rawBookingId);
        await this.booking(this.prisma, bookingId, user);
        const rows = await this.prisma.serviceBooking.findMany({
            where: { bookingId },
            orderBy: [{ createdAt: 'desc' }, { id: 'asc' }],
            include,
        });
        return { items: rows.map(item) };
    }

    async queue(date: unknown, status: unknown) {
        const rows = await this.prisma.serviceBooking.findMany({
            where: {
                startsAt: date === undefined ? undefined : resortDay(date),
                status:
                    status === undefined
                        ? undefined
                        : enumValue(
                              status,
                              Object.values(ServiceBookingStatus),
                          ),
            },
            orderBy: [{ startsAt: 'asc' }, { id: 'asc' }],
            include,
        });
        return {
            items: rows.map((row) => ({
                ...item(row),
                guestName: row.booking.guest.fullName,
                roomNumber: row.booking.room.number,
            })),
        };
    }

    // Staff pass assertBookingAccess; a guest must own the booking.
    cancel(rawId: string, user: SafeUser, cancelReason: string | null = null) {
        return this.change(rawId, async (tx, row) => {
            assertBookingAccess(user, row.booking.guestId);
            if (
                row.status !== 'BOOKED' ||
                (await readInvoice(tx, row.bookingId)).result.paidVnd
            )
                throw invalidState();
            if (row.startsAt <= new Date()) throw started();
            await tx.invoiceItem.updateMany({
                where: { serviceBookingId: row.id },
                data: { active: false },
            });
            return { status: 'CANCELLED', cancelReason };
        });
    }

    staffCancel(rawId: string, user: SafeUser, input: unknown) {
        return this.cancel(
            rawId,
            user,
            requestText(
                objectInput(input, ['reason']).reason,
                'reason',
                500,
                true,
            ),
        );
    }

    complete(rawId: string) {
        return this.change(rawId, async (_tx, row) => {
            if (row.status !== 'BOOKED') throw invalidState();
            return { status: 'DONE' };
        });
    }

    private async booking(
        tx: Prisma.TransactionClient,
        id: string,
        user: SafeUser,
    ) {
        const booking = await tx.booking.findUnique({ where: { id } });
        if (!booking) throw notFound();
        assertBookingAccess(user, booking.guestId);
        return booking;
    }

    // Locks the booking, the same row payment and check-out lock, then re-reads.
    private change(
        rawId: string,
        decide: (
            tx: Prisma.TransactionClient,
            row: Prisma.ServiceBookingGetPayload<{ include: typeof include }>,
        ) => Promise<Prisma.ServiceBookingUpdateInput>,
    ) {
        const id = uuid(rawId);
        return this.prisma.$transaction(async (tx) => {
            const initial = await tx.serviceBooking.findUnique({
                where: { id },
                select: { bookingId: true },
            });
            if (!initial) throw notFound();
            await tx.$queryRaw`SELECT id FROM bookings WHERE id = ${initial.bookingId}::uuid FOR UPDATE`;
            const row = await tx.serviceBooking.findUniqueOrThrow({
                where: { id },
                include,
            });
            const data = await decide(tx, row);
            return item(
                await tx.serviceBooking.update({
                    where: { id },
                    data,
                    include,
                }),
            );
        });
    }
}
