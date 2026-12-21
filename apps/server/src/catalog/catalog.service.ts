import { ConflictException, Injectable, NotFoundException } from '@nestjs/common';
import { Prisma, RoomStatus } from '@prisma/client';
import { PrismaService } from '../prisma/prisma.service.js';
import { validationError } from '../auth/auth.errors.js';

const errorBody = (code: string, message: string) => ({ error: { code, message, details: {} } });
const uuid = /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i;
type Data = Record<string, unknown>;
function fields(input: unknown, allowed: string[], required: string[]): Data {
  if (!input || typeof input !== 'object' || Array.isArray(input)) throw validationError();
  const data = input as Data;
  if (!Object.keys(data).length || Object.keys(data).some((key) => !allowed.includes(key)) || required.some((key) => !(key in data))) throw validationError();
  return data;
}
function string(value: unknown): string {
  if (typeof value !== 'string' || !value.trim()) throw validationError();
  return value.trim();
}
function positive(value: unknown): number {
  if (typeof value !== 'number' || !Number.isSafeInteger(value) || value <= 0) throw validationError();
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
function roomTypeData(input: unknown, create: boolean): Prisma.RoomTypeUncheckedCreateInput {
  const names = ['name', 'description', 'capacity', 'nightlyPriceVnd', 'active'];
  const data = fields(input, names, create ? names : []);
  const result: Data = {};
  if ('name' in data) result.name = string(data.name);
  if ('description' in data) result.description = data.description === null ? null : string(data.description);
  if ('capacity' in data) result.capacity = positive(data.capacity);
  if ('nightlyPriceVnd' in data) result.nightlyPriceVnd = BigInt(positive(data.nightlyPriceVnd));
  if ('active' in data) result.active = boolean(data.active);
  return result as Prisma.RoomTypeUncheckedCreateInput;
}
function roomData(input: unknown, create: boolean): Prisma.RoomUncheckedCreateInput {
  const names = ['number', 'roomTypeId', 'status', 'active'];
  const data = fields(input, names, create ? names : []);
  const result: Data = {};
  if ('number' in data) result.number = string(data.number);
  if ('roomTypeId' in data) result.roomTypeId = id(data.roomTypeId);
  if ('status' in data) {
    if (!Object.values(RoomStatus).includes(data.status as RoomStatus)) throw validationError();
    result.status = data.status;
  }
  if ('active' in data) result.active = boolean(data.active);
  return result as Prisma.RoomUncheckedCreateInput;
}
const roomTypeJson = (value: { nightlyPriceVnd: bigint }) => ({ ...value, nightlyPriceVnd: Number(value.nightlyPriceVnd) });

@Injectable()
export class CatalogService {
  constructor(private readonly prisma: PrismaService) {}
  async roomTypes(activeOnly: boolean) {
    const rows = await this.prisma.roomType.findMany({ where: activeOnly ? { active: true } : {}, orderBy: { name: 'asc' } });
    return { items: rows.map(roomTypeJson) };
  }
  async services() {
    const rows = await this.prisma.service.findMany({ where: { active: true }, orderBy: { name: 'asc' } });
    return { items: rows.map((row) => ({ ...row, priceVnd: Number(row.priceVnd) })) };
  }
  async places(category: unknown) {
    if (category !== undefined && (typeof category !== 'string' || !/^[A-Z][A-Z0-9_]*$/.test(category))) {
      throw validationError();
    }
    const items = await this.prisma.resortPlace.findMany({
      where: { active: true, category },
      orderBy: [{ name: 'asc' }, { id: 'asc' }],
    });
    return { items };
  }
  async rooms() { return { items: await this.prisma.room.findMany({ orderBy: { number: 'asc' } }) }; }
  async createRoomType(input: unknown) { return roomTypeJson(await this.prisma.roomType.create({ data: roomTypeData(input, true) })); }
  async updateRoomType(rawId: string, input: unknown) {
    id(rawId);
    const data = roomTypeData(input, false);
    if (!await this.prisma.roomType.findUnique({ where: { id: rawId } })) throw new NotFoundException(errorBody('NOT_FOUND', 'Không tìm thấy loại phòng'));
    return roomTypeJson(await this.prisma.roomType.update({ where: { id: rawId }, data }));
  }
  async createRoom(input: unknown) {
    const data = roomData(input, true);
    if (!await this.prisma.roomType.findUnique({ where: { id: data.roomTypeId } })) throw validationError();
    try { return await this.prisma.room.create({ data }); }
    catch (error) { if (error instanceof Prisma.PrismaClientKnownRequestError && error.code === 'P2002') throw new ConflictException(errorBody('INVALID_STATE', 'Số phòng đã tồn tại')); throw error; }
  }
  async updateRoom(rawId: string, input: unknown) {
    id(rawId);
    const data = roomData(input, false);
    const current = await this.prisma.room.findUnique({ where: { id: rawId } });
    if (!current) throw new NotFoundException(errorBody('NOT_FOUND', 'Không tìm thấy phòng'));
    if (data.roomTypeId && !await this.prisma.roomType.findUnique({ where: { id: data.roomTypeId } })) throw validationError();
    if (data.status === RoomStatus.MAINTENANCE && (current.status === RoomStatus.OCCUPIED || current.status === RoomStatus.DIRTY)) throw new ConflictException(errorBody('INVALID_STATE', 'Không thể bảo trì phòng đang sử dụng hoặc chưa dọn'));
    if (data.status && data.status !== current.status && !((current.status === RoomStatus.AVAILABLE && data.status === RoomStatus.MAINTENANCE) || (current.status === RoomStatus.MAINTENANCE && data.status === RoomStatus.AVAILABLE))) throw new ConflictException(errorBody('INVALID_STATE', 'Chuyển trạng thái phòng không hợp lệ'));
    try {
      return await this.prisma.room.update({
        where: { id: rawId, ...(data.status && { status: current.status }) },
        data,
      });
    } catch (error) {
      if (error instanceof Prisma.PrismaClientKnownRequestError && error.code === 'P2002') {
        throw new ConflictException(errorBody('INVALID_STATE', 'Số phòng đã tồn tại'));
      }
      if (error instanceof Prisma.PrismaClientKnownRequestError && error.code === 'P2025') {
        throw new ConflictException(errorBody('INVALID_STATE', 'Trạng thái phòng đã thay đổi'));
      }
      throw error;
    }
  }
}
