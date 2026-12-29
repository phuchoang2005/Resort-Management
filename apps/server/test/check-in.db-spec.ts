import { randomUUID } from 'node:crypto';
import type { INestApplication } from '@nestjs/common';
import { DocumentBuilder, SwaggerModule } from '@nestjs/swagger';
import { Test } from '@nestjs/testing';
import { RoomStatus, type Booking, type Room } from '@prisma/client';
import request from 'supertest';
import type { App } from 'supertest/types.js';
import { AppModule } from '../src/app.module.js';
import { TokenService } from '../src/auth/token.service.js';
import { configureMessagingWebSocket } from '../src/messaging/message.gateway.js';
import { PrismaService } from '../src/prisma/prisma.service.js';

const guestId = '11111111-1111-4111-8111-111111111111';
const otherGuestId = 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa';
const staffId = '22222222-2222-4222-8222-222222222222';
const adminId = '33333333-3333-4333-8333-333333333333';
const prefix = '/api/v1';

const localDay = new Intl.DateTimeFormat('en-CA', {
    timeZone: 'Asia/Ho_Chi_Minh',
});
const today = localDay.format(new Date());
const date = (offset: number) =>
    new Date(Date.parse(today) + offset * 86_400_000);

describe('staff check-in and invoice API against PostgreSQL', () => {
    let app: INestApplication<App>;
    let prisma: PrismaService;
    let token: (id: string) => string;
    let room: Room;
    let booking: Booking;
    let roomTypeId: string;

    async function startApp() {
        vi.stubEnv('JWT_SECRET', 'phase-one-test-secret-more-than-32-bytes');
        const module = await Test.createTestingModule({
            imports: [AppModule],
        }).compile();
        app = module.createNestApplication({ logger: false });
        configureMessagingWebSocket(app);
        app.setGlobalPrefix('api/v1');
        await app.init();
        prisma = app.get(PrismaService);
        const tokens = app.get(TokenService);
        token = (id) => tokens.sign(id);
    }

    beforeAll(async () => {
        await startApp();
        const roomType = await prisma.roomType.create({
            data: {
                name: 'Check-in test',
                capacity: 2,
                nightlyPriceVnd: 900000n,
            },
        });
        roomTypeId = roomType.id;
    });

    beforeEach(async () => {
        room = await prisma.room.create({
            data: { number: randomUUID(), roomTypeId },
        });
        booking = await prisma.booking.create({
            data: {
                code: randomUUID(),
                roomId: room.id,
                guestId,
                guests: 2,
                checkInDate: date(0),
                checkOutDate: date(2),
                nightlyPriceSnapshotVnd: 900000n,
                totalAmountVnd: 1800000n,
            },
        });
    });

    afterEach(async () => {
        await prisma.pushJob.deleteMany({
            where: { message: { conversation: { bookingId: booking.id } } },
        });
        await prisma.message.deleteMany({
            where: { conversation: { bookingId: booking.id } },
        });
        await prisma.conversation.deleteMany({
            where: { bookingId: booking.id },
        });
        await prisma.supportRequest.deleteMany({
            where: { bookingId: booking.id },
        });
        await prisma.paymentRecord.deleteMany({
            where: { invoice: { bookingId: booking.id } },
        });
        await prisma.invoiceItem.deleteMany({
            where: { invoice: { bookingId: booking.id } },
        });
        await prisma.invoice.deleteMany({ where: { bookingId: booking.id } });
        await prisma.booking.delete({ where: { id: booking.id } });
        await prisma.room.delete({ where: { id: room.id } });
    });

    afterAll(async () => {
        if (roomTypeId)
            await prisma.roomType.delete({ where: { id: roomTypeId } });
        await app?.close();
        vi.unstubAllEnvs();
    });

    const checkIn = (id = staffId) =>
        request(app.getHttpServer())
            .post(`${prefix}/staff/bookings/${booking.id}/check-in`)
            .set('Authorization', `Bearer ${token(id)}`);
    const get = (path: string, id: string) =>
        request(app.getHttpServer())
            .get(`${prefix}${path}`)
            .set('Authorization', `Bearer ${token(id)}`);

    const payment = (key: string, actor = staffId, id = booking.id) =>
        request(app.getHttpServer())
            .post(`${prefix}/staff/bookings/${id}/record-payment`)
            .set('Authorization', `Bearer ${token(actor)}`)
            .set('Idempotency-Key', key);

    it('checks staff access and rejects client payment overrides', async () => {
        const key = randomUUID();
        await payment(key, guestId).send({ method: 'CASH' }).expect(403);
        await payment('invalid').send({ method: 'CASH' }).expect(400);
        await payment(key).send({ method: 'CASH', amountVnd: 1 }).expect(400);
        await payment(key)
            .send({ method: 'CASH', recordedBy: staffId })
            .expect(400);
        await payment(key).send({ method: 'CARD' }).expect(400);
        await payment(key).send({ method: 'TRANSFER' }).expect(409);
    });

    it('serializes staff payments and replays only the original intent', async () => {
        await checkIn().expect(200);
        const staff = [staffId, 'c1000000-0000-4000-8000-000000000004'];
        const key = randomUUID();
        const results = await Promise.all(
            staff.map((actor) => payment(key, actor).send({ method: 'CASH' })),
        );
        expect(results.map((r) => r.status).sort()).toEqual([200, 409]);
        const winner = results.findIndex((r) => r.status === 200);
        const paid = results[winner].body;
        expect(paid).toMatchObject({ paidVnd: 1800000, balanceVnd: 0 });
        expect(
            await prisma.paymentRecord.count({
                where: { invoice: { bookingId: booking.id } },
            }),
        ).toBe(1);
        expect(
            (
                await payment(key, staff[winner])
                    .send({ method: 'CASH' })
                    .expect(200)
            ).body,
        ).toEqual(paid);
        const changedMethod = await payment(key, staff[winner])
            .send({ method: 'TRANSFER' })
            .expect(409);
        const changedBooking = await payment(key, staff[winner], randomUUID())
            .send({ method: 'CASH' })
            .expect(409);
        expect(changedMethod.body.error.code).toBe('IDEMPOTENCY_KEY_REUSED');
        expect(changedBooking.body.error.code).toBe('IDEMPOTENCY_KEY_REUSED');
        await app.close();
        await startApp();
        for (const actor of [guestId, staffId]) {
            expect(
                (
                    await get(`/bookings/${booking.id}/invoice`, actor).expect(
                        200,
                    )
                ).body,
            ).toEqual(paid);
        }
    });

    const checkOut = (actor = staffId) =>
        request(app.getHttpServer())
            .post(`${prefix}/staff/bookings/${booking.id}/check-out`)
            .set('Authorization', `Bearer ${token(actor)}`);

    it('rejects unauthorized, closed and unpaid stays without creating cleaning work', async () => {
        await checkOut(guestId).expect(403);
        await checkOut().expect(409);
        await checkIn().expect(200);
        expect((await checkOut().expect(409)).body.error.code).toBe(
            'PAYMENT_REQUIRED',
        );
        expect(
            await prisma.supportRequest.count({
                where: { bookingId: booking.id },
            }),
        ).toBe(0);
        expect(
            await prisma.room.findUnique({ where: { id: room.id } }),
        ).toMatchObject({ status: 'OCCUPIED' });
        expect(
            await prisma.booking.findUnique({ where: { id: booking.id } }),
        ).toMatchObject({ status: 'CHECKED_IN' });
    });

    it('rolls back a failed cleaning insert and hands one concurrent checkout to the assignee', async () => {
        await checkIn().expect(200);
        await payment(randomUUID()).send({ method: 'CASH' }).expect(200);
        const duplicate = await prisma.supportRequest.create({
            data: {
                bookingId: booking.id,
                roomId: room.id,
                type: 'HOUSEKEEPING',
                source: 'CHECKOUT',
                description: 'Dọn phòng',
            },
        });
        await checkOut().expect(500);
        expect(
            await prisma.booking.findUnique({ where: { id: booking.id } }),
        ).toMatchObject({ status: 'CHECKED_IN' });
        expect(
            await prisma.room.findUnique({ where: { id: room.id } }),
        ).toMatchObject({ status: 'OCCUPIED' });
        await prisma.supportRequest.delete({ where: { id: duplicate.id } });

        const conversation = await request(app.getHttpServer())
            .post(`${prefix}/conversations`)
            .set('Authorization', `Bearer ${token(guestId)}`)
            .send({ peerId: staffId, bookingId: booking.id })
            .expect(201);
        const path = `/conversations/${conversation.body.id}/messages`;
        const send = (key: string) =>
            request(app.getHttpServer())
                .post(prefix + path)
                .set('Authorization', `Bearer ${token(guestId)}`)
                .set('Idempotency-Key', key)
                .send({ body: 'Trả phòng' });
        const originalKey = randomUUID();
        const original = await send(originalKey).expect(201);
        const raceKey = randomUUID();
        const [first, second, message] = await Promise.all([
            checkOut(),
            checkOut(),
            send(raceKey),
        ]);
        const attempts = [first, second];
        expect([201, 409]).toContain(message.status);
        if (message.status === 201)
            expect((await send(raceKey).expect(201)).body).toEqual(
                message.body,
            );
        await send(randomUUID()).expect(409);
        expect((await send(originalKey).expect(201)).body).toEqual(
            original.body,
        );
        expect(
            (await get(path, guestId).expect(200)).body.items,
        ).toContainEqual(original.body);
        expect(attempts.map((r) => r.status).sort()).toEqual([200, 409]);
        expect(attempts.find((r) => r.status === 409)?.body.error.code).toBe(
            'INVALID_STATE',
        );
        const result = attempts.find((r) => r.status === 200)!.body;
        expect(result.booking.status).toBe('CHECKED_OUT');
        expect(result.room).toMatchObject({ id: room.id, status: 'DIRTY' });
        expect(result.request).toMatchObject({
            bookingId: booking.id,
            roomId: room.id,
            type: 'HOUSEKEEPING',
            source: 'CHECKOUT',
            status: 'NEW',
            history: [{ fromStatus: null, toStatus: 'NEW' }],
        });
        expect(
            await prisma.supportRequest.count({
                where: { bookingId: booking.id },
            }),
        ).toBe(1);
        const queue = await get('/staff/requests?status=NEW', staffId).expect(
            200,
        );
        expect(queue.body.items).toContainEqual(
            expect.objectContaining({ id: result.request.id }),
        );
        const action = (name: string, actor = staffId) =>
            request(app.getHttpServer())
                .post(`${prefix}/staff/requests/${result.request.id}/${name}`)
                .set('Authorization', `Bearer ${token(actor)}`);
        await action('decline').send({ reason: 'Bận' }).expect(409);
        await action('claim').expect(200);
        await action('complete', 'c1000000-0000-4000-8000-000000000004').expect(
            403,
        );
        expect(
            await prisma.room.findUnique({ where: { id: room.id } }),
        ).toMatchObject({ status: 'DIRTY' });
        await action('complete').expect(200);
        const rooms = await get('/staff/rooms', staffId).expect(200);
        expect(rooms.body.items).toContainEqual(
            expect.objectContaining({ id: room.id, status: 'AVAILABLE' }),
        );
        await checkOut().expect(409);
    });

    async function expectUnchanged(roomStatus: RoomStatus) {
        expect(
            await prisma.booking.findUniqueOrThrow({
                where: { id: booking.id },
            }),
        ).toMatchObject({ status: 'CONFIRMED' });
        expect(
            await prisma.room.findUniqueOrThrow({ where: { id: room.id } }),
        ).toMatchObject({ status: roomStatus });
        expect(
            await prisma.invoice.count({ where: { bookingId: booking.id } }),
        ).toBe(0);
        expect(
            await prisma.invoiceItem.count({
                where: { referenceId: booking.id },
            }),
        ).toBe(0);
    }

    it('commits one concurrent check-in, preserves the booked price and reloads both staff lists', async () => {
        await prisma.roomType.update({
            where: { id: roomTypeId },
            data: { nightlyPriceVnd: 1200000n },
        });
        const results = await Promise.all([checkIn(), checkIn()]);
        expect(
            results.map(({ status }) => status).sort((a, b) => a - b),
        ).toEqual([200, 409]);
        expect(
            results.find(({ status }) => status === 409)?.body.error.code,
        ).toBe('INVALID_STATE');
        expect(
            results.find(({ status }) => status === 200)?.body,
        ).toMatchObject({
            booking: {
                id: booking.id,
                status: 'CHECKED_IN',
                roomNumber: room.number,
            },
            room: { id: room.id, status: 'OCCUPIED' },
        });

        const invoices = await prisma.invoice.findMany({
            where: { bookingId: booking.id },
            include: { items: true },
        });
        expect(invoices).toHaveLength(1);
        const invoice = invoices[0];
        expect(invoice.items).toHaveLength(1);
        expect(invoice.items[0]).toMatchObject({
            type: 'ROOM',
            referenceId: booking.id,
            amountVnd: 1800000n,
        });
        await expect(
            prisma.invoiceItem.create({
                data: {
                    invoiceId: invoice.id,
                    type: 'ROOM',
                    referenceId: booking.id,
                    amountVnd: 1n,
                    active: false,
                },
            }),
        ).rejects.toMatchObject({ code: 'P2002' });
        await prisma.invoiceItem.createMany({
            data: [
                {
                    invoiceId: invoice.id,
                    type: 'SERVICE',
                    referenceId: randomUUID(),
                    amountVnd: 100000n,
                },
                {
                    invoiceId: invoice.id,
                    type: 'SERVICE',
                    referenceId: randomUUID(),
                    amountVnd: 200000n,
                    active: false,
                },
            ],
        });

        const invoicePath = `/bookings/${booking.id}/invoice`;
        const owner = await get(invoicePath, guestId).expect(200);
        expect(owner.body).toMatchObject({
            bookingId: booking.id,
            totalVnd: 1900000,
            paidVnd: 0,
            balanceVnd: 1900000,
            items: [
                {
                    type: 'ROOM',
                    referenceId: booking.id,
                    amountVnd: 1800000,
                    active: true,
                },
                expect.objectContaining({ type: 'SERVICE' }),
                expect.objectContaining({ type: 'SERVICE' }),
            ],
        });
        expect((await get(invoicePath, staffId).expect(200)).body).toEqual(
            owner.body,
        );
        await get(invoicePath, otherGuestId).expect(403);
        await get(invoicePath, adminId).expect(403);

        const bookings = await get(
            `/staff/bookings?date=${today}&status=CHECKED_IN`,
            staffId,
        ).expect(200);
        expect(bookings.body.items).toContainEqual(
            expect.objectContaining({
                id: booking.id,
                guestName: 'Trần Nguyễn Đăng Khoa',
                roomNumber: room.number,
                status: 'CHECKED_IN',
            }),
        );
        const departures = await get(
            `/staff/bookings?date=${date(2).toISOString().slice(0, 10)}`,
            staffId,
        ).expect(200);
        expect(departures.body.items).not.toContainEqual(
            expect.objectContaining({ id: booking.id }),
        );
        const rooms = await get('/staff/rooms', staffId).expect(200);
        expect(rooms.body.items).toContainEqual(
            expect.objectContaining({
                id: room.id,
                status: 'OCCUPIED',
                roomType: {
                    id: roomTypeId,
                    name: 'Check-in test',
                    capacity: 2,
                },
            }),
        );
    });

    it.each([RoomStatus.DIRTY, RoomStatus.MAINTENANCE, RoomStatus.OCCUPIED])(
        'rejects %s rooms without writes',
        async (status) => {
            await prisma.room.update({
                where: { id: room.id },
                data: { status },
            });
            const response = await checkIn().expect(409);
            expect(response.body.error.code).toBe('INVALID_STATE');
            await expectUnchanged(status);
        },
    );

    it.each([
        [1, 3],
        [-2, 0],
    ])(
        'rejects stays outside the local date window (%s, %s)',
        async (arrival, departure) => {
            await prisma.booking.update({
                where: { id: booking.id },
                data: {
                    checkInDate: date(arrival),
                    checkOutDate: date(departure),
                },
            });
            const response = await checkIn().expect(409);
            expect(response.body.error.code).toBe('INVALID_STATE');
            await expectUnchanged(RoomStatus.AVAILABLE);
        },
    );

    it('checks the resort date when the UTC calendar is still on the previous day', async () => {
        await prisma.booking.update({
            where: { id: booking.id },
            data: {
                checkInDate: new Date('2030-02-02'),
                checkOutDate: new Date('2030-02-03'),
            },
        });
        vi.useFakeTimers({ toFake: ['Date'] });
        try {
            vi.setSystemTime(new Date('2030-02-01T17:01:00Z'));
            await checkIn().expect(200);
        } finally {
            vi.useRealTimers();
        }
    });

    it('rolls back booking, room and invoice when the database rejects the room line', async () => {
        await prisma.booking.update({
            where: { id: booking.id },
            data: { totalAmountVnd: 7777777n },
        });
        await prisma.$executeRaw`ALTER TABLE invoice_items ADD CONSTRAINT test_reject_check_in_line CHECK (amount_vnd <> 7777777) NOT VALID`;
        try {
            await checkIn().expect(500);
            await expectUnchanged(RoomStatus.AVAILABLE);
        } finally {
            await prisma.$executeRaw`ALTER TABLE invoice_items DROP CONSTRAINT test_reject_check_in_line`;
        }
    });

    it('refuses unsafe invoice totals instead of rounding monetary values', async () => {
        await checkIn().expect(200);
        const invoice = await prisma.invoice.findUniqueOrThrow({
            where: { bookingId: booking.id },
        });
        await prisma.invoiceItem.create({
            data: {
                invoiceId: invoice.id,
                type: 'SERVICE',
                referenceId: randomUUID(),
                amountVnd: BigInt(Number.MAX_SAFE_INTEGER),
            },
        });
        const response = await get(
            `/bookings/${booking.id}/invoice`,
            guestId,
        ).expect(500);
        expect(response.body.error.code).toBe('INTERNAL_ERROR');
    });

    it('enforces staff access and validates filters', async () => {
        await checkIn(guestId).expect(403);
        await checkIn(adminId).expect(403);
        await get('/staff/rooms', adminId).expect(403);
        await get('/staff/bookings', guestId).expect(403);
        await get('/staff/bookings?date=2027-02-30', staffId).expect(400);
        await get('/staff/bookings?status=UNKNOWN', staffId).expect(400);
        await get(`/bookings/${booking.id}/invoice`, guestId).expect(404);
        await expectUnchanged(RoomStatus.AVAILABLE);
    });

    it('publishes the check-in and invoice responses in OpenAPI', () => {
        const document = SwaggerModule.createDocument(
            app,
            new DocumentBuilder().setTitle('Test').setVersion('1').build(),
        );
        expect(
            document.paths[`${prefix}/staff/bookings/{id}/check-in`].post
                ?.responses['409'],
        ).toBeDefined();
        expect(document.components?.schemas?.InvoiceDto).toBeDefined();
        expect(document.components?.schemas?.StaffRoomTypeDto).toBeDefined();
    });
});
