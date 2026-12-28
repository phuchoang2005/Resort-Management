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
import { CustomServiceStatus, Role } from '@prisma/client';
import {
    AuthGuard,
    Roles,
    type AuthenticatedRequest,
} from '../auth/auth.guard.js';
import { RequestErrorDto } from '../requests/requests.dto.js';
import {
    CreateCustomServiceRequestDto,
    CustomServiceOfferDto,
    CustomServiceRequestDto,
    CustomServiceRequestListDto,
    DeclineCustomServiceRequestDto,
    StaffCustomServiceRequestListDto,
} from './custom-services.dto.js';
import { forbidden } from './custom-services.rules.js';
import { CustomServicesService } from './custom-services.service.js';

const error = (description: string) => ({ type: RequestErrorDto, description });

function CustomServiceApi() {
    return applyDecorators(
        ApiTags('custom service requests'),
        ApiBearerAuth(),
        UseGuards(AuthGuard),
        ApiBadRequestResponse(error('VALIDATION_ERROR')),
        ApiUnauthorizedResponse(error('UNAUTHENTICATED')),
        ApiForbiddenResponse(error('FORBIDDEN')),
    );
}

function ResourceId() {
    return applyDecorators(
        ApiParam({ name: 'id', schema: { type: 'string', format: 'uuid' } }),
        ApiNotFoundResponse(error('NOT_FOUND')),
    );
}

function Command(codes: string) {
    return applyDecorators(
        HttpCode(200),
        ResourceId(),
        ApiOkResponse({ type: CustomServiceRequestDto }),
        ApiConflictResponse(error(codes)),
    );
}

const IdempotencyKey = () =>
    ApiHeader({
        name: 'Idempotency-Key',
        required: true,
        schema: { type: 'string', format: 'uuid' },
    });

@CustomServiceApi()
@Controller()
export class CustomServicesController {
    constructor(private readonly services: CustomServicesService) {}

    @Post('bookings/:id/custom-service-requests')
    @Roles(Role.GUEST)
    @ResourceId()
    @IdempotencyKey()
    @ApiBody({ type: CreateCustomServiceRequestDto })
    @ApiCreatedResponse({ type: CustomServiceRequestDto })
    @ApiConflictResponse(error('INVALID_STATE or IDEMPOTENCY_KEY_REUSED'))
    create(
        @Param('id') id: string,
        @Req() req: AuthenticatedRequest,
        @Headers('idempotency-key') key: unknown,
        @Body() body: unknown,
    ) {
        return this.services.create(id, req.user.id, key, body);
    }

    @Get('bookings/:id/custom-service-requests')
    @Roles(Role.GUEST)
    @ResourceId()
    @ApiOkResponse({ type: CustomServiceRequestListDto })
    list(@Param('id') id: string, @Req() req: AuthenticatedRequest) {
        return this.services.list(id, req.user.id);
    }

    @Post('custom-service-requests/:id/accept')
    @Roles(Role.GUEST)
    @IdempotencyKey()
    @Command('INVALID_STATE, OFFER_EXPIRED or IDEMPOTENCY_KEY_REUSED')
    accept(
        @Param('id') id: string,
        @Req() req: AuthenticatedRequest,
        @Headers('idempotency-key') key: unknown,
    ) {
        return this.services.accept(id, req.user.id, key);
    }

    @Post('custom-service-requests/:id/decline')
    @Roles(Role.GUEST)
    @ApiBody({ type: DeclineCustomServiceRequestDto, required: false })
    @Command('INVALID_STATE or OFFER_EXPIRED')
    decline(
        @Param('id') id: string,
        @Req() req: AuthenticatedRequest,
        @Body() body: unknown,
    ) {
        return this.services.guestDecline(id, req.user.id, body);
    }
}

@CustomServiceApi()
@Controller('staff/custom-service-requests')
export class StaffCustomServicesController {
    constructor(private readonly services: CustomServicesService) {}

    // Checked here instead of @Roles because the contract has its own message.
    @Get()
    @ApiQuery({
        name: 'status',
        enum: CustomServiceStatus,
        required: false,
        description: 'Defaults to PENDING_REVIEW and OFFERED.',
    })
    @ApiOkResponse({ type: StaffCustomServiceRequestListDto })
    queue(@Query('status') status: unknown, @Req() req: AuthenticatedRequest) {
        if (req.user.role !== Role.STAFF)
            throw forbidden('Chỉ nhân viên được xem hàng đợi.');
        return this.services.queue(status);
    }

    @Post(':id/offer')
    @Roles(Role.STAFF)
    @IdempotencyKey()
    @ApiBody({ type: CustomServiceOfferDto })
    @Command('INVALID_STATE or IDEMPOTENCY_KEY_REUSED')
    offer(
        @Param('id') id: string,
        @Req() req: AuthenticatedRequest,
        @Headers('idempotency-key') key: unknown,
        @Body() body: unknown,
    ) {
        return this.services.offer(id, req.user.id, key, body);
    }

    @Post(':id/decline')
    @Roles(Role.STAFF)
    @ApiBody({ type: DeclineCustomServiceRequestDto })
    @Command('INVALID_STATE')
    decline(@Param('id') id: string, @Body() body: unknown) {
        return this.services.staffDecline(id, body);
    }
}
