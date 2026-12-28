import type { INestApplication } from '@nestjs/common';
import { Test } from '@nestjs/testing';
import request from 'supertest';
import type { App } from 'supertest/types.js';
import { AppModule } from '../src/app.module.js';
import { configureMessagingWebSocket } from '../src/messaging/message.gateway.js';
import { PrismaService } from '../src/prisma/prisma.service.js';

const path = '/api/v1/resort/places';

describe('public resort places API against PostgreSQL', () => {
    let app: INestApplication<App>;

    beforeAll(async () => {
        vi.stubEnv('JWT_SECRET', 'phase-one-test-secret-more-than-32-bytes');
        const module = await Test.createTestingModule({
            imports: [AppModule],
        }).compile();
        app = module.createNestApplication();
        configureMessagingWebSocket(app);
        app.setGlobalPrefix('api/v1');
        await app.init();
    });

    afterAll(async () => {
        await app?.close();
        vi.unstubAllEnvs();
    });

    it('returns only the active seeded places and keeps the address without coordinates', async () => {
        const response = await request(app.getHttpServer())
            .get(path)
            .expect(200);
        expect(response.body.items).toEqual([
            expect.objectContaining({
                category: 'DINING',
                address: 'Cuối lối đi ven biển',
                latitude: null,
                longitude: null,
                active: true,
            }),
            expect.objectContaining({
                category: 'WELLNESS',
                latitude: 10.345,
                longitude: 107.081,
                active: true,
            }),
        ]);
        const prisma = app.get(PrismaService);
        const service = await prisma.service.findUnique({
            where: { id: '66666666-6666-4666-8666-666666666666' },
            include: { meetingPlace: true },
        });
        expect(service?.meetingPlace?.category).toBe('WELLNESS');
    });

    it('filters by category, returns an empty list and rejects invalid filters', async () => {
        const dining = await request(app.getHttpServer())
            .get(`${path}?category=DINING`)
            .expect(200);
        expect(dining.body.items).toEqual([
            expect.objectContaining({ category: 'DINING' }),
        ]);
        await request(app.getHttpServer())
            .get(`${path}?category=RECREATION`)
            .expect(200, { items: [] });
        await request(app.getHttpServer())
            .get(`${path}?category=UNKNOWN`)
            .expect(200, { items: [] });
        const invalid = await request(app.getHttpServer())
            .get(`${path}?category=dining`)
            .expect(400);
        expect(invalid.body.error.code).toBe('VALIDATION_ERROR');
    });
});
