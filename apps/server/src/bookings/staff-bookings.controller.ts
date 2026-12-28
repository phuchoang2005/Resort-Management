import { SupportRequestDto } from '../requests/requests.dto.js';
import {
    Body,
    Headers,
    Req,
    Controller,
    Get,
    HttpCode,
    Param,
    Post,
    Query,
    UseGuards,
} from '@nestjs/common';
import {
    ApiBody,
    ApiHeader,
    ApiBadRequestResponse,
    ApiBearerAuth,
    ApiConflictResponse,
    ApiForbiddenResponse,
    ApiNotFoundResponse,
    ApiOkResponse,
    ApiProperty,
    ApiQuery,
    ApiTags,
    ApiUnauthorizedResponse,
    PickType,
} from '@nestjs/swagger';
import { BookingStatus, Role } from '@prisma/client';
import {
    AuthGuard,
    Roles,
    type AuthenticatedRequest,
} from '../auth/auth.guard.js';
import { RoomDto, RoomTypeDto } from '../catalog/catalog.dto.js';
import { BookingDto, InvoiceDto } from './bookings.controller.js';
import { StaffBookingsService } from './staff-bookings.service.js';

class StaffBookingDto extends BookingDto {
    @ApiProperty() guestName!: string;
    @ApiProperty() roomNumber!: string;
}

class StaffBookingsDto {
    @ApiProperty({ type: [StaffBookingDto] }) items!: StaffBookingDto[];
}

class StaffRoomTypeDto extends PickType(RoomTypeDto, [
    'id',
    'name',
    'capacity',
]) {}

class StaffRoomDto extends RoomDto {
    @ApiProperty({ type: StaffRoomTypeDto }) roomType!: StaffRoomTypeDto;
}

class StaffRoomsDto {
    @ApiProperty({ type: [StaffRoomDto] }) items!: StaffRoomDto[];
}

class CheckedInRoomDto extends PickType(RoomDto, ['id', 'number', 'status']) {}

class CheckInDto {
    @ApiProperty({ type: StaffBookingDto }) booking!: StaffBookingDto;
    @ApiProperty({ type: CheckedInRoomDto }) room!: CheckedInRoomDto;
}

class CheckOutDto extends CheckInDto {
    @ApiProperty({ type: SupportRequestDto }) request!: SupportRequestDto;
}

@ApiTags('staff bookings')
@ApiBearerAuth()
@ApiUnauthorizedResponse({ description: 'UNAUTHENTICATED' })
@ApiForbiddenResponse({ description: 'FORBIDDEN' })
@UseGuards(AuthGuard)
@Roles(Role.STAFF)
@Controller('staff')
export class StaffBookingsController {
    constructor(private readonly bookings: StaffBookingsService) {}

    @Get('bookings')
    @ApiQuery({
        name: 'date',
        required: false,
        schema: { type: 'string', format: 'date' },
    })
    @ApiQuery({ name: 'status', required: false, enum: BookingStatus })
    @ApiOkResponse({ type: StaffBookingsDto })
    @ApiBadRequestResponse({ description: 'VALIDATION_ERROR' })
    list(@Query('date') date: unknown, @Query('status') status: unknown) {
        return this.bookings.staffBookings(date, status);
    }

    @Get('rooms')
    @ApiOkResponse({ type: StaffRoomsDto })
    rooms() {
        return this.bookings.staffRooms();
    }

    @Post('bookings/:id/record-payment')
    @HttpCode(200)
    @ApiHeader({
        name: 'Idempotency-Key',
        required: true,
        schema: { type: 'string', format: 'uuid' },
    })
    @ApiBody({
        schema: {
            type: 'object',
            required: ['method'],
            additionalProperties: false,
            properties: {
                method: { type: 'string', enum: ['CASH', 'TRANSFER'] },
            },
        },
    })
    @ApiOkResponse({ type: InvoiceDto })
    @ApiBadRequestResponse({ description: 'VALIDATION_ERROR' })
    @ApiNotFoundResponse({ description: 'NOT_FOUND' })
    @ApiConflictResponse({
        description: 'INVALID_STATE / IDEMPOTENCY_KEY_REUSED',
    })
    recordPayment(
        @Req() request: AuthenticatedRequest,
        @Param('id') id: string,
        @Headers('idempotency-key') key: string | undefined,
        @Body() body: unknown,
    ) {
        return this.bookings.recordPayment(request.user.id, id, key, body);
    }

    @Post('bookings/:id/check-out')
    @HttpCode(200)
    @ApiOkResponse({ type: CheckOutDto })
    @ApiBadRequestResponse({ description: 'VALIDATION_ERROR' })
    @ApiNotFoundResponse({ description: 'NOT_FOUND' })
    @ApiConflictResponse({ description: 'PAYMENT_REQUIRED / INVALID_STATE' })
    checkOut(@Param('id') id: string) {
        return this.bookings.checkOut(id);
    }

    @Post('bookings/:id/check-in')
    @HttpCode(200)
    @ApiOkResponse({ type: CheckInDto })
    @ApiBadRequestResponse({ description: 'VALIDATION_ERROR' })
    @ApiNotFoundResponse({ description: 'NOT_FOUND' })
    @ApiConflictResponse({ description: 'INVALID_STATE' })
    checkIn(@Param('id') id: string) {
        return this.bookings.checkIn(id);
    }
}
