import { Module } from '@nestjs/common';
import { MulterModule } from '@nestjs/platform-express';
import { mkdir } from 'node:fs/promises';
import { join } from 'node:path';
import { AuthModule } from '../auth/auth.module.js';
import { MediaController } from './media.controller.js';
import { mediaRoot, MediaService } from './media.service.js';
import { MessageGateway } from './message.gateway.js';
import { MessagingController } from './messaging.controller.js';
import { MessagingService } from './messaging.service.js';

@Module({
  imports: [
    AuthModule,
    MulterModule.registerAsync({
      useFactory: async () => {
        const dest = join(mediaRoot(), '.staging');
        await mkdir(dest, { recursive: true, mode: 0o700 });
        return { dest };
      },
    }),
  ],
  controllers: [MessagingController, MediaController],
  providers: [MessagingService, MediaService, MessageGateway],
})
export class MessagingModule {}
