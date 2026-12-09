import { query } from '../config/db.js';
import { computeLevelFromExperience, getUserRank } from '../models/userModel.js';
import { parseIntInRange } from '../utils/validation.js';

export async function getLeaderboard(request, response) {
  const limit = parseIntInRange(request.query.limit, { min: 1, max: 100, fallback: 20, field: 'limit' });

  const playersRes = await query(
    `SELECT id, explorer_name, experience, trophy_points, words_learned, streak_days
     FROM users
     WHERE deleted_at IS NULL AND COALESCE(role, 'player') <> 'admin'
     ORDER BY trophy_points DESC, experience DESC, created_at ASC, id ASC
     LIMIT $1`,
    [limit]
  );

  const players = playersRes.rows.map((row, index) => ({
    id: row.id,
    explorerName: row.explorer_name,
    level: computeLevelFromExperience(row.experience),
    experience: Number(row.experience),
    trophyPoints: Number(row.trophy_points),
    wordsLearned: Number(row.words_learned),
    streakDays: Number(row.streak_days),
    rank: index + 1
  }));

  let rank = null;
  let trophyPoints = null;
  if (request.user?.id) {
    rank = await getUserRank(null, request.user.id);
    trophyPoints = Number(request.user.trophy_points ?? 0);
  }

  response.json({
    players,
    rank,
    trophyPoints
  });
}
