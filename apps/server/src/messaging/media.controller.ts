import {
    ArgumentsHost,
    BadRequestException,
    Catch,
    Controller,
    ExceptionFilter,
    Get,
    Headers,
    Param,
    PayloadTooLargeException,
    Post,
    Req,
    Res,
    UploadedFile,
    UseFilters,
    UseGuards,
    UseInterceptors,
} from '@nestjs/common';
import { FileInterceptor } from '@nestjs/platform-express';
import {
    ApiBadRequestResponse,
    ApiBearerAuth,
    ApiBody,
    ApiConflictResponse,
    ApiConsumes,
    ApiCreatedResponse,
    ApiForbiddenResponse,
    ApiHeader,
    ApiNotFoundResponse,
    ApiResponse,
    ApiTags,
    ApiUnauthorizedResponse,
} from '@nestjs/swagger';
import type { Response } from 'express';
import { validationError } from '../auth/auth.errors.js';
import { AuthGuard, type AuthenticatedRequest } from '../auth/auth.guard.js';
import { AttachmentDto } from './messaging.dto.js';
import {
    maximumMediaBytes,
    MediaService,
    sizeError,
    type UploadedMedia,
} from './media.service.js';

@Catch(PayloadTooLargeException, BadRequestException)
export class UploadExceptionFilter implements ExceptionFilter {
    catch(
        error: PayloadTooLargeException | BadRequestException,
        host: ArgumentsHost,
    ) {
        const response = host.switchToHttp().getResponse<Response>();
        const envelope =
            error.getStatus() === 413 ? sizeError() : validationError();
        response.status(envelope.getStatus()).json(envelope.getResponse());
    }
}

@ApiTags('messaging attachments')
@ApiBearerAuth()
@ApiUnauthorizedResponse({ description: 'UNAUTHENTICATED' })
@ApiForbiddenResponse({ description: 'FORBIDDEN' })
@ApiBadRequestResponse({ description: 'VALIDATION_ERROR' })
@ApiNotFoundResponse({ description: 'NOT_FOUND' })
@UseGuards(AuthGuard)
@Controller('conversations/:id/attachments')
export class MediaController {
    constructor(private readonly media: MediaService) {}

    @Post()
    @ApiConsumes('multipart/form-data')
    @ApiBody({
        schema: {
            type: 'object',
            required: ['file'],
            properties: { file: { type: 'string', format: 'binary' } },
        },
    })
    @ApiHeader({
        name: 'Idempotency-Key',
        required: true,
        schema: { type: 'string', format: 'uuid' },
    })
    @ApiCreatedResponse({ type: AttachmentDto })
    @ApiConflictResponse({
        description: 'INVALID_STATE / IDEMPOTENCY_KEY_REUSED',
    })
    @ApiResponse({ status: 413, description: 'PAYLOAD_TOO_LARGE' })
    @ApiResponse({ status: 415, description: 'UNSUPPORTED_MEDIA_TYPE' })
    @UseFilters(UploadExceptionFilter)
    @UseInterceptors(
        FileInterceptor('file', {
            limits: {
                fileSize: maximumMediaBytes + 1,
                files: 1,
                fields: 0,
                parts: 2,
            },
        }),
    )
    upload(
        @Req() request: AuthenticatedRequest,
        @Param('id') id: string,
        @Headers('idempotency-key') key: unknown,
        @UploadedFile() file?: UploadedMedia,
    ) {
        return this.media.upload(request.user.id, id, key, file);
    }

    @Get(':attachmentId/content')
    @ApiHeader({ name: 'Range', required: false, example: 'bytes=0-1023' })
    @ApiResponse({ status: 200, description: 'Attachment bytes' })
    @ApiResponse({ status: 206, description: 'Requested byte range' })
    @ApiResponse({ status: 416, description: 'RANGE_NOT_SATISFIABLE' })
    async content(
        @Req() request: AuthenticatedRequest,
        @Param('id') id: string,
        @Param('attachmentId') attachmentId: string,
        @Headers('range') range: string | undefined,
        @Res({ passthrough: true }) response: Response,
    ) {
        const result = await this.media.content(
            request.user.id,
            id,
            attachmentId,
            range,
        );
        response.setHeader('Accept-Ranges', 'bytes');
        response.setHeader('Cache-Control', 'private, no-store');
        response.setHeader('X-Content-Type-Options', 'nosniff');
        if ('error' in result && result.error) {
            response.setHeader('Content-Range', `bytes */${result.size}`);
            throw result.error;
        }
        if (result.bounds) {
            response.status(206);
            response.setHeader(
                'Content-Range',
                `bytes ${result.bounds.start}-${result.bounds.end}/${result.size}`,
            );
        }
        return result.stream;
    }
}
