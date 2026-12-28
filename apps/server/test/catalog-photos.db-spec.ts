import type { INestApplication } from '@nestjs/common';
import { Test } from '@nestjs/testing';
import { mkdtemp, readdir, rm } from 'node:fs/promises';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import { randomUUID } from 'node:crypto';
import request from 'supertest';
import type { App } from 'supertest/types.js';
import { AppModule } from '../src/app.module.js';
import { TokenService } from '../src/auth/token.service.js';
import { configureMessagingWebSocket } from '../src/messaging/message.gateway.js';
import { PrismaService } from '../src/prisma/prisma.service.js';

const png = Buffer.from(
    'iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNk+M9QDwADhgGAWjR9awAAAABJRU5ErkJggg==',
    'base64',
);

describe('catalog photos and room status against PostgreSQL', () => {
    let app: INestApplication<App>;
    let db: PrismaService;
    let media: string;
    let admin: string;
    let staff: string;
    let typeId: string;
    let roomId: string;
    const api = () => request(app.getHttpServer());

    beforeAll(async () => {
        media = await mkdtemp(join(tmpdir(), 'resort-photos-'));
        vi.stubEnv('MEDIA_ROOT', media);
        vi.stubEnv('JWT_SECRET', 'photo-test-secret-with-more-than-32-bytes');
        const module = await Test.createTestingModule({
            imports: [AppModule],
        }).compile();
        app = module.createNestApplication({ logger: false });
        configureMessagingWebSocket(app);
        app.setGlobalPrefix('api/v1');
        await app.init();
        db = app.get(PrismaService);
        const tokens = app.get(TokenService);
        admin = 'Bearer ' + tokens.sign('33333333-3333-4333-8333-333333333333');
        staff = 'Bearer ' + tokens.sign('22222222-2222-4222-8222-222222222222');
        typeId = (
            await db.roomType.create({
                data: {
                    name: 'Photo test',
                    capacity: 2,
                    nightlyPriceVnd: 1n,
                    active: false,
                },
            })
        ).id;
        roomId = (
            await db.room.create({
                data: {
                    number: randomUUID(),
                    roomTypeId: typeId,
                    active: false,
                },
            })
        ).id;
    });

    afterAll(async () => {
        await db.room.deleteMany({ where: { roomTypeId: typeId } });
        await db.roomType.deleteMany({ where: { id: typeId } });
        await app.close();
        await rm(media, { recursive: true, force: true });
        vi.unstubAllEnvs();
    });

    const upload = (token: string, bytes: Buffer, id = typeId) =>
        api()
            .post(`/api/v1/admin/room-types/${id}/photo`)
            .set('Authorization', token)
            .attach('file', bytes, {
                filename: 'a.png',
                contentType: 'image/png',
            });

    it('stores a photo, serves it publicly and removes the replaced file', async () => {
        await upload(staff, png).expect(403);
        await upload(admin, Buffer.from('not an image')).expect(415);
        await upload(admin, png, randomUUID()).expect(404);
        const first = (await upload(admin, png).expect(201)).body
            .photo as string;
        const served = await api()
            .get(`/api/v1/photos/${first}`)
            .expect(200)
            .expect('Content-Type', 'image/png');
        expect(served.body).toEqual(png);
        const second = (await upload(admin, png).expect(201)).body
            .photo as string;
        await api().get(`/api/v1/photos/${first}`).expect(404);
        expect(await readdir(join(media, 'photos'))).toEqual([second]);
        expect(await readdir(join(media, '.staging'))).toEqual([]);
        await api().get('/api/v1/photos/..%2F..%2F.env').expect(404);
    });

    it('lets staff switch a free room to maintenance and back only', async () => {
        const change = (status: string) =>
            api()
                .patch(`/api/v1/rooms/${roomId}/status`)
                .set('Authorization', staff)
                .send({ status });
        expect((await change('MAINTENANCE').expect(200)).body.status).toBe(
            'MAINTENANCE',
        );
        await change('AVAILABLE').expect(200);
        await change('OCCUPIED').expect(400);
        await db.room.update({
            where: { id: roomId },
            data: { status: 'DIRTY' },
        });
        await change('AVAILABLE').expect(409);
        await change('MAINTENANCE').expect(409);
    });
});
