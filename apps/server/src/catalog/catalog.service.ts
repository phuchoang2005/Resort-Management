import {
    ConflictException,
    Injectable,
    NotFoundException,
} from '@nestjs/common';
import { Prisma, RoomStatus } from '@prisma/client';
import { PrismaService } from '../prisma/prisma.service.js';
import { validationError } from '../auth/auth.errors.js';
import {
    fields,
    id,
    roomData,
    roomTypeData,
    serviceData,
    slotData,
} from './catalog.input.js';
import { errorBody, writeError } from './catalog.rules.js';
import { roomTypeJson, serviceJson } from './catalog.view.js';

export async function slotUsage(tx: Prisma.TransactionClient, ids: string[]) {
    const totals = await tx.serviceBooking.groupBy({
        by: ['slotId'],
        where: { slotId: { in: ids }, status: { in: ['BOOKED', 'DONE'] } },
        _sum: { participants: true },
    });
    return new Map(
        totals.map((row) => [row.slotId!, row._sum.participants ?? 0]),
    );
}

@Injectable()
export class CatalogService {
    constructor(private readonly prisma: PrismaService) {}
    async roomTypes(activeOnly: boolean) {
        const rows = await this.prisma.roomType.findMany({
            where: activeOnly ? { active: true } : {},
            orderBy: { name: 'asc' },
        });
        return { items: rows.map(roomTypeJson) };
    }
    async services(activeOnly = true) {
        const rows = await this.prisma.service.findMany({
            where: activeOnly ? { active: true } : {},
            orderBy: { name: 'asc' },
        });
        return { items: rows.map(serviceJson) };
    }
    async places(category: unknown) {
        if (
            category !== undefined &&
            (typeof category !== 'string' ||
                !/^[A-Z][A-Z0-9_]*$/.test(category))
        ) {
            throw validationError();
        }
        const items = await this.prisma.resortPlace.findMany({
            where: { active: true, category },
            orderBy: [{ name: 'asc' }, { id: 'asc' }],
        });
        return { items };
    }
    async rooms() {
        return {
            items: await this.prisma.room.findMany({
                orderBy: { number: 'asc' },
            }),
        };
    }
    async createRoomType(input: unknown) {
        return roomTypeJson(
            await this.prisma.roomType.create({
                data: roomTypeData(input, true),
            }),
        );
    }
    async updateRoomType(rawId: string, input: unknown) {
        id(rawId);
        const data = roomTypeData(input, false);
        if (!(await this.prisma.roomType.findUnique({ where: { id: rawId } })))
            throw new NotFoundException(
                errorBody('NOT_FOUND', 'Không tìm thấy loại phòng'),
            );
        return roomTypeJson(
            await this.prisma.roomType.update({ where: { id: rawId }, data }),
        );
    }
    async createRoom(input: unknown) {
        const data = roomData(input, true);
        if (
            !(await this.prisma.roomType.findUnique({
                where: { id: data.roomTypeId },
            }))
        )
            throw validationError();
        try {
            return await this.prisma.room.create({ data });
        } catch (error) {
            if (
                error instanceof Prisma.PrismaClientKnownRequestError &&
                error.code === 'P2002'
            )
                throw new ConflictException(
                    errorBody('INVALID_STATE', 'Số phòng đã tồn tại'),
                );
            throw error;
        }
    }
    async updateRoom(rawId: string, input: unknown) {
        id(rawId);
        const data = roomData(input, false);
        const current = await this.prisma.room.findUnique({
            where: { id: rawId },
        });
        if (!current)
            throw new NotFoundException(
                errorBody('NOT_FOUND', 'Không tìm thấy phòng'),
            );
        if (
            data.roomTypeId &&
            !(await this.prisma.roomType.findUnique({
                where: { id: data.roomTypeId },
            }))
        )
            throw validationError();
        if (
            data.status === RoomStatus.MAINTENANCE &&
            (current.status === RoomStatus.OCCUPIED ||
                current.status === RoomStatus.DIRTY)
        )
            throw new ConflictException(
                errorBody(
                    'INVALID_STATE',
                    'Không thể bảo trì phòng đang sử dụng hoặc chưa dọn',
                ),
            );
        if (
            data.status &&
            data.status !== current.status &&
            !(
                (current.status === RoomStatus.AVAILABLE &&
                    data.status === RoomStatus.MAINTENANCE) ||
                (current.status === RoomStatus.MAINTENANCE &&
                    data.status === RoomStatus.AVAILABLE)
            )
        )
            throw new ConflictException(
                errorBody(
                    'INVALID_STATE',
                    'Chuyển trạng thái phòng không hợp lệ',
                ),
            );
        try {
            return await this.prisma.room.update({
                where: {
                    id: rawId,
                    ...(data.status && { status: current.status }),
                },
                data,
            });
        } catch (error) {
            if (
                error instanceof Prisma.PrismaClientKnownRequestError &&
                error.code === 'P2002'
            ) {
                throw new ConflictException(
                    errorBody('INVALID_STATE', 'Số phòng đã tồn tại'),
                );
            }
            if (
                error instanceof Prisma.PrismaClientKnownRequestError &&
                error.code === 'P2025'
            ) {
                throw new ConflictException(
                    errorBody('INVALID_STATE', 'Trạng thái phòng đã thay đổi'),
                );
            }
            throw error;
        }
    }

    async updateRoomStatus(rawId: string, input: unknown) {
        const { status } = fields(input, ['status'], ['status']);
        if (
            status !== RoomStatus.AVAILABLE &&
            status !== RoomStatus.MAINTENANCE
        )
            throw validationError();
        return this.updateRoom(rawId, { status });
    }

    async createService(input: unknown) {
        const data = serviceData(
            input,
            true,
        ) as Prisma.ServiceUncheckedCreateInput;
        try {
            return serviceJson(await this.prisma.service.create({ data }));
        } catch (error) {
            writeError(error);
        }
    }

    async updateService(rawId: string, input: unknown) {
        const where = { id: id(rawId) };
        const data = serviceData(input, false);
        try {
            return serviceJson(
                await this.prisma.service.update({ where, data }),
            );
        } catch (error) {
            writeError(error);
        }
    }

    async serviceSlots() {
        return this.prisma.$transaction(
            async (tx) => {
                const items = await tx.serviceSlot.findMany({
                    orderBy: [{ startsAt: 'asc' }, { id: 'asc' }],
                });
                if (!items.length) return { items: [] };
                const usage = await slotUsage(
                    tx,
                    items.map((row) => row.id),
                );
                return {
                    items: items.map((row) => ({
                        ...row,
                        remaining: row.capacity - (usage.get(row.id) ?? 0),
                    })),
                };
            },
            { isolationLevel: Prisma.TransactionIsolationLevel.RepeatableRead },
        );
    }

    async createServiceSlot(input: unknown) {
        const data = slotData(
            input,
            true,
        ) as Prisma.ServiceSlotUncheckedCreateInput;
        try {
            const row = await this.prisma.serviceSlot.create({ data });
            return { ...row, remaining: row.capacity };
        } catch (error) {
            writeError(error);
        }
    }

    async updateServiceSlot(rawId: string, input: unknown) {
        const slotId = id(rawId).toLowerCase();
        const data = slotData(input, false);
        try {
            return await this.prisma.$transaction(async (tx) => {
                const rows = await tx.$queryRaw<
                    { capacity: number }[]
                >`SELECT capacity FROM service_slots WHERE id = ${slotId}::uuid FOR UPDATE`;
                if (!rows.length)
                    throw new NotFoundException(
                        errorBody('NOT_FOUND', 'Không tìm thấy khung giờ'),
                    );
                const used = (await slotUsage(tx, [slotId])).get(slotId) ?? 0;
                if ((data.capacity ?? rows[0].capacity) < used) {
                    throw new ConflictException(
                        errorBody(
                            'INVALID_STATE',
                            'Sức chứa thấp hơn số chỗ đã dùng',
                        ),
                    );
                }
                const row = await tx.serviceSlot.update({
                    where: { id: slotId },
                    data,
                });
                return { ...row, remaining: row.capacity - used };
            });
        } catch (error) {
            writeError(error);
        }
    }
}
