import { HttpError } from './httpError.js';

const UUID_REGEX = /^[0-9a-f]{8}-[0-9a-f]{4}-[1-8][0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$/i;

export function validationError(message, details) {
  return new HttpError(400, message, 'validation_error', details);
}

export function isUuid(value) {
  return typeof value === 'string' && UUID_REGEX.test(value);
}

export function parseIntInRange(value, { min, max, fallback, field }) {
  if (value === undefined || value === null || value === '') {
    if (fallback !== undefined) return fallback;
    throw validationError(`${field} is required.`);
  }
  const num = Number(value);
  if (!Number.isInteger(num) || num < min || num > max) {
    throw validationError(`${field} must be an integer between ${min} and ${max}.`);
  }
  return num;
}

export function isPlainObject(value) {
  return Boolean(value) && typeof value === 'object' && !Array.isArray(value);
}
