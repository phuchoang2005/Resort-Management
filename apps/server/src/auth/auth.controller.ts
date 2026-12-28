import {
    Body,
    Controller,
    Get,
    HttpCode,
    Post,
    Req,
    UseGuards,
} from '@nestjs/common';
import {
    ApiBearerAuth,
    ApiBody,
    ApiNoContentResponse,
    ApiOkResponse,
    ApiCreatedResponse,
    ApiTags,
    ApiUnauthorizedResponse,
} from '@nestjs/swagger';
import { AuthGuard } from './auth.guard.js';
import type { AuthenticatedRequest } from './auth.guard.js';
import {
    AuthUserDto,
    LoginDto,
    LoginResponseDto,
    RegisterDto,
} from './auth.dto.js';
import { AuthService } from './auth.service.js';
import { SessionService } from './session.service.js';

@ApiTags('auth')
@Controller('auth')
export class AuthController {
    constructor(
        private readonly auth: AuthService,
        private readonly sessions: SessionService,
    ) {}

    @Post('register')
    @ApiBody({ type: RegisterDto })
    @ApiCreatedResponse({ type: AuthUserDto })
    register(@Body() body: unknown) {
        return this.auth.register(body);
    }

    @Post('login')
    @HttpCode(200)
    @ApiBody({ type: LoginDto })
    @ApiOkResponse({ type: LoginResponseDto })
    login(@Body() body: unknown) {
        return this.auth.login(body);
    }

    @Get('me')
    @UseGuards(AuthGuard)
    @ApiBearerAuth()
    @ApiOkResponse({ type: AuthUserDto })
    me(@Req() request: AuthenticatedRequest) {
        return request.user;
    }

    @Post('logout')
    @HttpCode(204)
    @UseGuards(AuthGuard)
    @ApiBearerAuth()
    @ApiNoContentResponse()
    @ApiUnauthorizedResponse({ description: 'UNAUTHENTICATED' })
    logout(@Req() request: AuthenticatedRequest) {
        return this.sessions.logout(request.session);
    }
}
