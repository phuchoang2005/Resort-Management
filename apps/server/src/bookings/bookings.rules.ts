import { ConflictException, NotFoundException } from '@nestjs/common';
import { BookingStatus, Prisma } from '@prisma/client';

export const err = (code: string, message: string) => ({
    error: { code, message, details: {} },
});
export const unavailable = () =>
    new ConflictException(
        err(
            'ROOM_UNAVAILABLE',
            'Phòng không còn trống trong khoảng ngày đã chọn',
        ),
    );
export const reused = () =>
    new ConflictException(
        err('IDEMPOTENCY_KEY_REUSED', 'Khóa đã dùng cho yêu cầu khác'),
    );
export const missing = () =>
    new NotFoundException(err('NOT_FOUND', 'Không tìm thấy booking'));
export const pendingServices = () =>
    new ConflictException(
        err(
            'INVALID_STATE',
            'Còn dịch vụ chưa hoàn tất. Hãy hoàn thành hoặc hủy trước.',
        ),
    );
export const invalidCheckIn = () =>
    new ConflictException(
        err(
            'INVALID_STATE',
            'Không thể nhận phòng cho booking ở trạng thái hiện tại',
        ),
    );

export const overlap = (from: Date, to: Date): Prisma.BookingWhereInput => ({
    status: { in: [BookingStatus.CONFIRMED, BookingStatus.CHECKED_IN] },
    checkInDate: { lt: to },
    checkOutDate: { gt: from },
});

export async function hasPendingServices(
    tx: Prisma.TransactionClient,
    bookingId: string,
) {
    return (
        (await tx.serviceBooking.count({
            where: { bookingId, status: 'BOOKED' },
        })) > 0
    );
}
