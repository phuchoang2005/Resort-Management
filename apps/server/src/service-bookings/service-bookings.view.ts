import type { Prisma } from '@prisma/client';

export const include = {
    slot: { include: { service: true } },
    customRequest: { include: { service: true } },
    booking: { include: { guest: { select: { fullName: true } }, room: true } },
} satisfies Prisma.ServiceBookingInclude;

export function item(
    row: Prisma.ServiceBookingGetPayload<{ include: typeof include }>,
) {
    const {
        id,
        bookingId,
        slotId,
        startsAt,
        status,
        source,
        participants,
        specialInstructions,
        cancelReason,
    } = row;
    const service = row.slot?.service ?? row.customRequest?.service;
    return {
        id,
        bookingId,
        slotId,
        startsAt,
        status,
        source,
        participants,
        specialInstructions,
        cancelReason,
        priceSnapshotVnd: Number(row.priceSnapshotVnd),
        serviceId: service?.id ?? null,
        serviceName: service?.name ?? 'Dịch vụ riêng',
    };
}
