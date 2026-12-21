import { randomUUID } from 'node:crypto';
import { createServer, type ServerResponse } from 'node:http';
import type { AddressInfo } from 'node:net';
import { PushWorker } from '../src/push/push.worker.js';
import { PushService } from '../src/push/push.service.js';
import { SessionService } from '../src/auth/session.service.js';
import { TokenService } from '../src/auth/token.service.js';
import { PrismaService } from '../src/prisma/prisma.service.js';

const senderId = '33333333-3333-4333-8333-333333333333';
const recipientId = '22222222-2222-4222-8222-222222222222';
const pushOrigin = 'https://push.resort.test';
const prisma = new PrismaService();
let tokens: TokenService;
let registrations: PushService;
const calls: { path: string; method: string | undefined; body: unknown }[] = [];
let respond: (response: ServerResponse) => void | Promise<void>;
const ntfy = createServer(async (request, response) => {
    const chunks: Buffer[] = [];
    for await (const chunk of request) chunks.push(chunk as Buffer);
    const body = Buffer.concat(chunks).toString();
    calls.push({
        path: request.url ?? '',
        method: request.method,
        body: body ? JSON.parse(body) : null,
    });
    await respond(response);
});

describe('Push worker against PostgreSQL and a simulated ntfy server', () => {
    const worker = new PushWorker(prisma);
    let conversationId: string;
    let installationId: string;
    let messageId: string;
    let recipientToken: string;
    let transport: ReturnType<typeof vi.spyOn<typeof globalThis, 'fetch'>>;
    const originalFetch = globalThis.fetch;

    beforeAll(async () => {
        vi.stubEnv('JWT_SECRET', 'push-worker-test-secret-at-least-32-bytes');
        vi.stubEnv('UNIFIED_PUSH_ORIGIN', pushOrigin);
        tokens = new TokenService();
        registrations = new PushService(
            prisma,
            new SessionService(prisma, tokens),
        );
        await new Promise<void>((resolve) =>
            ntfy.listen(0, '127.0.0.1', resolve),
        );
        const conversation = await prisma.conversation.create({
            data: { memberAId: recipientId, memberBId: senderId },
        });
        conversationId = conversation.id;
        const address = ntfy.address() as AddressInfo;
        transport = vi
            .spyOn(globalThis, 'fetch')
            .mockImplementation((input, init) => {
                const endpoint = new URL(
                    input instanceof Request ? input.url : input,
                );
                expect(endpoint.origin).toBe(pushOrigin);
                return originalFetch(
                    `http://127.0.0.1:${address.port}${endpoint.pathname}`,
                    init,
                );
            });
    });

    beforeEach(async () => {
        calls.length = 0;
        transport.mockClear();
        respond = (response) => {
            response.writeHead(204).end();
        };
        installationId = randomUUID();
        recipientToken = tokens.sign(recipientId);
        await registrations.put(installationId, tokens.verify(recipientToken), {
            endpoint: pushOrigin + '/upInitial',
        });
        const conversation = await prisma.conversation.update({
            where: { id: conversationId },
            data: { lastSeq: { increment: 1 } },
        });
        const message = await prisma.message.create({
            data: {
                conversationId,
                senderId,
                seq: conversation.lastSeq,
                idempotencyKey: randomUUID(),
                body: 'Private message',
            },
        });
        messageId = message.id;
    });

    afterEach(async () => {
        if (installationId)
            await prisma.pushDevice.deleteMany({ where: { installationId } });
    });

    afterAll(async () => {
        ntfy.closeAllConnections();
        await new Promise<void>((resolve) => ntfy.close(() => resolve()));
        if (conversationId) {
            await prisma.message.deleteMany({ where: { conversationId } });
            await prisma.conversation.delete({ where: { id: conversationId } });
        }
        await prisma.$disconnect();
        vi.restoreAllMocks();
        vi.unstubAllEnvs();
    });

    function job() {
        return prisma.pushJob.findUnique({
            where: { messageId_installationId: { messageId, installationId } },
        });
    }

    async function enqueue(
        overrides: {
            status?: 'PROCESSING';
            attempts?: number;
            leaseUntil?: Date;
            claimToken?: string;
        } = {},
    ) {
        await prisma.pushJob.create({
            data: {
                messageId,
                installationId,
                recipientId,
                nextAttemptAt: new Date(0),
                ...overrides,
            },
        });
    }

    async function due() {
        await prisma.pushJob.updateMany({
            where: { messageId, installationId },
            data: { nextAttemptAt: new Date(0) },
        });
    }

    it('sees only committed jobs and allows only one worker to claim a job', async () => {
        const rolledBack = new Error('rollback');
        await expect(
            prisma.$transaction(async (tx) => {
                await tx.pushJob.create({
                    data: {
                        messageId,
                        installationId,
                        recipientId,
                        nextAttemptAt: new Date(0),
                    },
                });
                expect(await worker.runOnce()).toBe(false);
                throw rolledBack;
            }),
        ).rejects.toBe(rolledBack);
        await enqueue();
        expect(
            (
                await Promise.all([
                    worker.runOnce(),
                    new PushWorker(prisma).runOnce(),
                ])
            ).sort(),
        ).toEqual([false, true]);
        expect(await job()).toMatchObject({
            status: 'SENT',
            attempts: 1,
            claimToken: null,
            leaseUntil: null,
        });
        expect(calls).toEqual([
            {
                path: '/upInitial',
                method: 'POST',
                body: { conversationId, messageId, recipientId },
            },
        ]);
    });

    it('retries timeout, throttling and server failures, then stops at the fifth attempt', async () => {
        await enqueue();
        respond = () => undefined;
        const first = Date.now();
        await worker.runOnce();
        const timedOut = await job();
        expect(timedOut).toMatchObject({
            status: 'PENDING',
            attempts: 1,
            failureCode: 'TIMEOUT',
        });
        expect(
            timedOut!.nextAttemptAt.getTime() - first,
        ).toBeGreaterThanOrEqual(14_500);
        expect(await worker.runOnce()).toBe(false);
        for (const [attempts, status, delay] of [
            [2, 429, 30_000],
            [3, 503, 120_000],
            [4, 503, 300_000],
            [5, 503, 0],
        ]) {
            respond = (response) => {
                response.writeHead(status).end();
            };
            await due();
            const before = Date.now();
            await worker.runOnce();
            const result = await job();
            expect(result).toMatchObject({
                status: delay ? 'PENDING' : 'FAILED',
                attempts,
                failureCode: `HTTP_${status}`,
            });
            if (delay)
                expect(
                    result!.nextAttemptAt.getTime() - before,
                ).toBeGreaterThanOrEqual(delay);
        }
        expect(await worker.runOnce()).toBe(false);
        expect(calls).toHaveLength(5);
    });

    it('re-reads an updated endpoint between retries and never follows a redirect', async () => {
        await enqueue();
        respond = (response) => {
            response.writeHead(503).end();
        };
        await worker.runOnce();
        await registrations.put(installationId, tokens.verify(recipientToken), {
            endpoint: pushOrigin + '/upUpdated',
        });
        await due();
        respond = (response) => {
            response.writeHead(302, { Location: '/upRedirectTarget' }).end();
        };
        await worker.runOnce();
        expect(calls.map(({ path }) => path)).toEqual([
            '/upInitial',
            '/upUpdated',
        ]);
        expect(await job()).toMatchObject({
            status: 'FAILED',
            failureCode: 'HTTP_302',
        });
        expect(
            await prisma.pushDevice.count({ where: { installationId } }),
        ).toBe(1);
    });

    it('recovers a lease after restart and prevents an old claim from writing over the new result', async () => {
        await enqueue();
        const restarted = new PushWorker(prisma);
        respond = async (response) => {
            if (calls.length === 1) {
                await prisma.pushJob.updateMany({
                    where: { messageId, installationId },
                    data: { leaseUntil: new Date(0) },
                });
                expect(await restarted.runOnce()).toBe(true);
                response.writeHead(503).end();
            } else {
                response.writeHead(204).end();
            }
        };
        await worker.runOnce();
        expect(await job()).toMatchObject({
            status: 'SENT',
            attempts: 2,
            failureCode: null,
        });
        expect(calls).toHaveLength(2);
    });

    it('expires a final abandoned attempt without sending it again', async () => {
        await enqueue({
            status: 'PROCESSING',
            attempts: 5,
            leaseUntil: new Date(0),
            claimToken: randomUUID(),
        });
        await worker.runOnce();
        expect(await job()).toMatchObject({
            status: 'FAILED',
            attempts: 5,
            failureCode: 'LEASE_EXPIRED',
        });
        expect(calls).toHaveLength(0);
    });

    it('discards jobs after an account switch and refuses an inconsistent queued recipient', async () => {
        await enqueue();
        respond = (response) => {
            response.writeHead(503).end();
        };
        await worker.runOnce();
        await due();
        await registrations.put(
            installationId,
            tokens.verify(tokens.sign(senderId)),
            { endpoint: pushOrigin + '/upOther' },
        );
        expect(await job()).toBeNull();
        expect(await worker.runOnce()).toBe(false);
        await enqueue();
        await worker.runOnce();
        expect(await job()).toBeNull();
        expect(calls).toHaveLength(1);
    });

    it('deletes a gone endpoint only if the registration still matches', async () => {
        await enqueue();
        respond = async (response) => {
            await registrations.put(
                installationId,
                tokens.verify(tokens.sign(recipientId)),
                { endpoint: pushOrigin + '/upReplacement' },
            );
            response.writeHead(410).end();
        };
        await worker.runOnce();
        expect(
            await prisma.pushDevice.findUnique({ where: { installationId } }),
        ).toMatchObject({ endpoint: pushOrigin + '/upReplacement' });
        expect(await job()).toMatchObject({ status: 'PENDING' });
        respond = (response) => {
            response.writeHead(410).end();
        };
        await worker.runOnce();
        expect(
            await prisma.pushDevice.findUnique({ where: { installationId } }),
        ).toBeNull();
        expect(await job()).toBeNull();
    });

    it('keeps registrations on authorization and TLS configuration failures', async () => {
        await enqueue();
        respond = (response) => {
            response.writeHead(403).end();
        };
        await worker.runOnce();
        expect(await job()).toMatchObject({
            status: 'FAILED',
            failureCode: 'HTTP_403',
        });
        await prisma.pushJob.deleteMany({
            where: { messageId, installationId },
        });
        await enqueue();
        transport.mockRejectedValueOnce(
            new TypeError('fetch failed', {
                cause: { code: 'CERT_HAS_EXPIRED' },
            }),
        );
        await worker.runOnce();
        expect(await job()).toMatchObject({
            status: 'FAILED',
            failureCode: 'TLS_CONFIGURATION',
        });
        expect(
            await prisma.pushDevice.count({ where: { installationId } }),
        ).toBe(1);
    });
});
