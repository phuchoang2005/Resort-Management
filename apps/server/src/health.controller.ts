import { Controller, Get, ServiceUnavailableException } from '@nestjs/common';
import { ApiOperation, ApiResponse, ApiTags } from '@nestjs/swagger';
import { PrismaService } from './prisma/prisma.service.js';

@ApiTags('health')
@Controller('health')
export class HealthController {
    constructor(private readonly prisma: PrismaService) {}

    @Get()
    @ApiOperation({ summary: 'Database readiness' })
    @ApiResponse({ status: 200, description: 'API and database are ready' })
    @ApiResponse({ status: 503, description: 'Database is unavailable' })
    async check(): Promise<{ status: 'ok' }> {
        try {
            await this.prisma.$queryRaw`SELECT 1`;
            return { status: 'ok' };
        } catch {
            throw new ServiceUnavailableException('Database unavailable');
        }
    }
}
