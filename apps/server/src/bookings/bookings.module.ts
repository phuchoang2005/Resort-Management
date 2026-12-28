import { Module } from '@nestjs/common';
import { AuthModule } from '../auth/auth.module.js';
import { PrismaModule } from '../prisma/prisma.module.js';
import { BookingsController } from './bookings.controller.js';
import { BookingsService } from './bookings.service.js';
import { StaffBookingsController } from './staff-bookings.controller.js';

@Module({
    imports: [AuthModule, PrismaModule],
    controllers: [BookingsController, StaffBookingsController],
    providers: [BookingsService],
})
export class BookingsModule {}
