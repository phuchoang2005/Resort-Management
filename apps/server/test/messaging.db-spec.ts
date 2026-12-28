import { randomUUID } from 'node:crypto';
import { once } from 'node:events';
import { mkdtemp, rm } from 'node:fs/promises';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import type { INestApplication } from '@nestjs/common';
import { DocumentBuilder, SwaggerModule } from '@nestjs/swagger';
import { Test } from '@nestjs/testing';
import request from 'supertest';
import type { App } from 'supertest/types.js';
import { WebSocket } from 'ws';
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
const prefix = '/api/v1';
const png = Buffer.from(
    'iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+/4kQAAAAASUVORK5CYII=',
    'base64',
);

describe('Phase 2 messaging, sessions and push against PostgreSQL', () => {
    let app: INestApplication<App>;
    let api: ReturnType<typeof request>;
    let prisma: PrismaService;
    let tokens: TokenService;
    let media: string;
    let socketUrl: string;
    const sockets = new Set<WebSocket>();
    const conversations = new Set<string>();
    const stays: string[] = [];
    const installations: string[] = [];
    const revoked: string[] = [];

    beforeAll(async () => {
        media = await mkdtemp(join(tmpdir(), 'resort-media-test-'));
        vi.stubEnv('JWT_SECRET', 'phase-two-test-secret-more-than-32-bytes');
        vi.stubEnv('MEDIA_ROOT', media);
        vi.stubEnv('UNIFIED_PUSH_ORIGIN', 'https://push.resort.test');
        const module = await Test.createTestingModule({
            imports: [AppModule],
        }).compile();
        app = module.createNestApplication({ logger: false });
        configureMessagingWebSocket(app);
        app.setGlobalPrefix('api/v1');
        await app.listen(0, '127.0.0.1');
        socketUrl = `${(await app.getUrl()).replace(/^http:/, 'ws:')}/ws/messages`;
        api = request(app.getHttpServer());
        prisma = app.get(PrismaService);
        tokens = app.get(TokenService);
    });

    afterAll(async () => {
        for (const socket of sockets) socket.terminate();
        if (prisma) {
            const ids = [...conversations];
            await prisma.pushDevice.deleteMany({
                where: { installationId: { in: installations } },
            });
            await prisma.pushJob.deleteMany({
                where: { message: { conversationId: { in: ids } } },
            });
            await prisma.attachment.deleteMany({
                where: { conversationId: { in: ids } },
            });
            await prisma.message.deleteMany({
                where: { conversationId: { in: ids } },
            });
            await prisma.conversation.deleteMany({
                where: { id: { in: ids } },
            });
            await prisma.booking.deleteMany({ where: { id: { in: stays } } });
            await prisma.revokedSession.deleteMany({
                where: { id: { in: revoked } },
            });
        }
        await app?.close();
        if (media) await rm(media, { recursive: true, force: true });
        vi.unstubAllEnvs();
    });

    function get(token: string, path: string) {
        return api.get(prefix + path).set('Authorization', `Bearer ${token}`);
    }
    function post(token: string, path: string) {
        return api.post(prefix + path).set('Authorization', `Bearer ${token}`);
    }
    function put(token: string, id: string, topic: string) {
        return api
            .put(`${prefix}/me/push-devices/${id}`)
            .set('Authorization', `Bearer ${token}`)
            .send({ endpoint: `https://push.resort.test/${topic}` });
    }
    function drop(token: string, id: string) {
        return api
            .delete(`${prefix}/me/push-devices/${id}`)
            .set('Authorization', `Bearer ${token}`);
    }
    function installation() {
        const id = randomUUID();
        installations.push(id);
        return id;
    }
    async function createStay() {
        const { id } = await prisma.booking.create({
            data: {
                code: randomUUID(),
                guestId: guest,
                roomId,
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
    async function open(token: string, peerId: string, bookingId?: string) {
        const response = await post(token, '/conversations').send({
            peerId,
            bookingId,
        });
        if (response.status === 201) conversations.add(response.body.id);
        return response;
    }
    function send(
        token: string,
        id: string,
        input: object,
        key = randomUUID() as string,
    ) {
        return post(token, `/conversations/${id}/messages`)
            .set('Idempotency-Key', key)
            .send(input);
    }
    function upload(token: string, id: string, key: string, bytes = png) {
        return post(token, `/conversations/${id}/attachments`)
            .set('Idempotency-Key', key)
            .attach('file', bytes, {
                filename: 'sample.png',
                contentType: 'image/png',
            });
    }
    async function connect(token: string) {
        const ws = new WebSocket(socketUrl, {
            headers: { Authorization: `Bearer ${token}` },
        });
        sockets.add(ws);
        ws.on('error', () => undefined);
        const frames: { event: string; data: { id: string; seq: number } }[] =
            [];
        ws.on('message', (data: Buffer) =>
            frames.push(JSON.parse(data.toString())),
        );
        await once(ws, 'open');
        ws.once('close', () => sockets.delete(ws));
        return { ws, frames };
    }
    async function rejectedUpgrade(token?: string) {
        const ws = new WebSocket(socketUrl, {
            headers: token ? { Authorization: `Bearer ${token}` } : {},
        });
        sockets.add(ws);
        try {
            return await new Promise<number>((resolve, reject) => {
                ws.once('error', reject);
                ws.once('open', () =>
                    reject(new Error('Unexpected WebSocket connection')),
                );
                ws.once('unexpected-response', (_request, response) => {
                    response.resume();
                    resolve(response.statusCode ?? 0);
                });
            });
        } finally {
            ws.on('error', () => undefined);
            ws.terminate();
            sockets.delete(ws);
        }
    }

    it('applies the three allowed pairs and gives both concurrent opens the same ID', async () => {
        const a = tokens.sign(staff);
        const b = tokens.sign(second);
        const g = tokens.sign(guest);
        const m = tokens.sign(admin);
        const stay = await createStay();
        const directory = await get(
            g,
            `/messaging/contacts?bookingId=${stay}`,
        ).expect(200);
        expect(
            directory.body.items.map(({ id }: { id: string }) => id),
        ).toEqual(expect.arrayContaining([staff, second]));
        const assigned = await get(
            a,
            `/messaging/contacts?bookingId=${stay}`,
        ).expect(200);
        expect(assigned.body.items).toEqual([
            expect.objectContaining({ id: guest, role: 'GUEST' }),
        ]);
        await get(
            tokens.sign(other),
            `/messaging/contacts?bookingId=${stay}`,
        ).expect(403);
        await get(m, `/messaging/contacts?bookingId=${stay}`).expect(403);
        expect(
            (await get(m, '/messaging/contacts').expect(200)).body.items,
        ).toEqual(
            expect.arrayContaining([
                expect.objectContaining({ id: second, role: 'STAFF' }),
            ]),
        );

        for (const [left, right, leftId, rightId, bookingId] of [
            [a, b, staff, second],
            [m, a, admin, staff],
            [g, a, guest, staff, stay],
        ] as const) {
            const pair = await Promise.all([
                open(left, rightId, bookingId),
                open(right, leftId, bookingId),
            ]);
            expect(
                pair.map(({ status }) => status).sort((l, r) => l - r),
            ).toEqual([200, 201]);
            expect(pair[0].body).toEqual(pair[1].body);
            expect(pair[0].body.memberIds).toEqual(
                expect.arrayContaining([leftId, rightId]),
            );
            const id: string = pair[0].body.id;
            const sent = await Promise.all([
                send(left, id, { body: 'left' }).expect(201),
                send(right, id, { body: 'right' }).expect(201),
            ]);
            expect(
                sent.map(({ body }) => Number(body.seq)).sort((l, r) => l - r),
            ).toEqual([1, 2]);
        }
        for (const [token, peerId, booking] of [
            [g, staff],
            [g, admin, stay],
            [a, staff],
            [a, second, stay],
            [tokens.sign(other), staff, stay],
        ] as const) {
            expect((await open(token, peerId, booking)).status).toBe(403);
        }
        await prisma.booking.update({
            where: { id: stay },
            data: { status: 'CHECKED_OUT' },
        });
        expect((await open(g, second, stay)).body.error.code).toBe(
            'INVALID_STATE',
        );
    });

    it('deduplicates message and upload retries, rejects other attachments and streams bound media privately', async () => {
        const a = tokens.sign(staff);
        const b = tokens.sign(second);
        const m = tokens.sign(admin);
        const stay = await createStay();
        const g = tokens.sign(guest);
        const context = await open(a, guest, stay);
        expect(context.status).toBe(201);
        const id: string = context.body.id;
        const internal = await open(a, second);
        const foreignId: string = internal.body.id;
        const wrong = await upload(a, foreignId, randomUUID()).expect(201);
        const wrongOwner = await upload(g, id, randomUUID()).expect(201);
        await send(a, id, { attachmentIds: [wrong.body.id] }).expect(403);
        await send(a, id, { attachmentIds: [wrongOwner.body.id] }).expect(403);
        await upload(m, id, randomUUID()).expect(403);
        await upload(a, id, randomUUID(), Buffer.from('not an image')).expect(
            415,
        );
        await upload(
            a,
            id,
            randomUUID(),
            Buffer.concat([png, Buffer.alloc(10 * 1024 * 1024)]),
        ).expect(413);

        const uploadKey = randomUUID();
        const file = await upload(a, id, uploadKey).expect(201);
        expect((await upload(a, id, uploadKey).expect(201)).body).toEqual(
            file.body,
        );
        await upload(
            a,
            id,
            uploadKey,
            Buffer.concat([png, Buffer.from([1])]),
        ).expect(409);
        const bytes = `/conversations/${id}/attachments/${file.body.id}/content`;
        await get(g, bytes).expect(404);

        const input = { attachmentIds: [file.body.id] };
        const key = randomUUID();
        const messages = await Promise.all([
            send(a, id, input, key).expect(201),
            send(a, id, input, key).expect(201),
        ]);
        const body = messages[0].body;
        expect(messages[1].body).toEqual(body);
        expect(body).toMatchObject({
            seq: 1,
            body: null,
            attachments: [file.body],
        });
        await send(a, id, { ...input, body: 'changed' }, key).expect(409);
        await send(a, id, input).expect(403);

        const opus = Buffer.concat([
            Buffer.from('OggS'),
            Buffer.alloc(24),
            Buffer.from('OpusHead'),
            Buffer.alloc(11),
        ]);
        const audio = (await upload(a, id, randomUUID(), opus).expect(201))
            .body;
        expect(audio.mimeType).toBe('audio/ogg');
        const competing = await Promise.all([
            send(a, id, { attachmentIds: [audio.id] }),
            send(a, id, { attachmentIds: [audio.id] }),
        ]);
        expect(
            competing.map(({ status }) => status).sort((l, r) => l - r),
        ).toEqual([201, 403]);
        const audioMessage = competing.find(
            ({ status }) => status === 201,
        )?.body;
        await get(m, bytes).expect(403);
        await get(b, `/conversations/${id}/messages`).expect(403);
        const range = await get(g, bytes).set('Range', 'bytes=2-6').expect(206);
        expect(range.headers['content-range']).toBe(`bytes 2-6/${png.length}`);
        expect(range.headers['content-length']).toBe('5');
        await get(g, bytes)
            .set('Range', 'bytes=9000-')
            .expect(416)
            .expect('Content-Range', `bytes */${png.length}`);

        await prisma.booking.update({
            where: { id: stay },
            data: { status: 'CHECKED_OUT' },
        });
        await send(a, id, { body: 'new' }).expect(409);
        expect((await send(a, id, input, key).expect(201)).body).toEqual(body);
        expect(
            (await get(g, '/conversations').expect(200)).body.items,
        ).toContainEqual(expect.objectContaining({ id }));
        expect(
            (await get(g, `/conversations/${id}/messages`).expect(200)).body
                .items,
        ).toEqual([body, audioMessage]);
        expect(
            await prisma.attachment.count({
                where: { conversationId: id, uploaderId: staff, uploadKey },
            }),
        ).toBe(1);
    });

    it('queues one job per recipient installation and removes the old account jobs on transfer', async () => {
        const a = tokens.sign(staff);
        const m = tokens.sign(admin);
        const fresh = tokens.sign(staff);
        const id: string = (await open(m, staff)).body.id;
        const first = installation();
        const secondDevice = installation();
        await put(a, first, 'upFirst').expect(204);
        await put(a, first, 'upFirst').expect(204);
        await put(a, secondDevice, 'upSecond').expect(204);
        await api
            .put(`${prefix}/me/push-devices/${first}`)
            .set('Authorization', `Bearer ${a}`)
            .send({ endpoint: 'https://untrusted.example/upFirst' })
            .expect(400);
        const message = await send(m, id, { body: 'queue' }).expect(201);
        const where = { messageId: message.body.id as string };
        expect(
            await prisma.pushJob.count({
                where: { ...where, recipientId: staff },
            }),
        ).toBe(2);
        await put(fresh, first, 'upUpdated').expect(204);
        await drop(a, first).expect(204);
        expect(await prisma.pushJob.count({ where })).toBe(2);
        await put(m, first, 'upMoved').expect(204);
        await drop(fresh, first).expect(204);
        expect(await prisma.pushJob.count({ where })).toBe(1);
        expect(
            await prisma.pushDevice.findUnique({
                where: { installationId: first },
            }),
        ).toMatchObject({ userId: admin });
        await drop(a, secondDevice).expect(204);
        expect(await prisma.pushJob.count({ where })).toBe(0);
        await drop(m, first).expect(204);
    });

    it('publishes only committed new messages and lets both clients recover 51 missed messages', async () => {
        const a = tokens.sign(staff);
        const m = tokens.sign(admin);
        const staffSocket = await connect(a);
        const adminSocket = await connect(m);
        const outsider = await connect(tokens.sign(other));
        const id: string = (await open(m, staff)).body.id;
        const device = installation();
        await put(a, device, 'upRollback').expect(204);
        const previous = await prisma.conversation.findUniqueOrThrow({
            where: { id },
        });
        await prisma.$executeRaw`ALTER TABLE push_jobs ADD CONSTRAINT test_stop_push_job CHECK (false) NOT VALID`;
        try {
            await send(m, id, { body: 'roll back' }).expect(500);
            expect(
                await prisma.message.count({
                    where: {
                        conversationId: id,
                        seq: { gt: previous.lastSeq },
                    },
                }),
            ).toBe(0);
            expect(
                await prisma.pushJob.count({
                    where: { installationId: device },
                }),
            ).toBe(0);
        } finally {
            await prisma.$executeRaw`ALTER TABLE push_jobs DROP CONSTRAINT test_stop_push_job`;
        }
        const key = randomUUID();
        const first = await send(m, id, { body: 'committed' }, key).expect(201);
        await send(m, id, { body: 'committed' }, key).expect(201);
        const secondMessage = await send(a, id, { body: 'reply' }).expect(201);
        const live = [first, secondMessage].map(({ body }) => ({
            event: 'message.created',
            data: body,
        }));
        await vi.waitFor(() => {
            expect(staffSocket.frames).toEqual(live);
            expect(adminSocket.frames).toEqual(live);
        });
        expect(outsider.frames).toEqual([]);
        expect(first.body.seq).toBe(previous.lastSeq + 1);
        const base: number = secondMessage.body.seq;
        for (const client of [staffSocket, adminSocket]) {
            const closed = once(client.ws, 'close');
            client.ws.close();
            await closed;
        }
        for (let seq = 1; seq <= 51; seq++) {
            await send(m, id, { body: `missed ${seq}` }).expect(201);
        }
        for (const token of [a, m]) {
            const client = await connect(token);
            const page = (after: number) =>
                get(
                    token,
                    `/conversations/${id}/messages?afterSeq=${after}`,
                ).expect(200);
            const one = (await page(base)).body.items;
            const two = (await page(base + 50)).body.items;
            expect(one).toHaveLength(50);
            expect(two).toHaveLength(1);
            expect(
                [...one, ...two].map(({ seq }: { seq: number }) => seq),
            ).toEqual(
                Array.from({ length: 51 }, (_, index) => base + index + 1),
            );
            expect((await page(base + 51)).body.items).toEqual([]);
            client.ws.close();
        }
        const newest = await get(a, `/conversations/${id}/messages`).expect(
            200,
        );
        expect(newest.body.items[0].seq).toBe(base + 2);
        const older = await get(
            a,
            `/conversations/${id}/messages?beforeSeq=${base + 2}`,
        ).expect(200);
        expect(older.body.items.at(-1).seq).toBe(base + 1);
        await get(
            a,
            `/conversations/${id}/messages?beforeSeq=2&afterSeq=0`,
        ).expect(400);
        await drop(a, device).expect(204);
        outsider.ws.close();
    });

    it('rejects invalid upgrades, closes expired sockets and revokes only the logging-out session', async () => {
        expect(await rejectedUpgrade()).toBe(401);
        expect(await rejectedUpgrade(tokens.sign(staff, -1))).toBe(401);
        const inactive = await prisma.user.create({
            data: {
                email: `${randomUUID()}@resort.demo`,
                passwordHash: 'unused',
                fullName: 'Inactive',
                role: 'STAFF',
                active: false,
            },
        });
        try {
            expect(await rejectedUpgrade(tokens.sign(inactive.id))).toBe(401);
        } finally {
            await prisma.user.delete({ where: { id: inactive.id } });
        }
        const short = await connect(tokens.sign(staff, 3));
        expect(await once(short.ws, 'close')).toEqual([
            1008,
            Buffer.from('Session expired'),
        ]);

        const login = async () =>
            (
                await api
                    .post(`${prefix}/auth/login`)
                    .send({
                        email: 'binh.staff@resort.demo',
                        password: 'DemoPass123!',
                    })
                    .expect(200)
            ).body.accessToken as string;
        const a = await login();
        const b = await login();
        const old = await connect(a);
        const remaining = await connect(b);
        const id = installation();
        await put(a, id, 'upLogout').expect(204);
        const closing = once(old.ws, 'close');
        revoked.push(tokens.verify(a).sessionId!);
        await post(a, '/auth/logout').expect(204);
        expect(await closing).toEqual([1008, Buffer.from('Session revoked')]);
        expect(await rejectedUpgrade(a)).toBe(401);
        await get(a, '/auth/me').expect(401);
        await get(b, '/auth/me').expect(200);
        expect(
            await prisma.pushDevice.count({ where: { installationId: id } }),
        ).toBe(0);
        const m = tokens.sign(admin);
        const conversationId: string = (await open(m, staff)).body.id;
        const message = await send(m, conversationId, {
            body: 'remaining session only',
        }).expect(201);
        await vi.waitFor(() =>
            expect(remaining.frames).toEqual([
                { event: 'message.created', data: message.body },
            ]),
        );
        expect(old.frames).toEqual([]);
        remaining.ws.close();
    });

    it('publishes all Phase 2 HTTP routes in the generated OpenAPI contract', () => {
        const document = SwaggerModule.createDocument(
            app,
            new DocumentBuilder().setTitle('Test').setVersion('1').build(),
        );
        expect(
            document.paths[`${prefix}/auth/logout`].post?.responses['204'],
        ).toBeDefined();
        expect(
            document.paths[`${prefix}/conversations/{id}/messages`].get
                ?.responses['200'],
        ).toBeDefined();
        expect(
            document.paths[`${prefix}/conversations/{id}/attachments`].post
                ?.responses['415'],
        ).toBeDefined();
        expect(
            document.paths[`${prefix}/me/push-devices/{installationId}`].put
                ?.responses['204'],
        ).toBeDefined();
    });
});
