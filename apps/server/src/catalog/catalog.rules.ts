import { ConflictException, NotFoundException } from '@nestjs/common';
import { Prisma } from '@prisma/client';
import { validationError } from '../auth/auth.errors.js';

export const errorBody = (code: string, message: string) => ({
    error: { code, message, details: {} },
});
export function writeError(error: unknown): never {
    if (error instanceof Prisma.PrismaClientKnownRequestError) {
        if (error.code === 'P2025')
            throw new NotFoundException(
                errorBody('NOT_FOUND', 'Không tìm thấy bản ghi'),
            );
        if (error.code === 'P2003') throw validationError();
        if (error.code === 'P2002')
            throw new ConflictException(
                errorBody('INVALID_STATE', 'Khung giờ đã tồn tại'),
            );
    }
    throw error;
}
