import { withTransaction } from '../config/db.js';
import { env } from '../config/env.js';
import * as userModel from '../models/userModel.js';
import { refreshStamina } from '../services/staminaService.js';
import { HttpError } from '../utils/httpError.js';

export async function me(request, response) {
  const { user, rank } = await withTransaction(async (client) => {
    const existing = await userModel.findPublicUser(client, request.user.id);
    if (!existing) {
      throw new HttpError(404, 'Account not found.', 'user_not_found');
    }
    const refreshed = await refreshStamina(client, request.user.id);
    const rankValue = await userModel.getUserRank(client, request.user.id);
    return {
      user: { ...existing, stamina: refreshed.stamina },
      rank: rankValue
    };
  });

  response.json({
    user: {
      ...userModel.formatPublicUser(user, rank),
      maxStamina: env.STAMINA_MAX,
      createdAt: user.created_at
    }
  });
}
