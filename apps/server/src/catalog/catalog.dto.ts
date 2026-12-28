import { ApiProperty, ApiPropertyOptional } from '@nestjs/swagger';

export class RoomTypeDto {
    @ApiProperty({ format: 'uuid' }) id!: string;
    @ApiProperty() name!: string;
    @ApiPropertyOptional({ nullable: true }) description!: string | null;
    @ApiProperty({ minimum: 1 }) capacity!: number;
    @ApiProperty({ type: 'integer', minimum: 1 }) nightlyPriceVnd!: number;
    @ApiPropertyOptional({
        nullable: true,
        description: 'Tên file, xem tại GET /photos/{photo}',
    })
    photo!: string | null;
    @ApiProperty() active!: boolean;
}

export class RoomDto {
    @ApiProperty({ format: 'uuid' }) id!: string;
    @ApiProperty() number!: string;
    @ApiProperty({ format: 'uuid' }) roomTypeId!: string;
    @ApiProperty({ enum: ['AVAILABLE', 'OCCUPIED', 'DIRTY', 'MAINTENANCE'] })
    status!: string;
    @ApiProperty() active!: boolean;
}

export class ServiceDto {
    @ApiProperty({ format: 'uuid' }) id!: string;
    @ApiProperty() name!: string;
    @ApiPropertyOptional({ nullable: true }) description!: string | null;
    @ApiProperty({ type: 'integer', minimum: 1 }) priceVnd!: number;
    @ApiPropertyOptional({
        nullable: true,
        description: 'Tên file, xem tại GET /photos/{photo}',
    })
    photo!: string | null;
    @ApiProperty() active!: boolean;
    @ApiProperty({ enum: ['STANDARD', 'EXPERIENCE'] }) category!: string;
    @ApiPropertyOptional({ format: 'uuid', nullable: true }) meetingPlaceId!:
        string | null;
    @ApiProperty({ minimum: 1 }) maxParticipants!: number;
}

export class ServiceSlotDto {
    @ApiProperty({ format: 'uuid' }) id!: string;
    @ApiProperty({ format: 'uuid' }) serviceId!: string;
    @ApiProperty({ format: 'date-time' }) startsAt!: string;
    @ApiProperty({ minimum: 1 }) capacity!: number;
    @ApiProperty({ minimum: 0 }) remaining!: number;
    @ApiProperty() active!: boolean;
}

class ResortPlaceDto {
    @ApiProperty({ format: 'uuid' }) id!: string;
    @ApiProperty() name!: string;
    @ApiProperty() category!: string;
    @ApiProperty() description!: string;
    @ApiProperty() address!: string;
    @ApiProperty() openingHours!: string;
    @ApiProperty({ type: Number, nullable: true }) latitude!: number | null;
    @ApiProperty({ type: Number, nullable: true }) longitude!: number | null;
    @ApiProperty() active!: boolean;
}

export class ResortPlacesDto {
    @ApiProperty({ type: [ResortPlaceDto] }) items!: ResortPlaceDto[];
}

export class StaffDto {
    @ApiProperty({ format: 'uuid' }) id!: string;
    @ApiProperty() fullName!: string;
    @ApiProperty({ format: 'email' }) email!: string;
    @ApiProperty() active!: boolean;
}
