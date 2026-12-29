import { validationError } from '../auth/auth.errors.js';
import { maxInt } from '../request-input.js';

export const uuid =
    /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i;
const datePattern = /^\d{4}-\d{2}-\d{2}$/;

export const resortDate = new Intl.DateTimeFormat('en-CA', {
    timeZone: 'Asia/Ho_Chi_Minh',
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
});

type Dates = {
    checkIn: string;
    checkOut: string;
    guests: number;
    from: Date;
    to: Date;
    nights: number;
};

export function parseDate(value: unknown): Date {
    if (typeof value !== 'string' || !datePattern.test(value))
        throw validationError();
    const parsed = new Date(`${value}T00:00:00.000Z`);
    if (
        !Number.isFinite(parsed.getTime()) ||
        parsed.toISOString().slice(0, 10) !== value
    )
        throw validationError();
    return parsed;
}
export function dates(input: Record<string, unknown>): Dates {
    const from = parseDate(input.checkIn);
    const to = parseDate(input.checkOut);
    const nights = (to.getTime() - from.getTime()) / 86400000;
    const today = resortDate.format(new Date());
    if (
        from.toISOString().slice(0, 10) < today ||
        !Number.isSafeInteger(nights) ||
        nights < 1 ||
        typeof input.guests !== 'number' ||
        !Number.isSafeInteger(input.guests) ||
        input.guests < 1 ||
        input.guests > maxInt
    )
        throw validationError();
    return {
        from,
        to,
        nights,
        checkIn: input.checkIn as string,
        checkOut: input.checkOut as string,
        guests: input.guests,
    };
}
