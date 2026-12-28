import { randomUUID } from 'node:crypto';
import type { INestApplication } from '@nestjs/common';
import { Test } from '@nestjs/testing';
import { compare } from 'bcryptjs';
import request from 'supertest';
import type { App } from 'supertest/types.js';
import { AppModule } from '../src/app.module.js';
import { TokenService } from '../src/auth/token.service.js';
import { PrismaService } from '../src/prisma/prisma.service.js';
import { configureMessagingWebSocket } from '../src/messaging/message.gateway.js';

describe('admin catalog against PostgreSQL', () => {
    let app: INestApplication<App>;
    let db: PrismaService;
    let admin: string;
    let staff: string;
    const adminId = '33333333-3333-4333-8333-333333333333';
    const email = `${randomUUID()}@example.org`;
    const name = randomUUID();

    beforeAll(async () => {
        vi.stubEnv('JWT_SECRET', 'admin-test-secret-with-more-than-32-bytes');
        const module = await Test.createTestingModule({
            imports: [AppModule],
        }).compile();
        app = module.createNestApplication({ logger: false });
        configureMessagingWebSocket(app);
        app.setGlobalPrefix('api/v1');
        await app.init();
        db = app.get(PrismaService);
        const tokens = app.get(TokenService);
        admin = 'Bearer ' + tokens.sign(adminId);
        staff = 'Bearer ' + tokens.sign('22222222-2222-4222-8222-222222222222');
    });

    afterAll(async () => {
        await db.serviceSlot.deleteMany({ where: { service: { name } } });
        await db.service.deleteMany({ where: { name } });
        await db.user.deleteMany({ where: { email, role: 'STAFF' } });
        await app.close();
        vi.unstubAllEnvs();
    });

    const api = () => request(app.getHttpServer());
    const list = (path: string) =>
        api()
            .get('/api/v1/admin/' + path)
            .set('Authorization', admin);
    const create = (path: string) =>
        api()
            .post('/api/v1/admin/' + path)
            .set('Authorization', admin);
    const patch = (path: string) =>
        api()
            .patch('/api/v1/admin/' + path)
            .set('Authorization', admin);

    it.each(['services', 'service-slots', 'staff'])(
        'protects all %s routes and rejects unknown fields',
        async (path) => {
            const url = '/api/v1/admin/' + path;
            await api().get(url).set('Authorization', staff).expect(403);
            await api()
                .post(url)
                .set('Authorization', staff)
                .send({})
                .expect(403);
            await api()
                .patch(url + '/' + adminId)
                .set('Authorization', staff)
                .send({})
                .expect(403);
            await create(path).send({ role: 'ADMIN' }).expect(400);
            await patch(path + '/' + adminId)
                .send({ active: true, extra: 1 })
                .expect(400);
        },
    );

    it('restricts staff writes and returns only public staff fields', async () => {
        const initialPassword = randomUUID();
        const data = { fullName: 'Test Staff', email, active: true };
        const result = await create('staff')
            .send({ ...data, initialPassword })
            .expect(201);
        const expected = { ...data, id: result.body.id };
        expect(result.body).toEqual(expected);
        const row = await db.user.findUniqueOrThrow({ where: { email } });
        expect(row.role).toBe('STAFF');
        expect(await compare(initialPassword, row.passwordHash)).toBe(true);
        await patch('staff/' + adminId)
            .send({ active: false })
            .expect(404);
        await patch('staff/' + row.id)
            .send({ email })
            .expect(400);
        const updated = await patch('staff/' + row.id)
            .send({ active: false })
            .expect(200);
        expect(updated.body).toEqual({ ...expected, active: false });
        expect((await list('staff').expect(200)).body.items).toContainEqual(
            updated.body,
        );
    });

    it('keeps inactive services visible to admin and derives remaining on slot creation', async () => {
        const data = {
            name,
            description: null,
            priceVnd: 200000,
            maxParticipants: 4,
            category: 'STANDARD',
            active: true,
        };
        const service = (await create('services').send(data).expect(201)).body;
        expect(service).toMatchObject(data);
        const updated = await patch('services/' + service.id)
            .send({ active: false })
            .expect(200);
        expect((await list('services').expect(200)).body.items).toContainEqual(
            updated.body,
        );
        expect(
            (await api().get('/api/v1/services').expect(200)).body.items,
        ).not.toContainEqual(updated.body);
        const slot = {
            serviceId: service.id,
            startsAt: '2027-01-01T10:00:00+07:00',
            capacity: 6,
            active: false,
        };
        await create('service-slots')
            .send({ ...slot, startsAt: '2027-02-30T10:00:00Z' })
            .expect(400);
        await create('service-slots')
            .send({ ...slot, remaining: 6 })
            .expect(400);
        const created = (await create('service-slots').send(slot).expect(201))
            .body;
        expect(created).toMatchObject({
            capacity: 6,
            remaining: 6,
            active: false,
        });
        await create('service-slots').send(slot).expect(409);
        const changed = await patch('service-slots/' + created.id)
            .send({ capacity: 5 })
            .expect(200);
        expect(changed.body).toMatchObject({ capacity: 5, remaining: 5 });
        expect(
            (await list('service-slots').expect(200)).body.items,
        ).toContainEqual(changed.body);
    });

    it('waits for the booking lock and counts BOOKED and DONE only', async () => {
        const service = await db.service.create({
            data: { name, maxParticipants: 5, priceVnd: 100000 },
        });
        const slot = await db.serviceSlot.create({
            data: { serviceId: service.id, startsAt: new Date(), capacity: 6 },
        });
        const roomType = await db.roomType.create({
            data: { name, capacity: 5, nightlyPriceVnd: 100000 },
        });
        const room = await db.room.create({
            data: { number: randomUUID(), roomTypeId: roomType.id },
        });
        const stay = await db.booking.create({
            data: {
                code: randomUUID(),
                guestId: '11111111-1111-4111-8111-111111111111',
                roomId: room.id,
                guests: 5,
                checkInDate: new Date(),
                checkOutDate: new Date(Date.now() + 86_400_000),
                nightlyPriceSnapshotVnd: 100000,
                totalAmountVnd: 100000,
            },
        });
        const taken = {
            bookingId: stay.id,
            slotId: slot.id,
            source: 'CATALOG' as const,
            startsAt: slot.startsAt,
            priceSnapshotVnd: 100000,
        };
        const path = 'service-slots/' + slot.id;
        try {
            let reduction: Promise<request.Response> | undefined;
            await db.$transaction(async (tx) => {
                await tx.$queryRaw`SELECT id FROM service_slots WHERE id = ${slot.id}::uuid FOR UPDATE`;
                await tx.serviceBooking.createMany({
                    data: [
                        { ...taken, status: 'BOOKED', participants: 2 },
                        { ...taken, status: 'DONE', participants: 2 },
                        { ...taken, status: 'CANCELLED', participants: 3 },
                    ],
                });
                reduction = patch(path)
                    .send({ capacity: 3 })
                    .then((response) => response);
                await vi.waitFor(
                    async () => {
                        const [state] = await tx.$queryRaw<
                            { waiting: boolean }[]
                        >`
            SELECT EXISTS (SELECT 1 FROM pg_locks
              WHERE pg_backend_pid() = ANY(pg_blocking_pids(pid))
                AND NOT granted) AS waiting`;
                        expect(state.waiting).toBe(true);
                    },
                    { timeout: 3000 },
                );
            });
            expect((await reduction)?.status).toBe(409);
            expect(
                await db.serviceSlot.findUnique({ where: { id: slot.id } }),
            ).toMatchObject({ capacity: 6 });
            const exact = await patch(path).send({ capacity: 4 }).expect(200);
            expect(exact.body.remaining).toBe(0);
            expect(
                (await list('service-slots').expect(200)).body.items,
            ).toContainEqual(exact.body);
        } finally {
            await db.serviceBooking.deleteMany({ where: { slotId: slot.id } });
            await db.booking.delete({ where: { id: stay.id } });
            await db.room.delete({ where: { id: room.id } });
            await db.roomType.delete({ where: { id: roomType.id } });
        }
    });
});
