import { Body, Controller, Get, Headers, Param, Post, Query, Req, UseGuards } from '@nestjs/common';
import { ApiBearerAuth, ApiCreatedResponse, ApiProperty, ApiTags } from '@nestjs/swagger';
import { Role } from '@prisma/client';
import { AuthGuard, Roles, type AuthenticatedRequest } from '../auth/auth.guard.js';
import { BookingsService } from './bookings.service.js';

export class BookingDto {
  @ApiProperty() id!: string;
  @ApiProperty() code!: string;
  @ApiProperty() guestId!: string;
  @ApiProperty() roomId!: string;
  @ApiProperty() checkIn!: string;
  @ApiProperty() checkOut!: string;
  @ApiProperty() guests!: number;
  @ApiProperty() status!: string;
  @ApiProperty() nightlyPriceSnapshotVnd!: number;
  @ApiProperty() totalAmountVnd!: number;
}

@ApiTags('bookings')
@Controller()
export class BookingsController {
  constructor(private readonly bookings: BookingsService) {}

  @Get('rooms/available')
  available(@Query() query: Record<string, unknown>) { return this.bookings.available(query); }

  @Post('bookings') @ApiBearerAuth() @UseGuards(AuthGuard) @Roles(Role.GUEST) @ApiCreatedResponse({ type: BookingDto })
  create(@Req() request: AuthenticatedRequest, @Headers('idempotency-key') key: string | undefined, @Body() body: unknown) { return this.bookings.create(request.user.id, key, body); }

  @Get('bookings/mine') @ApiBearerAuth() @UseGuards(AuthGuard) @Roles(Role.GUEST)
  mine(@Req() request: AuthenticatedRequest) { return this.bookings.mine(request.user.id); }

  @Get('bookings/:id') @ApiBearerAuth() @UseGuards(AuthGuard) @Roles(Role.GUEST, Role.STAFF)
  detail(@Param('id') id: string, @Req() request: AuthenticatedRequest) { return this.bookings.detail(id, request); }

  @Post('bookings/:id/cancel') @ApiBearerAuth() @UseGuards(AuthGuard) @Roles(Role.GUEST)
  cancel(@Param('id') id: string, @Req() request: AuthenticatedRequest) { return this.bookings.cancel(id, request.user.id); }
}
