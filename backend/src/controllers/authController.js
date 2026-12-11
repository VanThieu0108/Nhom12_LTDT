import bcrypt from 'bcryptjs';
import { withTransaction } from '../config/db.js';
import * as userModel from '../models/userModel.js';
import { HttpError } from '../utils/httpError.js';
import { signAccessToken } from '../utils/jwt.js';
import { validationError } from '../utils/validation.js';
import { me as getUserProfile } from './userController.js';

const EXPLORER_NAME_REGEX = /^[\p{L}\p{N} _-]+$/u;
const PIN_REGEX = /^\d{4,12}$/;
const DUMMY_PIN_HASH = bcrypt.hashSync('not-a-real-explorer-pin', 10);

function validateRegisterBody(body) {
  const explorerName = typeof body?.explorerName === 'string' ? body.explorerName.trim() : '';
  const pin = typeof body?.pin === 'string' ? body.pin : '';
  if (explorerName.length < 2 || explorerName.length > 32 || !EXPLORER_NAME_REGEX.test(explorerName)) {
    throw validationError('Explorer name must be 2 to 32 valid characters.');
  }
  if (!PIN_REGEX.test(pin)) {
    throw validationError('PIN must contain 4 to 12 digits.');
  }
  return { explorerName, pin };
}

function validateLoginBody(body) {
  const explorerName = typeof body?.explorerName === 'string' ? body.explorerName.trim() : '';
  const pin = typeof body?.pin === 'string' ? body.pin : '';
  if (explorerName.length < 1 || explorerName.length > 32) {
    throw validationError('Explorer name is required.');
  }
  if (!PIN_REGEX.test(pin)) {
    throw validationError('PIN must contain 4 to 12 digits.');
  }
  return { explorerName, pin };
}

export async function register(request, response) {
  const { explorerName, pin } = validateRegisterBody(request.body);
  const normalizedName = explorerName.toLocaleLowerCase('en-US');
  const pinHash = await bcrypt.hash(pin, 12);

  const user = await withTransaction((client) =>
    userModel.createUser(client, { explorerName, normalizedName, pinHash })
  );

  const accessToken = signAccessToken(user);
  response.status(201).json({
    user: userModel.formatPublicUser(user),
    accessToken,
    tokenType: 'Bearer'
  });
}

export async function login(request, response) {
  const { explorerName, pin } = validateLoginBody(request.body);
  const user = await userModel.findByName(null, explorerName.toLocaleLowerCase('en-US'));
  const validPin = await bcrypt.compare(pin, user?.pin_hash ?? DUMMY_PIN_HASH);

  if (!user || !validPin) {
    throw new HttpError(401, 'Explorer name or PIN is incorrect.', 'invalid_credentials');
  }

  if (user.is_locked) {
    throw new HttpError(
      403,
      'Tài khoản của bạn đã bị khóa. Vui lòng liên hệ với Admin để được hỗ trợ.',
      'ACCOUNT_LOCKED'
    );
  }

  const accessToken = signAccessToken(user);
  response.json({
    user: userModel.formatPublicUser(user),
    accessToken,
    tokenType: 'Bearer'
  });
}

export async function me(request, response) {
  return getUserProfile(request, response);
}
