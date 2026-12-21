import { Body, Controller, Get, Param, Patch, Post, Query, UseGuards } from '@nestjs/common';
import { ApiBadRequestResponse, ApiBearerAuth, ApiCreatedResponse, ApiOkResponse, ApiQuery, ApiTags } from '@nestjs/swagger';
import { Role } from '@prisma/client';
import { AuthGuard, Roles } from '../auth/auth.guard.js';
import { CatalogService } from './catalog.service.js';
import { ResortPlacesDto, RoomDto, RoomTypeDto } from './catalog.dto.js';

const listOf = (model: string) => ({ schema: { type: 'object', properties: { items: { type: 'array', items: { $ref: `#/components/schemas/${model}` } } } } });

@ApiTags('catalog')
@Controller()
export class CatalogController {
  constructor(private readonly catalog: CatalogService) {}
  @Get('room-types') @ApiOkResponse(listOf('RoomTypeDto')) roomTypes() { return this.catalog.roomTypes(true); }
  @Get('services') @ApiOkResponse(listOf('ServiceDto')) services() { return this.catalog.services(); }

  @Get('resort/places')
  @ApiQuery({ name: 'category', required: false, schema: { type: 'string', pattern: '^[A-Z][A-Z0-9_]*$' }, example: 'WELLNESS' })
  @ApiOkResponse({ type: ResortPlacesDto })
  @ApiBadRequestResponse({ description: 'VALIDATION_ERROR' })
  places(@Query('category') category: unknown) { return this.catalog.places(category); }
}

@ApiTags('admin catalog')
@ApiBearerAuth()
@UseGuards(AuthGuard)
@Roles(Role.ADMIN)
@Controller('admin')
export class AdminCatalogController {
  constructor(private readonly catalog: CatalogService) {}
  @Get('room-types') @ApiOkResponse(listOf('RoomTypeDto')) roomTypes() { return this.catalog.roomTypes(false); }
  @Post('room-types') @ApiCreatedResponse({ type: RoomTypeDto }) createRoomType(@Body() body: unknown) { return this.catalog.createRoomType(body); }
  @Patch('room-types/:id') @ApiOkResponse({ type: RoomTypeDto }) updateRoomType(@Param('id') id: string, @Body() body: unknown) { return this.catalog.updateRoomType(id, body); }
  @Get('rooms') @ApiOkResponse(listOf('RoomDto')) rooms() { return this.catalog.rooms(); }
  @Post('rooms') @ApiCreatedResponse({ type: RoomDto }) createRoom(@Body() body: unknown) { return this.catalog.createRoom(body); }
  @Patch('rooms/:id') @ApiOkResponse({ type: RoomDto }) updateRoom(@Param('id') id: string, @Body() body: unknown) { return this.catalog.updateRoom(id, body); }
}
