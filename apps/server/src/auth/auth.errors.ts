import {
    BadRequestException,
    ConflictException,
    ForbiddenException,
    UnauthorizedException,
} from '@nestjs/common';

const body = (code: string, message: string) => ({
    error: { code, message, details: {} },
});

export const validationError = () =>
    new BadRequestException(body('VALIDATION_ERROR', 'Dữ liệu không hợp lệ'));
export const unauthenticated = (message = 'Chưa xác thực') =>
    new UnauthorizedException(body('UNAUTHENTICATED', message));
export const forbidden = () =>
    new ForbiddenException(body('FORBIDDEN', 'Không có quyền truy cập'));
export const emailConflict = () =>
    new ConflictException(
        body('EMAIL_ALREADY_REGISTERED', 'Email đã được sử dụng'),
    );
