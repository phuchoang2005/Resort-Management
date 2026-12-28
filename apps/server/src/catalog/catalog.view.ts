import type { Service } from '@prisma/client';

export const roomTypeJson = (value: { nightlyPriceVnd: bigint }) => ({
    ...value,
    nightlyPriceVnd: Number(value.nightlyPriceVnd),
});

export const serviceJson = (row: Service) => ({
    ...row,
    priceVnd: Number(row.priceVnd),
});
export const staffSelect = {
    id: true,
    fullName: true,
    email: true,
    active: true,
};
