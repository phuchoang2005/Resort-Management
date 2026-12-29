import { Prisma, RoomStatus } from '@prisma/client';
import { validationError } from '../auth/auth.errors.js';
import { maxInt, offsetTime } from '../request-input.js';

const uuid = /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i;
type Data = Record<string, unknown>;
export function fields(
    input: unknown,
    allowed: string[],
    required: string[],
): Data {
    if (!input || typeof input !== 'object' || Array.isArray(input))
        throw validationError();
    const data = input as Data;
    if (
        !Object.keys(data).length ||
        Object.keys(data).some((key) => !allowed.includes(key)) ||
        required.some((key) => !(key in data))
    )
        throw validationError();
    return data;
}
export function string(value: unknown): string {
    if (typeof value !== 'string' || !value.trim() || value.includes('\0'))
        throw validationError();
    return value.trim();
}
function positive(value: unknown): number {
    if (typeof value !== 'number' || !Number.isSafeInteger(value) || value <= 0)
        throw validationError();
    return value;
}
export function boolean(value: unknown): boolean {
    if (typeof value !== 'boolean') throw validationError();
    return value;
}
export function id(value: unknown): string {
    if (typeof value !== 'string' || !uuid.test(value)) throw validationError();
    return value;
}
export function roomTypeData(
    input: unknown,
    create: boolean,
): Prisma.RoomTypeUncheckedCreateInput {
    const names = [
        'name',
        'description',
        'capacity',
        'nightlyPriceVnd',
        'active',
    ];
    const data = fields(input, names, create ? names : []);
    const result: Data = {};
    if ('name' in data) result.name = string(data.name);
    if ('description' in data)
        result.description =
            data.description === null ? null : string(data.description);
    if ('capacity' in data) result.capacity = count(data.capacity);
    if ('nightlyPriceVnd' in data)
        result.nightlyPriceVnd = BigInt(positive(data.nightlyPriceVnd));
    if ('active' in data) result.active = boolean(data.active);
    return result as Prisma.RoomTypeUncheckedCreateInput;
}
export function roomData(
    input: unknown,
    create: boolean,
): Prisma.RoomUncheckedCreateInput {
    const names = ['number', 'roomTypeId', 'status', 'active'];
    const data = fields(input, names, create ? names : []);
    const result: Data = {};
    if ('number' in data) result.number = string(data.number);
    if ('roomTypeId' in data) result.roomTypeId = id(data.roomTypeId);
    if ('status' in data) {
        if (!Object.values(RoomStatus).includes(data.status as RoomStatus))
            throw validationError();
        result.status = data.status;
    }
    if ('active' in data) result.active = boolean(data.active);
    return result as Prisma.RoomUncheckedCreateInput;
}
function count(value: unknown) {
    const n = positive(value);
    if (n > maxInt) throw validationError();
    return n;
}

export function serviceData(input: unknown, create: boolean) {
    const required = [
        'name',
        'description',
        'priceVnd',
        'active',
        'category',
        'maxParticipants',
    ];
    const data = fields(
        input,
        [...required, 'meetingPlaceId'],
        create ? required : [],
    );
    const result: Partial<Prisma.ServiceUncheckedCreateInput> = {};
    if ('name' in data) result.name = string(data.name);
    if ('description' in data)
        result.description =
            data.description === null ? null : string(data.description);
    if ('priceVnd' in data) result.priceVnd = BigInt(positive(data.priceVnd));
    if ('active' in data) result.active = boolean(data.active);
    if ('category' in data) {
        if (data.category !== 'STANDARD' && data.category !== 'EXPERIENCE')
            throw validationError();
        result.category = data.category;
    }
    if ('meetingPlaceId' in data)
        result.meetingPlaceId =
            data.meetingPlaceId === null ? null : id(data.meetingPlaceId);
    if ('maxParticipants' in data)
        result.maxParticipants = count(data.maxParticipants);
    return result;
}

export function slotData(input: unknown, create: boolean) {
    const names = ['serviceId', 'startsAt', 'capacity', 'active'];
    const data = fields(input, names, create ? names : []);
    const result: Partial<Prisma.ServiceSlotUncheckedCreateInput> = {};
    if ('serviceId' in data) result.serviceId = id(data.serviceId);
    if ('capacity' in data) result.capacity = count(data.capacity);
    if ('active' in data) result.active = boolean(data.active);
    if ('startsAt' in data) {
        result.startsAt = offsetTime(data.startsAt);
    }
    return result;
}
