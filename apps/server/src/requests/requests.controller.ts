import {
    applyDecorators,
    Body,
    Controller,
    Get,
    Headers,
    HttpCode,
    Param,
    Post,
    Query,
    Req,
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
    ApiParam,
    ApiQuery,
    ApiTags,
    ApiUnauthorizedResponse,
} from '@nestjs/swagger';
import { RequestStatus, Role } from '@prisma/client';
import {
    AuthGuard,
    Roles,
    type AuthenticatedRequest,
} from '../auth/auth.guard.js';
import {
    CompleteRequestDto,
    CreateRequestDto,
    DeclineRequestDto,
    RequestErrorDto,
    RequestListDto,
    StaffRequestDto,
    StaffRequestListDto,
    SupportRequestDto,
} from './requests.dto.js';
import { RequestsService } from './requests.service.js';

function RequestApi(tag: string) {
    return applyDecorators(
        ApiTags(tag),
        ApiBearerAuth(),
        UseGuards(AuthGuard),
        ApiBadRequestResponse({
            type: RequestErrorDto,
            description: 'VALIDATION_ERROR',
        }),
        ApiUnauthorizedResponse({
            type: RequestErrorDto,
            description: 'UNAUTHENTICATED',
        }),
        ApiForbiddenResponse({
            type: RequestErrorDto,
            description: 'FORBIDDEN',
        }),
    );
}

function RequestId() {
    return applyDecorators(
        ApiParam({ name: 'id', schema: { type: 'string', format: 'uuid' } }),
        ApiNotFoundResponse({
            type: RequestErrorDto,
            description: 'NOT_FOUND',
        }),
    );
}

@RequestApi('support requests')
@Controller()
export class RequestsController {
    constructor(private readonly requests: RequestsService) {}

    @Post('bookings/:id/requests')
    @Roles(Role.GUEST)
    @RequestId()
    @ApiHeader({
        name: 'Idempotency-Key',
        required: true,
        schema: { type: 'string', format: 'uuid' },
    })
    @ApiBody({ type: CreateRequestDto })
    @ApiCreatedResponse({ type: SupportRequestDto })
    @ApiConflictResponse({
        type: RequestErrorDto,
        description: 'INVALID_STATE or IDEMPOTENCY_KEY_REUSED',
    })
    create(
        @Param('id') id: string,
        @Req() req: AuthenticatedRequest,
        @Headers('idempotency-key') key: unknown,
        @Body() body: unknown,
    ) {
        return this.requests.create(id, req.user, key, body);
    }

    @Get('bookings/:id/requests')
    @Roles(Role.GUEST, Role.STAFF)
    @RequestId()
    @ApiOkResponse({ type: RequestListDto })
    list(@Param('id') id: string, @Req() req: AuthenticatedRequest) {
        return this.requests.list(id, req.user);
    }

    @Post('requests/:id/cancel')
    @Roles(Role.GUEST)
    @HttpCode(200)
    @RequestId()
    @ApiOkResponse({ type: SupportRequestDto })
    @ApiConflictResponse({
        type: RequestErrorDto,
        description: 'INVALID_STATE',
    })
    cancel(@Param('id') id: string, @Req() req: AuthenticatedRequest) {
        return this.requests.transition(id, req.user, 'cancel');
    }
}

@RequestApi('staff requests')
@Roles(Role.STAFF)
@Controller('staff/requests')
export class StaffRequestsController {
    constructor(private readonly requests: RequestsService) {}

    @Get()
    @ApiQuery({
        name: 'status',
        enum: RequestStatus,
        required: false,
        description: 'Defaults to NEW and IN_PROGRESS.',
    })
    @ApiOkResponse({ type: StaffRequestListDto })
    queue(@Query('status') status: unknown) {
        return this.requests.queue(status);
    }

    @Post(':id/claim')
    @HttpCode(200)
    @RequestId()
    @ApiOkResponse({ type: StaffRequestDto })
    @ApiConflictResponse({
        type: RequestErrorDto,
        description: 'INVALID_STATE or REQUEST_ALREADY_CLAIMED',
    })
    claim(@Param('id') id: string, @Req() req: AuthenticatedRequest) {
        return this.requests.transition(id, req.user, 'claim');
    }

    @Post(':id/complete')
    @HttpCode(200)
    @RequestId()
    @ApiBody({ type: CompleteRequestDto, required: false })
    @ApiOkResponse({ type: StaffRequestDto })
    @ApiConflictResponse({
        type: RequestErrorDto,
        description: 'INVALID_STATE',
    })
    complete(
        @Param('id') id: string,
        @Req() req: AuthenticatedRequest,
        @Body() body: unknown,
    ) {
        return this.requests.complete(id, req.user, body);
    }

    @Post(':id/decline')
    @HttpCode(200)
    @RequestId()
    @ApiBody({ type: DeclineRequestDto })
    @ApiOkResponse({ type: StaffRequestDto })
    @ApiConflictResponse({
        type: RequestErrorDto,
        description: 'INVALID_STATE',
    })
    decline(
        @Param('id') id: string,
        @Req() req: AuthenticatedRequest,
        @Body() body: unknown,
    ) {
        return this.requests.decline(id, req.user, body);
    }
}
