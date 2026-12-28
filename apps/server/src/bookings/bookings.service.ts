import { ConflictException, Injectable } from '@nestjs/common';
import { BookingStatus, RoomStatus } from '@prisma/client';
import { createHash, randomBytes } from 'node:crypto';
import { PrismaService } from '../prisma/prisma.service.js';
import {
    assertBookingAccess,
    type AuthenticatedRequest,
} from '../auth/auth.guard.js';
import { validationError } from '../auth/auth.errors.js';
import { dates, uuid } from './bookings.input.js';
import {
    err,
    missing,
    overlap,
    reused,
    unavailable,
} from './bookings.rules.js';
import { bookingJson, readInvoice } from './bookings.view.js';

@Injectable()
export class BookingsService {
    constructor(private readonly prisma: PrismaService) {}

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
}
