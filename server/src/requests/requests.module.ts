import { Module } from '@nestjs/common';
import { AuthModule } from '../auth/auth.module.js';
import {
    RequestsController,
    StaffRequestsController,
} from './requests.controller.js';
import { RequestsService } from './requests.service.js';

@Module({
    imports: [AuthModule],
    controllers: [RequestsController, StaffRequestsController],
    providers: [RequestsService],
})
export class RequestsModule {}
