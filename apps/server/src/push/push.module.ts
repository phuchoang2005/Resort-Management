import { Module } from '@nestjs/common';
import { AuthModule } from '../auth/auth.module.js';
import { PushController } from './push.controller.js';
import { PushWorker } from './push.worker.js';
import { PushService } from './push.service.js';

@Module({
    imports: [AuthModule],
    controllers: [PushController],
    providers: [PushService, PushWorker],
})
export class PushModule {}
