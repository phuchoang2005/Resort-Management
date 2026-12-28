import { Controller, Get, INestApplication, UseGuards } from '@nestjs/common';
import { Test } from '@nestjs/testing';
import { Prisma, Role, User } from '@prisma/client';
import { hash } from 'bcryptjs';
import request from 'supertest';
import { App } from 'supertest/types.js';
import { AuthController } from '../src/auth/auth.controller.js';
import {
    AuthGuard,
    Roles,
    assertBookingAccess,
} from '../src/auth/auth.guard.js';
import { AuthService } from '../src/auth/auth.service.js';
import { TokenService } from '../src/auth/token.service.js';
import { SessionService } from '../src/auth/session.service.js';
import { PrismaService } from '../src/prisma/prisma.service.js';

@Controller('admin/check')
@UseGuards(AuthGuard)
@Roles(Role.ADMIN)
class AdminCheckController {
    @Get() check() {
        return { ok: true };
    }
}

describe('auth API', () => {
    let app: INestApplication<App>;
    let tokens: TokenService;
    const users = new Map<string, User>();
    const prisma = {
        user: {
            findUnique: async ({
                where,
            }: {
                where: { email?: string; id?: string };
            }) =>
                [...users.values()].find(
                    (user) =>
                        user.email === where.email || user.id === where.id,
                ) ?? null,
            create: async ({ data }: { data: Partial<User> }) => {
                if (users.has(data.email!))
                    throw new Prisma.PrismaClientKnownRequestError(
                        'Unique constraint',
                        { code: 'P2002', clientVersion: '6.19.0' },
                    );
                const user = {
                    id: crypto.randomUUID(),
                    active: true,
                    ...data,
                } as User;
                users.set(user.email, user);
                return user;
            },
        },
        revokedSession: { findUnique: async () => null },
    };

    beforeAll(async () => {
        process.env.JWT_SECRET = 'test-secret-with-more-than-thirty-two-bytes';
        const passwordHash = await hash('DemoPass123!', 4);
        for (const [id, email, role] of [
            [
                '11111111-1111-4111-8111-111111111111',
                'an.guest@resort.demo',
                Role.GUEST,
            ],
            [
                '22222222-2222-4222-8222-222222222222',
                'binh.staff@resort.demo',
                Role.STAFF,
            ],
            [
                '33333333-3333-4333-8333-333333333333',
                'chi.admin@resort.demo',
                Role.ADMIN,
            ],
            [
                'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa',
                'mai.guest@resort.demo',
                Role.GUEST,
            ],
        ] as const)
            users.set(email, {
                id,
                email,
                role,
                fullName: email,
                active: true,
                passwordHash,
            } as User);
        const module = await Test.createTestingModule({
            controllers: [AuthController, AdminCheckController],
            providers: [
                AuthService,
                AuthGuard,
                TokenService,
                SessionService,
                { provide: PrismaService, useValue: prisma },
            ],
        }).compile();
        app = module.createNestApplication();
        app.setGlobalPrefix('api/v1');
        await app.init();
        tokens = module.get(TokenService);
    });
    afterAll(async () => {
        await app.close();
    });

    it('registers Guest and validates input', async () => {
        const created = await request(app.getHttpServer())
            .post('/api/v1/auth/register')
            .send({
                email: 'New@Resort.demo',
                password: 'password123',
                fullName: ' New Guest ',
            })
            .expect(201);
        expect(created.body).toMatchObject({
            role: 'GUEST',
            fullName: 'New Guest',
        });
        expect(created.body).not.toHaveProperty('passwordHash');
        const invalid = await request(app.getHttpServer())
            .post('/api/v1/auth/register')
            .send({
                email: 'new@resort.demo',
                password: 'password123',
                fullName: 'Guest',
                role: 'ADMIN',
            })
            .expect(400);
        expect(invalid.body.error.code).toBe('VALIDATION_ERROR');
        const duplicate = await request(app.getHttpServer())
            .post('/api/v1/auth/register')
            .send({
                email: 'new@resort.demo',
                password: 'password123',
                fullName: 'Guest',
            })
            .expect(409);
        expect(duplicate.body.error.code).toBe('EMAIL_ALREADY_REGISTERED');
    });

    it.each([Role.GUEST, Role.STAFF, Role.ADMIN])(
        'logs in %s and returns current user',
        async (role) => {
            const user = [...users.values()].find(
                (entry) => entry.role === role,
            )!;
            const login = await request(app.getHttpServer())
                .post('/api/v1/auth/login')
                .send({ email: user.email, password: 'DemoPass123!' })
                .expect(200);
            expect(login.body.user).toMatchObject({ id: user.id, role });
            expect(login.body.user).not.toHaveProperty('passwordHash');
            await request(app.getHttpServer())
                .get('/api/v1/auth/me')
                .set('Authorization', `Bearer ${login.body.accessToken}`)
                .expect(200, login.body.user);
        },
    );

    it('rejects bad credentials, absent and expired tokens', async () => {
        const bad = await request(app.getHttpServer())
            .post('/api/v1/auth/login')
            .send({ email: 'an.guest@resort.demo', password: 'wrong' })
            .expect(401);
        expect(bad.body.error.code).toBe('UNAUTHENTICATED');
        await request(app.getHttpServer()).get('/api/v1/auth/me').expect(401);
        await request(app.getHttpServer())
            .get('/api/v1/auth/me')
            .set(
                'Authorization',
                `Bearer ${tokens.sign('11111111-1111-4111-8111-111111111111', -1)}`,
            )
            .expect(401);
    });

    it('permits Admin and rejects Staff and Guest on Admin route', async () => {
        for (const role of [Role.GUEST, Role.STAFF]) {
            const user = [...users.values()].find(
                (entry) => entry.role === role,
            )!;
            const response = await request(app.getHttpServer())
                .get('/api/v1/admin/check')
                .set('Authorization', `Bearer ${tokens.sign(user.id)}`)
                .expect(403);
            expect(response.body.error.code).toBe('FORBIDDEN');
        }
        await request(app.getHttpServer())
            .get('/api/v1/admin/check')
            .set(
                'Authorization',
                `Bearer ${tokens.sign('33333333-3333-4333-8333-333333333333')}`,
            )
            .expect(200);
    });

    it('blocks one Guest from another Guest booking', () => {
        const guest = {
            id: '11111111-1111-4111-8111-111111111111',
            role: Role.GUEST,
            fullName: 'Guest A',
        };
        expect(() =>
            assertBookingAccess(guest, 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa'),
        ).toThrow();
        expect(() => assertBookingAccess(guest, guest.id)).not.toThrow();
    });
});
