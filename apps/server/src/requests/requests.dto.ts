import { ApiProperty, ApiPropertyOptional, PickType } from '@nestjs/swagger';
import { RequestSource, RequestStatus, RequestType } from '@prisma/client';

export class TransferDto {
    @ApiProperty({ format: 'uuid' }) fromPlaceId!: string;
    @ApiProperty({ format: 'uuid' }) toPlaceId!: string;
    @ApiProperty({ format: 'date-time', example: '2027-01-15T10:30:00+07:00' })
    requestedAt!: string;
    @ApiProperty({ type: 'integer', minimum: 1 }) passengers!: number;
    @ApiProperty({ type: String, maxLength: 200, nullable: true })
    luggageNote!: string | null;
}

class TransferInputDto extends PickType(TransferDto, [
    'fromPlaceId',
    'toPlaceId',
    'requestedAt',
    'passengers',
]) {
    @ApiPropertyOptional({ type: String, maxLength: 200, nullable: true })
    luggageNote?: string | null;
}

export class CreateRequestDto {
    @ApiProperty({ enum: RequestType }) type!: RequestType;
    @ApiProperty({ minLength: 1, maxLength: 500 }) description!: string;
    @ApiPropertyOptional({
        type: TransferInputDto,
        nullable: true,
        description: 'Required for TRANSFER.',
    })
    transfer?: TransferInputDto | null;
}

class RequestHistoryDto {
    @ApiProperty({ format: 'uuid' }) id!: string;
    @ApiProperty({ enum: RequestStatus, nullable: true })
    fromStatus!: RequestStatus | null;
    @ApiProperty({ enum: RequestStatus }) toStatus!: RequestStatus;
    @ApiProperty({ type: String, format: 'uuid', nullable: true }) actorId!:
        string | null;
    @ApiProperty({ format: 'date-time' }) changedAt!: string;
}

export class SupportRequestDto {
    @ApiProperty({ format: 'uuid' }) id!: string;
    @ApiProperty({ format: 'uuid' }) bookingId!: string;
    @ApiProperty({ format: 'uuid' }) roomId!: string;
    @ApiProperty({ enum: RequestType }) type!: RequestType;
    @ApiProperty({ enum: RequestSource }) source!: RequestSource;
    @ApiProperty() description!: string;
    @ApiProperty({ type: TransferDto, nullable: true })
    transfer!: TransferDto | null;
    @ApiProperty({ enum: RequestStatus }) status!: RequestStatus;
    @ApiProperty({ type: String, format: 'uuid', nullable: true }) assignedTo!:
        string | null;
    @ApiProperty({ type: String, nullable: true }) resolutionNote!:
        string | null;
    @ApiProperty({ type: String, nullable: true }) declineReason!:
        string | null;
    @ApiProperty({ format: 'date-time' }) createdAt!: string;
    @ApiProperty({ format: 'date-time' }) updatedAt!: string;
    @ApiProperty({ type: [RequestHistoryDto] }) history!: RequestHistoryDto[];
}

export class RequestListDto {
    @ApiProperty({ type: [SupportRequestDto] }) items!: SupportRequestDto[];
}

class StaffTransferDto extends TransferDto {
    @ApiProperty() fromPlaceName!: string;
    @ApiProperty() toPlaceName!: string;
}

export class StaffRequestDto extends SupportRequestDto {
    @ApiProperty({ type: StaffTransferDto, nullable: true })
    declare transfer: StaffTransferDto | null;
    @ApiProperty() guestName!: string;
    @ApiProperty() roomNumber!: string;
    @ApiProperty({ type: String, nullable: true }) assignedStaffName!:
        string | null;
}

export class StaffRequestListDto {
    @ApiProperty({ type: [StaffRequestDto] }) items!: StaffRequestDto[];
}

export class CompleteRequestDto {
    @ApiPropertyOptional({ type: String, maxLength: 500, nullable: true })
    resolutionNote?: string | null;
}

export class DeclineRequestDto {
    @ApiProperty({ minLength: 1, maxLength: 500 }) reason!: string;
}

class RequestErrorDetailsDto {
    @ApiProperty() code!: string;
    @ApiProperty() message!: string;
    @ApiProperty({ type: 'object', additionalProperties: true })
    details!: Record<string, unknown>;
}

export class RequestErrorDto {
    @ApiProperty({ type: RequestErrorDetailsDto })
    error!: RequestErrorDetailsDto;
}
