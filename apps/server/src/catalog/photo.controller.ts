import {
    Controller,
    Get,
    Header,
    Param,
    Post,
    UploadedFile,
    UseFilters,
    UseGuards,
    UseInterceptors,
} from '@nestjs/common';
import { FileInterceptor } from '@nestjs/platform-express';
import {
    ApiBearerAuth,
    ApiBody,
    ApiConsumes,
    ApiCreatedResponse,
    ApiResponse,
    ApiTags,
} from '@nestjs/swagger';
import { Role } from '@prisma/client';
import { AuthGuard, Roles } from '../auth/auth.guard.js';
import { UploadExceptionFilter } from '../messaging/media.controller.js';
import type { UploadedMedia } from '../messaging/media.service.js';
import { RoomTypeDto, ServiceDto } from './catalog.dto.js';
import { maximumPhotoBytes, PhotoService } from './photo.service.js';

const photoFile = () =>
    FileInterceptor('file', {
        limits: {
            fileSize: maximumPhotoBytes + 1,
            files: 1,
            fields: 0,
            parts: 2,
        },
    });
const fileBody = {
    schema: {
        type: 'object',
        required: ['file'],
        properties: { file: { type: 'string', format: 'binary' } },
    },
};

@ApiTags('catalog')
@Controller('photos')
export class PhotoController {
    constructor(private readonly photos: PhotoService) {}

    @Get(':name')
    @Header('Cache-Control', 'public, max-age=31536000, immutable')
    @Header('X-Content-Type-Options', 'nosniff')
    content(@Param('name') name: string) {
        return this.photos.content(name);
    }
}

@ApiTags('admin catalog')
@ApiBearerAuth()
@ApiResponse({ status: 413, description: 'PAYLOAD_TOO_LARGE' })
@ApiResponse({ status: 415, description: 'UNSUPPORTED_MEDIA_TYPE' })
@UseGuards(AuthGuard)
@Roles(Role.ADMIN)
@UseFilters(UploadExceptionFilter)
@Controller('admin')
export class AdminPhotoController {
    constructor(private readonly photos: PhotoService) {}

    @Post('room-types/:id/photo')
    @ApiConsumes('multipart/form-data')
    @ApiBody(fileBody)
    @ApiCreatedResponse({ type: RoomTypeDto })
    @UseInterceptors(photoFile())
    roomType(@Param('id') id: string, @UploadedFile() file?: UploadedMedia) {
        return this.photos.setRoomTypePhoto(id, file);
    }

    @Post('services/:id/photo')
    @ApiConsumes('multipart/form-data')
    @ApiBody(fileBody)
    @ApiCreatedResponse({ type: ServiceDto })
    @UseInterceptors(photoFile())
    service(@Param('id') id: string, @UploadedFile() file?: UploadedMedia) {
        return this.photos.setServicePhoto(id, file);
    }
}
