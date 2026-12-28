import { ApiProperty, ApiPropertyOptional } from '@nestjs/swagger';
import { Role } from '@prisma/client';

class ContactDto {
    @ApiProperty({ format: 'uuid' }) id!: string;
    @ApiProperty() fullName!: string;
    @ApiProperty({ enum: Role }) role!: Role;
}

export class ContactsDto {
    @ApiProperty({ type: [ContactDto] }) items!: ContactDto[];
}

export class ConversationInputDto {
    @ApiProperty({ format: 'uuid' }) peerId!: string;
    @ApiPropertyOptional({ format: 'uuid' }) bookingId?: string;
}

export class ConversationDto {
    @ApiProperty({ format: 'uuid' }) id!: string;
    @ApiProperty({
        type: 'array',
        items: { type: 'string', format: 'uuid' },
        minItems: 2,
        maxItems: 2,
    })
    memberIds!: [string, string];
    @ApiProperty({ type: String, format: 'uuid', nullable: true }) bookingId!:
        string | null;
    @ApiProperty({ type: 'integer', minimum: 0 }) lastSeq!: number;
}

export class ConversationsDto {
    @ApiProperty({ type: [ConversationDto] }) items!: ConversationDto[];
}

export class MessageInputDto {
    @ApiPropertyOptional({ maxLength: 500 }) body?: string;
    @ApiPropertyOptional({
        type: 'array',
        items: { type: 'string', format: 'uuid' },
        maxItems: 1,
    })
    attachmentIds?: string[];
}

export class AttachmentDto {
    @ApiProperty({ format: 'uuid' }) id!: string;
    @ApiProperty() mimeType!: string;
    @ApiProperty({ type: 'integer', minimum: 1 }) byteSize!: number;
}

export class MessageDto {
    @ApiProperty({ format: 'uuid' }) id!: string;
    @ApiProperty({ format: 'uuid' }) conversationId!: string;
    @ApiProperty({ format: 'uuid' }) senderId!: string;
    @ApiProperty({ type: 'integer', minimum: 1 }) seq!: number;
    @ApiProperty({ type: String, nullable: true }) body!: string | null;
    @ApiProperty({ type: [AttachmentDto] }) attachments!: AttachmentDto[];
    @ApiProperty({ format: 'date-time' }) createdAt!: string;
}

export class MessagesDto {
    @ApiProperty({ type: [MessageDto] }) items!: MessageDto[];
}
