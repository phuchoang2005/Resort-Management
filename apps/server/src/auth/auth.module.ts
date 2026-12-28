import { Module } from '@nestjs/common';
import { AuthController } from './auth.controller.js';
import { AuthGuard } from './auth.guard.js';
import { AuthService } from './auth.service.js';
import { TokenService } from './token.service.js';
import { SessionService } from './session.service.js';

@Module({
    controllers: [AuthController],
    providers: [AuthService, AuthGuard, TokenService, SessionService],
    exports: [AuthGuard, TokenService, SessionService],
})
export class AuthModule {}
