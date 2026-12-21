import { readFileSync } from 'node:fs';
import { describe, expect, it } from 'vitest';

type Schema = {
    $ref?: string;
    type?: string;
    format?: string;
    properties?: Record<string, Schema>;
    required?: string[];
    additionalProperties?: boolean;
    items?: Schema;
    anyOf?: Schema[];
    enum?: string[];
};
type Operation = {
    operationId: string;
    'x-role': string;
    'x-owner-required': boolean;
    responses: Record<
        string,
        { content: { 'application/json': { schema: Schema } } }
    >;
    parameters?: Schema[];
    requestBody?: {
        required: boolean;
        content: { 'application/json': { schema: Schema } };
    };
};
type Context = {
    bookingStatus: string;
    invoiceState: string;
    now: string;
    offerExpiresAt: string;
    existingServiceBooking: boolean;
    resultingStatus?: string;
};
type Case = {
    name: string;
    operationId: string;
    beforeStatus: string | null;
    originalCase?: string;
    context?: Context;
    request: {
        method: string;
        path: string;
        role: string;
        actorId: string;
        headers?: Record<string, string>;
        body?: unknown;
    };
    response: {
        status: number;
        body: {
            status?: string;
            offer?: unknown;
            serviceBookingId?: string | null;
            error?: { code: string };
        };
    };
    writes: { serviceBookings: number; invoiceItems: number };
};

const parse = <T>(path: string) =>
    JSON.parse(readFileSync(new URL(path, import.meta.url), 'utf8')) as T;

const spec = parse<{
    paths: Record<string, { get?: Operation; post?: Operation }>;
    components: { schemas: Record<string, Schema> };
    'x-state-transitions': Record<
        string,
        { from: (string | null)[]; to: string; actor?: string }
    >;
    'x-accept-requires': {
        bookingStatus: string;
        invoiceState: string;
        beforeOfferExpiry: boolean;
        existingServiceBooking: boolean;
    };
}>('../../../docs/pb-27-custom-service.openapi.json');
const { cases, bookingOwnerId } = parse<{
    cases: Case[];
    bookingOwnerId: string;
}>('../../../fixtures/api/v1/custom-service-requests/contract.json');

const operations = Object.entries(spec.paths).flatMap(([path, methods]) =>
    (['get', 'post'] as const).flatMap((method) => {
        const op = methods[method];
        return op
            ? [
                  [
                      op.operationId,
                      {
                          path: `/api/v1${path}`,
                          method: method.toUpperCase(),
                          op,
                      },
                  ] as const,
              ]
            : [];
    }),
);
const byId = new Map(operations);
const casesByName = new Map(cases.map((item) => [item.name, item]));

function expectShape(schema: Schema, value: unknown): void {
    if (schema.$ref) {
        const target = spec.components.schemas[schema.$ref.split('/').at(-1)!];
        expect(target).toBeDefined();
        expectShape(target, value);
    } else if (schema.anyOf) {
        const branch = schema.anyOf[value === null ? 1 : 0];
        expect(branch).toBeDefined();
        expectShape(branch, value);
    } else if (schema.type === 'object') {
        expect(value).not.toBeNull();
        expect(typeof value).toBe('object');
        expect(Array.isArray(value)).toBe(false);
        const fields = value as Record<string, unknown>;
        for (const key of schema.required ?? [])
            expect(fields).toHaveProperty(key);
        for (const [key, field] of Object.entries(fields)) {
            const property = schema.properties?.[key];
            if (property) expectShape(property, field);
            else expect(schema.additionalProperties).not.toBe(false);
        }
    } else if (schema.type === 'array') {
        expect(Array.isArray(value)).toBe(true);
        for (const item of value as unknown[]) expectShape(schema.items!, item);
    } else if (schema.type === 'null') {
        expect(value).toBeNull();
    } else if (schema.type === 'integer') {
        expect(Number.isInteger(value)).toBe(true);
    } else {
        expect(typeof value).toBe(schema.type);
        if (schema.enum) expect(schema.enum).toContain(value);
        if (schema.format === 'uuid')
            expect(value).toMatch(
                /^[\da-f]{8}(?:-[\da-f]{4}){3}-[\da-f]{12}$/i,
            );
        if (schema.format === 'date-time')
            expect(Number.isFinite(Date.parse(value as string))).toBe(true);
    }
}

describe('PB-27 draft contract and fixtures for Sprint 4', () => {
    it('specifies the seven HTTP operations and a system-only expiry', () => {
        expect([...byId.keys()].sort()).toEqual([
            'acceptCustomServiceRequest',
            'createCustomServiceRequest',
            'guestDeclineCustomServiceRequest',
            'listBookingCustomServiceRequests',
            'listStaffCustomServiceRequests',
            'offerCustomServiceRequest',
            'staffDeclineCustomServiceRequest',
        ]);
        expect(spec['x-state-transitions'].expireCustomServiceRequest).toEqual({
            from: ['OFFERED'],
            to: 'EXPIRED',
            actor: 'SYSTEM',
        });
        expect(new Set(cases.map(({ operationId }) => operationId))).toEqual(
            new Set(byId.keys()),
        );
    });

    it.each(cases)(
        'validates the DTO, role and rule illustrated by $name',
        (scenario) => {
            const entry = byId.get(scenario.operationId)!;
            const { path, method, op } = entry;
            const { request, response } = scenario;
            expect(request.method).toBe(method);
            expect(request.path).toMatch(
                new RegExp(
                    '^' + path.replace('{id}', '[\\da-f-]{36}') + '$',
                    'i',
                ),
            );
            if (
                op.parameters?.some((parameter) =>
                    parameter.$ref?.endsWith('/IdempotencyKey'),
                )
            ) {
                expectShape(
                    { type: 'string', format: 'uuid' },
                    request.headers?.['Idempotency-Key'],
                );
            }
            if (request.body !== undefined || op.requestBody?.required) {
                expectShape(
                    op.requestBody!.content['application/json'].schema,
                    request.body,
                );
            }
            expectShape(
                op.responses[response.status].content['application/json']
                    .schema,
                response.body,
            );

            const forbidden =
                request.role !== op['x-role'] ||
                (op['x-owner-required'] && request.actorId !== bookingOwnerId);
            if (forbidden) {
                expect(response.status).toBe(403);
                expect(response.body.error?.code).toBe('FORBIDDEN');
            } else {
                expect(response.status).not.toBe(403);
            }
            const original = scenario.originalCase
                ? casesByName.get(scenario.originalCase)
                : undefined;
            if (original) {
                expect(request.headers?.['Idempotency-Key']).toBe(
                    original.request.headers?.['Idempotency-Key'],
                );
                expect(request.actorId).toBe(original.request.actorId);
                expect(request.path).toBe(original.request.path);
                if (response.status < 300) {
                    expect(request.body).toEqual(original.request.body);
                    expect(response).toEqual(original.response);
                } else {
                    expect(request.body).not.toEqual(original.request.body);
                    expect(response.body.error?.code).toBe(
                        'IDEMPOTENCY_KEY_REUSED',
                    );
                }
            }
            const isAccept =
                scenario.operationId === 'acceptCustomServiceRequest';
            const firstSuccess =
                isAccept && response.status === 200 && !original;
            expect(scenario.writes).toEqual({
                serviceBookings: firstSuccess ? 1 : 0,
                invoiceItems: firstSuccess ? 1 : 0,
            });
            if (isAccept && scenario.context && !original && !forbidden) {
                const context = scenario.context;
                const rules = spec['x-accept-requires'];
                const unexpired =
                    Date.parse(context.now) <
                    Date.parse(context.offerExpiresAt);
                const eligible =
                    scenario.beforeStatus === 'OFFERED' &&
                    unexpired &&
                    context.bookingStatus === rules.bookingStatus &&
                    context.invoiceState === rules.invoiceState &&
                    context.existingServiceBooking ===
                        rules.existingServiceBooking;
                expect(rules.beforeOfferExpiry).toBe(true);
                expect(response.status).toBe(eligible ? 200 : 409);
                if (!unexpired)
                    expect(context.resultingStatus).toBe(
                        spec['x-state-transitions'].expireCustomServiceRequest
                            .to,
                    );
            }
            const transition =
                spec['x-state-transitions'][scenario.operationId];
            if (transition && response.status < 300 && !original) {
                expect(transition.from).toContain(scenario.beforeStatus);
                expect(response.body.status).toBe(transition.to);
                expect(response.body.serviceBookingId === null).toBe(
                    !firstSuccess,
                );
            }
        },
    );
});
