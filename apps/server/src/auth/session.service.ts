import { Injectable } from '@nestjs/common';
import { Prisma } from '@prisma/client';
import { EventEmitter } from 'node:events';
import { PrismaService } from '../prisma/prisma.service.js';
import { unauthenticated } from './auth.errors.js';
import { safeUser } from './auth.service.js';
import { TokenService, type TokenClaims } from './token.service.js';

type IdentifiedSession = TokenClaims & { sessionId: string };

export function requireSession(session: TokenClaims): IdentifiedSession {
    if (!session.sessionId) throw unauthenticated();
    return { ...session, sessionId: session.sessionId };
}

export async function lockSession(tx: Prisma.TransactionClient, id: string) {
    await tx.$queryRaw`SELECT 1::int AS locked FROM pg_advisory_xact_lock(hashtextextended(${`session:${id}`}, 0))`;
}

@Injectable()
export class SessionService {
    private readonly events = new EventEmitter();
    private readonly revokedLocally = new Map<string, number>();

    constructor(
        private readonly prisma: PrismaService,
        private readonly tokens: TokenService,
    ) {}

    async authenticate(authorization?: string) {
        const match = /^Bearer ([^\s]+)$/i.exec(authorization ?? '');
        if (!match) throw unauthenticated();
        const session = this.tokens.verify(match[1]);
        const user = await this.prisma.user.findUnique({
            where: { id: session.userId },
        });
        if (!user?.active) throw unauthenticated();
        await this.assertCurrent(this.prisma, session);
        return { user: safeUser(user), session };
    }

    async assertCurrent(tx: Prisma.TransactionClient, session: TokenClaims) {
        if (
            session.expiresAt <= Date.now() ||
            (session.sessionId &&
                (await tx.revokedSession.findUnique({
                    where: { id: session.sessionId },
                    select: { id: true },
                })))
        ) {
            throw unauthenticated();
        }
    }

    onRevoked(listener: (id: string) => void) {
        this.events.on('revoked', listener);
        return () => this.events.off('revoked', listener);
    }

    isCurrentLocally(session: IdentifiedSession): boolean {
        return (
            session.expiresAt > Date.now() &&
            !this.revokedLocally.has(session.sessionId)
        );
    }

    async logout(claims: TokenClaims) {
        const { sessionId, userId, expiresAt } = requireSession(claims);
        await this.prisma.$transaction(
            async (tx) => {
                await lockSession(tx, sessionId);
                await tx.revokedSession.upsert({
                    where: { id: sessionId },
                    update: {},
                    create: { id: sessionId, expiresAt: new Date(expiresAt) },
                });
                await tx.$queryRaw`SELECT installation_id FROM push_devices
        WHERE session_id = ${sessionId}::uuid AND user_id = ${userId}::uuid
        ORDER BY installation_id FOR UPDATE`;
                await tx.pushDevice.deleteMany({
                    where: { userId, sessionId },
                });
            },
            { isolationLevel: Prisma.TransactionIsolationLevel.ReadCommitted },
        );
        for (const [id, expiration] of this.revokedLocally) {
            if (expiration <= Date.now()) this.revokedLocally.delete(id);
        }
        this.revokedLocally.set(sessionId, expiresAt);
        this.events.emit('revoked', sessionId);
    }
}
