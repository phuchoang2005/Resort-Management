import {
    ConflictException,
    ForbiddenException,
    NotFoundException,
} from '@nestjs/common';
import type {
    BookingStatus,
    CustomServiceStatus,
    Prisma,
} from '@prisma/client';

const body = (code: string, message: string) => ({
    error: { code, message, details: {} },
});

export const notFound = () =>
    new NotFoundException(
        body('NOT_FOUND', 'Không tìm thấy kỳ ở, dịch vụ hoặc yêu cầu.'),
    );
export const forbidden = (message = 'Không có quyền truy cập.') =>
    new ForbiddenException(body('FORBIDDEN', message));
export const invalidState = (
    message = 'Không thể thực hiện thao tác ở trạng thái hiện tại.',
) => new ConflictException(body('INVALID_STATE', message));

export function requireLiveOffer(status: CustomServiceStatus) {
    if (status === 'EXPIRED') {
        throw new ConflictException(
            body('OFFER_EXPIRED', 'Phương án đã hết hạn.'),
        );
    }
    if (status !== 'OFFERED') throw invalidState();
}

export async function expireOffers(
    db: Prisma.TransactionClient,
    where: Prisma.CustomServiceRequestWhereInput,
) {
    await db.customServiceRequest.updateMany({
        where: {
            ...where,
            status: 'OFFERED',
            offerExpiresAt: { lte: new Date() },
        },
        data: { status: 'EXPIRED' },
    });
}

export async function lockBooking(tx: Prisma.TransactionClient, id: string) {
    await tx.$queryRaw`SELECT id FROM bookings WHERE id = ${id}::uuid FOR UPDATE`;
    return tx.booking.findUnique({
        where: { id },
        select: { id: true, guestId: true, guests: true, status: true },
    });
}

// New charges need a current stay whose invoice has no payment yet.
export async function openInvoice(
    tx: Prisma.TransactionClient,
    booking: { id: string; status: BookingStatus },
) {
    if (booking.status !== 'CHECKED_IN') {
        throw invalidState(
            booking.status === 'CHECKED_OUT'
                ? 'Kỳ ở đã trả phòng.'
                : 'Kỳ ở chưa nhận phòng.',
        );
    }
    const invoice = await tx.invoice.findUnique({
        where: { bookingId: booking.id },
        select: { id: true, payment: { select: { invoiceId: true } } },
    });
    if (!invoice) throw invalidState('Kỳ ở chưa có hóa đơn.');
    if (invoice.payment) throw invalidState('Hóa đơn đã thanh toán.');
    return invoice.id;
}
