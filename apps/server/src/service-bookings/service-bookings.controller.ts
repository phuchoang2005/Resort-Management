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
import { Role, ServiceBookingStatus } from '@prisma/client';
import {
    AuthGuard,
    Roles,
    type AuthenticatedRequest,
} from '../auth/auth.guard.js';
import { RequestErrorDto } from '../requests/requests.dto.js';
import {
    CancelServiceBookingDto,
    CreateServiceBookingDto,
    ServiceBookingDto,
    ServiceBookingListDto,
    SlotListDto,
    StaffServiceBookingListDto,
} from './service-bookings.dto.js';
import { ServiceBookingsService } from './service-bookings.service.js';

const error = (description: string) => ({ type: RequestErrorDto, description });

function Secured() {
    return applyDecorators(
        ApiBearerAuth(),
        UseGuards(AuthGuard),
        ApiUnauthorizedResponse(error('UNAUTHENTICATED')),
        ApiForbiddenResponse(error('FORBIDDEN')),
    );
}

function ResourceId() {
    return applyDecorators(
        ApiParam({ name: 'id', schema: { type: 'string', format: 'uuid' } }),
        ApiBadRequestResponse(error('VALIDATION_ERROR')),
        ApiNotFoundResponse(error('NOT_FOUND')),
    );
}

@ApiTags('service bookings')
@Controller()
export class ServiceBookingsController {
    constructor(private readonly services: ServiceBookingsService) {}

    @Get('services/:id/slots')
    @ResourceId()
    @ApiQuery({ name: 'date', schema: { type: 'string', format: 'date' } })
    @ApiOkResponse({ type: SlotListDto })
    slots(@Param('id') id: string, @Query('date') date: unknown) {
        return this.services.slots(id, date);
    }

    @Post('bookings/:id/services')
    @Secured()
    @Roles(Role.GUEST)
    @ResourceId()
    @ApiHeader({
        name: 'Idempotency-Key',
        required: true,
        schema: { type: 'string', format: 'uuid' },
    })
    @ApiBody({ type: CreateServiceBookingDto })
    @ApiCreatedResponse({ type: ServiceBookingDto })
    @ApiConflictResponse(
        error(
            'INVALID_STATE, SERVICE_FULL, SERVICE_ALREADY_STARTED or IDEMPOTENCY_KEY_REUSED',
        ),
    )
    create(
        @Param('id') id: string,
        @Req() req: AuthenticatedRequest,
        @Headers('idempotency-key') key: unknown,
        @Body() body: unknown,
    ) {
        return this.services.create(id, req.user, key, body);
    }

    @Get('bookings/:id/services')
    @Secured()
    @Roles(Role.GUEST, Role.STAFF)
    @ResourceId()
    @ApiOkResponse({ type: ServiceBookingListDto })
    list(@Param('id') id: string, @Req() req: AuthenticatedRequest) {
        return this.services.list(id, req.user);
    }

    @Post('service-bookings/:id/cancel')
    @Secured()
    @Roles(Role.GUEST)
    @HttpCode(200)
    @ResourceId()
    @ApiOkResponse({ type: ServiceBookingDto })
    @ApiConflictResponse(error('INVALID_STATE or SERVICE_ALREADY_STARTED'))
    cancel(@Param('id') id: string, @Req() req: AuthenticatedRequest) {
        return this.services.cancel(id, req.user);
    }
}

@ApiTags('staff service bookings')
@Secured()
@Roles(Role.STAFF)
@Controller('staff/service-bookings')
export class StaffServiceBookingsController {
    constructor(private readonly services: ServiceBookingsService) {}

    @Get()
    @ApiQuery({
        name: 'date',
        required: false,
        schema: { type: 'string', format: 'date' },
    })
    @ApiQuery({ name: 'status', required: false, enum: ServiceBookingStatus })
    @ApiOkResponse({ type: StaffServiceBookingListDto })
    @ApiBadRequestResponse(error('VALIDATION_ERROR'))
    queue(@Query('date') date: unknown, @Query('status') status: unknown) {
        return this.services.queue(date, status);
    }

    @Post(':id/complete')
    @HttpCode(200)
    @ResourceId()
    @ApiOkResponse({ type: ServiceBookingDto })
    @ApiConflictResponse(error('INVALID_STATE'))
    complete(@Param('id') id: string) {
        return this.services.complete(id);
    }

    @Post(':id/cancel')
    @HttpCode(200)
    @ResourceId()
    @ApiBody({ type: CancelServiceBookingDto })
    @ApiOkResponse({ type: ServiceBookingDto })
    @ApiConflictResponse(error('INVALID_STATE or SERVICE_ALREADY_STARTED'))
    cancel(
        @Param('id') id: string,
        @Req() req: AuthenticatedRequest,
        @Body() body: unknown,
    ) {
        return this.services.staffCancel(id, req.user, body);
    }
}
