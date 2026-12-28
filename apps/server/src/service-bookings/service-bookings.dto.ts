import { ApiProperty, ApiPropertyOptional } from '@nestjs/swagger';
import { ServiceBookingSource, ServiceBookingStatus } from '@prisma/client';

export class CreateServiceBookingDto {
    @ApiProperty({ format: 'uuid' }) slotId!: string;
    @ApiPropertyOptional({ type: 'integer', minimum: 1, default: 1 })
    participants?: number;
    @ApiPropertyOptional({ type: String, maxLength: 500, nullable: true })
    specialInstructions?: string | null;
}

export class CancelServiceBookingDto {
    @ApiProperty({ minLength: 1, maxLength: 500 }) reason!: string;
}

export class SlotDto {
    @ApiProperty({ format: 'uuid' }) id!: string;
    @ApiProperty({ format: 'uuid' }) serviceId!: string;
    @ApiProperty({ format: 'date-time' }) startsAt!: string;
    @ApiProperty() capacity!: number;
    @ApiProperty() remaining!: number;
    @ApiProperty() active!: boolean;
}

export class SlotListDto {
    @ApiProperty({ type: [SlotDto] }) items!: SlotDto[];
}

export class ServiceBookingDto {
    @ApiProperty({ format: 'uuid' }) id!: string;
    @ApiProperty({ format: 'uuid' }) bookingId!: string;
    @ApiProperty({ type: String, format: 'uuid', nullable: true }) slotId!:
        string | null;
    @ApiProperty({ format: 'date-time' }) startsAt!: string;
    @ApiProperty({ enum: ServiceBookingStatus }) status!: ServiceBookingStatus;
    @ApiProperty({ enum: ServiceBookingSource }) source!: ServiceBookingSource;
    @ApiProperty() priceSnapshotVnd!: number;
    @ApiProperty() participants!: number;
    @ApiProperty({ type: String, nullable: true }) specialInstructions!:
        string | null;
    @ApiProperty({ type: String, nullable: true }) cancelReason!: string | null;
    @ApiProperty({ type: String, format: 'uuid', nullable: true }) serviceId!:
        string | null;
    @ApiProperty() serviceName!: string;
}

export class ServiceBookingListDto {
    @ApiProperty({ type: [ServiceBookingDto] }) items!: ServiceBookingDto[];
}

export class StaffServiceBookingDto extends ServiceBookingDto {
    @ApiProperty() guestName!: string;
    @ApiProperty() roomNumber!: string;
}

export class StaffServiceBookingListDto {
    @ApiProperty({ type: [StaffServiceBookingDto] })
    items!: StaffServiceBookingDto[];
}
