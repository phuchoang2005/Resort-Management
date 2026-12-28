import {
    HttpException,
    Injectable,
    InternalServerErrorException,
    StreamableFile,
} from '@nestjs/common';
import { Prisma } from '@prisma/client';
import { fileTypeFromFile } from 'file-type';
import { createHash, randomUUID } from 'node:crypto';
import { createReadStream } from 'node:fs';
import { open, rename, rm } from 'node:fs/promises';
import { join, resolve } from 'node:path';
import { validationError } from '../auth/auth.errors.js';
import { PrismaService } from '../prisma/prisma.service.js';
import { uuid } from '../request-input.js';
import {
    assertMember,
    assertWritable,
    lockConversation,
    missing,
    reusedKey,
} from './messaging-access.js';

const mib = 1024 * 1024;
export const maximumMediaBytes = 30 * mib;
export type UploadedMedia = { path: string; size: number };
const metadata = { id: true, mimeType: true, byteSize: true } as const;
const allowedTypes = new Map([
    ['image/jpeg', 10 * mib],
    ['image/png', 10 * mib],
    ['video/mp4', maximumMediaBytes],
    ['audio/mp4', 10 * mib],
    ['audio/ogg', 10 * mib],
]);

export function mediaRoot() {
    return resolve(process.env.MEDIA_ROOT ?? 'media');
}

export function formatError() {
    return new HttpException(
        {
            error: {
                code: 'UNSUPPORTED_MEDIA_TYPE',
                message: 'Định dạng tệp không được hỗ trợ',
                details: {},
            },
        },
        415,
    );
}

export function sizeError() {
    return new HttpException(
        {
            error: {
                code: 'PAYLOAD_TOO_LARGE',
                message: 'Tệp vượt quá dung lượng cho phép',
                details: {},
            },
        },
        413,
    );
}

async function inspect(path: string, byteSize: number) {
    // Detect from bytes. File extensions and multipart MIME headers come from the client.
    const detected = await fileTypeFromFile(path).catch(() => undefined);
    const mime = detected?.mime.split(';', 1)[0];
    const mimeType = mime === 'audio/x-m4a' ? 'audio/mp4' : mime;
    if (!mimeType) throw formatError();
    const limit = allowedTypes.get(mimeType);
    if (!limit) throw formatError();
    if (byteSize > limit) throw sizeError();
    const hash = createHash('sha256');
    for await (const data of createReadStream(path)) hash.update(data);
    return { mimeType, contentHash: hash.digest('hex') };
}

function byteRange(header: string, size: number) {
    const match = /^bytes=([0-9]{0,16})-([0-9]{0,16})$/.exec(header);
    if (match && (match[1] || match[2])) {
        const start = match[1]
            ? Number(match[1])
            : Math.max(0, size - Number(match[2]));
        const end =
            match[1] && match[2]
                ? Math.min(size - 1, Number(match[2]))
                : size - 1;
        if (
            Number.isSafeInteger(start) &&
            Number.isSafeInteger(end) &&
            start <= end &&
            start < size
        ) {
            return { start, end };
        }
    }
    throw new HttpException(
        {
            error: {
                code: 'RANGE_NOT_SATISFIABLE',
                message: 'Phạm vi byte không hợp lệ',
                details: {},
            },
        },
        416,
    );
}

@Injectable()
export class MediaService {
    constructor(private readonly prisma: PrismaService) {}

    async upload(
        userId: string,
        rawId: string,
        rawKey: unknown,
        file?: UploadedMedia,
    ) {
        if (!file) throw validationError();
        let storedId: string | undefined;
        try {
            const conversationId = uuid(rawId);
            const uploadKey = uuid(rawKey);
            const initial = await this.prisma.conversation.findUnique({
                where: { id: conversationId },
            });
            if (!initial) throw missing();
            assertMember(initial, userId);
            const { mimeType, contentHash } = await inspect(
                file.path,
                file.size,
            );

            return await this.prisma.$transaction(
                async (tx) => {
                    const { conversation, booking } = await lockConversation(
                        tx,
                        conversationId,
                        userId,
                    );
                    await assertWritable(tx, conversation, booking);
                    const key = {
                        conversationId,
                        uploaderId: userId,
                        uploadKey,
                    };
                    const previous = await tx.attachment.findUnique({
                        where: { conversationId_uploaderId_uploadKey: key },
                        select: { ...metadata, contentHash: true },
                    });
                    if (previous) {
                        if (previous.contentHash !== contentHash)
                            throw reusedKey();
                        return {
                            id: previous.id,
                            mimeType: previous.mimeType,
                            byteSize: previous.byteSize,
                        };
                    }
                    const id = randomUUID();
                    const row = await tx.attachment.create({
                        data: {
                            id,
                            ...key,
                            byteSize: file.size,
                            mimeType,
                            contentHash,
                        },
                        select: metadata,
                    });
                    await rename(file.path, join(mediaRoot(), id));
                    storedId = id;
                    return row;
                },
                {
                    isolationLevel:
                        Prisma.TransactionIsolationLevel.ReadCommitted,
                },
            );
        } catch (error) {
            if (storedId) {
                const id = storedId;
                // If commit status is unknown, preserve the bytes until the database can confirm.
                await this.prisma.attachment
                    .findUnique({ where: { id }, select: { id: true } })
                    .then(async (row) => {
                        if (!row)
                            await rm(join(mediaRoot(), id), { force: true });
                    })
                    .catch(() => undefined);
            }
            throw error;
        } finally {
            await rm(file.path, { force: true });
        }
    }

    async content(
        userId: string,
        rawId: string,
        rawAttachment: string,
        range?: string,
    ) {
        const conversationId = uuid(rawId);
        const attachmentId = uuid(rawAttachment);
        const conversation = await this.prisma.conversation.findUnique({
            where: { id: conversationId },
        });
        if (!conversation) throw missing();
        assertMember(conversation, userId);
        const attachment = await this.prisma.attachment.findFirst({
            where: {
                id: attachmentId,
                conversationId,
                message: { conversationId },
            },
            select: metadata,
        });
        if (!attachment) throw missing();

        const size = attachment.byteSize;
        let bounds: { start: number; end: number } | undefined;
        try {
            bounds = range === undefined ? undefined : byteRange(range, size);
        } catch (error) {
            if (error instanceof HttpException && error.getStatus() === 416)
                return { size, error } as const;
            throw error;
        }
        const handle = await open(join(mediaRoot(), attachment.id), 'r').catch(
            () => {
                throw new InternalServerErrorException({
                    error: {
                        code: 'MEDIA_UNAVAILABLE',
                        message: 'Không thể đọc nội dung tệp',
                        details: {},
                    },
                });
            },
        );
        const length = bounds ? bounds.end - bounds.start + 1 : size;
        const stream = new StreamableFile(handle.createReadStream(bounds), {
            type: attachment.mimeType,
            length,
        });
        return { size, bounds, stream };
    }
}
