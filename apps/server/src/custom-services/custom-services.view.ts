import type { Prisma } from '@prisma/client';

export const requestFields = {
    id: true,
    bookingId: true,
    serviceId: true,
    description: true,
    preferredAt: true,
    participants: true,
    status: true,
    offerDescription: true,
    offerStartsAt: true,
    offerPriceVnd: true,
    offerExpiresAt: true,
    declineReason: true,
    serviceBookingId: true,
} satisfies Prisma.CustomServiceRequestSelect;

export const staffFields = {
    ...requestFields,
    booking: {
        select: {
            guest: { select: { fullName: true } },
            room: { select: { number: true } },
        },
    },
} satisfies Prisma.CustomServiceRequestSelect;

type Row = Prisma.CustomServiceRequestGetPayload<{
    select: typeof requestFields;
}>;
type StaffRow = Prisma.CustomServiceRequestGetPayload<{
    select: typeof staffFields;
}>;

export function view({
    offerDescription,
    offerStartsAt,
    offerPriceVnd,
    offerExpiresAt,
    ...row
}: Row) {
    const offer =
        offerDescription === null
            ? null
            : {
                  description: offerDescription,
                  startsAt: offerStartsAt,
                  priceVnd: Number(offerPriceVnd),
                  expiresAt: offerExpiresAt,
              };
    return { ...row, offer };
}

export function staffView({ booking, ...row }: StaffRow) {
    return {
        ...view(row),
        guestName: booking.guest.fullName,
        roomNumber: booking.room.number,
    };
}
