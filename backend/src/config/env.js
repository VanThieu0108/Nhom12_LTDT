import 'dotenv/config';

const parsePositiveInt = (value, fallback) => {
  const num = Number(value);
  return Number.isInteger(num) && num > 0 ? num : fallback;
};

const parseOptionalPositiveInt = (value) => {
  if (value === undefined || value === null || String(value).trim() === '') return null;
  const num = Number(value);
  return Number.isInteger(num) && num > 0 ? num : null;
};

export const env = {
  NODE_ENV: process.env.NODE_ENV || 'development',
  PORT: parsePositiveInt(process.env.PORT, 3000),
  DATABASE_URL: process.env.DATABASE_URL || '',
  DATABASE_SSL: process.env.DATABASE_SSL,
  JWT_SECRET: process.env.JWT_SECRET || '',
  JWT_ISSUER: process.env.JWT_ISSUER || 'kids-english-adventure',
  JWT_AUDIENCE: process.env.JWT_AUDIENCE || 'kids-english-mobile',
  JWT_TTL: process.env.JWT_TTL || '7d',
  ADMIN_USERNAME: process.env.ADMIN_USERNAME || '',
  ADMIN_PASSWORD: process.env.ADMIN_PASSWORD || '',
  CORS_ORIGINS: process.env.CORS_ORIGINS || '*',
  STAMINA_MAX: parsePositiveInt(process.env.STAMINA_MAX, 5),
  STAMINA_REGEN_SECONDS: parsePositiveInt(process.env.STAMINA_REGEN_SECONDS, 1800),
  INCUBATION_SECONDS_OVERRIDE: parseOptionalPositiveInt(process.env.INCUBATION_SECONDS)
};

export const corsOrigins = env.CORS_ORIGINS
  .split(',')
  .map((item) => item.trim())
  .filter(Boolean);

export function validateEnv() {
  if (!env.DATABASE_URL) {
    throw new Error('Missing required environment variable: DATABASE_URL');
  }
  if (!env.JWT_SECRET) {
    throw new Error('Missing required environment variable: JWT_SECRET');
  }
}
