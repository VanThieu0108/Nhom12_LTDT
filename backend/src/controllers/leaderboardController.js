import { query } from '../config/db.js';
import { HttpError } from '../utils/httpError.js';
import { parseIntInRange } from '../utils/validation.js';

const CATEGORY_CONFIG = {
  streak: {
    valueExpr: 'COALESCE(u.streak_days, 0)::int',
    joinClause: '',
    groupByClause: ''
  },
  xp: {
    valueExpr: 'COALESCE(u.experience, 0)::int',
    joinClause: '',
    groupByClause: ''
  },
  words: {
    valueExpr: 'COALESCE(u.words_learned, 0)::int',
    joinClause: '',
    groupByClause: ''
  }
};

export async function getLeaderboard(request, response) {
  const rawCategory = (request.query.category ?? 'streak').toString().trim().toLowerCase();
  const config = CATEGORY_CONFIG[rawCategory];
  if (!config) {
    throw new HttpError(400, 'Invalid leaderboard category. Must be one of: streak, xp, words.');
  }

  const limit = parseIntInRange(request.query.limit, { min: 1, max: 100, fallback: 10, field: 'limit' });
  const { valueExpr, joinClause, groupByClause } = config;

  try {
    const topRes = await query(
      `SELECT
         u.id AS user_id,
         u.explorer_name,
         ${valueExpr} AS value
       FROM users u
       ${joinClause}
       WHERE u.deleted_at IS NULL AND COALESCE(u.role, 'player') <> 'admin'
       ${groupByClause}
       ORDER BY value DESC, u.experience DESC, u.created_at ASC, u.id ASC
       LIMIT $1`,
      [limit]
    );

    const topUsers = topRes.rows.map((row, index) => ({
      rank: index + 1,
      userId: row.user_id,
      username: row.explorer_name,
      displayName: row.explorer_name,
      avatarUrl: null,
      value: Number(row.value ?? 0)
    }));

    let currentUserRank = null;
    if (request.user?.id) {
      const rankRes = await query(
        `WITH ranked AS (
           SELECT
             u.id AS user_id,
             u.explorer_name,
             ${valueExpr} AS value,
             ROW_NUMBER() OVER (
               ORDER BY ${valueExpr} DESC, u.experience DESC, u.created_at ASC, u.id ASC
             ) AS rank
           FROM users u
           ${joinClause}
           WHERE u.deleted_at IS NULL AND COALESCE(u.role, 'player') <> 'admin'
           ${groupByClause}
         )
         SELECT user_id, explorer_name, value, rank
         FROM ranked
         WHERE user_id = $1`,
        [request.user.id]
      );

      if (rankRes.rowCount > 0) {
        const row = rankRes.rows[0];
        currentUserRank = {
          rank: Number(row.rank),
          userId: row.user_id,
          username: row.explorer_name,
          displayName: row.explorer_name,
          avatarUrl: null,
          value: Number(row.value ?? 0)
        };
      }
    }

    response.json({
      category: rawCategory,
      topUsers,
      currentUserRank
    });
  } catch (error) {
    console.error(`[leaderboardController] Failed to query category="${rawCategory}":`, error);
    throw error;
  }
}
