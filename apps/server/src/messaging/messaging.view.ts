import type { Conversation, Prisma } from '@prisma/client';
import { memberIds } from './messaging-access.js';

export const participantFields = {
    id: true,
    role: true,
    active: true,
    fullName: true,
} as const;
export const attachmentFields = {
    id: true,
    mimeType: true,
    byteSize: true,
} as const;
export const messageInclude = {
    attachment: { select: attachmentFields },
} as const;

export function conversationJson(row: Conversation) {
    return {
        id: row.id,
        memberIds: memberIds(row),
        bookingId: row.bookingId,
        lastSeq: row.lastSeq,
    };
}

export function messageJson(
    row: Prisma.MessageGetPayload<{ include: typeof messageInclude }>,
) {
    return {
        id: row.id,
        conversationId: row.conversationId,
        seq: row.seq,
        senderId: row.senderId,
        body: row.body,
        attachments: row.attachment ? [row.attachment] : [],
        createdAt: row.createdAt.toISOString(),
    };
}
