import { queryWith } from './queryWith.js';

export function computeLevelFromExperience(experience) {
  const xp = Math.max(0, Number(experience) || 0);
  return Math.floor(xp / 100) + 1;
}

export function formatPublicUser(user, rank = null) {
  const experience = Number(user.experience ?? 0);
  return {
    id: user.id,
    explorerName: user.explorer_name,
    coins: Number(user.coins ?? 0),
    stamina: Number(user.stamina ?? 0),
    level: computeLevelFromExperience(experience),
    experience,
    trophyPoints: Number(user.trophy_points ?? 0),
    wordsLearned: Number(user.words_learned ?? 0),
    streakDays: Number(user.streak_days ?? 0),
    perfectScores: Number(user.perfect_scores ?? 0),
    ...(rank !== null ? { rank } : {})
  };
}

export async function createUser(client, { explorerName, normalizedName, pinHash }) {
  const result = await queryWith(client,
    `INSERT INTO users (explorer_name, explorer_name_normalized, pin_hash)
     VALUES ($1, $2, $3)
     RETURNING id, explorer_name, coins, stamina, experience, trophy_points,
               words_learned, streak_days, perfect_scores, created_at`,
    [explorerName, normalizedName, pinHash]
  );
  return result.rows[0];
}

export async function findByName(client, normalizedName) {
  const result = await queryWith(client,
    `SELECT id, explorer_name, explorer_name_normalized, pin_hash,
            coins, stamina, experience, trophy_points,
            words_learned, streak_days, perfect_scores,
            COALESCE(is_locked, FALSE) AS is_locked
     FROM users
     WHERE explorer_name_normalized = $1 AND deleted_at IS NULL`,
    [normalizedName]
  );
  return result.rows[0] ?? null;
}

export async function findPublicUser(client, id) {
  const result = await queryWith(client,
    `SELECT id, explorer_name, coins, stamina, experience, trophy_points,
            words_learned, streak_days, last_activity_date, perfect_scores, created_at
     FROM users
     WHERE id = $1 AND deleted_at IS NULL`,
    [id]
  );
  return result.rows[0] ?? null;
}

export async function getUserRank(client, userId) {
  const result = await queryWith(client,
    `SELECT ranked.rank::int AS rank
     FROM (
       SELECT id,
              ROW_NUMBER() OVER (ORDER BY trophy_points DESC, experience DESC, created_at ASC, id ASC) AS rank
       FROM users
       WHERE deleted_at IS NULL AND COALESCE(role, 'player') <> 'admin'
     ) AS ranked
     WHERE ranked.id = $1`,
    [userId]
  );
  return result.rows[0]?.rank ?? null;
}
