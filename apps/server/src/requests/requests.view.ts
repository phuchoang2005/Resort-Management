import type { Prisma } from '@prisma/client';

export const requestFields = {
    id: true,
    bookingId: true,
    roomId: true,
    type: true,
    source: true,
    description: true,
    status: true,
    assignedTo: true,
    resolutionNote: true,
    declineReason: true,
    createdAt: true,
    updatedAt: true,
    transfer: {
        select: {
            fromPlaceId: true,
            toPlaceId: true,
            requestedAt: true,
            passengers: true,
            luggageNote: true,
        },
    },
    history: {
        orderBy: [{ changedAt: 'asc' }, { toStatus: 'asc' }],
        select: {
            id: true,
            fromStatus: true,
            toStatus: true,
            actorId: true,
            changedAt: true,
        },
    },
} satisfies Prisma.SupportRequestSelect;

export const staffFields = {
    ...requestFields,
    transfer: {
        select: {
            ...requestFields.transfer.select,
            fromPlace: { select: { name: true } },
            toPlace: { select: { name: true } },
        },
    },
    booking: { select: { guest: { select: { fullName: true } } } },
    room: { select: { number: true } },
    assignee: { select: { fullName: true } },
} satisfies Prisma.SupportRequestSelect;

type StaffRow = Prisma.SupportRequestGetPayload<{ select: typeof staffFields }>;

export function staffResult({
    booking,
    room,
    assignee,
    transfer,
    ...request
}: StaffRow) {
    const trip = transfer ? staffTransfer(transfer) : null;
    return {
        ...request,
        transfer: trip,
        guestName: booking.guest.fullName,
        roomNumber: room.number,
        assignedStaffName: assignee?.fullName ?? null,
    };
}

function staffTransfer({
    fromPlace,
    toPlace,
    ...detail
}: NonNullable<StaffRow['transfer']>) {
    return {
        ...detail,
        fromPlaceName: fromPlace.name,
        toPlaceName: toPlace.name,
    };
}
