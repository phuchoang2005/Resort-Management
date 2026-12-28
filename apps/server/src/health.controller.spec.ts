import { ServiceUnavailableException } from '@nestjs/common';
import { HealthController } from './health.controller.js';
import { PrismaService } from './prisma/prisma.service.js';

describe('HealthController', () => {
    it('reports ready when PostgreSQL responds', async () => {
        const prisma = {
            $queryRaw: async () => [{ '?column?': 1 }],
        } as unknown as PrismaService;
        await expect(new HealthController(prisma).check()).resolves.toEqual({
            status: 'ok',
        });
    });

    it('reports unavailable when PostgreSQL fails', async () => {
        const prisma = {
            $queryRaw: async () => {
                throw new Error('connection refused');
            },
        } as unknown as PrismaService;
        await expect(
            new HealthController(prisma).check(),
        ).rejects.toBeInstanceOf(ServiceUnavailableException);
    });
});
