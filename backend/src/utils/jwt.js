import jwt from 'jsonwebtoken';
import { env } from '../config/env.js';

function getJwtSecret() {
  if (!env.JWT_SECRET) {
    throw new Error('JWT_SECRET environment variable is not configured.');
  }
  return env.JWT_SECRET;
}

export function signAccessToken(user) {
  return jwt.sign(
    {
      sub: user.id,
      name: user.explorer_name ?? user.explorerName
    },
    getJwtSecret(),
    {
      algorithm: 'HS256',
      expiresIn: env.JWT_TTL,
      issuer: env.JWT_ISSUER,
      audience: env.JWT_AUDIENCE
    }
  );
}

export function signAdminToken(username) {
  return jwt.sign(
    {
      sub: username,
      role: 'admin'
    },
    getJwtSecret(),
    {
      algorithm: 'HS256',
      expiresIn: env.JWT_TTL,
      issuer: env.JWT_ISSUER,
      audience: env.JWT_AUDIENCE
    }
  );
}

export function verifyAccessToken(token) {
  const payload = jwt.verify(token, getJwtSecret(), {
    algorithms: ['HS256'],
    issuer: env.JWT_ISSUER,
    audience: env.JWT_AUDIENCE
  });
  if (!payload || typeof payload !== 'object' || !payload.sub) {
    throw new Error('Token subject is missing');
  }
  return payload;
}
