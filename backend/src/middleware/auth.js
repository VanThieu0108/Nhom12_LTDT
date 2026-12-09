import { query } from '../config/db.js';
import { HttpError } from '../utils/httpError.js';
import { verifyAccessToken } from '../utils/jwt.js';

const USER_SELECT = `
  SELECT id, explorer_name, coins, stamina, experience, trophy_points,
         words_learned, streak_days, last_activity_date, perfect_scores, created_at
  FROM users
  WHERE id = $1 AND deleted_at IS NULL
`;

export async function requireAuth(request, _response, next) {
  const authorization = request.get('authorization') ?? '';
  const match = authorization.match(/^Bearer\s+(.+)$/i);
  if (!match) {
    next(new HttpError(401, 'Authentication required.', 'unauthorized'));
    return;
  }

  let payload;
  try {
    payload = verifyAccessToken(match[1]);
  } catch {
    next(new HttpError(401, 'Invalid or expired token.', 'unauthorized'));
    return;
  }

  try {
    const result = await query(USER_SELECT, [payload.sub]);
    if (!result.rowCount) {
      next(new HttpError(401, 'Account is unavailable.', 'unauthorized'));
      return;
    }
    request.user = result.rows[0];
    next();
  } catch (error) {
    next(error);
  }
}

export async function optionalAuth(request, _response, next) {
  const authorization = request.get('authorization') ?? '';
  const match = authorization.match(/^Bearer\s+(.+)$/i);
  if (!match) {
    next();
    return;
  }

  try {
    const payload = verifyAccessToken(match[1]);
    const result = await query(USER_SELECT, [payload.sub]);
    if (result.rowCount) {
      request.user = result.rows[0];
    }
  } catch {
    // Ignore invalid optional token for public endpoints like leaderboard.
  }
  next();
}
