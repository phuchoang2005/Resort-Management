import { dates } from './bookings/bookings.input.js';
import { roomTypeData, serviceData } from './catalog/catalog.input.js';
import { requestText } from './requests/requests.input.js';

describe('values PostgreSQL cannot store', () => {
    it('rejects numbers above the integer range', () => {
        const stay = { checkIn: '2099-01-01', checkOut: '2099-01-02' };
        expect(dates({ ...stay, guests: 2_147_483_647 }).nights).toBe(1);
        expect(() => dates({ ...stay, guests: 2_147_483_648 })).toThrow();
        expect(() =>
            roomTypeData({ capacity: 2_147_483_648 }, false),
        ).toThrow();
    });

    it('rejects null characters in text', () => {
        expect(() => serviceData({ name: 'a\0' }, false)).toThrow();
        expect(() => requestText('a\0', 'description', 500, true)).toThrow();
    });
});
