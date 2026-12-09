import { withTransaction } from '../config/db.js';
import * as progressModel from '../models/progressModel.js';
import * as userModel from '../models/userModel.js';
import { refreshStamina } from '../services/staminaService.js';
import { HttpError } from '../utils/httpError.js';
import { parseIntInRange, validationError } from '../utils/validation.js';

export const PROGRESS_ZONES = ['listening', 'speaking', 'reading', 'writing', 'match'];
const MAX_LEVEL = 50;

export function isLevelPassed(zone, correctCount, totalQuestions) {
  if (zone === 'match') {
    return totalQuestions >= 8 && correctCount >= 8 && correctCount === totalQuestions;
  }
  return totalQuestions > 0 && correctCount * 5 >= totalQuestions * 4;
}

export function computeUnlockedLevel(passedLevels, maxLevel = MAX_LEVEL) {
  const set = passedLevels instanceof Set ? passedLevels : new Set(passedLevels);
  let unlocked = 1;
  while (set.has(unlocked) && unlocked < maxLevel) {
    unlocked += 1;
  }
  return unlocked;
}

function buildZoneSummary(progressRows) {
  const summary = {};
  for (const zone of PROGRESS_ZONES) {
    const completedLevels = progressRows
      .filter((row) => row.zone === zone && row.passed)
      .map((row) => row.level)
      .sort((a, b) => a - b);
    summary[zone] = {
      unlockedLevel: computeUnlockedLevel(completedLevels),
      completedLevels
    };
  }
  return summary;
}

export async function getProgress(request, response) {
  const data = await withTransaction(async (client) => {
    const user = await userModel.findPublicUser(client, request.user.id);
    if (!user) {
      throw new HttpError(404, 'Account not found.', 'user_not_found');
    }
    const refreshed = await refreshStamina(client, request.user.id);
    const progressRows = await progressModel.listUserProgress(client, request.user.id);
    const rank = await userModel.getUserRank(client, request.user.id);
    return {
      user: userModel.formatPublicUser({ ...user, stamina: refreshed.stamina }, rank),
      progressRows
    };
  });

  response.json({
    zones: buildZoneSummary(data.progressRows),
    progress: data.progressRows.map((row) => ({
      zone: row.zone,
      level: row.level,
      correctCount: row.correct_answers,
      totalQuestions: row.total_questions,
      points: row.points,
      passed: row.passed,
      completedAt: row.completed_at
    })),
    user: data.user
  });
}

export async function completeProgress(request, response) {
  const rawZone = typeof request.body?.zone === 'string' ? request.body.zone.trim().toLowerCase() : '';
  if (!PROGRESS_ZONES.includes(rawZone)) {
    throw validationError(`zone must be one of: ${PROGRESS_ZONES.join(', ')}.`);
  }

  const level = parseIntInRange(request.body?.level, { min: 1, max: 100, field: 'level' });
  const totalQuestionsFallback = rawZone === 'match' ? 8 : undefined;
  const totalQuestions = parseIntInRange(request.body?.totalQuestions, {
    min: 1,
    max: 100,
    fallback: totalQuestionsFallback,
    field: 'totalQuestions'
  });

  const rawCorrect = request.body?.correctCount ?? request.body?.correctAnswers;
  const correctCount = parseIntInRange(rawCorrect, {
    min: 0,
    max: totalQuestions,
    field: 'correctCount'
  });

  const result = await withTransaction(async (client) => {
    const lockedUser = await client.query(
      `SELECT id, explorer_name, coins, stamina, experience, trophy_points,
              words_learned, streak_days, last_activity_date, perfect_scores
       FROM users
       WHERE id = $1 AND deleted_at IS NULL
       FOR UPDATE`,
      [request.user.id]
    );
    if (!lockedUser.rowCount) {
      throw new HttpError(404, 'Account not found.', 'user_not_found');
    }

    const unlocked = await progressModel.hasPassedLevel(client, request.user.id, rawZone, level);
    if (!unlocked) {
      throw new HttpError(
        403,
        'Complete the previous level with at least 80% correct answers to unlock this level.',
        'level_locked'
      );
    }

    const priorRes = await client.query(
      `SELECT id, correct_answers, total_questions, points, passed
       FROM user_progress
       WHERE user_id = $1 AND zone = $2 AND level = $3`,
      [request.user.id, rawZone, level]
    );
    const prior = priorRes.rows[0] ?? null;
    const alreadyPassed = Boolean(prior?.passed);
    const passed = isLevelPassed(rawZone, correctCount, totalQuestions);

    const prevBestCorrect = prior ? Number(prior.correct_answers) : 0;
    const bestCorrect = Math.max(prevBestCorrect, correctCount);
    const points = passed ? (rawZone === 'match' ? 40 : correctCount * 10) : 0;

    const coinsEarned = passed ? (!alreadyPassed ? (rawZone === 'match' ? 25 : correctCount * 5 + 10) : 5) : 0;
    const xpEarned = passed ? (!alreadyPassed ? (rawZone === 'match' ? 40 : correctCount * 10) : 10) : 0;
    const trophyEarned = passed && !alreadyPassed ? xpEarned : 0;
    const wordsAdded = passed ? Math.max(0, bestCorrect - prevBestCorrect) : 0;
    const perfectAdded = passed && !alreadyPassed && correctCount === totalQuestions ? 1 : 0;

    const savedRes = await client.query(
      `INSERT INTO user_progress
         (user_id, zone, level, correct_answers, total_questions, points, passed)
       VALUES ($1, $2, $3, $4, $5, $6, $7)
       ON CONFLICT (user_id, zone, level) DO UPDATE
         SET correct_answers = GREATEST(user_progress.correct_answers, EXCLUDED.correct_answers),
             total_questions = EXCLUDED.total_questions,
             points = GREATEST(user_progress.points, EXCLUDED.points),
             passed = user_progress.passed OR EXCLUDED.passed,
             completed_at = NOW()
       RETURNING id, zone, level, correct_answers, total_questions, points, passed, completed_at`,
      [request.user.id, rawZone, level, correctCount, totalQuestions, points, passed]
    );

    let updatedUserRow = lockedUser.rows[0];
    if (passed) {
      const updateUserRes = await client.query(
        `UPDATE users
         SET coins = coins + $2,
             experience = experience + $3,
             trophy_points = trophy_points + $4,
             words_learned = words_learned + $5,
             perfect_scores = perfect_scores + $6,
             streak_days = CASE
               WHEN last_activity_date = CURRENT_DATE THEN GREATEST(streak_days, 1)
               WHEN last_activity_date = CURRENT_DATE - 1 THEN streak_days + 1
               ELSE 1
             END,
             last_activity_date = CURRENT_DATE,
             updated_at = NOW()
         WHERE id = $1
         RETURNING id, explorer_name, coins, stamina, experience, trophy_points,
                   words_learned, streak_days, perfect_scores, created_at`,
        [request.user.id, coinsEarned, xpEarned, trophyEarned, wordsAdded, perfectAdded]
      );
      updatedUserRow = updateUserRes.rows[0];
    }

    const passedRes = await client.query(
      `SELECT level FROM user_progress WHERE user_id = $1 AND zone = $2 AND passed = TRUE`,
      [request.user.id, rawZone]
    );
    const unlockedLevel = computeUnlockedLevel(passedRes.rows.map((r) => r.level));
    const rank = await userModel.getUserRank(client, request.user.id);

    return {
      passed,
      alreadyCompleted: alreadyPassed,
      zone: rawZone,
      level,
      correctCount,
      totalQuestions,
      accuracy: Number((correctCount / totalQuestions).toFixed(2)),
      unlockedLevel,
      nextLevelUnlocked: passed && !alreadyPassed && level < MAX_LEVEL,
      rewards: {
        coins: coinsEarned,
        experience: xpEarned,
        trophyPoints: trophyEarned,
        wordsLearned: wordsAdded
      },
      progress: {
        id: savedRes.rows[0].id,
        zone: savedRes.rows[0].zone,
        level: savedRes.rows[0].level,
        correctCount: savedRes.rows[0].correct_answers,
        totalQuestions: savedRes.rows[0].total_questions,
        points: savedRes.rows[0].points,
        passed: savedRes.rows[0].passed,
        completedAt: savedRes.rows[0].completed_at
      },
      user: userModel.formatPublicUser(updatedUserRow, rank)
    };
  });

  response.json(result);
}
