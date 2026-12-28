import { validationError } from '../auth/auth.errors.js';
import { objectInput, offsetTime, uuid } from '../request-input.js';
import { requestText } from '../requests/requests.input.js';

function integer(value: unknown, min: number): number {
    if (
        typeof value !== 'number' ||
        !Number.isSafeInteger(value) ||
        value < min
    )
        throw validationError();
    return value;
}

export function createInput(input: unknown) {
    const data = objectInput(input, [
        'serviceId',
        'description',
        'preferredAt',
        'participants',
    ]);
    return {
        serviceId: data.serviceId == null ? null : uuid(data.serviceId),
        description: requestText(data.description, 'description', 500, true),
        preferredAt: offsetTime(data.preferredAt),
        participants: integer(data.participants, 1),
    };
}

export function offerInput(input: unknown) {
    const data = objectInput(input, [
        'description',
        'startsAt',
        'priceVnd',
        'expiresAt',
    ]);
    const startsAt = offsetTime(data.startsAt);
    const expiresAt = offsetTime(data.expiresAt);
    if (expiresAt > startsAt) throw validationError();
    return {
        description: requestText(data.description, 'description', 500, true),
        startsAt,
        priceVnd: integer(data.priceVnd, 0),
        expiresAt,
    };
}

export function staffDeclineReason(input: unknown) {
    return requestText(
        objectInput(input, ['reason']).reason,
        'reason',
        500,
        true,
    );
}

// The guest may send no body at all.
export function guestDeclineReason(input: unknown) {
    const { reason } = objectInput(input ?? {}, ['reason']);
    return reason === undefined
        ? null
        : requestText(reason, 'reason', 500, true);
}
