import { requestFields } from '../requests/requests.service.js';
import {
    ConflictException,
    Injectable,
    InternalServerErrorException,
    NotFoundException,
} from '@nestjs/common';
import {
    Booking,
    BookingStatus,
    InvoiceItemType,
    Prisma,
    RoomStatus,
} from '@prisma/client';
import { createHash, randomBytes } from 'node:crypto';
import { PrismaService } from '../prisma/prisma.service.js';
import {
    assertBookingAccess,
    type AuthenticatedRequest,
} from '../auth/auth.guard.js';
import { validationError } from '../auth/auth.errors.js';

const uuid = /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i;
const datePattern = /^\d{4}-\d{2}-\d{2}$/;
const err = (code: string, message: string) => ({
    error: { code, message, details: {} },
});
const unavailable = () =>
    new ConflictException(
        err(
            'ROOM_UNAVAILABLE',
            'Phòng không còn trống trong khoảng ngày đã chọn',
        ),
    );
const reused = () =>
    new ConflictException(
        err('IDEMPOTENCY_KEY_REUSED', 'Khóa đã dùng cho yêu cầu khác'),
    );
const missing = () =>
    new NotFoundException(err('NOT_FOUND', 'Không tìm thấy booking'));
const pendingServices = () =>
    new ConflictException(
        err(
            'INVALID_STATE',
            'Còn dịch vụ chưa hoàn tất. Hãy hoàn thành hoặc hủy trước.',
        ),
    );
const invalidCheckIn = () =>
    new ConflictException(
        err(
            'INVALID_STATE',
            'Không thể nhận phòng cho booking ở trạng thái hiện tại',
        ),
    );
const resortDate = new Intl.DateTimeFormat('en-CA', {
    timeZone: 'Asia/Ho_Chi_Minh',
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
});
const staffBookingInclude = {
    guest: { select: { fullName: true } },
    room: true,
} satisfies Prisma.BookingInclude;
type Dates = {
    checkIn: string;
    checkOut: string;
    guests: number;
    from: Date;
    to: Date;
    nights: number;
};

function parseDate(value: unknown): Date {
    if (typeof value !== 'string' || !datePattern.test(value))
        throw validationError();
    const parsed = new Date(`${value}T00:00:00.000Z`);
    if (
        !Number.isFinite(parsed.getTime()) ||
        parsed.toISOString().slice(0, 10) !== value
    )
        throw validationError();
    return parsed;
}
function dates(input: Record<string, unknown>): Dates {
    const from = parseDate(input.checkIn);
    const to = parseDate(input.checkOut);
    const nights = (to.getTime() - from.getTime()) / 86400000;
    const today = resortDate.format(new Date());
    if (
        from.toISOString().slice(0, 10) < today ||
        !Number.isSafeInteger(nights) ||
        nights < 1 ||
        typeof input.guests !== 'number' ||
        !Number.isSafeInteger(input.guests) ||
        input.guests < 1
    )
        throw validationError();
    return {
        from,
        to,
        nights,
        checkIn: input.checkIn as string,
        checkOut: input.checkOut as string,
        guests: input.guests,
    };
}
function bookingJson(row: Booking) {
    return {
        id: row.id,
        code: row.code,
        guestId: row.guestId,
        roomId: row.roomId,
        checkIn: row.checkInDate.toISOString().slice(0, 10),
        checkOut: row.checkOutDate.toISOString().slice(0, 10),
        guests: row.guests,
        status: row.status,
        nightlyPriceSnapshotVnd: moneyJson(row.nightlyPriceSnapshotVnd),
        totalAmountVnd: moneyJson(row.totalAmountVnd),
    };
}
function moneyJson(amount: bigint): number {
    const value = Number(amount);
    if (!Number.isSafeInteger(value)) {
        throw new InternalServerErrorException(
            err('INTERNAL_ERROR', 'Số tiền vượt giới hạn biểu diễn'),
        );
    }
    return value;
}
function staffBookingJson(
    row: Prisma.BookingGetPayload<{ include: typeof staffBookingInclude }>,
) {
    return {
        ...bookingJson(row),
        guestName: row.guest.fullName,
        roomNumber: row.room.number,
    };
}
const overlap = (from: Date, to: Date): Prisma.BookingWhereInput => ({
    status: { in: [BookingStatus.CONFIRMED, BookingStatus.CHECKED_IN] },
    checkInDate: { lt: to },
    checkOutDate: { gt: from },
});

export async function readInvoice(
    db: Prisma.TransactionClient,
    bookingId: string,
) {
    const invoice = await db.invoice.findUnique({
        where: { bookingId },
        include: {
            items: { orderBy: [{ type: 'asc' }, { id: 'asc' }] },
            payment: { select: { amountVnd: true } },
        },
    });
    if (!invoice)
        throw new NotFoundException(
            err('NOT_FOUND', 'Chưa có hóa đơn cho booking'),
        );

    const totalVnd = moneyJson(
        invoice.items.reduce(
            (sum, item) => (item.active ? sum + item.amountVnd : sum),
            0n,
        ),
    );
    const paidVnd = moneyJson(invoice.payment?.amountVnd ?? 0n);
    const result = {
        bookingId,
        items: invoice.items.map(
            ({ id, type, referenceId, amountVnd, active }) => ({
                id,
                type,
                referenceId,
                amountVnd: moneyJson(amountVnd),
                active,
            }),
        ),
        totalVnd,
        paidVnd,
        balanceVnd: totalVnd - paidVnd,
    };
    return { invoiceId: invoice.id, result };
}

async function hasPendingServices(
    tx: Prisma.TransactionClient,
    bookingId: string,
) {
    return (
        (await tx.serviceBooking.count({
            where: { bookingId, status: 'BOOKED' },
        })) > 0
    );
}

@Injectable()
export class BookingsService {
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

    async invoice(id: string, request: AuthenticatedRequest) {
        if (!uuid.test(id)) throw validationError();
        const booking = await this.prisma.booking.findUnique({
            where: { id },
            select: { guestId: true },
        });
        if (!booking) throw missing();
        assertBookingAccess(request.user, booking.guestId);

        return (await readInvoice(this.prisma, id)).result;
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

    async available(query: Record<string, unknown>) {
        if (Object.keys(query).sort().join(',') !== 'checkIn,checkOut,guests')
            throw validationError();
        const parsed = dates({ ...query, guests: Number(query.guests) });
        const rows = await this.prisma.room.findMany({
            where: {
                active: true,
                status: { not: RoomStatus.MAINTENANCE },
                roomType: { active: true, capacity: { gte: parsed.guests } },
                bookings: { none: overlap(parsed.from, parsed.to) },
            },
            include: { roomType: true },
            orderBy: { number: 'asc' },
        });
        return {
            items: rows.map((room) => ({
                id: room.id,
                number: room.number,
                roomType: {
                    id: room.roomType.id,
                    name: room.roomType.name,
                    capacity: room.roomType.capacity,
                    photo: room.roomType.photo,
                },
                nightlyPriceVnd: Number(room.roomType.nightlyPriceVnd),
                totalVnd: Number(room.roomType.nightlyPriceVnd) * parsed.nights,
                checkIn: parsed.checkIn,
                checkOut: parsed.checkOut,
            })),
        };
    }

    async create(userId: string, key: string | undefined, input: unknown) {
        if (
            !key ||
            !uuid.test(key) ||
            !input ||
            typeof input !== 'object' ||
            Array.isArray(input)
        )
            throw validationError();
        const data = input as Record<string, unknown>;
        if (
            Object.keys(data).sort().join(',') !==
                'checkIn,checkOut,guests,roomId' ||
            typeof data.roomId !== 'string' ||
            !uuid.test(data.roomId)
        )
            throw validationError();
        const parsed = dates(data);
        const roomId = data.roomId;
        const bodyHash = createHash('sha256')
            .update(
                JSON.stringify({
                    roomId,
                    checkIn: parsed.checkIn,
                    checkOut: parsed.checkOut,
                    guests: parsed.guests,
                }),
            )
            .digest('hex');
        return this.prisma.$transaction(async (tx) => {
            // Serialize retries from one guest, then serialize all requests for one room.
            await tx.$queryRaw`SELECT id FROM users WHERE id = ${userId}::uuid FOR UPDATE`;
            const previous = await tx.bookingKey.findUnique({
                where: { guestId_key: { guestId: userId, key } },
                include: { booking: true },
            });
            if (previous) {
                if (previous.bodyHash !== bodyHash) throw reused();
                return {
                    ...bookingJson(previous.booking),
                    status: BookingStatus.CONFIRMED,
                };
            }
            await tx.$queryRaw`SELECT id FROM rooms WHERE id = ${roomId}::uuid FOR UPDATE`;
            const room = await tx.room.findUnique({
                where: { id: roomId },
                include: { roomType: true },
            });
            if (
                !room ||
                !room.active ||
                !room.roomType.active ||
                room.status === RoomStatus.MAINTENANCE ||
                parsed.guests > room.roomType.capacity
            )
                throw unavailable();
            if (
                await tx.booking.count({
                    where: { roomId, ...overlap(parsed.from, parsed.to) },
                })
            )
                throw unavailable();
            const total = room.roomType.nightlyPriceVnd * BigInt(parsed.nights);
            if (total > BigInt(Number.MAX_SAFE_INTEGER))
                throw validationError();
            const booking = await tx.booking.create({
                data: {
                    code: `BK-${randomBytes(4).toString('hex').toUpperCase()}`,
                    guestId: userId,
                    roomId,
                    checkInDate: parsed.from,
                    checkOutDate: parsed.to,
                    guests: parsed.guests,
                    nightlyPriceSnapshotVnd: room.roomType.nightlyPriceVnd,
                    totalAmountVnd: total,
                },
            });
            await tx.bookingKey.create({
                data: { guestId: userId, key, bodyHash, bookingId: booking.id },
            });
            return bookingJson(booking);
        });
    }

    async mine(userId: string) {
        return {
            items: (
                await this.prisma.booking.findMany({
                    where: { guestId: userId },
                    orderBy: { createdAt: 'desc' },
                })
            ).map(bookingJson),
        };
    }
    async detail(id: string, request: AuthenticatedRequest) {
        if (!uuid.test(id)) throw validationError();
        const row = await this.prisma.booking.findUnique({
            where: { id },
            include: { room: true },
        });
        if (!row) throw missing();
        assertBookingAccess(request.user, row.guestId);
        return {
            ...bookingJson(row),
            room: {
                id: row.room.id,
                number: row.room.number,
                status: row.room.status,
            },
        };
    }
    async cancel(id: string, userId: string) {
        if (!uuid.test(id)) throw validationError();
        return this.prisma.$transaction(async (tx) => {
            const current = await tx.booking.findUnique({ where: { id } });
            if (!current || current.guestId !== userId) throw missing();
            await tx.$queryRaw`SELECT id FROM rooms WHERE id = ${current.roomId}::uuid FOR UPDATE`;
            const updated = await tx.booking.updateMany({
                where: { id, guestId: userId, status: BookingStatus.CONFIRMED },
                data: { status: BookingStatus.CANCELLED },
            });
            if (!updated.count)
                throw new ConflictException(
                    err(
                        'INVALID_STATE',
                        'Không thể hủy booking ở trạng thái hiện tại',
                    ),
                );
            return bookingJson(
                (await tx.booking.findUnique({ where: { id } }))!,
            );
        });
    }
}
