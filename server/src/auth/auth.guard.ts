import { CanActivate, ExecutionContext, Injectable, SetMetadata } from '@nestjs/common';
import { Reflector } from '@nestjs/core';
import { Role } from '@prisma/client';
import { Request } from 'express';
import { PrismaService } from '../prisma/prisma.service.js';
import { forbidden, unauthenticated } from './auth.errors.js';
import { safeUser, SafeUser } from './auth.service.js';
import { TokenService } from './token.service.js';

export type AuthenticatedRequest = Request & { user: SafeUser };
export const Roles = (...roles: Role[]) => SetMetadata('roles', roles);

@Injectable()
export class AuthGuard implements CanActivate {
  constructor(private readonly prisma: PrismaService, private readonly tokens: TokenService, private readonly reflector: Reflector) {}

  async canActivate(context: ExecutionContext): Promise<boolean> {
    const request = context.switchToHttp().getRequest<AuthenticatedRequest>();
    const match = /^Bearer ([^\s]+)$/i.exec(request.headers.authorization ?? '');
    if (!match) throw unauthenticated();
    const user = await this.prisma.user.findUnique({ where: { id: this.tokens.verify(match[1]) } });
    if (!user || !user.active) throw unauthenticated();
    request.user = safeUser(user);
    const roles = this.reflector.getAllAndOverride<Role[]>('roles', [context.getHandler(), context.getClass()]);
    if (roles && !roles.includes(user.role)) throw forbidden();
    return true;
  }
}

export function assertBookingAccess(user: SafeUser, guestId: string): void {
  if (user.role === Role.GUEST && user.id !== guestId) throw forbidden();
  if (user.role === Role.ADMIN) throw forbidden();
}
