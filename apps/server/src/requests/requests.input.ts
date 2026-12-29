import { BadRequestException } from '@nestjs/common';
import { RequestStatus, RequestType } from '@prisma/client';
import { validationError } from '../auth/auth.errors.js';
import { enumValue, objectInput, offsetTime, uuid } from '../request-input.js';

export function requestText(
    value: unknown,
    field: string,
    maxLength: number,
    required: true,
): string;
export function requestText(
    value: unknown,
    field: string,
    maxLength: number,
    required?: false,
): string | null;
export function requestText(
    value: unknown,
    field: string,
    maxLength: number,
    required = false,
) {
    if (value == null && !required) return null;
    const normalized = typeof value === 'string' ? value.trim() : null;
    // PostgreSQL varchar limits count Unicode code points.
    if (
        normalized === null ||
        normalized.includes('\0') ||
        (required && !normalized) ||
        Array.from(normalized).length > maxLength
    ) {
        throw new BadRequestException({
            error: {
                code: 'VALIDATION_ERROR',
                message: 'Dữ liệu văn bản không hợp lệ',
                details: { field, maxLength },
            },
        });
    }
    return normalized || null;
}

function transferInput(input: unknown) {
    const data = objectInput(input, [
        'fromPlaceId',
        'toPlaceId',
        'requestedAt',
        'passengers',
        'luggageNote',
    ]);
    const fromPlaceId = uuid(data.fromPlaceId);
    const toPlaceId = uuid(data.toPlaceId);
    const { passengers } = data;
    if (
        fromPlaceId === toPlaceId ||
        typeof passengers !== 'number' ||
        !Number.isInteger(passengers) ||
        passengers < 1 ||
        passengers > 2_147_483_647
    ) {
        throw validationError();
    }
    return {
        fromPlaceId,
        toPlaceId,
        requestedAt: offsetTime(data.requestedAt),
        passengers,
        luggageNote: requestText(data.luggageNote, 'luggageNote', 200),
    };
}

export function createRequestInput(input: unknown) {
    const data = objectInput(input, ['type', 'description', 'transfer']);
    const type = enumValue(data.type, Object.values(RequestType));
    const description = requestText(data.description, 'description', 500, true);
    if (type !== 'TRANSFER' && data.transfer != null) throw validationError();
    return {
        type,
        description,
        transfer: type === 'TRANSFER' ? transferInput(data.transfer) : null,
    };
}

export function requestStatus(value: unknown) {
    return enumValue(value, Object.values(RequestStatus));
}
