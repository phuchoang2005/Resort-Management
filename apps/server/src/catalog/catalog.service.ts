import {
    ConflictException,
    Injectable,
    NotFoundException,
} from '@nestjs/common';
import { hash } from 'bcryptjs';
import { Prisma, RoomStatus, type Service } from '@prisma/client';
import { PrismaService } from '../prisma/prisma.service.js';
import { emailConflict, validationError } from '../auth/auth.errors.js';
import { offsetTime } from '../request-input.js';

const errorBody = (code: string, message: string) => ({
    error: { code, message, details: {} },
});
const uuid = /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i;
type Data = Record<string, unknown>;
function fields(input: unknown, allowed: string[], required: string[]): Data {
    if (!input || typeof input !== 'object' || Array.isArray(input))
        throw validationError();
    const data = input as Data;
    if (
        !Object.keys(data).length ||
        Object.keys(data).some((key) => !allowed.includes(key)) ||
        required.some((key) => !(key in data))
    )
        throw validationError();
    return data;
}
function string(value: unknown): string {
    if (typeof value !== 'string' || !value.trim()) throw validationError();
    return value.trim();
}
function positive(value: unknown): number {
    if (typeof value !== 'number' || !Number.isSafeInteger(value) || value <= 0)
        throw validationError();
    return value;
}
function boolean(value: unknown): boolean {
    if (typeof value !== 'boolean') throw validationError();
    return value;
}
function id(value: unknown): string {
    if (typeof value !== 'string' || !uuid.test(value)) throw validationError();
    return value;
}
function roomTypeData(
    input: unknown,
    create: boolean,
): Prisma.RoomTypeUncheckedCreateInput {
    const names = [
        'name',
        'description',
        'capacity',
        'nightlyPriceVnd',
        'active',
    ];
    const data = fields(input, names, create ? names : []);
    const result: Data = {};
    if ('name' in data) result.name = string(data.name);
    if ('description' in data)
        result.description =
            data.description === null ? null : string(data.description);
    if ('capacity' in data) result.capacity = positive(data.capacity);
    if ('nightlyPriceVnd' in data)
        result.nightlyPriceVnd = BigInt(positive(data.nightlyPriceVnd));
    if ('active' in data) result.active = boolean(data.active);
    return result as Prisma.RoomTypeUncheckedCreateInput;
}
function roomData(
    input: unknown,
    create: boolean,
): Prisma.RoomUncheckedCreateInput {
    const names = ['number', 'roomTypeId', 'status', 'active'];
    const data = fields(input, names, create ? names : []);
    const result: Data = {};
    if ('number' in data) result.number = string(data.number);
    if ('roomTypeId' in data) result.roomTypeId = id(data.roomTypeId);
    if ('status' in data) {
        if (!Object.values(RoomStatus).includes(data.status as RoomStatus))
            throw validationError();
        result.status = data.status;
    }
    if ('active' in data) result.active = boolean(data.active);
    return result as Prisma.RoomUncheckedCreateInput;
}
const roomTypeJson = (value: { nightlyPriceVnd: bigint }) => ({
    ...value,
    nightlyPriceVnd: Number(value.nightlyPriceVnd),
});

const serviceJson = (row: Service) => ({
    ...row,
    priceVnd: Number(row.priceVnd),
});
const staffSelect = { id: true, fullName: true, email: true, active: true };

function count(value: unknown) {
    const n = positive(value);
    if (n > 2147483647) throw validationError();
    return n;
}

function serviceData(input: unknown, create: boolean) {
    const required = [
        'name',
        'description',
        'priceVnd',
        'active',
        'category',
        'maxParticipants',
    ];
    const data = fields(
        input,
        [...required, 'meetingPlaceId'],
        create ? required : [],
    );
    const result: Partial<Prisma.ServiceUncheckedCreateInput> = {};
    if ('name' in data) result.name = string(data.name);
    if ('description' in data)
        result.description =
            data.description === null ? null : string(data.description);
    if ('priceVnd' in data) result.priceVnd = BigInt(positive(data.priceVnd));
    if ('active' in data) result.active = boolean(data.active);
    if ('category' in data) {
        if (data.category !== 'STANDARD' && data.category !== 'EXPERIENCE')
            throw validationError();
        result.category = data.category;
    }
    if ('meetingPlaceId' in data)
        result.meetingPlaceId =
            data.meetingPlaceId === null ? null : id(data.meetingPlaceId);
    if ('maxParticipants' in data)
        result.maxParticipants = count(data.maxParticipants);
    return result;
}

function slotData(input: unknown, create: boolean) {
    const names = ['serviceId', 'startsAt', 'capacity', 'active'];
    const data = fields(input, names, create ? names : []);
    const result: Partial<Prisma.ServiceSlotUncheckedCreateInput> = {};
    if ('serviceId' in data) result.serviceId = id(data.serviceId);
    if ('capacity' in data) result.capacity = count(data.capacity);
    if ('active' in data) result.active = boolean(data.active);
    if ('startsAt' in data) {
        result.startsAt = offsetTime(data.startsAt);
    }
    return result;
}

function writeError(error: unknown): never {
    if (error instanceof Prisma.PrismaClientKnownRequestError) {
        if (error.code === 'P2025')
            throw new NotFoundException(
                errorBody('NOT_FOUND', 'Không tìm thấy bản ghi'),
            );
        if (error.code === 'P2003') throw validationError();
        if (error.code === 'P2002')
            throw new ConflictException(
                errorBody('INVALID_STATE', 'Khung giờ đã tồn tại'),
            );
    }
    throw error;
}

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

    async staff() {
        const items = await this.prisma.user.findMany({
            where: { role: 'STAFF' },
            select: staffSelect,
            orderBy: [{ fullName: 'asc' }, { id: 'asc' }],
        });
        return { items };
    }

    async createStaff(input: unknown) {
        const names = ['fullName', 'email', 'initialPassword', 'active'];
        const data = fields(input, names, names);
        const fullName = string(data.fullName);
        const email = string(data.email).toLowerCase();
        const active = boolean(data.active);
        const password = data.initialPassword;
        if (
            fullName.length > 100 ||
            email.length > 254 ||
            !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email) ||
            typeof password !== 'string' ||
            password.length < 8 ||
            Buffer.byteLength(password) > 72
        )
            throw validationError();
        try {
            return await this.prisma.user.create({
                data: {
                    fullName,
                    email,
                    active,
                    role: 'STAFF',
                    passwordHash: await hash(password, 12),
                },
                select: staffSelect,
            });
        } catch (error) {
            if (
                error instanceof Prisma.PrismaClientKnownRequestError &&
                error.code === 'P2002'
            )
                throw emailConflict();
            throw error;
        }
    }

    async updateStaff(rawId: string, input: unknown) {
        const where = { id: id(rawId), role: 'STAFF' as const };
        const data = fields(input, ['fullName', 'active'], []);
        const fullName = 'fullName' in data ? string(data.fullName) : undefined;
        if (fullName && fullName.length > 100) throw validationError();
        const active = 'active' in data ? boolean(data.active) : undefined;
        try {
            return await this.prisma.user.update({
                where,
                data: { fullName, active },
                select: staffSelect,
            });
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
