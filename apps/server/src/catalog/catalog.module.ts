import { Module } from '@nestjs/common';
import { AuthModule } from '../auth/auth.module.js';
import { mediaUploads } from '../messaging/media-uploads.js';
import {
    AdminCatalogController,
    CatalogController,
    RoomStatusController,
} from './catalog.controller.js';
import { CatalogService } from './catalog.service.js';
import { AdminPhotoController, PhotoController } from './photo.controller.js';
import { PhotoService } from './photo.service.js';
import { StaffAccountsService } from './staff-accounts.service.js';

@Module({
    imports: [AuthModule, mediaUploads],
    controllers: [
        CatalogController,
        AdminCatalogController,
        RoomStatusController,
        PhotoController,
        AdminPhotoController,
    ],
    providers: [CatalogService, StaffAccountsService, PhotoService],
})
export class CatalogModule {}
