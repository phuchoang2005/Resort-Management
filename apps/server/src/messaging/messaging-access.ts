import { ConflictException, NotFoundException } from '@nestjs/common';
import {
    BookingStatus,
    Role,
    type Booking,
    type Conversation,
    type Prisma,
} from '@prisma/client';
import { forbidden } from '../auth/auth.errors.js';

export const missing = () =>
    new NotFoundException({
        error: {
            code: 'NOT_FOUND',
            message: 'Không tìm thấy dữ liệu yêu cầu',
            details: {},
        },
    });

export const closedStay = () =>
    new ConflictException({
        error: {
            code: 'INVALID_STATE',
            message: 'Kỳ ở không ở trạng thái đang lưu trú',
            details: {},
        },
    });

export const reusedKey = () =>
    new ConflictException({
        error: {
            code: 'IDEMPOTENCY_KEY_REUSED',
            message: 'Khóa đã dùng cho yêu cầu khác',
            details: {},
        },
    });

type Participant = { id: string; role: Role; active: boolean };

export function allowedPair(
    a: Participant,
    b: Participant,
    booking?: Pick<Booking, 'guestId'>,
): boolean {
    if (a.id === b.id || !a.active || !b.active) return false;
    if (booking) {
        return (
            (a.role === Role.STAFF &&
                b.role === Role.GUEST &&
                b.id === booking.guestId) ||
            (b.role === Role.STAFF &&
                a.role === Role.GUEST &&
                a.id === booking.guestId)
        );
    }
    return (
        (a.role === Role.STAFF &&
            (b.role === Role.STAFF || b.role === Role.ADMIN)) ||
        (a.role === Role.ADMIN && b.role === Role.STAFF)
    );
}

export function memberIds(conversation: Conversation): [string, string] {
    return [conversation.memberAId, conversation.memberBId];
}

export function assertMember(conversation: Conversation, userId: string): void {
    if (!memberIds(conversation).includes(userId)) throw forbidden();
}

export async function lockBooking(tx: Prisma.TransactionClient, id: string) {
    await tx.$queryRaw`SELECT id FROM bookings WHERE id = ${id}::uuid FOR UPDATE`;
    const booking = await tx.booking.findUnique({ where: { id } });
    if (!booking) throw missing();
    return booking;
}

export async function lockConversation(
    tx: Prisma.TransactionClient,
    id: string,
    userId: string,
) {
    const initial = await tx.conversation.findUnique({ where: { id } });
    if (!initial) throw missing();
    assertMember(initial, userId);
    const booking = initial.bookingId
        ? await lockBooking(tx, initial.bookingId)
        : undefined;
    await tx.$queryRaw`SELECT id FROM conversations WHERE id = ${id}::uuid FOR UPDATE`;
    const conversation = await tx.conversation.findUnique({ where: { id } });
    if (!conversation || conversation.bookingId !== initial.bookingId)
        throw missing();
    assertMember(conversation, userId);
    return { conversation, booking };
}

export async function assertParticipants(
    tx: Prisma.TransactionClient,
    ids: [string, string],
    booking?: Pick<Booking, 'guestId'>,
) {
    await tx.$queryRaw`SELECT id FROM users WHERE id IN (${ids[0]}::uuid, ${ids[1]}::uuid) ORDER BY id FOR SHARE`;
    const [a, b] = await tx.user.findMany({
        where: { id: { in: ids } },
        select: { id: true, role: true, active: true },
    });
    if (!a || !b || !allowedPair(a, b, booking)) throw forbidden();
}

export async function assertWritable(
    tx: Prisma.TransactionClient,
    conversation: Conversation,
    booking?: Pick<Booking, 'guestId' | 'status'>,
) {
    await assertParticipants(tx, memberIds(conversation), booking);
    if (booking && booking.status !== BookingStatus.CHECKED_IN)
        throw closedStay();
}
