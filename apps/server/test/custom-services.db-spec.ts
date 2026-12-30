import { randomUUID } from 'node:crypto';
import type { INestApplication } from '@nestjs/common';
import { DocumentBuilder, SwaggerModule } from '@nestjs/swagger';
import { Test } from '@nestjs/testing';
import type { Booking, Room } from '@prisma/client';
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
const fields = [
    'bookingId',
    'declineReason',
    'description',
    'id',
    'offer',
    'participants',
    'preferredAt',
    'serviceBookingId',
    'serviceId',
    'status',
];
const later = (hours: number) =>
    new Date(Date.now() + hours * 3_600_000).toISOString();

describe('custom service request API against PostgreSQL', () => {
    let app: INestApplication<App>;
    let prisma: PrismaService;
    let tokens: TokenService;
    let room: Room;
    let booking: Booking;
    let roomTypeId: string;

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
        const roomType = await prisma.roomType.create({
            data: {
                name: 'Custom service test',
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
                status: 'CHECKED_IN',
                checkInDate: new Date('2030-01-01'),
                checkOutDate: new Date('2030-01-03'),
                nightlyPriceSnapshotVnd: 900000n,
                totalAmountVnd: 1800000n,
            },
        });
        await prisma.invoice.create({
            data: {
                bookingId: booking.id,
                items: {
                    create: {
                        type: 'ROOM',
                        referenceId: booking.id,
                        amountVnd: 1800000n,
                    },
                },
            },
        });
    });

    afterEach(async () => {
        const where = { bookingId: booking.id };
        await prisma.idempotencyKey.deleteMany({
            where: { operation: { startsWith: 'custom-service.' } },
        });
        await prisma.customServiceRequest.deleteMany({ where });
        await prisma.paymentRecord.deleteMany({ where: { invoice: where } });
        await prisma.invoiceItem.deleteMany({ where: { invoice: where } });
        await prisma.serviceBooking.deleteMany({ where });
        await prisma.invoice.deleteMany({ where });
        await prisma.booking.delete({ where: { id: booking.id } });
        await prisma.room.delete({ where: { id: room.id } });
    });

    afterAll(async () => {
        if (roomTypeId)
            await prisma.roomType.delete({ where: { id: roomTypeId } });
        await app?.close();
        vi.unstubAllEnvs();
    });

    const auth = (actor: string) => `Bearer ${tokens.sign(actor)}`;
    const post = (path: string, actor: string, key?: string) => {
        const call = request(app.getHttpServer())
            .post(prefix + path)
            .set('Authorization', auth(actor));
        return key ? call.set('Idempotency-Key', key) : call;
    };
    const get = (path: string, actor: string) =>
        request(app.getHttpServer())
            .get(prefix + path)
            .set('Authorization', auth(actor));

    const bookingPath = () => `/bookings/${booking.id}/custom-service-requests`;
    const newRequest = () => ({
        description: 'Spa riêng cho hai khách.',
        preferredAt: later(48),
        participants: 2,
    });
    const newOffer = () => ({
        description: 'Phòng riêng và hai kỹ thuật viên.',
        startsAt: later(48),
        priceVnd: 1500000,
        expiresAt: later(24),
    });
    const create = (
        body: object = newRequest(),
        key: string = randomUUID(),
        actor = guestId,
    ) => post(bookingPath(), actor, key).send(body);
    const offer = (
        id: string,
        body: object = newOffer(),
        key: string = randomUUID(),
    ) =>
        post(`/staff/custom-service-requests/${id}/offer`, staffId, key).send(
            body,
        );
    const accept = (id: string, key: string = randomUUID(), actor = guestId) =>
        post(`/custom-service-requests/${id}/accept`, actor, key);
    const guestDecline = (id: string, actor = guestId) =>
        post(`/custom-service-requests/${id}/decline`, actor);
    const staffDecline = (
        id: string,
        body: object = { reason: 'Hết phòng riêng.' },
    ) =>
        post(`/staff/custom-service-requests/${id}/decline`, staffId).send(
            body,
        );

    const pending = async (): Promise<string> =>
        (await create().expect(201)).body.id;
    const offered = async () => {
        const id = await pending();
        await offer(id).expect(200);
        return id;
    };
    const lapse = (id: string) =>
        prisma.customServiceRequest.update({
            where: { id },
            data: { offerExpiresAt: new Date(Date.now() - 1000) },
        });
    const stored = (id: string) =>
        prisma.customServiceRequest.findUniqueOrThrow({ where: { id } });
    const code = (response: { body: { error?: { code: string } } }) =>
        response.body.error?.code;

    async function expectCharges(count: number) {
        expect(
            await prisma.serviceBooking.count({
                where: { bookingId: booking.id },
            }),
        ).toBe(count);
        expect(
            await prisma.invoiceItem.count({
                where: { invoice: { bookingId: booking.id }, type: 'SERVICE' },
            }),
        ).toBe(count);
    }

    it('creates once, replays the saved response and rejects a reused key', async () => {
        const key = randomUUID();
        const body = newRequest();
        const created = await create(body, key).expect(201);
        expect(Object.keys(created.body).sort()).toEqual(fields);
        expect(created.body).toMatchObject({
            bookingId: booking.id,
            serviceId: null,
            status: 'PENDING_REVIEW',
            offer: null,
            declineReason: null,
            serviceBookingId: null,
        });
        await offer(created.body.id).expect(200);
        expect((await create(body, key).expect(201)).body).toEqual(
            created.body,
        );
        const reused = await create({ ...body, participants: 1 }, key).expect(
            409,
        );
        expect(reused.body.error).toEqual({
            code: 'IDEMPOTENCY_KEY_REUSED',
            message: 'Khóa đã dùng cho nội dung khác.',
            details: {},
        });
        expect(
            await prisma.customServiceRequest.count({
                where: { bookingId: booking.id },
            }),
        ).toBe(1);
        await expectCharges(0);
    });

    it('validates input, service and stay before creating', async () => {
        await post(bookingPath(), guestId).send(newRequest()).expect(400);
        await create({ ...newRequest(), participants: 3 }).expect(400);
        await create({ ...newRequest(), participants: 0 }).expect(400);
        await create({ ...newRequest(), preferredAt: later(-1) }).expect(400);
        await create({ ...newRequest(), description: ' ' }).expect(400);
        await create({ ...newRequest(), priceVnd: 1 }).expect(400);
        await create({ ...newRequest(), serviceId: randomUUID() }).expect(404);
        const service = await prisma.service.create({
            data: {
                name: randomUUID(),
                priceVnd: 1n,
                maxParticipants: 2,
                active: false,
            },
        });
        try {
            expect(
                code(
                    await create({
                        ...newRequest(),
                        serviceId: service.id,
                    }).expect(409),
                ),
            ).toBe('INVALID_STATE');
        } finally {
            await prisma.service.delete({ where: { id: service.id } });
        }
        await prisma.booking.update({
            where: { id: booking.id },
            data: { status: 'CHECKED_OUT' },
        });
        expect(code(await create().expect(409))).toBe('INVALID_STATE');
    });

    it('keeps other guests and roles out, even on replay', async () => {
        const id = await offered();
        const key = randomUUID();
        await accept(id, key).expect(200);
        const denied = await accept(id, key, otherGuestId).expect(403);
        expect(denied.body.error.message).toBe('Không có quyền truy cập.');
        await create(newRequest(), randomUUID(), otherGuestId).expect(403);
        await create(newRequest(), randomUUID(), staffId).expect(403);
        await guestDecline(id, otherGuestId).expect(403);
        await get(bookingPath(), otherGuestId).expect(403);
        await get(bookingPath(), staffId).expect(403);
        await get(bookingPath(), adminId).expect(403);
        await offer(randomUUID()).expect(404);
        await post(`/staff/custom-service-requests/${id}/decline`, guestId)
            .send({ reason: 'x' })
            .expect(403);
        const queue = await get(
            '/staff/custom-service-requests',
            guestId,
        ).expect(403);
        expect(queue.body.error.message).toBe(
            'Chỉ nhân viên được xem hàng đợi.',
        );
    });

    it('accepts one offer only and lists it for staff', async () => {
        const first = await pending();
        const second = await pending();
        await offer(first, { ...newOffer(), expiresAt: later(72) }).expect(400);
        await offer(first, { ...newOffer(), expiresAt: later(-1) }).expect(400);
        await offer(first, { ...newOffer(), priceVnd: 1.5 }).expect(400);
        const key = randomUUID();
        const body = newOffer();
        const sent = await offer(first, body, key).expect(200);
        expect(sent.body).toMatchObject({ status: 'OFFERED', offer: body });
        expect((await stored(first)).offeredBy).toBe(staffId);
        expect((await offer(first, body, key).expect(200)).body).toEqual(
            sent.body,
        );
        expect(code(await offer(first).expect(409))).toBe('INVALID_STATE');

        const items = async (query = '') =>
            (
                await get(
                    `/staff/custom-service-requests${query}`,
                    staffId,
                ).expect(200)
            ).body.items.filter(
                (item: { bookingId: string }) => item.bookingId === booking.id,
            );
        expect((await items()).map((item: { id: string }) => item.id)).toEqual([
            first,
            second,
        ]);
        expect(await items('?status=OFFERED')).toEqual([
            {
                ...sent.body,
                guestName: 'Trần Nguyễn Đăng Khoa',
                roomNumber: room.number,
            },
        ]);
        await get('/staff/custom-service-requests?status=DONE', staffId).expect(
            400,
        );
        const mine = await get(bookingPath(), guestId).expect(200);
        expect(mine.body.items.map((item: { id: string }) => item.id)).toEqual([
            second,
            first,
        ]);
    });

    it('lets staff and guest decline from the allowed states', async () => {
        const early = await pending();
        await guestDecline(early).expect(409);
        await staffDecline(early, {}).expect(400);
        expect((await staffDecline(early).expect(200)).body).toMatchObject({
            status: 'DECLINED',
            offer: null,
            declineReason: 'Hết phòng riêng.',
        });
        await staffDecline(early).expect(409);
        await offer(early).expect(409);

        await staffDecline(await offered()).expect(200);
        const silent = await guestDecline(await offered()).expect(200);
        expect(silent.body).toMatchObject({
            status: 'DECLINED',
            declineReason: null,
        });
        const explained = await guestDecline(await offered())
            .send({ reason: 'Đổi lịch.' })
            .expect(200);
        expect(explained.body.declineReason).toBe('Đổi lịch.');
        await expectCharges(0);
    });

    it('persists expiry even though the command is refused', async () => {
        for (const command of [accept, guestDecline]) {
            const id = await offered();
            await lapse(id);
            expect(code(await command(id).expect(409))).toBe('OFFER_EXPIRED');
            expect((await stored(id)).status).toBe('EXPIRED');
            expect(code(await command(id).expect(409))).toBe('OFFER_EXPIRED');
        }
        const declined = await offered();
        await lapse(declined);
        await staffDecline(declined).expect(409);
        expect((await stored(declined)).status).toBe('EXPIRED');

        const listed = await offered();
        await lapse(listed);
        const mine = await get(bookingPath(), guestId).expect(200);
        expect(mine.body.items[0]).toMatchObject({
            id: listed,
            status: 'EXPIRED',
        });
        await expectCharges(0);
    });

    it('charges exactly once and replays the accept response', async () => {
        const id = await offered();
        const key = randomUUID();
        const accepted = await accept(id, key).expect(200);
        expect(accepted.body.status).toBe('ACCEPTED');
        const service = await prisma.serviceBooking.findUniqueOrThrow({
            where: { id: accepted.body.serviceBookingId },
            include: { invoiceItem: true },
        });
        expect(service).toMatchObject({
            bookingId: booking.id,
            source: 'CUSTOM',
            slotId: null,
            participants: 2,
            status: 'BOOKED',
            startsAt: new Date(accepted.body.offer.startsAt),
            priceSnapshotVnd: 1500000n,
            specialInstructions: 'Phòng riêng và hai kỹ thuật viên.',
            invoiceItem: {
                type: 'SERVICE',
                referenceId: service.id,
                amountVnd: 1500000n,
                active: true,
            },
        });
        const again = await accept(id).expect(409);
        expect(again.body.error).toMatchObject({
            code: 'INVALID_STATE',
            message: 'Yêu cầu đã được chấp nhận.',
        });
        await staffDecline(id).expect(409);
        await prisma.booking.update({
            where: { id: booking.id },
            data: { status: 'CHECKED_OUT' },
        });
        expect((await accept(id, key).expect(200)).body).toEqual(accepted.body);
        expect(
            (await get(bookingPath(), guestId).expect(200)).body.items,
        ).toEqual([accepted.body]);
        await expectCharges(1);
    });

    it('refuses an accept key reused on another request', async () => {
        const first = await offered();
        const second = await offered();
        const key = randomUUID();
        await accept(first, key).expect(200);
        expect(code(await accept(second, key).expect(409))).toBe(
            'IDEMPOTENCY_KEY_REUSED',
        );
        await expectCharges(1);
    });

    it('gives two concurrent accepts a single success', async () => {
        const id = await offered();
        const results = await Promise.all([accept(id), accept(id)]);
        expect(
            results.map(({ status }) => status).sort((a, b) => a - b),
        ).toEqual([200, 409]);
        await expectCharges(1);
    });

    it('drops the charge when the accepted service is cancelled', async () => {
        const accepted = await accept(await offered()).expect(200);
        const id = accepted.body.serviceBookingId;
        const cancelled = await post(
            `/service-bookings/${id}/cancel`,
            guestId,
        ).expect(200);
        expect(cancelled.body).toMatchObject({
            id,
            slotId: null,
            status: 'CANCELLED',
            serviceName: 'Dịch vụ riêng',
        });
        expect(
            await prisma.invoiceItem.findUniqueOrThrow({
                where: { serviceBookingId: id },
            }),
        ).toMatchObject({ active: false });
    });

    it('refuses to offer or accept after payment', async () => {
        const id = await offered();
        const waiting = await pending();
        await post(
            `/staff/bookings/${booking.id}/record-payment`,
            staffId,
            randomUUID(),
        )
            .send({ method: 'CASH' })
            .expect(200);
        const refused = await accept(id).expect(409);
        expect(refused.body.error).toMatchObject({
            code: 'INVALID_STATE',
            message: 'Hóa đơn đã thanh toán.',
        });
        await offer(waiting).expect(409);
        await create().expect(409);
        await expectCharges(0);
    });

    it('refuses to accept after check-out', async () => {
        const id = await offered();
        await prisma.booking.update({
            where: { id: booking.id },
            data: { status: 'CHECKED_OUT' },
        });
        const refused = await accept(id).expect(409);
        expect(refused.body.error).toMatchObject({
            code: 'INVALID_STATE',
            message: 'Kỳ ở đã trả phòng.',
        });
        expect((await stored(id)).status).toBe('OFFERED');
        await expectCharges(0);
    });

    it('publishes the seven operations in OpenAPI', () => {
        const document = SwaggerModule.createDocument(
            app,
            new DocumentBuilder().setTitle('Test').setVersion('1').build(),
        );
        const operations = Object.entries(document.paths)
            .filter(([path]) => path.includes('custom-service-requests'))
            .flatMap(([, methods]) => Object.keys(methods));
        expect(operations).toHaveLength(7);
    });
});
