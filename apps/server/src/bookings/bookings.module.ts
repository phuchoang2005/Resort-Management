import { Module } from '@nestjs/common';
import { AuthModule } from '../auth/auth.module.js';
import { PrismaModule } from '../prisma/prisma.module.js';
import { BookingsController } from './bookings.controller.js';
import { BookingsService } from './bookings.service.js';
import { StaffBookingsController } from './staff-bookings.controller.js';
import { StaffBookingsService } from './staff-bookings.service.js';

@Module({
    imports: [AuthModule, PrismaModule],
    controllers: [BookingsController, StaffBookingsController],
    providers: [BookingsService, StaffBookingsService],
})
export class BookingsModule {}
