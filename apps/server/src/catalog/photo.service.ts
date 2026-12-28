import { Injectable, NotFoundException, StreamableFile } from '@nestjs/common';
import { fileTypeFromFile } from 'file-type';
import { randomUUID } from 'node:crypto';
import { mkdir, open, rename, rm } from 'node:fs/promises';
import { join } from 'node:path';
import { validationError } from '../auth/auth.errors.js';
import {
    formatError,
    mediaRoot,
    sizeError,
    type UploadedMedia,
} from '../messaging/media.service.js';
import { PrismaService } from '../prisma/prisma.service.js';
import { uuid } from '../request-input.js';

export const maximumPhotoBytes = 10 * 1024 * 1024;
const mimeTypes: Record<string, string> = {
    jpg: 'image/jpeg',
    png: 'image/png',
    webp: 'image/webp',
};
const photoName = /^[0-9a-f-]{36}\.(jpg|png|webp)$/;

const missing = (message: string) =>
    new NotFoundException({
        error: { code: 'NOT_FOUND', message, details: {} },
    });
const photoPath = (name: string) => join(mediaRoot(), 'photos', name);

@Injectable()
export class PhotoService {
    constructor(private readonly prisma: PrismaService) {}

    async setRoomTypePhoto(rawId: string, file?: UploadedMedia) {
        return this.replace(file, async (photo) => {
            const where = { id: uuid(rawId) };
            const current = await this.prisma.roomType.findUnique({ where });
            if (!current) throw missing('Không tìm thấy loại phòng');
            const row = await this.prisma.roomType.update({
                where,
                data: { photo },
            });
            return {
                old: current.photo,
                result: {
                    ...row,
                    nightlyPriceVnd: Number(row.nightlyPriceVnd),
                },
            };
        });
    }

    async setServicePhoto(rawId: string, file?: UploadedMedia) {
        return this.replace(file, async (photo) => {
            const where = { id: uuid(rawId) };
            const current = await this.prisma.service.findUnique({ where });
            if (!current) throw missing('Không tìm thấy dịch vụ');
            const row = await this.prisma.service.update({
                where,
                data: { photo },
            });
            return {
                old: current.photo,
                result: { ...row, priceVnd: Number(row.priceVnd) },
            };
        });
    }

    async content(name: string) {
        const extension = photoName.exec(name)?.[1];
        if (!extension) throw missing('Không tìm thấy ảnh');
        const handle = await open(photoPath(name), 'r').catch(() => {
            throw missing('Không tìm thấy ảnh');
        });
        return new StreamableFile(handle.createReadStream(), {
            type: mimeTypes[extension],
        });
    }

    private async replace<T>(
        file: UploadedMedia | undefined,
        save: (photo: string) => Promise<{ old: string | null; result: T }>,
    ) {
        if (!file) throw validationError();
        try {
            // Detect from bytes, the client controls the name and MIME header.
            const type = await fileTypeFromFile(file.path);
            if (!type || !(type.ext in mimeTypes)) throw formatError();
            if (file.size > maximumPhotoBytes) throw sizeError();
            const photo = `${randomUUID()}.${type.ext}`;
            await mkdir(join(mediaRoot(), 'photos'), { recursive: true });
            await rename(file.path, photoPath(photo));
            try {
                const { old, result } = await save(photo);
                if (old) await rm(photoPath(old), { force: true });
                return result;
            } catch (error) {
                await rm(photoPath(photo), { force: true });
                throw error;
            }
        } finally {
            await rm(file.path, { force: true });
        }
    }
}
