import { Module } from '@nestjs/common';
import { AuthModule } from '../auth/auth.module.js';
import {
    CustomServicesController,
    StaffCustomServicesController,
} from './custom-services.controller.js';
import { CustomServicesService } from './custom-services.service.js';

@Module({
    imports: [AuthModule],
    controllers: [CustomServicesController, StaffCustomServicesController],
    providers: [CustomServicesService],
})
export class CustomServicesModule {}
