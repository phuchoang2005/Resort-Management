import { NestFactory } from '@nestjs/core';
import { AppModule } from './app.module.js';
import { DocumentBuilder, SwaggerModule } from '@nestjs/swagger';
import {
    RoomDto,
    RoomTypeDto,
    ServiceDto,
    ServiceSlotDto,
} from './catalog/catalog.dto.js';
import { BookingDto } from './bookings/bookings.controller.js';
import { loadEnvFile } from 'node:process';
import { configureMessagingWebSocket } from './messaging/message.gateway.js';

async function bootstrap() {
    loadEnvFile('.env');
    const app = await NestFactory.create(AppModule);
    configureMessagingWebSocket(app);
    app.enableCors({
        origin: process.env.ADMIN_WEB_ORIGIN ?? 'http://localhost:3001',
    });
    app.setGlobalPrefix('api/v1');
    const config = new DocumentBuilder()
        .setTitle('Resort API')
        .setVersion('1')
        .addBearerAuth()
        .build();
    const document = SwaggerModule.createDocument(app, config, {
        extraModels: [
            RoomTypeDto,
            RoomDto,
            ServiceDto,
            ServiceSlotDto,
            BookingDto,
        ],
    });
    SwaggerModule.setup('api/docs', app, document, {
        jsonDocumentUrl: 'api/docs-json',
    });
    await app.listen(process.env.PORT ?? 3000);
}
await bootstrap();
