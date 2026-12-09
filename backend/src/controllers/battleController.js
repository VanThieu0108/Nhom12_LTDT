import { withTransaction } from '../config/db.js';
import * as userModel from '../models/userModel.js';
import { HttpError } from '../utils/httpError.js';
import { parseIntInRange } from '../utils/validation.js';

export async function quickMatch(request, response) {
  const hasCorrectCount = request.body?.correctCount !== undefined;
  const hasPlayerScore = request.body?.playerScore !== undefined;

  let customPlayerScore = null;
  if (hasCorrectCount) {
    const totalQuestions = parseIntInRange(request.body?.totalQuestions, {
      min: 1,
      max: 20,
      fallback: 5,
      field: 'totalQuestions'
    });
    const correctCount = parseIntInRange(request.body?.correctCount, {
      min: 0,
      max: totalQuestions,
      field: 'correctCount'
    });
    customPlayerScore = Math.round((correctCount / totalQuestions) * 100);
  } else if (hasPlayerScore) {
    customPlayerScore = parseIntInRange(request.body?.playerScore, {
      min: 0,
      max: 1000,
      field: 'playerScore'
    });
  }

  const outcome = await withTransaction(async (client) => {
    const playerRes = await client.query(
      `SELECT id, explorer_name, coins, stamina, experience, trophy_points,
              words_learned, streak_days, perfect_scores
       FROM users
       WHERE id = $1 AND deleted_at IS NULL
       FOR UPDATE`,
      [request.user.id]
    );
    if (!playerRes.rowCount) {
      throw new HttpError(404, 'Account not found.', 'user_not_found');
    }
    const player = playerRes.rows[0];

    const opponentRes = await client.query(
      `SELECT id, explorer_name, trophy_points, experience
       FROM users
       WHERE id <> $1 AND deleted_at IS NULL AND COALESCE(role, 'player') <> 'admin'
       ORDER BY ABS(trophy_points - $2) ASC, random()
       LIMIT 1`,
      [player.id, player.trophy_points]
    );

    const opponentRow = opponentRes.rows[0] ?? null;
    const opponent = opponentRow
      ? {
        id: opponentRow.id,
        explorerName: opponentRow.explorer_name,
        trophyPoints: Number(opponentRow.trophy_points),
        isBot: false
      }
      : {
        id: null,
        explorerName: 'Dragon Bot',
        trophyPoints: Number(player.trophy_points),
        isBot: true
      };

    const playerScore = customPlayerScore ?? (Math.floor(Math.random() * 3) + 3) * 20; // 60, 80, or 100
    const opponentScore = (Math.floor(Math.random() * 4) + 2) * 20; // 40, 60, 80, or 100

    let result = 'draw';
    if (playerScore > opponentScore) result = 'win';
    else if (playerScore < opponentScore) result = 'lose';

    const rewards = result === 'win'
      ? { coins: 20, trophyPoints: 25, experience: 30 }
      : result === 'draw'
        ? { coins: 10, trophyPoints: 10, experience: 15 }
        : { coins: 5, trophyPoints: 0, experience: 10 };

    const updatedUserRes = await client.query(
      `UPDATE users
       SET coins = coins + $2,
           trophy_points = trophy_points + $3,
           experience = experience + $4,
           updated_at = NOW()
       WHERE id = $1
       RETURNING id, explorer_name, coins, stamina, experience, trophy_points,
                 words_learned, streak_days, perfect_scores`,
      [player.id, rewards.coins, rewards.trophyPoints, rewards.experience]
    );

    const matchRes = await client.query(
      `INSERT INTO battle_matches
         (user_id, opponent_id, opponent_name, player_score, opponent_score, result, coins_reward, trophy_reward, xp_reward)
       VALUES ($1, $2, $3, $4, $5, $6, $7, $8, $9)
       RETURNING id, created_at`,
      [
        player.id,
        opponent.id,
        opponent.explorerName,
        playerScore,
        opponentScore,
        result,
        rewards.coins,
        rewards.trophyPoints,
        rewards.experience
      ]
    );

    const questionsRes = await client.query(
      `SELECT id, word_en, meaning_vi, phonetic, difficulty_level AS level, category
       FROM vocabulary_words
       ORDER BY random()
       LIMIT 5`
    );

    const rank = await userModel.getUserRank(client, player.id);

    return {
      matchId: matchRes.rows[0].id,
      createdAt: matchRes.rows[0].created_at,
      result,
      player: {
        id: player.id,
        explorerName: player.explorer_name,
        score: playerScore
      },
      opponent: {
        ...opponent,
        score: opponentScore
      },
      rewards,
      questions: questionsRes.rows,
      user: userModel.formatPublicUser(updatedUserRes.rows[0], rank)
    };
  });

  response.json(outcome);
}
