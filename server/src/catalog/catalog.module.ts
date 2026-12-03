import { Module } from '@nestjs/common';
import { AuthModule } from '../auth/auth.module.js';
import { CatalogController, AdminCatalogController } from './catalog.controller.js';
import { CatalogService } from './catalog.service.js';

@Module({ imports: [AuthModule], controllers: [CatalogController, AdminCatalogController], providers: [CatalogService] })
export class CatalogModule {}
