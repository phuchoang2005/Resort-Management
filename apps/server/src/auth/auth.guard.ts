import {
    CanActivate,
    ExecutionContext,
    Injectable,
    SetMetadata,
} from '@nestjs/common';
import { Reflector } from '@nestjs/core';
import { Role } from '@prisma/client';
import { Request } from 'express';
import { forbidden } from './auth.errors.js';
import type { SafeUser } from './auth.service.js';
import { SessionService } from './session.service.js';
import type { TokenClaims } from './token.service.js';

export type AuthenticatedRequest = Request & {
    user: SafeUser;
    session: TokenClaims;
};
export const Roles = (...roles: Role[]) => SetMetadata('roles', roles);

@Injectable()
export class AuthGuard implements CanActivate {
    constructor(
        private readonly sessions: SessionService,
        private readonly reflector: Reflector,
    ) {}

    async canActivate(context: ExecutionContext): Promise<boolean> {
        const request = context
            .switchToHttp()
            .getRequest<AuthenticatedRequest>();
        const { user, session } = await this.sessions.authenticate(
            request.headers.authorization,
        );
        request.user = user;
        request.session = session;
        const roles = this.reflector.getAllAndOverride<Role[]>('roles', [
            context.getHandler(),
            context.getClass(),
        ]);
        if (roles && !roles.includes(user.role)) throw forbidden();
        return true;
    }
}

export function assertBookingAccess(user: SafeUser, guestId: string): void {
    if (user.role === Role.GUEST && user.id !== guestId) throw forbidden();
    if (user.role === Role.ADMIN) throw forbidden();
}
