import { randomUUID } from 'node:crypto';
import type { INestApplication } from '@nestjs/common';
import { Test } from '@nestjs/testing';
import request from 'supertest';
import type { App } from 'supertest/types.js';
import { AppModule } from '../src/app.module.js';
import { TokenService } from '../src/auth/token.service.js';
import { configureMessagingWebSocket } from '../src/messaging/message.gateway.js';
import { PrismaService } from '../src/prisma/prisma.service.js';

const guestId = '11111111-1111-4111-8111-111111111111';
const otherGuestId = 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa';
const staffId = '22222222-2222-4222-8222-222222222222';
const prefix = '/api/v1';
const localDay = new Intl.DateTimeFormat('en-CA', {
    timeZone: 'Asia/Ho_Chi_Minh',
});
const day = '2030-03-05';
const at = (time: string, date = day) => new Date(`${date}T${time}:00+07:00`);

describe('service booking API against PostgreSQL', () => {
    let app: INestApplication<App>;
    let prisma: PrismaService;
    let tokens: TokenService;
    let roomTypeId: string;
    let serviceId: string;
    let bookingIds: string[];
    let roomIds: string[];

    beforeAll(async () => {
        vi.stubEnv('JWT_SECRET', 'phase-one-test-secret-more-than-32-bytes');
        const module = await Test.createTestingModule({
            imports: [AppModule],
        }).compile();
        app = module.createNestApplication({ logger: false });
        configureMessagingWebSocket(app);
        app.setGlobalPrefix('api/v1');
        await app.init();
        prisma = app.get(PrismaService);
        tokens = app.get(TokenService);
        roomTypeId = (
            await prisma.roomType.create({
                data: {
                    name: 'Service test',
                    capacity: 4,
                    nightlyPriceVnd: 900000n,
                },
            })
        ).id;
    });

    beforeEach(async () => {
        bookingIds = [];
        roomIds = [];
        serviceId = (
            await prisma.service.create({
                data: {
                    name: 'Spa test',
                    priceVnd: 300000n,
                    maxParticipants: 3,
                },
            })
        ).id;
    });

    afterEach(async () => {
        await prisma.idempotencyKey.deleteMany({
            where: { operation: 'service-booking' },
        });
        await prisma.supportRequest.deleteMany({
            where: { bookingId: { in: bookingIds } },
        });
        await prisma.paymentRecord.deleteMany({
            where: { invoice: { bookingId: { in: bookingIds } } },
        });
        await prisma.invoiceItem.deleteMany({
            where: { invoice: { bookingId: { in: bookingIds } } },
        });
        await prisma.invoice.deleteMany({
            where: { bookingId: { in: bookingIds } },
        });
        await prisma.serviceBooking.deleteMany({
            where: { bookingId: { in: bookingIds } },
        });
        await prisma.booking.deleteMany({ where: { id: { in: bookingIds } } });
        await prisma.room.deleteMany({ where: { id: { in: roomIds } } });
        await prisma.serviceSlot.deleteMany({ where: { serviceId } });
        await prisma.service.delete({ where: { id: serviceId } });
    });

    afterAll(async () => {
        if (roomTypeId)
            await prisma.roomType.delete({ where: { id: roomTypeId } });
        await app?.close();
        vi.unstubAllEnvs();
    });

    async function stay(
        guest = guestId,
        status: 'CONFIRMED' | 'CHECKED_IN' = 'CHECKED_IN',
    ) {
        const room = await prisma.room.create({
            data: { number: randomUUID(), roomTypeId, status: 'OCCUPIED' },
        });
        const id = randomUUID();
        await prisma.booking.create({
            data: {
                id,
                code: randomUUID(),
                roomId: room.id,
                guestId: guest,
                guests: 2,
                status,
                checkInDate: new Date('2030-03-01'),
                checkOutDate: new Date('2030-03-10'),
                nightlyPriceSnapshotVnd: 900000n,
                totalAmountVnd: 900000n,
                invoice: {
                    create: {
                        items: {
                            create: {
                                type: 'ROOM',
                                referenceId: id,
                                amountVnd: 900000n,
                            },
                        },
                    },
                },
            },
        });
        roomIds.push(room.id);
        bookingIds.push(id);
        return id;
    }

    const slot = (startsAt = at('10:00'), capacity = 5, active = true) =>
        prisma.serviceSlot.create({
            data: { serviceId, startsAt, capacity, active },
        });
    const get = (path: string, actor = guestId) =>
        request(app.getHttpServer())
            .get(prefix + path)
            .set('Authorization', `Bearer ${tokens.sign(actor)}`);
    const post = (path: string, actor = guestId) =>
        request(app.getHttpServer())
            .post(prefix + path)
            .set('Authorization', `Bearer ${tokens.sign(actor)}`);
    const book = (
        bookingId: string,
        body: object,
        actor = guestId,
        key: string = randomUUID(),
    ) =>
        post(`/bookings/${bookingId}/services`, actor)
            .set('Idempotency-Key', key)
            .send(body);
    const pay = (bookingId: string) =>
        post(`/staff/bookings/${bookingId}/record-payment`, staffId)
            .set('Idempotency-Key', randomUUID())
            .send({ method: 'CASH' });
    const items = (bookingId: string) =>
        prisma.invoiceItem.findMany({
            where: { invoice: { bookingId }, type: 'SERVICE' },
        });
    const code = (response: { body: { error: { code: string } } }) =>
        response.body.error.code;

    it('lists the active future slots of one resort day with remaining seats', async () => {
        const late = await slot(at('23:30'));
        const early = await slot(at('00:30'), 4);
        await slot(at('00:00', '2030-03-06'));
        await slot(at('12:00'), 5, false);
        await book(await stay(), { slotId: early.id, participants: 2 }).expect(
            201,
        );
        const path = `/services/${serviceId}/slots`;
        const response = await request(app.getHttpServer())
            .get(`${prefix}${path}?date=${day}`)
            .expect(200);
        expect(response.body.items).toEqual([
            {
                id: early.id,
                serviceId,
                startsAt: early.startsAt.toISOString(),
                capacity: 4,
                remaining: 2,
                active: true,
            },
            {
                id: late.id,
                serviceId,
                startsAt: late.startsAt.toISOString(),
                capacity: 5,
                remaining: 5,
                active: true,
            },
        ]);
        const past = await slot(new Date(Date.now() - 60_000));
        const today = await get(
            `${path}?date=${localDay.format(past.startsAt)}`,
        ).expect(200);
        expect(today.body.items).toEqual([]);
        for (const query of [
            '',
            '?date=2030-02-30',
            '?date=2030-3-5',
            `?date=${day}&date=${day}`,
        ]) {
            await get(path + query).expect(400);
        }
        await get(`/services/${randomUUID()}/slots?date=${day}`).expect(404);
        await prisma.service.update({
            where: { id: serviceId },
            data: { active: false },
        });
        await get(`${path}?date=${day}`).expect(404);
    });

    it('books with a price snapshot and one invoice item, and replays the same key', async () => {
        const bookingId = await stay();
        const { id: slotId } = await slot();
        const key = randomUUID();
        const body = {
            slotId,
            participants: 2,
            specialInstructions: '  Ít tinh dầu  ',
        };
        const created = await book(bookingId, body, guestId, key).expect(201);
        expect(created.body).toEqual({
            id: expect.any(String),
            bookingId,
            slotId,
            startsAt: at('10:00').toISOString(),
            status: 'BOOKED',
            source: 'CATALOG',
            priceSnapshotVnd: 300000,
            participants: 2,
            specialInstructions: 'Ít tinh dầu',
            cancelReason: null,
            serviceId,
            serviceName: 'Spa test',
        });
        await prisma.service.update({
            where: { id: serviceId },
            data: { priceVnd: 500000n },
        });
        expect(
            (await book(bookingId, body, guestId, key).expect(201)).body,
        ).toEqual(created.body);
        expect(
            code(
                await book(
                    bookingId,
                    { ...body, participants: 1 },
                    guestId,
                    key,
                ).expect(409),
            ),
        ).toBe('IDEMPOTENCY_KEY_REUSED');
        expect(await items(bookingId)).toMatchObject([
            {
                referenceId: created.body.id,
                serviceBookingId: created.body.id,
                amountVnd: 300000n,
                active: true,
            },
        ]);
        for (const actor of [guestId, staffId]) {
            expect(
                (
                    await get(`/bookings/${bookingId}/services`, actor).expect(
                        200,
                    )
                ).body.items,
            ).toEqual([created.body]);
        }
    });

    it('gives the last seats to only one of two racing guests', async () => {
        const [first, second] = [await stay(), await stay(otherGuestId)];
        const { id: slotId } = await slot(at('10:00'), 3);
        const results = await Promise.all([
            book(first, { slotId, participants: 2 }),
            book(second, { slotId, participants: 2 }, otherGuestId),
        ]);
        expect(results.map((r) => r.status).sort((a, b) => a - b)).toEqual([
            201, 409,
        ]);
        expect(code(results.find((r) => r.status === 409)!)).toBe(
            'SERVICE_FULL',
        );
        expect(await prisma.serviceBooking.count({ where: { slotId } })).toBe(
            1,
        );
    });

    it('rejects other guests, closed stays, bad input and unavailable slots', async () => {
        const bookingId = await stay();
        const { id: slotId } = await slot();
        await book(bookingId, { slotId }, otherGuestId).expect(403);
        await book(bookingId, { slotId }, staffId).expect(403);
        await get(`/bookings/${bookingId}/services`, otherGuestId).expect(403);
        await book(randomUUID(), { slotId }).expect(404);
        await book(bookingId, { slotId: randomUUID() }).expect(404);
        expect(
            code(
                await book(await stay(guestId, 'CONFIRMED'), { slotId }).expect(
                    409,
                ),
            ),
        ).toBe('INVALID_STATE');
        for (const body of [
            {},
            { slotId, participants: 0 },
            { slotId, participants: null },
            { slotId, participants: 3 },
            { slotId, specialInstructions: 'a'.repeat(501) },
            { slotId, amountVnd: 1 },
        ]) {
            expect(code(await book(bookingId, body).expect(400))).toBe(
                'VALIDATION_ERROR',
            );
        }
        await post(`/bookings/${bookingId}/services`)
            .send({ slotId })
            .expect(400);
        const past = await slot(new Date(Date.now() - 60_000));
        expect(
            code(await book(bookingId, { slotId: past.id }).expect(409)),
        ).toBe('SERVICE_ALREADY_STARTED');
        const closed = await slot(at('11:00'), 5, false);
        expect(
            code(await book(bookingId, { slotId: closed.id }).expect(409)),
        ).toBe('INVALID_STATE');
        expect(await items(bookingId)).toEqual([]);
    });

    it('cancels before the start, deactivates the invoice item and frees the seats', async () => {
        const bookingId = await stay();
        const { id: slotId } = await slot(at('10:00'), 2);
        const first = await book(bookingId, { slotId, participants: 2 }).expect(
            201,
        );
        const path = `/service-bookings/${first.body.id}/cancel`;
        await post(path, otherGuestId).expect(403);
        expect((await post(path).expect(200)).body).toMatchObject({
            status: 'CANCELLED',
            cancelReason: null,
        });
        await post(path).expect(409);
        await post(
            `/staff/service-bookings/${first.body.id}/complete`,
            staffId,
        ).expect(409);
        expect(await items(bookingId)).toMatchObject([{ active: false }]);

        const second = await book(bookingId, {
            slotId,
            participants: 2,
        }).expect(201);
        const staffCancel = `/staff/service-bookings/${second.body.id}/cancel`;
        await post(staffCancel, guestId).send({ reason: 'Bận' }).expect(403);
        await post(staffCancel, staffId).send({}).expect(400);
        await post(staffCancel, staffId).send({ reason: '  ' }).expect(400);
        expect(
            (
                await post(staffCancel, staffId)
                    .send({ reason: 'Trời mưa' })
                    .expect(200)
            ).body,
        ).toMatchObject({ status: 'CANCELLED', cancelReason: 'Trời mưa' });
        expect(await items(bookingId)).toMatchObject([
            { active: false },
            { active: false },
        ]);
        await post(`/service-bookings/${randomUUID()}/cancel`).expect(404);
    });

    it('refuses to cancel a started service but lets staff complete it', async () => {
        const bookingId = await stay();
        const { id: slotId } = await slot();
        const { body } = await book(bookingId, { slotId }).expect(201);
        await prisma.serviceBooking.update({
            where: { id: body.id },
            data: { startsAt: new Date(Date.now() - 60_000) },
        });
        expect(
            code(await post(`/service-bookings/${body.id}/cancel`).expect(409)),
        ).toBe('SERVICE_ALREADY_STARTED');
        await post(`/staff/service-bookings/${body.id}/cancel`, staffId)
            .send({ reason: 'Muộn' })
            .expect(409);
        const complete = `/staff/service-bookings/${body.id}/complete`;
        await post(complete, guestId).expect(403);
        expect((await post(complete, staffId).expect(200)).body.status).toBe(
            'DONE',
        );
        await post(complete, staffId).expect(409);
        expect(await items(bookingId)).toMatchObject([{ active: true }]);
    });

    it('lists the staff queue by resort day and status, naming custom services', async () => {
        const bookingId = await stay();
        const { id: slotId } = await slot(at('00:30'));
        const catalog = await book(bookingId, { slotId }).expect(201);
        const custom = await prisma.serviceBooking.create({
            data: {
                bookingId,
                source: 'CUSTOM',
                startsAt: at('08:00'),
                participants: 1,
                priceSnapshotVnd: 100000n,
            },
        });
        const queue = await get(
            `/staff/service-bookings?date=${day}&status=BOOKED`,
            staffId,
        ).expect(200);
        expect(queue.body.items).toMatchObject([
            {
                id: catalog.body.id,
                guestName: 'Trần Nguyễn Đăng Khoa',
                roomNumber: expect.any(String),
                serviceName: 'Spa test',
            },
            {
                id: custom.id,
                slotId: null,
                serviceId: null,
                serviceName: 'Dịch vụ riêng',
                priceSnapshotVnd: 100000,
            },
        ]);
        expect(
            (
                await get(
                    '/staff/service-bookings?date=2030-03-04',
                    staffId,
                ).expect(200)
            ).body.items,
        ).toEqual([]);
        await get('/staff/service-bookings?status=UNKNOWN', staffId).expect(
            400,
        );
        await get('/staff/service-bookings?date=2030-02-30', staffId).expect(
            400,
        );
        await get('/staff/service-bookings', guestId).expect(403);
    });

    it('blocks payment until the service is done, then pays and checks out', async () => {
        const bookingId = await stay();
        const { id: slotId } = await slot();
        const { body } = await book(bookingId, { slotId }).expect(201);
        await pay(bookingId).expect(409);
        await post(
            `/staff/service-bookings/${body.id}/complete`,
            staffId,
        ).expect(200);
        expect((await pay(bookingId).expect(200)).body).toMatchObject({
            totalVnd: 1200000,
            balanceVnd: 0,
        });
        expect(code(await book(bookingId, { slotId }).expect(409))).toBe(
            'INVALID_STATE',
        );
        await post(`/staff/bookings/${bookingId}/check-out`, staffId).expect(
            200,
        );
        expect(
            (await get(`/bookings/${bookingId}/services`).expect(200)).body
                .items,
        ).toMatchObject([{ id: body.id, status: 'DONE' }]);
    });

    it('does not cancel a booked service once payment is recorded', async () => {
        const bookingId = await stay();
        const { id: slotId } = await slot();
        const { body } = await book(bookingId, { slotId }).expect(201);
        const invoice = await prisma.invoice.findUniqueOrThrow({
            where: { bookingId },
        });
        await prisma.paymentRecord.create({
            data: {
                invoiceId: invoice.id,
                amountVnd: 1200000n,
                method: 'CASH',
                recordedBy: staffId,
                key: randomUUID(),
                response: {},
            },
        });
        expect(
            code(await post(`/service-bookings/${body.id}/cancel`).expect(409)),
        ).toBe('INVALID_STATE');
        await post(`/staff/service-bookings/${body.id}/cancel`, staffId)
            .send({ reason: 'Bận' })
            .expect(409);
        expect(await items(bookingId)).toMatchObject([{ active: true }]);
    });
});
