import { ConflictException } from '@nestjs/common';
import type { Prisma } from '@prisma/client';
import { createHash } from 'node:crypto';

// Check access before calling: a replay returns the stored response as is.
export async function once<T>(
    tx: Prisma.TransactionClient,
    intent: { actorId: string; operation: string; key: string; body: unknown },
    run: () => Promise<T>,
): Promise<T> {
    const { actorId, operation, key } = intent;
    const bodyHash = createHash('sha256')
        .update(JSON.stringify(intent.body))
        .digest('hex');
    await tx.$queryRaw`SELECT 1::int FROM pg_advisory_xact_lock(
    hashtextextended(${`${operation}:${actorId}:${key}`}, 0))`;
    const previous = await tx.idempotencyKey.findUnique({
        where: { actorId_operation_key: { actorId, operation, key } },
    });
    if (previous) {
        if (previous.bodyHash === bodyHash) return previous.response as T;
        throw new ConflictException({
            error: {
                code: 'IDEMPOTENCY_KEY_REUSED',
                message: 'Khóa đã dùng cho nội dung khác.',
                details: {},
            },
        });
    }
    const response = JSON.parse(JSON.stringify(await run())) as T;
    await tx.idempotencyKey.create({
        data: {
            actorId,
            operation,
            key,
            bodyHash,
            response: response as Prisma.InputJsonValue,
        },
    });
    return response;
}
