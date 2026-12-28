import { Prisma, RoomStatus } from '@prisma/client';
import { CatalogService } from './catalog.service.js';
import { PrismaService } from '../prisma/prisma.service.js';

const typeId = '44444444-4444-4444-8444-444444444444';
const roomId = '55555555-5555-4555-8555-555555555555';

describe('catalog service', () => {
    const type = {
        id: typeId,
        name: 'Deluxe',
        description: null,
        capacity: 2,
        nightlyPriceVnd: 900000n,
        active: true,
    };
    const room = {
        id: roomId,
        number: 'A101',
        roomTypeId: typeId,
        status: RoomStatus.OCCUPIED,
        active: true,
    };
    const prisma = {
        roomType: {
            findMany: vi.fn().mockResolvedValue([type]),
            findUnique: vi.fn().mockResolvedValue(type),
            create: vi.fn().mockResolvedValue(type),
            update: vi.fn().mockResolvedValue(type),
        },
        room: {
            findMany: vi.fn().mockResolvedValue([room]),
            findUnique: vi.fn().mockResolvedValue(room),
            create: vi.fn().mockResolvedValue(room),
            update: vi.fn().mockResolvedValue(room),
        },
        service: { findMany: vi.fn().mockResolvedValue([]) },
    };
    const catalog = new CatalogService(prisma as unknown as PrismaService);

    beforeEach(() => vi.clearAllMocks());

    it('returns public active room types with numeric VND', async () => {
        expect(await catalog.roomTypes(true)).toEqual({
            items: [{ ...type, nightlyPriceVnd: 900000 }],
        });
        expect(prisma.roomType.findMany).toHaveBeenCalledWith({
            where: { active: true },
            orderBy: { name: 'asc' },
        });
    });

    it('validates create and patch payloads before writes', async () => {
        await expect(
            catalog.createRoomType({
                name: 'Bad',
                description: null,
                capacity: 0,
                nightlyPriceVnd: 1,
                active: true,
            }),
        ).rejects.toMatchObject({ status: 400 });
        await expect(
            catalog.createRoomType({
                name: 'Bad',
                description: null,
                capacity: 2,
                nightlyPriceVnd: 1,
                active: true,
                role: 'ADMIN',
            }),
        ).rejects.toMatchObject({ status: 400 });
        expect(prisma.roomType.create).not.toHaveBeenCalled();
        await catalog.updateRoomType(typeId, { nightlyPriceVnd: 1000000 });
        expect(prisma.roomType.update).toHaveBeenCalledWith({
            where: { id: typeId },
            data: { nightlyPriceVnd: 1000000n },
        });
    });

    it('rejects occupied room maintenance and missing records', async () => {
        await expect(
            catalog.updateRoom(roomId, { status: RoomStatus.MAINTENANCE }),
        ).rejects.toMatchObject({ status: 409 });
        expect(prisma.room.update).not.toHaveBeenCalled();
        prisma.room.findUnique.mockResolvedValueOnce(null);
        await expect(
            catalog.updateRoom(roomId, { active: false }),
        ).rejects.toMatchObject({ status: 404 });
    });

    it('rejects a room status update if check-in changed the room since it was read', async () => {
        prisma.room.findUnique.mockResolvedValueOnce({
            ...room,
            status: RoomStatus.AVAILABLE,
        });
        prisma.room.update.mockRejectedValueOnce(
            new Prisma.PrismaClientKnownRequestError('State changed', {
                code: 'P2025',
                clientVersion: 'test',
            }),
        );
        await expect(
            catalog.updateRoom(roomId, { status: RoomStatus.MAINTENANCE }),
        ).rejects.toMatchObject({
            status: 409,
            response: { error: { code: 'INVALID_STATE' } },
        });
        expect(prisma.room.update).toHaveBeenCalledWith({
            where: { id: roomId, status: RoomStatus.AVAILABLE },
            data: { status: RoomStatus.MAINTENANCE },
        });
    });
});
