import {
    Body,
    Controller,
    Delete,
    HttpCode,
    Param,
    Put,
    Req,
    UseGuards,
} from '@nestjs/common';
import {
    ApiBadRequestResponse,
    ApiBearerAuth,
    ApiBody,
    ApiConflictResponse,
    ApiNoContentResponse,
    ApiProperty,
    ApiServiceUnavailableResponse,
    ApiTags,
    ApiUnauthorizedResponse,
} from '@nestjs/swagger';
import { AuthGuard, type AuthenticatedRequest } from '../auth/auth.guard.js';
import { PushService } from './push.service.js';

class PushEndpointDto {
    @ApiProperty({
        format: 'uri',
        example: 'https://push.resort.example/upDemoTopic',
    })
    endpoint!: string;
}

@ApiTags('push devices')
@ApiBearerAuth()
@ApiUnauthorizedResponse({ description: 'UNAUTHENTICATED' })
@ApiBadRequestResponse({ description: 'VALIDATION_ERROR' })
@UseGuards(AuthGuard)
@Controller('me/push-devices/:installationId')
export class PushController {
    constructor(private readonly push: PushService) {}

    @Put()
    @HttpCode(204)
    @ApiBody({ type: PushEndpointDto })
    @ApiNoContentResponse()
    @ApiConflictResponse({ description: 'INVALID_STATE' })
    @ApiServiceUnavailableResponse({ description: 'PUSH_UNAVAILABLE' })
    put(
        @Param('installationId') id: string,
        @Req() request: AuthenticatedRequest,
        @Body() input: unknown,
    ) {
        return this.push.put(id, request.session, input);
    }

    @Delete()
    @HttpCode(204)
    @ApiNoContentResponse()
    delete(
        @Param('installationId') id: string,
        @Req() request: AuthenticatedRequest,
    ) {
        return this.push.delete(id, request.session);
    }
}
