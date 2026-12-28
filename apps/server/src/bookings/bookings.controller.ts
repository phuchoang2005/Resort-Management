import {
    Body,
    Controller,
    Get,
    Headers,
    Param,
    Post,
    Query,
    Req,
    UseGuards,
} from '@nestjs/common';
import {
    ApiBadRequestResponse,
    ApiBearerAuth,
    ApiCreatedResponse,
    ApiForbiddenResponse,
    ApiNotFoundResponse,
    ApiOkResponse,
    ApiProperty,
    ApiTags,
    ApiUnauthorizedResponse,
} from '@nestjs/swagger';
import { BookingStatus, InvoiceItemType, Role } from '@prisma/client';
import {
    AuthGuard,
    Roles,
    type AuthenticatedRequest,
} from '../auth/auth.guard.js';
import { BookingsService } from './bookings.service.js';

export class BookingDto {
    @ApiProperty() id!: string;
    @ApiProperty() code!: string;
    @ApiProperty() guestId!: string;
    @ApiProperty() roomId!: string;
    @ApiProperty({ format: 'date' }) checkIn!: string;
    @ApiProperty({ format: 'date' }) checkOut!: string;
    @ApiProperty({ type: 'integer' }) guests!: number;
    @ApiProperty({ enum: BookingStatus }) status!: BookingStatus;
    @ApiProperty({ type: 'integer' }) nightlyPriceSnapshotVnd!: number;
    @ApiProperty({ type: 'integer' }) totalAmountVnd!: number;
}

class InvoiceItemDto {
    @ApiProperty({ format: 'uuid' }) id!: string;
    @ApiProperty({ enum: InvoiceItemType }) type!: InvoiceItemType;
    @ApiProperty({ format: 'uuid' }) referenceId!: string;
    @ApiProperty({ type: 'integer' }) amountVnd!: number;
    @ApiProperty() active!: boolean;
}

export class InvoiceDto {
    @ApiProperty({ format: 'uuid' }) bookingId!: string;
    @ApiProperty({ type: [InvoiceItemDto] }) items!: InvoiceItemDto[];
    @ApiProperty({ type: 'integer' }) totalVnd!: number;
    @ApiProperty({ type: 'integer' }) paidVnd!: number;
    @ApiProperty({ type: 'integer' }) balanceVnd!: number;
}

@ApiTags('bookings')
@Controller()
export class BookingsController {
    constructor(private readonly bookings: BookingsService) {}

    @Get('rooms/available')
    available(@Query() query: Record<string, unknown>) {
        return this.bookings.available(query);
    }

    @Post('bookings')
    @ApiBearerAuth()
    @UseGuards(AuthGuard)
    @Roles(Role.GUEST)
    @ApiCreatedResponse({ type: BookingDto })
    create(
        @Req() request: AuthenticatedRequest,
        @Headers('idempotency-key') key: string | undefined,
        @Body() body: unknown,
    ) {
        return this.bookings.create(request.user.id, key, body);
    }

    @Get('bookings/mine')
    @ApiBearerAuth()
    @UseGuards(AuthGuard)
    @Roles(Role.GUEST)
    mine(@Req() request: AuthenticatedRequest) {
        return this.bookings.mine(request.user.id);
    }

    @Get('bookings/:id')
    @ApiBearerAuth()
    @UseGuards(AuthGuard)
    @Roles(Role.GUEST, Role.STAFF)
    detail(@Param('id') id: string, @Req() request: AuthenticatedRequest) {
        return this.bookings.detail(id, request);
    }

    @Get('bookings/:id/invoice')
    @ApiBearerAuth()
    @UseGuards(AuthGuard)
    @Roles(Role.GUEST, Role.STAFF)
    @ApiOkResponse({ type: InvoiceDto })
    @ApiBadRequestResponse({ description: 'VALIDATION_ERROR' })
    @ApiUnauthorizedResponse({ description: 'UNAUTHENTICATED' })
    @ApiForbiddenResponse({ description: 'FORBIDDEN' })
    @ApiNotFoundResponse({ description: 'NOT_FOUND' })
    invoice(@Param('id') id: string, @Req() request: AuthenticatedRequest) {
        return this.bookings.invoice(id, request);
    }

    @Post('bookings/:id/cancel')
    @ApiBearerAuth()
    @UseGuards(AuthGuard)
    @Roles(Role.GUEST)
    cancel(@Param('id') id: string, @Req() request: AuthenticatedRequest) {
        return this.bookings.cancel(id, request.user.id);
    }
}
