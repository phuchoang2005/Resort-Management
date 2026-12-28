import {
    InternalServerErrorException,
    NotFoundException,
} from '@nestjs/common';
import type { Booking, Prisma } from '@prisma/client';
import { err } from './bookings.rules.js';

export const staffBookingInclude = {
    guest: { select: { fullName: true } },
    room: true,
} satisfies Prisma.BookingInclude;

export function bookingJson(row: Booking) {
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
export function staffBookingJson(
    row: Prisma.BookingGetPayload<{ include: typeof staffBookingInclude }>,
) {
    return {
        ...bookingJson(row),
        guestName: row.guest.fullName,
        roomNumber: row.room.number,
    };
}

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
