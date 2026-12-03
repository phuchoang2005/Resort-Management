import { Injectable } from '@nestjs/common';
import { createHmac, timingSafeEqual } from 'node:crypto';
import { unauthenticated } from './auth.errors.js';

const encode = (value: object) => Buffer.from(JSON.stringify(value)).toString('base64url');

@Injectable()
export class TokenService {
  private readonly secret: string;

  constructor() {
    this.secret = process.env.JWT_SECRET ?? '';
    if (Buffer.byteLength(this.secret) < 32) throw new Error('JWT_SECRET must contain at least 32 bytes');
  }

  sign(userId: string, expiresInSeconds = 900): string {
    const header = encode({ alg: 'HS256', typ: 'JWT' });
    const payload = encode({ sub: userId, iat: Math.floor(Date.now() / 1000), exp: Math.floor(Date.now() / 1000) + expiresInSeconds });
    const input = `${header}.${payload}`;
    return `${input}.${createHmac('sha256', this.secret).update(input).digest('base64url')}`;
  }

  verify(token: string): string {
    const parts = token.split('.');
    if (parts.length !== 3) throw unauthenticated();
    const [header, payload, signature] = parts;
    const expected = createHmac('sha256', this.secret).update(`${header}.${payload}`).digest();
    let supplied: Buffer;
    try { supplied = Buffer.from(signature, 'base64url'); } catch { throw unauthenticated(); }
    if (supplied.length !== expected.length || !timingSafeEqual(supplied, expected)) throw unauthenticated();
    try {
      const jwtHeader = JSON.parse(Buffer.from(header, 'base64url').toString());
      const claims = JSON.parse(Buffer.from(payload, 'base64url').toString());
      if (jwtHeader.alg !== 'HS256' || jwtHeader.typ !== 'JWT' || typeof claims.sub !== 'string' ||
          typeof claims.exp !== 'number' || !Number.isInteger(claims.exp) || claims.exp <= Math.floor(Date.now() / 1000)) throw unauthenticated();
      return claims.sub;
    } catch { throw unauthenticated(); }
  }
}
