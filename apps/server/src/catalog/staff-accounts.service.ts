import { Injectable } from '@nestjs/common';
import { Prisma } from '@prisma/client';
import { hash } from 'bcryptjs';
import { emailConflict, validationError } from '../auth/auth.errors.js';
import { PrismaService } from '../prisma/prisma.service.js';
import { boolean, fields, id, string } from './catalog.input.js';
import { writeError } from './catalog.rules.js';
import { staffSelect } from './catalog.view.js';

@Injectable()
export class StaffAccountsService {
    constructor(private readonly prisma: PrismaService) {}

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
}
