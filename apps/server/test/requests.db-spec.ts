import { randomUUID } from 'node:crypto';
import type { INestApplication } from '@nestjs/common';
import { DocumentBuilder, SwaggerModule } from '@nestjs/swagger';
import { Test } from '@nestjs/testing';
import request from 'supertest';
import type { App } from 'supertest/types.js';
import { AppModule } from '../src/app.module.js';
import { TokenService } from '../src/auth/token.service.js';
import { configureMessagingWebSocket } from '../src/messaging/message.gateway.js';
import { PrismaService } from '../src/prisma/prisma.service.js';

const guest = '11111111-1111-4111-8111-111111111111';
const other = 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa';
const staff = '22222222-2222-4222-8222-222222222222';
const second = 'c1000000-0000-4000-8000-000000000004';
const admin = '33333333-3333-4333-8333-333333333333';
const roomId = '55555555-5555-4555-8555-555555555555';
const spa = 'c1000000-0000-4000-8000-000000000001';
const restaurant = 'c1000000-0000-4000-8000-000000000002';
const inactive = 'c1000000-0000-4000-8000-000000000003';
const prefix = '/api/v1';
const amenity = { type: 'AMENITY', description: '  Mang thêm khăn tắm.  ' };

describe('Phase 1 request APIs against PostgreSQL', () => {
    let app: INestApplication<App>;
    let api: ReturnType<typeof request>;
    let prisma: PrismaService;
    let tokens: TokenService;
    let bookingId: string;
    let testRoomId: string;
    const stays: string[] = [];

    beforeAll(async () => {
        vi.stubEnv('JWT_SECRET', 'requests-test-secret-at-least-32-bytes');
        const module = await Test.createTestingModule({
            imports: [AppModule],
        }).compile();
        app = module.createNestApplication({ logger: false });
        configureMessagingWebSocket(app);
        app.setGlobalPrefix('api/v1');
        await app.init();
        api = request(app.getHttpServer());
        prisma = app.get(PrismaService);
        tokens = app.get(TokenService);
        bookingId = await stay();
    });

    afterAll(async () => {
        if (prisma) {
            await prisma.supportRequest.deleteMany({
                where: { bookingId: { in: stays } },
            });
            await prisma.booking.deleteMany({ where: { id: { in: stays } } });
            if (testRoomId)
                await prisma.room.delete({ where: { id: testRoomId } });
        }
        await app?.close();
        vi.unstubAllEnvs();
    });

    async function stay(guestId = guest, room = roomId) {
        const { id } = await prisma.booking.create({
            data: {
                code: randomUUID(),
                guestId,
                roomId: room,
                status: 'CHECKED_IN',
                guests: 1,
                checkInDate: new Date('2026-12-20'),
                checkOutDate: new Date('2026-12-23'),
                nightlyPriceSnapshotVnd: 900000n,
                totalAmountVnd: 2700000n,
            },
        });
        stays.push(id);
        return id;
    }

    function get(user: string, path: string) {
        return api
            .get(prefix + path)
            .set('Authorization', `Bearer ${tokens.sign(user)}`);
    }

    function post(user: string, path: string) {
        return api
            .post(prefix + path)
            .set('Authorization', `Bearer ${tokens.sign(user)}`);
    }

    function create(
        body: object = amenity,
        key: string = randomUUID(),
        user = guest,
        stayId = bookingId,
    ) {
        return post(user, `/bookings/${stayId}/requests`)
            .set('Idempotency-Key', key)
            .send(body);
    }

    function action(user: string, id: string, operation: string) {
        return post(user, `/staff/requests/${id}/${operation}`);
    }

    async function newRequest() {
        return (await create().expect(201)).body.id as string;
    }

    it('deduplicates concurrent creation and checks ownership before replay', async () => {
        const key = randomUUID();
        const results = await Promise.all([
            create(amenity, key).expect(201),
            create(amenity, key).expect(201),
        ]);
        const row = results[0].body;
        expect(results[1].body).toEqual(row);
        expect(row).toMatchObject({
            bookingId,
            roomId,
            source: 'GUEST',
            description: amenity.description.trim(),
            status: 'NEW',
            assignedTo: null,
            transfer: null,
            resolutionNote: null,
            declineReason: null,
            history: [{ actorId: guest, fromStatus: null, toStatus: 'NEW' }],
        });
        expect(
            await prisma.supportRequest.count({ where: { bookingId } }),
        ).toBe(1);
        expect(
            (await create({ ...amenity, description: 'Khác' }, key).expect(409))
                .body.error.code,
        ).toBe('IDEMPOTENCY_KEY_REUSED');
        expect(
            (await create(amenity, key, guest, await stay()).expect(409)).body
                .error.code,
        ).toBe('IDEMPOTENCY_KEY_REUSED');
        await create(amenity, key, other).expect(403);
        await create(amenity, key, guest, await stay(other)).expect(403);
        await get(other, `/bookings/${bookingId}/requests`).expect(403);
        await get(admin, `/bookings/${bookingId}/requests`).expect(403);
        await get(guest, '/staff/requests').expect(403);
        expect(
            (await get(staff, `/bookings/${bookingId}/requests`).expect(200))
                .body.items,
        ).toEqual([row]);
        await post(other, `/requests/${row.id}/cancel`).expect(403);
        expect(
            (await post(guest, `/requests/${row.id}/cancel`).expect(200)).body
                .history,
        ).toMatchObject([
            { fromStatus: null, toStatus: 'NEW' },
            { fromStatus: 'NEW', toStatus: 'CANCELLED', actorId: guest },
        ]);
        await post(guest, `/requests/${row.id}/cancel`).expect(409);
    });

    it('validates and normalizes serviceable transfers while replaying a key after creation conditions change', async () => {
        const id = await stay();
        const key = randomUUID();
        const requestedAt = new Date(Date.now() + 60_000).toISOString();
        const transfer = {
            fromPlaceId: spa,
            toPlaceId: restaurant,
            requestedAt,
            passengers: 2,
            luggageNote: '  Hai vali  ',
        };
        const body = {
            type: 'TRANSFER',
            description: 'Đón ở cổng Spa Sen',
            transfer,
        };
        const result = await create(body, key, guest, id).expect(201);
        expect(result.body.transfer).toEqual({
            ...transfer,
            luggageNote: 'Hai vali',
        });
        expect(
            (await get(staff, '/staff/requests?status=NEW').expect(200)).body
                .items,
        ).toEqual(
            expect.arrayContaining([
                expect.objectContaining({
                    id: result.body.id,
                    transfer: expect.objectContaining({
                        fromPlaceName: 'Spa Sen',
                        toPlaceName: 'Nhà hàng Biển',
                    }),
                }),
            ]),
        );
        const hour = Number(requestedAt.slice(11, 13));
        const sameInstant = requestedAt
            .replace(
                /T\d\d/,
                `T${String(hour === 23 ? 22 : hour + 1).padStart(2, '0')}`,
            )
            .replace('Z', hour === 23 ? '-01:00' : '+01:00');
        const clock = vi
            .spyOn(Date, 'now')
            .mockReturnValue(new Date(requestedAt).getTime() + 1);
        try {
            const replay = await create(
                {
                    ...body,
                    transfer: { ...transfer, requestedAt: sameInstant },
                },
                key,
                guest,
                id,
            ).expect(201);
            expect(replay.body.id).toBe(result.body.id);
            await create(body, randomUUID(), guest, id).expect(400);
        } finally {
            clock.mockRestore();
        }
        await prisma.booking.update({
            where: { id },
            data: { status: 'CHECKED_OUT' },
        });
        expect((await create(body, key, guest, id).expect(201)).body.id).toBe(
            result.body.id,
        );
        expect(
            (await create(body, randomUUID(), guest, id).expect(409)).body.error
                .code,
        ).toBe('INVALID_STATE');
        for (const invalid of [
            { fromPlaceId: restaurant },
            { fromPlaceId: inactive },
            { fromPlaceId: randomUUID() },
            { requestedAt: '2020-01-01T10:00:00+07:00' },
            { requestedAt: '2099-02-30T10:00:00+07:00' },
            { requestedAt: requestedAt.replace('Z', '') },
            { passengers: 0 },
            { passengers: 1.5 },
            { luggageNote: 'x'.repeat(201) },
        ]) {
            await create({
                ...body,
                transfer: { ...transfer, ...invalid },
            }).expect(400);
        }
        await create({ ...amenity, transfer }).expect(400);
        await create({ ...amenity, description: ' ' }).expect(400);
        await create({ ...amenity, description: 'x'.repeat(501) }).expect(400);
        await create(amenity, 'bad-key').expect(400);
        await post(guest, `/bookings/${bookingId}/requests`)
            .send(amenity)
            .expect(400);
        expect(await prisma.invoice.count({ where: { bookingId: id } })).toBe(
            0,
        );
    });

    it('allows one claim winner and restricts completion to that assignee', async () => {
        const id = await newRequest();
        const claims = await Promise.all([
            action(staff, id, 'claim'),
            action(second, id, 'claim'),
        ]);
        expect(
            claims.map(({ status }) => status).sort((a, b) => a - b),
        ).toEqual([200, 409]);
        expect(
            claims.find(({ status }) => status === 409)?.body.error.code,
        ).toBe('REQUEST_ALREADY_CLAIMED');
        const winner = claims[0].status === 200 ? staff : second;
        const loser = winner === staff ? second : staff;
        await action(loser, id, 'complete').expect(403);
        await action(loser, id, 'decline')
            .send({ reason: 'Đã hết' })
            .expect(403);
        await action(winner, id, 'complete')
            .send({ resolutionNote: 'x'.repeat(501) })
            .expect(400);
        const completed = (
            await action(winner, id, 'complete')
                .send({ resolutionNote: '  Đã giao  ' })
                .expect(200)
        ).body;
        expect(completed).toMatchObject({
            status: 'DONE',
            resolutionNote: 'Đã giao',
            assignedTo: winner,
            guestName: 'Nguyễn An',
            roomNumber: 'A101',
            history: [
                { toStatus: 'NEW' },
                { fromStatus: 'NEW', toStatus: 'IN_PROGRESS', actorId: winner },
                {
                    fromStatus: 'IN_PROGRESS',
                    toStatus: 'DONE',
                    actorId: winner,
                },
            ],
        });
        expect(
            (await get(staff, '/staff/requests?status=DONE').expect(200)).body
                .items,
        ).toContainEqual(completed);
        expect(
            (await get(staff, '/staff/requests').expect(200)).body.items,
        ).not.toContainEqual(completed);
        await get(staff, '/staff/requests?status=WRONG').expect(400);
    });

    it('writes only the winning transition for claim versus cancel or decline', async () => {
        const cancelled = await newRequest();
        const declined = await newRequest();
        for (const [id, competitor] of [
            [cancelled, post(guest, `/requests/${cancelled}/cancel`)],
            [
                declined,
                action(second, declined, 'decline').send({ reason: 'Hết xe' }),
            ],
        ] as const) {
            const results = await Promise.all([
                action(staff, id, 'claim'),
                competitor,
            ]);
            const winners = results.filter(({ status }) => status === 200);
            expect(winners).toHaveLength(1);
            const failure = results.find(({ status }) => status !== 200);
            if (id === cancelled || results[0].status === 409) {
                expect(failure?.status).toBe(409);
                expect(failure?.body.error.code).toBe('INVALID_STATE');
            } else {
                expect([403, 409]).toContain(failure?.status);
            }
            expect(
                await prisma.requestHistory.count({ where: { requestId: id } }),
            ).toBe(2);
        }
    });

    it('supports both decline paths but blocks checkout declines and rolls back failed completion', async () => {
        const direct = await newRequest();
        await action(staff, direct, 'decline')
            .send({ reason: '  ' })
            .expect(400);
        await action(staff, direct, 'decline')
            .send({ reason: 'Hết xe' })
            .expect(200);
        const assigned = await newRequest();
        await action(staff, assigned, 'claim').expect(200);
        const declined = (
            await action(staff, assigned, 'decline')
                .send({ reason: '  Hết xe  ' })
                .expect(200)
        ).body;
        expect(declined).toMatchObject({
            status: 'DECLINED',
            declineReason: 'Hết xe',
            history: [
                { toStatus: 'NEW' },
                { toStatus: 'IN_PROGRESS' },
                { toStatus: 'DECLINED', actorId: staff },
            ],
        });

        const room = await prisma.room.create({
            data: {
                number: randomUUID(),
                roomTypeId: '44444444-4444-4444-8444-444444444444',
            },
        });
        testRoomId = room.id;
        const checkout = await stay(guest, room.id);
        const data = {
            bookingId: checkout,
            roomId: room.id,
            type: 'HOUSEKEEPING',
            source: 'CHECKOUT',
            description: 'Dọn phòng',
        } as const;
        const task = await prisma.supportRequest.create({
            data: { ...data, history: { create: { toStatus: 'NEW' } } },
        });
        await expect(
            prisma.supportRequest.create({ data }),
        ).rejects.toMatchObject({ code: 'P2002' });
        await action(staff, task.id, 'decline')
            .send({ reason: 'Không thể' })
            .expect(409);
        await action(staff, task.id, 'claim').expect(200);
        await action(staff, task.id, 'decline')
            .send({ reason: 'Không thể' })
            .expect(409);
        await action(staff, task.id, 'complete').expect(409);
        expect(
            await prisma.requestHistory.count({
                where: { requestId: task.id },
            }),
        ).toBe(2);
        await prisma.room.update({
            where: { id: room.id },
            data: { status: 'DIRTY' },
        });
        await action(staff, task.id, 'complete').expect(200);
        expect(
            await prisma.room.findUnique({ where: { id: room.id } }),
        ).toMatchObject({ status: 'AVAILABLE' });
    });

    it('publishes all seven operations and the nullable fields in OpenAPI', () => {
        const doc = SwaggerModule.createDocument(
            app,
            new DocumentBuilder().setTitle('Test').setVersion('1').build(),
        );
        expect(
            Object.keys(doc.paths).some((path) =>
                path.includes('custom-service-requests'),
            ),
        ).toBe(false);
        const booking = doc.paths[`${prefix}/bookings/{id}/requests`];
        expect(booking.get?.responses['200']).toBeDefined();
        expect(Object.keys(booking.post?.responses ?? {})).toEqual(
            expect.arrayContaining(['201', '400', '403', '409']),
        );
        expect(
            doc.paths[`${prefix}/requests/{id}/cancel`].post?.responses['200'],
        ).toBeDefined();
        expect(
            doc.paths[`${prefix}/staff/requests`].get?.responses['200'],
        ).toBeDefined();
        for (const operation of ['claim', 'complete', 'decline']) {
            expect(
                doc.paths[`${prefix}/staff/requests/{id}/${operation}`].post
                    ?.responses['409'],
            ).toBeDefined();
        }
        expect(doc.components?.schemas?.SupportRequestDto).toMatchObject({
            properties: {
                transfer: { nullable: true },
                assignedTo: { nullable: true },
                resolutionNote: { nullable: true },
                declineReason: { nullable: true },
            },
        });
    });
});
