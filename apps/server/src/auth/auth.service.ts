import { Injectable } from '@nestjs/common';
import { Prisma, Role, User } from '@prisma/client';
import { compare, hash } from 'bcryptjs';
import { PrismaService } from '../prisma/prisma.service.js';
import {
    emailConflict,
    unauthenticated,
    validationError,
} from './auth.errors.js';
import { TokenService } from './token.service.js';

export type SafeUser = { id: string; role: Role; fullName: string };
export const safeUser = (user: User): SafeUser => ({
    id: user.id,
    role: user.role,
    fullName: user.fullName,
});

function fields(body: unknown, names: string[]): Record<string, unknown> {
    if (
        typeof body !== 'object' ||
        body === null ||
        Array.isArray(body) ||
        Object.keys(body).some((key) => !names.includes(key))
    )
        throw validationError();
    return body as Record<string, unknown>;
}

function email(value: unknown): string {
    if (typeof value !== 'string') throw validationError();
    const normalized = value.trim().toLowerCase();
    if (
        normalized.length > 254 ||
        normalized.includes('\0') ||
        !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(normalized)
    )
        throw validationError();
    return normalized;
}

@Injectable()
export class AuthService {
    constructor(
        private readonly prisma: PrismaService,
        private readonly tokens: TokenService,
    ) {}

    async register(input: unknown): Promise<SafeUser> {
        const data = fields(input, ['email', 'password', 'fullName']);
        const normalizedEmail = email(data.email);
        if (
            typeof data.password !== 'string' ||
            data.password.length < 8 ||
            data.password.length > 128 ||
            typeof data.fullName !== 'string' ||
            !data.fullName.trim() ||
            data.fullName.includes('\0') ||
            data.fullName.trim().length > 100
        )
            throw validationError();
        try {
            const user = await this.prisma.user.create({
                data: {
                    email: normalizedEmail,
                    passwordHash: await hash(data.password, 12),
                    fullName: data.fullName.trim(),
                    role: Role.GUEST,
                },
            });
            return safeUser(user);
        } catch (error) {
            if (
                error instanceof Prisma.PrismaClientKnownRequestError &&
                error.code === 'P2002'
            )
                throw emailConflict();
            throw error;
        }
    }

    async login(
        input: unknown,
    ): Promise<{ accessToken: string; user: SafeUser }> {
        const data = fields(input, ['email', 'password']);
        const normalizedEmail = email(data.email);
        if (typeof data.password !== 'string' || !data.password)
            throw validationError();
        const user = await this.prisma.user.findUnique({
            where: { email: normalizedEmail },
        });
        if (
            !user ||
            !user.active ||
            !(await compare(data.password, user.passwordHash))
        )
            throw unauthenticated('Email hoặc mật khẩu không đúng');
        return { accessToken: this.tokens.sign(user.id), user: safeUser(user) };
    }
}
