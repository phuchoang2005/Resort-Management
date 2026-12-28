import { requestFields } from '../requests/requests.view.js';
import { ConflictException, Injectable } from '@nestjs/common';
import {
    BookingStatus,
    InvoiceItemType,
    Prisma,
    RoomStatus,
} from '@prisma/client';
import { PrismaService } from '../prisma/prisma.service.js';
import { validationError } from '../auth/auth.errors.js';
import { parseDate, resortDate, uuid } from './bookings.input.js';
import {
    err,
    hasPendingServices,
    invalidCheckIn,
    missing,
    pendingServices,
    reused,
} from './bookings.rules.js';
import {
    readInvoice,
    staffBookingInclude,
    staffBookingJson,
} from './bookings.view.js';

@Injectable()
export class StaffBookingsService {
    constructor(private readonly prisma: PrismaService) {}

    async staffBookings(rawDate: unknown, rawStatus: unknown) {
        const day = rawDate === undefined ? undefined : parseDate(rawDate);
        if (
            rawStatus !== undefined &&
            !Object.values(BookingStatus).includes(rawStatus as BookingStatus)
        ) {
            throw validationError();
        }
        const rows = await this.prisma.booking.findMany({
            where: {
                ...(day && {
                    checkInDate: { lte: day },
                    checkOutDate: { gt: day },
                }),
                ...(rawStatus !== undefined && {
                    status: rawStatus as BookingStatus,
                }),
            },
            include: staffBookingInclude,
            orderBy: [{ checkInDate: 'asc' }, { code: 'asc' }],
        });
        return { items: rows.map(staffBookingJson) };
    }

    async staffRooms() {
        const items = await this.prisma.room.findMany({
            include: {
                roomType: { select: { id: true, name: true, capacity: true } },
            },
            orderBy: { number: 'asc' },
        });
        return { items };
    }

    async checkIn(id: string) {
        if (!uuid.test(id)) throw validationError();
        return this.prisma.$transaction(
            async (tx) => {
                const initial = await tx.booking.findUnique({
                    where: { id },
                    select: { roomId: true },
                });
                if (!initial) throw missing();

                // Match the room-first locking order used by booking cancellation.
                await tx.$queryRaw`SELECT id FROM rooms WHERE id = ${initial.roomId}::uuid FOR UPDATE`;
                await tx.$queryRaw`SELECT id FROM bookings WHERE id = ${id}::uuid FOR UPDATE`;
                const booking = await tx.booking.findUnique({
                    where: { id },
                    include: staffBookingInclude,
                });
                if (!booking) throw missing();
                const today = parseDate(resortDate.format(new Date()));
                if (
                    booking.roomId !== initial.roomId ||
                    booking.status !== BookingStatus.CONFIRMED ||
                    !booking.room.active ||
                    booking.room.status !== RoomStatus.AVAILABLE ||
                    today < booking.checkInDate ||
                    today >= booking.checkOutDate
                )
                    throw invalidCheckIn();

                const updated = await tx.booking.update({
                    where: { id },
                    data: { status: BookingStatus.CHECKED_IN },
                    include: staffBookingInclude,
                });
                const room = await tx.room.update({
                    where: { id: initial.roomId },
                    data: { status: RoomStatus.OCCUPIED },
                    select: { id: true, number: true, status: true },
                });
                await tx.invoice.create({
                    data: {
                        bookingId: id,
                        items: {
                            create: {
                                type: InvoiceItemType.ROOM,
                                referenceId: id,
                                amountVnd: booking.totalAmountVnd,
                            },
                        },
                    },
                });
                return { booking: staffBookingJson(updated), room };
            },
            { isolationLevel: Prisma.TransactionIsolationLevel.ReadCommitted },
        );
    }

    async checkOut(id: string) {
        if (!uuid.test(id)) throw validationError();
        const invalid = () =>
            new ConflictException(
                err(
                    'INVALID_STATE',
                    'Không thể trả phòng ở trạng thái hiện tại',
                ),
            );
        return this.prisma.$transaction(async (tx) => {
            const initial = await tx.booking.findUnique({
                where: { id },
                select: { roomId: true },
            });
            if (!initial) throw missing();

            await tx.$queryRaw`SELECT id FROM rooms WHERE id = ${initial.roomId}::uuid FOR UPDATE`;
            await tx.$queryRaw`SELECT id FROM bookings WHERE id = ${id}::uuid FOR UPDATE`;
            const booking = await tx.booking.findUnique({
                where: { id },
                include: staffBookingInclude,
            });
            if (
                !booking ||
                booking.roomId !== initial.roomId ||
                booking.status !== BookingStatus.CHECKED_IN ||
                booking.room.status !== RoomStatus.OCCUPIED
            )
                throw invalid();

            const { result } = await readInvoice(tx, booking.id);
            if (result.balanceVnd > 0)
                throw new ConflictException(
                    err('PAYMENT_REQUIRED', 'Hóa đơn chưa thanh toán đủ'),
                );
            if (result.balanceVnd !== 0) throw invalid();
            if (await hasPendingServices(tx, booking.id))
                throw pendingServices();

            const updated = await tx.booking.update({
                where: { id },
                data: { status: BookingStatus.CHECKED_OUT },
                include: staffBookingInclude,
            });
            const room = await tx.room.update({
                where: { id: booking.roomId },
                data: { status: RoomStatus.DIRTY },
                select: { id: true, number: true, status: true },
            });
            const request = await tx.supportRequest.create({
                data: {
                    bookingId: booking.id,
                    roomId: room.id,
                    type: 'HOUSEKEEPING',
                    source: 'CHECKOUT',
                    description: `Dọn phòng ${room.number}`,
                    history: { create: { toStatus: 'NEW' } },
                },
                select: requestFields,
            });
            return { booking: staffBookingJson(updated), room, request };
        });
    }

    async recordPayment(
        staffId: string,
        id: string,
        key: string | undefined,
        body: unknown,
    ) {
        if (!uuid.test(id) || !key || !uuid.test(key)) throw validationError();
        if (
            !body ||
            typeof body !== 'object' ||
            Object.keys(body).length !== 1 ||
            !Object.hasOwn(body, 'method')
        ) {
            throw validationError();
        }
        const method = (body as Record<string, unknown>).method;
        if (method !== 'CASH' && method !== 'TRANSFER') throw validationError();
        const invalid = () =>
            new ConflictException(
                err(
                    'INVALID_STATE',
                    'Không thể thu tiền cho booking ở trạng thái hiện tại',
                ),
            );
        const bookingId = id.toLowerCase();

        return this.prisma.$transaction(async (tx) => {
            // Serialize retries even when the same staff key targets different bookings.
            await tx.$queryRaw`SELECT id FROM users WHERE id = ${staffId}::uuid FOR UPDATE`;
            const previous = await tx.paymentRecord.findUnique({
                where: { recordedBy_key: { recordedBy: staffId, key } },
                include: { invoice: { select: { bookingId: true } } },
            });
            if (previous) {
                if (
                    previous.invoice.bookingId !== bookingId ||
                    previous.method !== method
                )
                    throw reused();
                return previous.response;
            }

            await tx.$queryRaw`SELECT id FROM bookings WHERE id = ${bookingId}::uuid FOR UPDATE`;
            const booking = await tx.booking.findUnique({
                where: { id: bookingId },
            });
            if (!booking) throw missing();
            if (booking.status !== BookingStatus.CHECKED_IN) throw invalid();
            const { invoiceId, result } = await readInvoice(tx, bookingId);
            if (result.paidVnd || result.balanceVnd <= 0) throw invalid();
            if (await hasPendingServices(tx, bookingId))
                throw pendingServices();

            const response = {
                ...result,
                paidVnd: result.totalVnd,
                balanceVnd: 0,
            };
            await tx.paymentRecord.create({
                data: {
                    invoiceId,
                    amountVnd: BigInt(result.balanceVnd),
                    method,
                    recordedBy: staffId,
                    key,
                    response,
                },
            });
            return response;
        });
    }
}
