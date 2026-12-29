import { validationError } from './auth/auth.errors.js';

export const uuidPattern =
    /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i;

export function uuid(value: unknown): string {
    if (typeof value !== 'string' || !uuidPattern.test(value))
        throw validationError();
    return value.toLowerCase();
}

export function objectInput(
    input: unknown,
    allowed: string[],
): Record<string, unknown> {
    if (
        !input ||
        typeof input !== 'object' ||
        Array.isArray(input) ||
        Object.keys(input).some((key) => !allowed.includes(key))
    )
        throw validationError();
    return input as Record<string, unknown>;
}

export function enumValue<T extends string>(
    value: unknown,
    values: readonly T[],
): T {
    const match = values.find((item) => item === value);
    if (!match) throw validationError();
    return match;
}

export const maxInt = 2_147_483_647;

const offsetDateTime =
    /^(\d{4}-\d{2}-\d{2})T(?:[01]\d|2[0-3]):[0-5]\d:[0-5]\d(?:\.\d+)?(?:Z|[+-](?:[01]\d|2[0-3]):[0-5]\d)$/;

export function offsetTime(value: unknown): Date {
    const match = typeof value === 'string' ? offsetDateTime.exec(value) : null;
    const time = new Date(match ? match[0] : NaN);
    const day = new Date(match ? `${match[1]}T00:00:00Z` : NaN);
    // Date rolls 30 February over to March, so compare the calendar day too.
    if (
        !match ||
        Number.isNaN(time.getTime()) ||
        Number.isNaN(day.getTime()) ||
        !day.toISOString().startsWith(match[1])
    )
        throw validationError();
    return time;
}
