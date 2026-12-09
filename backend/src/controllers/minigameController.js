import { query } from '../config/db.js';
import { HttpError } from '../utils/httpError.js';
import { isPlainObject, parseIntInRange, validationError } from '../utils/validation.js';

const GAME_TYPES = new Set(['word_match', 'runner', 'meteor']);

function normalizeGameType(value) {
  if (typeof value !== 'string') return '';
  const trimmed = value.trim().toLowerCase();
  if (trimmed === 'match') return 'word_match';
  return trimmed;
}

export async function saveScore(request, response) {
  const gameType = normalizeGameType(request.body?.gameType);
  if (!GAME_TYPES.has(gameType)) {
    throw validationError('gameType must be one of: word_match, runner, meteor.');
  }

  const score = parseIntInRange(request.body?.score, { min: 0, max: 100_000, field: 'score' });
  const distance = parseIntInRange(request.body?.distance, {
    min: 0,
    max: 10_000_000,
    fallback: 0,
    field: 'distance'
  });

  if (gameType !== 'runner' && distance !== 0) {
    throw new HttpError(400, 'Distance is only valid for runner scores.', 'invalid_score');
  }

  const metadata = request.body?.metadata === undefined ? {} : request.body.metadata;
  if (!isPlainObject(metadata)) {
    throw validationError('metadata must be a JSON object.');
  }

  const prevBestRes = await query(
    `SELECT COALESCE(MAX(score), -1)::int AS best_score
     FROM minigame_scores
     WHERE user_id = $1 AND game_type = $2`,
    [request.user.id, gameType]
  );
  const previousBest = prevBestRes.rows[0].best_score;

  const insertRes = await query(
    `INSERT INTO minigame_scores (user_id, game_type, score, distance, metadata)
     VALUES ($1, $2, $3, $4, $5::jsonb)
     RETURNING id, game_type, score, distance, metadata, created_at`,
    [request.user.id, gameType, score, distance, JSON.stringify(metadata)]
  );
  const row = insertRes.rows[0];

  response.status(201).json({
    saved: {
      id: row.id,
      gameType: row.game_type,
      score: row.score,
      distance: row.distance,
      metadata: row.metadata,
      createdAt: row.created_at
    },
    isNewHighScore: score > previousBest
  });
}

export async function getRecords(request, response) {
  const rawGameType = request.query.gameType;
  let gameType = null;
  if (rawGameType !== undefined && String(rawGameType).trim() !== '') {
    gameType = normalizeGameType(String(rawGameType));
    if (!GAME_TYPES.has(gameType)) {
      throw validationError('gameType must be one of: word_match, runner, meteor.');
    }
  }

  const limit = parseIntInRange(request.query.limit, { min: 1, max: 100, fallback: 20, field: 'limit' });

  const [recordsRes, recentRes] = await Promise.all([
    query(
      `SELECT game_type,
              MAX(score)::int AS best_score,
              MAX(distance)::int AS best_distance,
              COUNT(*)::int AS plays,
              MAX(created_at) AS last_played_at
       FROM minigame_scores
       WHERE user_id = $1
         AND ($2::text IS NULL OR game_type = $2)
       GROUP BY game_type
       ORDER BY game_type`,
      [request.user.id, gameType]
    ),
    query(
      `SELECT id, game_type, score, distance, metadata, created_at
       FROM minigame_scores
       WHERE user_id = $1
         AND ($2::text IS NULL OR game_type = $2)
       ORDER BY created_at DESC
       LIMIT $3`,
      [request.user.id, gameType, limit]
    )
  ]);

  response.json({
    records: recordsRes.rows.map((row) => ({
      gameType: row.game_type,
      bestScore: row.best_score,
      bestDistance: row.best_distance,
      plays: row.plays,
      lastPlayedAt: row.last_played_at
    })),
    recentScores: recentRes.rows.map((row) => ({
      id: row.id,
      gameType: row.game_type,
      score: row.score,
      distance: row.distance,
      metadata: row.metadata,
      createdAt: row.created_at
    }))
  });
}
