import { Module } from '@nestjs/common';
import { HealthController } from './health.controller.js';
import { PrismaModule } from './prisma/prisma.module.js';
import { AuthModule } from './auth/auth.module.js';
import { CatalogModule } from './catalog/catalog.module.js';
import { BookingsModule } from './bookings/bookings.module.js';
import { MessagingModule } from './messaging/messaging.module.js';
import { PushModule } from './push/push.module.js';
import { RequestsModule } from './requests/requests.module.js';
import { ServiceBookingsModule } from './service-bookings/service-bookings.module.js';
import { CustomServicesModule } from './custom-services/custom-services.module.js';

@Module({
    imports: [
        PrismaModule,
        AuthModule,
        CatalogModule,
        BookingsModule,
        MessagingModule,
        PushModule,
        RequestsModule,
        ServiceBookingsModule,
        CustomServicesModule,
    ],
    controllers: [HealthController],
})
export class AppModule {}
