import {
    Body,
    Controller,
    Get,
    Param,
    Patch,
    Post,
    Query,
    UseGuards,
} from '@nestjs/common';
import {
    ApiBadRequestResponse,
    ApiBearerAuth,
    ApiCreatedResponse,
    ApiExtraModels,
    ApiOkResponse,
    ApiQuery,
    ApiTags,
} from '@nestjs/swagger';
import { Role } from '@prisma/client';
import { AuthGuard, Roles } from '../auth/auth.guard.js';
import { CatalogService } from './catalog.service.js';
import { StaffAccountsService } from './staff-accounts.service.js';
import {
    ServiceDto,
    ServiceSlotDto,
    StaffDto,
    ResortPlacesDto,
    RoomDto,
    RoomTypeDto,
} from './catalog.dto.js';

const listOf = (model: string) => ({
    schema: {
        type: 'object',
        properties: {
            items: {
                type: 'array',
                items: { $ref: `#/components/schemas/${model}` },
            },
        },
    },
});

@ApiExtraModels(ServiceDto)
@ApiTags('catalog')
@Controller()
export class CatalogController {
    constructor(private readonly catalog: CatalogService) {}
    @Get('room-types') @ApiOkResponse(listOf('RoomTypeDto')) roomTypes() {
        return this.catalog.roomTypes(true);
    }
    @Get('services') @ApiOkResponse(listOf('ServiceDto')) services() {
        return this.catalog.services();
    }

    @Get('resort/places')
    @ApiQuery({
        name: 'category',
        required: false,
        schema: { type: 'string', pattern: '^[A-Z][A-Z0-9_]*$' },
        example: 'WELLNESS',
    })
    @ApiOkResponse({ type: ResortPlacesDto })
    @ApiBadRequestResponse({ description: 'VALIDATION_ERROR' })
    places(@Query('category') category: unknown) {
        return this.catalog.places(category);
    }
}

@ApiTags('rooms')
@ApiBearerAuth()
@UseGuards(AuthGuard)
@Roles(Role.STAFF, Role.ADMIN)
@Controller('rooms')
export class RoomStatusController {
    constructor(private readonly catalog: CatalogService) {}

    @Patch(':id/status')
    @ApiOkResponse({ type: RoomDto })
    update(@Param('id') id: string, @Body() body: unknown) {
        return this.catalog.updateRoomStatus(id, body);
    }
}

@ApiExtraModels(ServiceDto, ServiceSlotDto, StaffDto)
@ApiTags('admin catalog')
@ApiBearerAuth()
@UseGuards(AuthGuard)
@Roles(Role.ADMIN)
@Controller('admin')
export class AdminCatalogController {
    constructor(
        private readonly catalog: CatalogService,
        private readonly staffAccounts: StaffAccountsService,
    ) {}
    @Get('room-types') @ApiOkResponse(listOf('RoomTypeDto')) roomTypes() {
        return this.catalog.roomTypes(false);
    }
    @Post('room-types')
    @ApiCreatedResponse({ type: RoomTypeDto })
    createRoomType(@Body() body: unknown) {
        return this.catalog.createRoomType(body);
    }
    @Patch('room-types/:id')
    @ApiOkResponse({ type: RoomTypeDto })
    updateRoomType(@Param('id') id: string, @Body() body: unknown) {
        return this.catalog.updateRoomType(id, body);
    }
    @Get('rooms') @ApiOkResponse(listOf('RoomDto')) rooms() {
        return this.catalog.rooms();
    }
    @Post('rooms') @ApiCreatedResponse({ type: RoomDto }) createRoom(
        @Body() body: unknown,
    ) {
        return this.catalog.createRoom(body);
    }
    @Patch('rooms/:id') @ApiOkResponse({ type: RoomDto }) updateRoom(
        @Param('id') id: string,
        @Body() body: unknown,
    ) {
        return this.catalog.updateRoom(id, body);
    }

    @Get('services')
    @ApiOkResponse(listOf('ServiceDto'))
    services() {
        return this.catalog.services(false);
    }

    @Post('services')
    @ApiCreatedResponse({ type: ServiceDto })
    createService(@Body() body: unknown) {
        return this.catalog.createService(body);
    }

    @Patch('services/:id')
    @ApiOkResponse({ type: ServiceDto })
    updateService(@Param('id') id: string, @Body() body: unknown) {
        return this.catalog.updateService(id, body);
    }

    @Get('service-slots')
    @ApiOkResponse(listOf('ServiceSlotDto'))
    serviceSlots() {
        return this.catalog.serviceSlots();
    }

    @Post('service-slots')
    @ApiCreatedResponse({ type: ServiceSlotDto })
    createServiceSlot(@Body() body: unknown) {
        return this.catalog.createServiceSlot(body);
    }

    @Patch('service-slots/:id')
    @ApiOkResponse({ type: ServiceSlotDto })
    updateServiceSlot(@Param('id') id: string, @Body() body: unknown) {
        return this.catalog.updateServiceSlot(id, body);
    }

    @Get('staff')
    @ApiOkResponse(listOf('StaffDto'))
    staff() {
        return this.staffAccounts.staff();
    }

    @Post('staff')
    @ApiCreatedResponse({ type: StaffDto })
    createStaff(@Body() body: unknown) {
        return this.staffAccounts.createStaff(body);
    }

    @Patch('staff/:id')
    @ApiOkResponse({ type: StaffDto })
    updateStaff(@Param('id') id: string, @Body() body: unknown) {
        return this.staffAccounts.updateStaff(id, body);
    }
}
