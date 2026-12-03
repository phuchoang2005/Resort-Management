import { NestFactory } from '@nestjs/core';
import { AppModule } from './app.module.js';
import { DocumentBuilder, SwaggerModule } from '@nestjs/swagger';
import { RoomDto, RoomTypeDto, ServiceDto, ServiceSlotDto } from './catalog/catalog.dto.js';

async function bootstrap() {
  const app = await NestFactory.create(AppModule);
  app.setGlobalPrefix('api/v1');
  const config = new DocumentBuilder().setTitle('Resort API').setVersion('1').addBearerAuth().build();
  const document = SwaggerModule.createDocument(app, config, { extraModels: [RoomTypeDto, RoomDto, ServiceDto, ServiceSlotDto] });
  SwaggerModule.setup('api/docs', app, document, { jsonDocumentUrl: 'api/docs-json' });
  await app.listen(process.env.PORT ?? 3000);
}
await bootstrap();
