import { randomUUID } from 'node:crypto';
import { PrismaService } from '../src/prisma/prisma.service.js';
import { BookingsService } from '../src/bookings/bookings.service.js';

const roomId = '55555555-5555-4555-8555-555555555555';
const guestA = '11111111-1111-4111-8111-111111111111';
const guestB = 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa';

describe('booking transaction against PostgreSQL', () => {
    const prisma = new PrismaService();
    const service = new BookingsService(prisma);
    const bookingIds: string[] = [];
    afterAll(async () => {
        await prisma.bookingKey.deleteMany({
            where: { bookingId: { in: bookingIds } },
        });
        await prisma.booking.deleteMany({ where: { id: { in: bookingIds } } });
        await prisma.$disconnect();
    });

    it('permits exactly one of two competing guests and preserves idempotency', async () => {
        const day = 10 + Math.floor(Math.random() * 10);
        const checkIn = `2030-02-${day}`;
        const checkOut = `2030-02-${day + 2}`;
        const body = { roomId, checkIn, checkOut, guests: 2 };
        const keyA = randomUUID();
        const keyB = randomUUID();
        const results = await Promise.allSettled([
            service.create(guestA, keyA, body),
            service.create(guestB, keyB, body),
        ]);
        const wins = results.filter((result) => result.status === 'fulfilled');
        const losses = results.filter((result) => result.status === 'rejected');
        expect(wins).toHaveLength(1);
        expect(losses).toHaveLength(1);
        const winner = wins[0] as PromiseFulfilledResult<
            Awaited<ReturnType<typeof service.create>>
        >;
        bookingIds.push(winner.value.id);
        expect(winner.value.code).toMatch(/^BK-[0-9A-F]{8}$/);
        expect(
            (losses[0] as PromiseRejectedResult).reason.getResponse().error
                .code,
        ).toBe('ROOM_UNAVAILABLE');
        expect(
            await prisma.booking.count({
                where: {
                    roomId,
                    checkInDate: new Date(`${checkIn}T00:00:00Z`),
                    checkOutDate: new Date(`${checkOut}T00:00:00Z`),
                },
            }),
        ).toBe(1);
        const winnerGuest = results[0].status === 'fulfilled' ? guestA : guestB;
        const winnerKey = results[0].status === 'fulfilled' ? keyA : keyB;
        const otherGuest = winnerGuest === guestA ? guestB : guestA;
        expect(
            (await service.mine(winnerGuest)).items.some(
                (item) => item.id === winner.value.id,
            ),
        ).toBe(true);
        await expect(
            service.detail(winner.value.id, {
                user: { id: otherGuest, role: 'GUEST' },
            } as Parameters<typeof service.detail>[1]),
        ).rejects.toMatchObject({ status: 403 });
        expect(
            (
                await service.detail(winner.value.id, {
                    user: { id: winnerGuest, role: 'GUEST' },
                } as Parameters<typeof service.detail>[1])
            ).id,
        ).toBe(winner.value.id);
        expect((await service.create(winnerGuest, winnerKey, body)).id).toBe(
            winner.value.id,
        );
        await expect(
            service.create(winnerGuest, winnerKey, { ...body, guests: 1 }),
        ).rejects.toMatchObject({ status: 409 });
        await expect(
            service.create(winnerGuest, randomUUID(), {
                ...body,
                checkOut: checkIn,
            }),
        ).rejects.toMatchObject({ status: 400 });
        expect(winner.value.totalAmountVnd).toBe(
            winner.value.nightlyPriceSnapshotVnd * 2,
        );
        const adjacent = await service.create(winnerGuest, randomUUID(), {
            ...body,
            checkIn: checkOut,
            checkOut: `2030-02-${day + 3}`,
        });
        expect(adjacent.roomId).toBe(roomId);
        bookingIds.push(adjacent.id);
        expect(
            (await service.cancel(winner.value.id, winnerGuest)).status,
        ).toBe('CANCELLED');
        await expect(
            service.cancel(winner.value.id, winnerGuest),
        ).rejects.toMatchObject({ status: 409 });
        expect(
            (await service.create(winnerGuest, winnerKey, body)).status,
        ).toBe('CONFIRMED');
    });
});
