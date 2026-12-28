import { ApiProperty } from '@nestjs/swagger';
import { Role } from '@prisma/client';

export class RegisterDto {
    @ApiProperty() email: string;
    @ApiProperty({ minLength: 8 }) password: string;
    @ApiProperty() fullName: string;
}

export class LoginDto {
    @ApiProperty() email: string;
    @ApiProperty() password: string;
}

export class AuthUserDto {
    @ApiProperty({ format: 'uuid' }) id: string;
    @ApiProperty({ enum: Role }) role: Role;
    @ApiProperty() fullName: string;
}

export class LoginResponseDto {
    @ApiProperty() accessToken: string;
    @ApiProperty({ type: AuthUserDto }) user: AuthUserDto;
}
