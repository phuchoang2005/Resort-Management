import { Module } from '@nestjs/common';
import { AuthModule } from '../auth/auth.module.js';
import { mediaUploads } from './media-uploads.js';
import { MediaController } from './media.controller.js';
import { MediaService } from './media.service.js';
import { MessageGateway } from './message.gateway.js';
import { MessagingController } from './messaging.controller.js';
import { MessagingService } from './messaging.service.js';

@Module({
  imports: [
    AuthModule,
    mediaUploads,
  ],
  controllers: [MessagingController, MediaController],
  providers: [MessagingService, MediaService, MessageGateway],
})
export class MessagingModule {}
