import { ApiProperty, ApiPropertyOptional } from '@nestjs/swagger';
import { CustomServiceStatus } from '@prisma/client';

export class CreateCustomServiceRequestDto {
    @ApiPropertyOptional({ type: String, format: 'uuid', nullable: true })
    serviceId?: string | null;
    @ApiProperty({ minLength: 1, maxLength: 500 }) description!: string;
    @ApiProperty({ format: 'date-time' }) preferredAt!: string;
    @ApiProperty({ type: 'integer', minimum: 1 }) participants!: number;
}

export class CustomServiceOfferDto {
    @ApiProperty({ minLength: 1, maxLength: 500 }) description!: string;
    @ApiProperty({ format: 'date-time' }) startsAt!: string;
    @ApiProperty({
        type: 'integer',
        minimum: 0,
        maximum: Number.MAX_SAFE_INTEGER,
    })
    priceVnd!: number;
    @ApiProperty({ format: 'date-time' }) expiresAt!: string;
}

export class DeclineCustomServiceRequestDto {
    @ApiProperty({ minLength: 1, maxLength: 500 }) reason!: string;
}

export class CustomServiceRequestDto {
    @ApiProperty({ format: 'uuid' }) id!: string;
    @ApiProperty({ format: 'uuid' }) bookingId!: string;
    @ApiProperty({ type: String, format: 'uuid', nullable: true }) serviceId!:
        string | null;
    @ApiProperty() description!: string;
    @ApiProperty({ format: 'date-time' }) preferredAt!: string;
    @ApiProperty({ type: 'integer', minimum: 1 }) participants!: number;
    @ApiProperty({ enum: CustomServiceStatus }) status!: CustomServiceStatus;
    @ApiProperty({ type: CustomServiceOfferDto, nullable: true })
    offer!: CustomServiceOfferDto | null;
    @ApiProperty({ type: String, nullable: true }) declineReason!:
        string | null;
    @ApiProperty({ type: String, format: 'uuid', nullable: true })
    serviceBookingId!: string | null;
}

export class StaffCustomServiceRequestDto extends CustomServiceRequestDto {
    @ApiProperty() guestName!: string;
    @ApiProperty() roomNumber!: string;
}

export class CustomServiceRequestListDto {
    @ApiProperty({ type: [CustomServiceRequestDto] })
    items!: CustomServiceRequestDto[];
}

export class StaffCustomServiceRequestListDto {
    @ApiProperty({ type: [StaffCustomServiceRequestDto] })
    items!: StaffCustomServiceRequestDto[];
}
