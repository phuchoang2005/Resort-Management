import {
    Injectable,
    Logger,
    type OnModuleDestroy,
    type OnModuleInit,
} from '@nestjs/common';
import { type Prisma, type PushDevice } from '@prisma/client';
import { randomUUID } from 'node:crypto';
import { PrismaService } from '../prisma/prisma.service.js';
import { pushEndpoint } from './push.service.js';

const retryDelaysMs = [10_000, 30_000, 120_000, 300_000];
const maxAttempts = retryDelaysMs.length + 1;
const timeoutMs = 5_000;
const leaseMs = 30_000;

type Claim = {
    messageId: string;
    installationId: string;
    claimToken: string;
    attempts: number;
};

function ownedClaim({
    messageId,
    installationId,
    claimToken,
}: Claim): Prisma.PushJobWhereInput {
    return { messageId, installationId, status: 'PROCESSING', claimToken };
}

function transportFailure(error: unknown) {
    const cause = error instanceof Error ? error.cause : undefined;
    const code =
        cause && typeof cause === 'object' && 'code' in cause
            ? String(cause.code)
            : '';
    if (/CERT|TLS|SSL|^UNABLE_TO_|^DEPTH_ZERO_|^SELF_SIGNED_/.test(code))
        return 'TLS_CONFIGURATION';
    return error instanceof Error && error.name === 'TimeoutError'
        ? 'TIMEOUT'
        : 'NETWORK_ERROR';
}

@Injectable()
export class PushWorker implements OnModuleInit, OnModuleDestroy {
    private readonly logger = new Logger(PushWorker.name);
    private timer?: NodeJS.Timeout;
    private running?: Promise<void>;

    constructor(private readonly prisma: PrismaService) {}

    onModuleInit() {
        if (
            process.env.PUSH_WORKER_ENABLED !== 'true' ||
            !process.env.UNIFIED_PUSH_ORIGIN
        )
            return;
        this.timer = setInterval(() => {
            this.running ??= this.runOnce()
                .then(() => undefined)
                .catch(() => this.logger.error('Push job processing failed'))
                .finally(() => {
                    this.running = undefined;
                });
        }, 1_000);
        this.timer.unref();
    }

    async onModuleDestroy() {
        clearInterval(this.timer);
        await this.running;
    }

    async runOnce(): Promise<boolean> {
        const claim = await this.claim();
        if (!claim) return false;

        // Read the claim, current registration and message in one database snapshot.
        const [job] = await this.prisma.$queryRaw<
            (PushDevice & {
                recipientId: string;
                conversationId: string;
                receiverId: string | null;
            })[]
        >`
          SELECT device.installation_id AS "installationId", device.user_id AS "userId",
                 device.session_id AS "sessionId", device.endpoint,
                 job.recipient_id AS "recipientId", message.conversation_id AS "conversationId",
                 CASE message.sender_id
                   WHEN conversation.member_a_id THEN conversation.member_b_id
                   WHEN conversation.member_b_id THEN conversation.member_a_id
                 END AS "receiverId"
          FROM push_jobs AS job
          JOIN push_devices AS device ON device.installation_id = job.installation_id
          JOIN messages AS message ON message.id = job.message_id
          JOIN conversations AS conversation ON conversation.id = message.conversation_id
          WHERE job.message_id = ${claim.messageId}::uuid
            AND job.installation_id = ${claim.installationId}::uuid
            AND job.status = 'PROCESSING' AND job.claim_token = ${claim.claimToken}::uuid
            AND job.lease_until > now()
        `;
        if (!job) return true;
        const { recipientId, conversationId, receiverId, ...device } = job;
        if (device.userId !== recipientId || receiverId !== recipientId) {
            await this.prisma.pushJob.deleteMany({ where: ownedClaim(claim) });
            return true;
        }

        let endpoint: string;
        try {
            endpoint = pushEndpoint(device.endpoint);
        } catch {
            await this.finish(claim, 'FAILED', 'INVALID_ENDPOINT');
            return true;
        }

        let response: Response;
        try {
            response = await fetch(endpoint, {
                method: 'POST',
                redirect: 'manual',
                signal: AbortSignal.timeout(timeoutMs),
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({
                    conversationId,
                    messageId: claim.messageId,
                    recipientId,
                }),
            });
        } catch (error) {
            const failure = transportFailure(error);
            if (failure === 'TLS_CONFIGURATION')
                await this.finish(claim, 'FAILED', failure);
            else await this.retry(claim, failure);
            return true;
        }
        await response.body?.cancel().catch(() => undefined);
        const { status } = response;
        if (response.ok) await this.finish(claim, 'SENT');
        else if (status === 410) await this.removeGoneDevice(claim, device);
        else if (status === 429 || status >= 500)
            await this.retry(claim, `HTTP_${status}`);
        else await this.finish(claim, 'FAILED', `HTTP_${status}`);
        return true;
    }

    private async claim(): Promise<Claim | undefined> {
        const claimToken = randomUUID();
        const claims = await this.prisma.$queryRaw<Claim[]>`
      WITH candidate AS (
        SELECT message_id, installation_id
        FROM push_jobs
        WHERE (status = 'PENDING' AND next_attempt_at <= now())
           OR (status = 'PROCESSING' AND lease_until <= now())
        ORDER BY next_attempt_at, message_id, installation_id
        LIMIT 1 FOR UPDATE SKIP LOCKED
      )
      UPDATE push_jobs AS job
      SET status = CASE WHEN attempts >= ${maxAttempts} THEN 'FAILED'::"PushJobStatus"
                        ELSE 'PROCESSING'::"PushJobStatus" END,
          attempts = LEAST(attempts + 1, ${maxAttempts}),
          lease_until = CASE WHEN attempts < ${maxAttempts}
                             THEN now() + ${leaseMs} * interval '1 millisecond' END,
          claim_token = CASE WHEN attempts < ${maxAttempts} THEN ${claimToken}::uuid END,
          failure_code = CASE WHEN attempts >= ${maxAttempts} THEN 'LEASE_EXPIRED' ELSE failure_code END
      FROM candidate
      WHERE job.message_id = candidate.message_id AND job.installation_id = candidate.installation_id
      RETURNING job.message_id AS "messageId", job.installation_id AS "installationId",
                job.attempts, job.claim_token AS "claimToken"
    `;
        return claims[0]?.claimToken ? claims[0] : undefined;
    }

    private async finish(
        claim: Claim,
        status: 'SENT' | 'FAILED',
        failureCode: string | null = null,
    ) {
        await this.prisma.pushJob.updateMany({
            where: ownedClaim(claim),
            data: { status, failureCode, claimToken: null, leaseUntil: null },
        });
    }

    private async retry(claim: Claim, failureCode: string) {
        const delay = retryDelaysMs[claim.attempts - 1];
        if (delay === undefined) {
            await this.finish(claim, 'FAILED', failureCode);
            return;
        }
        await this.prisma.pushJob.updateMany({
            where: ownedClaim(claim),
            data: {
                status: 'PENDING',
                failureCode,
                nextAttemptAt: new Date(Date.now() + delay),
                claimToken: null,
                leaseUntil: null,
            },
        });
    }

    private async removeGoneDevice(claim: Claim, device: PushDevice) {
        await this.prisma.$transaction(async (tx) => {
            // Match the registration path's lock order: device, then its jobs.
            await tx.$queryRaw`SELECT installation_id FROM push_devices
        WHERE installation_id = ${device.installationId}::uuid FOR UPDATE`;
            const owned = await tx.pushJob.updateMany({
                where: ownedClaim(claim),
                data: {
                    status: 'FAILED',
                    failureCode: 'HTTP_410',
                    claimToken: null,
                    leaseUntil: null,
                },
            });
            if (owned.count) {
                const deleted = await tx.pushDevice.deleteMany({
                    where: device,
                });
                if (!deleted.count && claim.attempts < maxAttempts) {
                    // A fresh registration replaced the endpoint while the request was in flight.
                    await tx.pushJob.updateMany({
                        where: {
                            messageId: claim.messageId,
                            installationId: claim.installationId,
                        },
                        data: {
                            status: 'PENDING',
                            failureCode: null,
                        },
                    });
                }
            }
        });
    }
}
