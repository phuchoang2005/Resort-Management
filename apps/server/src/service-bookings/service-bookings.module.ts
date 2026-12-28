import { Module } from '@nestjs/common';
import { AuthModule } from '../auth/auth.module.js';
import {
    ServiceBookingsController,
    StaffServiceBookingsController,
} from './service-bookings.controller.js';
import { ServiceBookingsService } from './service-bookings.service.js';

@Module({
    imports: [AuthModule],
    controllers: [ServiceBookingsController, StaffServiceBookingsController],
    providers: [ServiceBookingsService],
})
export class ServiceBookingsModule {}
