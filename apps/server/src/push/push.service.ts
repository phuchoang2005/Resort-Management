import {
    ConflictException,
    Injectable,
    ServiceUnavailableException,
} from '@nestjs/common';
import { Prisma } from '@prisma/client';
import { validationError } from '../auth/auth.errors.js';
import {
    lockSession,
    requireSession,
    SessionService,
} from '../auth/session.service.js';
import type { TokenClaims } from '../auth/token.service.js';
import { PrismaService } from '../prisma/prisma.service.js';
import { objectInput, uuid } from '../request-input.js';

export function pushEndpoint(endpoint: unknown): string {
    const origin = process.env.UNIFIED_PUSH_ORIGIN;
    if (!origin)
        throw new ServiceUnavailableException({
            error: {
                code: 'PUSH_UNAVAILABLE',
                message: 'Chưa cấu hình máy chủ thông báo',
                details: {},
            },
        });
    if (typeof endpoint !== 'string' || endpoint.length > 512)
        throw validationError();
    const url = URL.parse(endpoint);
    if (
        !url ||
        url.protocol !== 'https:' ||
        url.origin !== origin ||
        endpoint !== url.href ||
        !/^\/up[A-Za-z0-9_-]{1,62}$/.test(url.pathname) ||
        endpoint !== url.origin + url.pathname
    ) {
        throw validationError();
    }
    return url.href;
}

@Injectable()
export class PushService {
    constructor(
        private readonly prisma: PrismaService,
        private readonly sessions: SessionService,
    ) {}

    async put(rawId: string, claims: TokenClaims, input: unknown) {
        const installationId = uuid(rawId);
        const session = requireSession(claims);
        const endpoint = pushEndpoint(
            objectInput(input, ['endpoint']).endpoint,
        );
        const { userId, sessionId } = session;

        try {
            await this.prisma.$transaction(
                async (tx) => {
                    await lockSession(tx, sessionId);
                    await this.sessions.assertCurrent(tx, session);
                    // The advisory lock also serializes concurrent registrations before a row exists.
                    await tx.$queryRaw`SELECT 1::int AS locked FROM pg_advisory_xact_lock(hashtextextended(${`installation:${installationId}`}, 0))`;
                    await tx.$queryRaw`SELECT installation_id FROM push_devices WHERE installation_id = ${installationId}::uuid FOR UPDATE`;
                    const current = await tx.pushDevice.findUnique({
                        where: { installationId },
                    });
                    if (current && current.userId !== userId) {
                        await tx.pushJob.deleteMany({
                            where: { installationId },
                        });
                    }
                    await tx.pushDevice.upsert({
                        where: { installationId },
                        update: { userId, sessionId, endpoint },
                        create: { installationId, userId, sessionId, endpoint },
                    });
                },
                {
                    isolationLevel:
                        Prisma.TransactionIsolationLevel.ReadCommitted,
                },
            );
        } catch (error) {
            if (
                error instanceof Prisma.PrismaClientKnownRequestError &&
                error.code === 'P2002'
            ) {
                throw new ConflictException({
                    error: {
                        code: 'INVALID_STATE',
                        message: 'Endpoint đã được đăng ký cho bản cài khác',
                        details: {},
                    },
                });
            }
            // Database error details may contain the private endpoint.
            if (
                error instanceof Prisma.PrismaClientKnownRequestError ||
                error instanceof Prisma.PrismaClientUnknownRequestError ||
                error instanceof Prisma.PrismaClientValidationError
            ) {
                throw new ServiceUnavailableException({
                    error: {
                        code: 'PUSH_UNAVAILABLE',
                        message: 'Không thể lưu đăng ký nhận thông báo',
                        details: {},
                    },
                });
            }
            throw error;
        }
    }

    async delete(rawId: string, claims: TokenClaims) {
        const installationId = uuid(rawId);
        const { userId, sessionId } = requireSession(claims);
        // The FK cascade removes jobs in the same transaction as the guarded deletion.
        await this.prisma.pushDevice.deleteMany({
            where: { installationId, userId, sessionId },
        });
    }
}
