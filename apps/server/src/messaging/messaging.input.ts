import { validationError } from '../auth/auth.errors.js';
import { objectInput, uuid } from '../request-input.js';

export function cursor(value: unknown, min: number) {
    if (typeof value !== 'string' || !/^[0-9]+$/.test(value))
        throw validationError();
    const number = Number(value);
    if (!Number.isInteger(number) || number < min || number > 2_147_483_647)
        throw validationError();
    return number;
}

export function messageInput(input: unknown) {
    const data = objectInput(input, ['body', 'attachmentIds']);
    if (data.body !== undefined && typeof data.body !== 'string')
        throw validationError();
    const body =
        typeof data.body === 'string' ? data.body.trim() || null : null;
    const attachments =
        data.attachmentIds === undefined ? [] : data.attachmentIds;
    if (!Array.isArray(attachments) || attachments.length > 1)
        throw validationError();
    const attachmentId = attachments.length ? uuid(attachments[0]) : null;
    if (
        (!body && !attachmentId) ||
        (body && Array.from(body).length > 500) ||
        body?.includes('\0')
    )
        throw validationError();
    return { body, attachmentId };
}
