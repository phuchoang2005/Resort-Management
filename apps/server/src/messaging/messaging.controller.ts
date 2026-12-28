import {
    Body,
    Controller,
    Get,
    Headers,
    HttpStatus,
    Param,
    Post,
    Query,
    Req,
    Res,
    UseGuards,
} from '@nestjs/common';
import {
    ApiBadRequestResponse,
    ApiBearerAuth,
    ApiBody,
    ApiConflictResponse,
    ApiCreatedResponse,
    ApiForbiddenResponse,
    ApiHeader,
    ApiNotFoundResponse,
    ApiOkResponse,
    ApiQuery,
    ApiTags,
    ApiUnauthorizedResponse,
} from '@nestjs/swagger';
import type { Response } from 'express';
import { AuthGuard, type AuthenticatedRequest } from '../auth/auth.guard.js';
import {
    ContactsDto,
    ConversationDto,
    ConversationInputDto,
    ConversationsDto,
    MessageDto,
    MessageInputDto,
    MessagesDto,
} from './messaging.dto.js';
import { MessagingService } from './messaging.service.js';

@ApiTags('messaging')
@ApiBearerAuth()
@ApiUnauthorizedResponse({ description: 'UNAUTHENTICATED' })
@ApiForbiddenResponse({ description: 'FORBIDDEN' })
@ApiBadRequestResponse({ description: 'VALIDATION_ERROR' })
@UseGuards(AuthGuard)
@Controller()
export class MessagingController {
    constructor(private readonly messages: MessagingService) {}

    @Get('messaging/contacts')
    @ApiQuery({
        name: 'bookingId',
        required: false,
        schema: { type: 'string', format: 'uuid' },
    })
    @ApiOkResponse({ type: ContactsDto })
    @ApiNotFoundResponse({ description: 'NOT_FOUND' })
    @ApiConflictResponse({ description: 'INVALID_STATE' })
    contacts(
        @Req() request: AuthenticatedRequest,
        @Query('bookingId') bookingId: unknown,
    ) {
        return this.messages.contacts(request.user.id, bookingId);
    }

    @Post('conversations')
    @ApiBody({ type: ConversationInputDto })
    @ApiCreatedResponse({ type: ConversationDto })
    @ApiOkResponse({ type: ConversationDto })
    @ApiNotFoundResponse({ description: 'NOT_FOUND' })
    @ApiConflictResponse({ description: 'INVALID_STATE' })
    async open(
        @Req() request: AuthenticatedRequest,
        @Body() input: unknown,
        @Res({ passthrough: true }) response: Response,
    ) {
        const result = await this.messages.open(request.user.id, input);
        response.status(result.created ? HttpStatus.CREATED : HttpStatus.OK);
        return result.conversation;
    }

    @Get('conversations')
    @ApiOkResponse({ type: ConversationsDto })
    list(@Req() request: AuthenticatedRequest) {
        return this.messages.list(request.user.id);
    }

    @Get('conversations/:id/messages')
    @ApiQuery({
        name: 'beforeSeq',
        required: false,
        schema: { type: 'integer', minimum: 1 },
    })
    @ApiQuery({
        name: 'afterSeq',
        required: false,
        schema: { type: 'integer', minimum: 0 },
    })
    @ApiOkResponse({ type: MessagesDto })
    @ApiNotFoundResponse({ description: 'NOT_FOUND' })
    history(
        @Req() request: AuthenticatedRequest,
        @Param('id') id: string,
        @Query('beforeSeq') before: unknown,
        @Query('afterSeq') after: unknown,
    ) {
        return this.messages.history(request.user.id, id, before, after);
    }

    @Post('conversations/:id/messages')
    @ApiHeader({
        name: 'Idempotency-Key',
        required: true,
        schema: { type: 'string', format: 'uuid' },
    })
    @ApiBody({ type: MessageInputDto })
    @ApiCreatedResponse({ type: MessageDto })
    @ApiNotFoundResponse({ description: 'NOT_FOUND' })
    @ApiConflictResponse({
        description: 'INVALID_STATE / IDEMPOTENCY_KEY_REUSED',
    })
    send(
        @Req() request: AuthenticatedRequest,
        @Param('id') id: string,
        @Headers('idempotency-key') key: unknown,
        @Body() input: unknown,
    ) {
        return this.messages.send(request.user.id, id, key, input);
    }
}
