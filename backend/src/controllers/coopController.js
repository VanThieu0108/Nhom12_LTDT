import { withTransaction } from '../config/db.js';
import * as userModel from '../models/userModel.js';
import { HttpError } from '../utils/httpError.js';

const UUID_REGEX = /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i;

function generateFourDigitCode() {
  return String(Math.floor(1000 + Math.random() * 9000));
}

async function buildAssistWordPayload(client, assistWordId) {
  if (!assistWordId) return null;
  const wordRes = await client.query(
    `SELECT id, word_en, meaning_vi, phonetic
     FROM vocabulary_words
     WHERE id = $1`,
    [assistWordId]
  );
  if (!wordRes.rowCount) return null;
  const word = wordRes.rows[0];
  const distractorsRes = await client.query(
    `SELECT meaning_vi
     FROM vocabulary_words
     WHERE id <> $1 AND meaning_vi <> $2
     ORDER BY RANDOM()
     LIMIT 3`,
    [word.id, word.meaning_vi]
  );
  return {
    id: word.id,
    wordEn: word.word_en,
    meaningVi: word.meaning_vi,
    phonetic: word.phonetic,
    distractors: distractorsRes.rows.map((r) => r.meaning_vi)
  };
}

async function formatCoopRoom(client, room) {
  const userIds = [room.host_user_id, room.guest_user_id].filter(Boolean);
  const usersRes = userIds.length
    ? await client.query(
        `SELECT id, explorer_name FROM users WHERE id = ANY($1::uuid[])`,
        [userIds]
      )
    : { rows: [] };
  const nameById = new Map(usersRes.rows.map((u) => [u.id, u.explorer_name]));
  const assistWord = await buildAssistWordPayload(client, room.assist_word_id);

  return {
    id: room.id,
    roomCode: room.room_code,
    hostUserId: room.host_user_id,
    hostName: nameById.get(room.host_user_id) || 'Host',
    guestUserId: room.guest_user_id,
    guestName: room.guest_user_id ? nameById.get(room.guest_user_id) || 'Teammate' : null,
    bossMaxHp: Number(room.boss_max_hp),
    bossCurrentHp: Number(room.boss_current_hp),
    sharedScore: Number(room.shared_score),
    comboCount: Number(room.combo_count),
    assistWordId: room.assist_word_id,
    assistFromUserId: room.assist_from_user_id,
    assistFromName: room.assist_from_user_id ? nameById.get(room.assist_from_user_id) || null : null,
    assistWord,
    status: room.status,
    rewardClaimedHost: Boolean(room.reward_claimed_host),
    rewardClaimedGuest: Boolean(room.reward_claimed_guest)
  };
}

export async function createRoom(request, response) {
  const room = await withTransaction(async (client) => {
    let inserted = null;
    for (let attempt = 0; attempt < 10; attempt += 1) {
      const code = generateFourDigitCode();
      const exists = await client.query(
        `SELECT 1 FROM coop_rooms WHERE room_code = $1`,
        [code]
      );
      if (exists.rowCount > 0) continue;

      const res = await client.query(
        `INSERT INTO coop_rooms (room_code, host_user_id, boss_max_hp, boss_current_hp, status)
         VALUES ($1, $2, 300, 300, 'waiting')
         RETURNING *`,
        [code, request.user.id]
      );
      inserted = res.rows[0];
      break;
    }

    if (!inserted) {
      throw new HttpError(503, 'Không thể tạo mã phòng lúc này, vui lòng thử lại.', 'room_code_exhausted');
    }
    return formatCoopRoom(client, inserted);
  });

  response.status(201).json({ room });
}

export async function joinRoom(request, response) {
  const rawCode = typeof request.body?.roomCode === 'string' ? request.body.roomCode.trim() : '';
  if (!/^\d{4,6}$/.test(rawCode)) {
    throw new HttpError(400, 'Mã phòng phải gồm 4–6 chữ số.', 'invalid_room_code');
  }

  const room = await withTransaction(async (client) => {
    const res = await client.query(
      `SELECT * FROM coop_rooms WHERE room_code = $1 FOR UPDATE`,
      [rawCode]
    );
    if (!res.rowCount) {
      throw new HttpError(404, 'Không tìm thấy phòng với mã này.', 'room_not_found');
    }
    const existing = res.rows[0];

    if (existing.host_user_id === request.user.id || existing.guest_user_id === request.user.id) {
      return formatCoopRoom(client, existing);
    }

    if (existing.guest_user_id != null) {
      throw new HttpError(409, 'Phòng này đã đủ 2 người chơi.', 'room_full');
    }
    if (existing.status !== 'waiting') {
      throw new HttpError(409, 'Phòng này không còn ở trạng thái chờ.', 'room_not_waiting');
    }

    const updated = await client.query(
      `UPDATE coop_rooms
       SET guest_user_id = $2,
           status = 'playing',
           updated_at = NOW()
       WHERE id = $1
       RETURNING *`,
      [existing.id, request.user.id]
    );
    return formatCoopRoom(client, updated.rows[0]);
  });

  response.json({ room });
}

export async function getRoom(request, response) {
  const rawCode = typeof request.params?.roomCode === 'string' ? request.params.roomCode.trim() : '';
  const room = await withTransaction(async (client) => {
    const res = await client.query(
      `SELECT * FROM coop_rooms WHERE room_code = $1`,
      [rawCode]
    );
    if (!res.rowCount) {
      throw new HttpError(404, 'Không tìm thấy phòng.', 'room_not_found');
    }
    const row = res.rows[0];
    if (row.host_user_id !== request.user.id && row.guest_user_id !== request.user.id) {
      throw new HttpError(403, 'Bạn không phải thành viên của phòng này.', 'forbidden_room');
    }
    return formatCoopRoom(client, row);
  });

  response.json({ room });
}

export async function attackBoss(request, response) {
  const rawCode = typeof request.params?.roomCode === 'string' ? request.params.roomCode.trim() : '';
  const isAssistAnswer = Boolean(request.body?.isAssistAnswer);

  const payload = await withTransaction(async (client) => {
    const res = await client.query(
      `SELECT * FROM coop_rooms WHERE room_code = $1 FOR UPDATE`,
      [rawCode]
    );
    if (!res.rowCount) {
      throw new HttpError(404, 'Không tìm thấy phòng.', 'room_not_found');
    }
    const row = res.rows[0];
    if (row.host_user_id !== request.user.id && row.guest_user_id !== request.user.id) {
      throw new HttpError(403, 'Bạn không phải thành viên của phòng này.', 'forbidden_room');
    }
    if (row.status === 'victory' || row.boss_current_hp <= 0) {
      return {
        room: await formatCoopRoom(client, row),
        damage: 0,
        scoreAdded: 0
      };
    }

    const damage = isAssistAnswer ? 35 : 25;
    const newHp = Math.max(0, Number(row.boss_current_hp) - damage);
    const newCombo = Number(row.combo_count) + 1;
    const scoreAdded = 20 + newCombo * 5;
    const newScore = Number(row.shared_score) + scoreAdded;
    const newStatus = newHp <= 0 ? 'victory' : row.status;

    const updated = await client.query(
      `UPDATE coop_rooms
       SET boss_current_hp = $2,
           combo_count = $3,
           shared_score = $4,
           status = $5,
           assist_word_id = CASE WHEN $6 THEN NULL ELSE assist_word_id END,
           assist_from_user_id = CASE WHEN $6 THEN NULL ELSE assist_from_user_id END,
           updated_at = NOW()
       WHERE id = $1
       RETURNING *`,
      [row.id, newHp, newCombo, newScore, newStatus, isAssistAnswer]
    );

    return {
      room: await formatCoopRoom(client, updated.rows[0]),
      damage,
      scoreAdded
    };
  });

  response.json(payload);
}

export async function requestAssist(request, response) {
  const rawCode = typeof request.params?.roomCode === 'string' ? request.params.roomCode.trim() : '';
  const rawWordId = typeof request.body?.wordId === 'string' ? request.body.wordId.trim() : '';
  const rawWordEn = typeof request.body?.wordEn === 'string' ? request.body.wordEn.trim() : '';

  const room = await withTransaction(async (client) => {
    const res = await client.query(
      `SELECT * FROM coop_rooms WHERE room_code = $1 FOR UPDATE`,
      [rawCode]
    );
    if (!res.rowCount) {
      throw new HttpError(404, 'Không tìm thấy phòng.', 'room_not_found');
    }
    const row = res.rows[0];
    if (row.host_user_id !== request.user.id && row.guest_user_id !== request.user.id) {
      throw new HttpError(403, 'Bạn không phải thành viên của phòng này.', 'forbidden_room');
    }

    let resolvedWordId = null;
    if (UUID_REGEX.test(rawWordId)) {
      const w = await client.query(`SELECT id FROM vocabulary_words WHERE id = $1`, [rawWordId]);
      if (w.rowCount) resolvedWordId = w.rows[0].id;
    }
    if (!resolvedWordId && rawWordEn) {
      const w = await client.query(
        `SELECT id FROM vocabulary_words WHERE lower(word_en) = lower($1) LIMIT 1`,
        [rawWordEn]
      );
      if (w.rowCount) resolvedWordId = w.rows[0].id;
    }
    if (!resolvedWordId) {
      const fallback = await client.query(`SELECT id FROM vocabulary_words ORDER BY RANDOM() LIMIT 1`);
      if (fallback.rowCount) resolvedWordId = fallback.rows[0].id;
    }

    const updated = await client.query(
      `UPDATE coop_rooms
       SET assist_word_id = $2,
           assist_from_user_id = $3,
           updated_at = NOW()
       WHERE id = $1
       RETURNING *`,
      [row.id, resolvedWordId, request.user.id]
    );
    return formatCoopRoom(client, updated.rows[0]);
  });

  response.json({ room });
}

export async function claimReward(request, response) {
  const rawCode = typeof request.params?.roomCode === 'string' ? request.params.roomCode.trim() : '';

  const payload = await withTransaction(async (client) => {
    const res = await client.query(
      `SELECT * FROM coop_rooms WHERE room_code = $1 FOR UPDATE`,
      [rawCode]
    );
    if (!res.rowCount) {
      throw new HttpError(404, 'Không tìm thấy phòng.', 'room_not_found');
    }
    const row = res.rows[0];
    const isHost = row.host_user_id === request.user.id;
    const isGuest = row.guest_user_id === request.user.id;
    if (!isHost && !isGuest) {
      throw new HttpError(403, 'Bạn không phải thành viên của phòng này.', 'forbidden_room');
    }
    if (row.status !== 'victory') {
      throw new HttpError(409, 'Boss chưa bị đánh bại.', 'coop_not_victory');
    }
    if ((isHost && row.reward_claimed_host) || (isGuest && row.reward_claimed_guest)) {
      throw new HttpError(409, 'Bạn đã nhận thưởng cho trận này rồi.', 'reward_already_claimed');
    }

    const updatedRoom = await client.query(
      `UPDATE coop_rooms
       SET reward_claimed_host = CASE WHEN $2 THEN TRUE ELSE reward_claimed_host END,
           reward_claimed_guest = CASE WHEN $3 THEN TRUE ELSE reward_claimed_guest END,
           updated_at = NOW()
       WHERE id = $1
       RETURNING *`,
      [row.id, isHost, isGuest]
    );

    const userRes = await client.query(
      `UPDATE users
       SET coins = coins + 150,
           experience = experience + 100,
           updated_at = NOW()
       WHERE id = $1 AND deleted_at IS NULL
       RETURNING id, explorer_name, coins, stamina, experience, trophy_points,
                 words_learned, streak_days, perfect_scores, created_at`,
      [request.user.id]
    );
    const rank = await userModel.getUserRank(client, request.user.id);
    const formattedUser = userModel.formatPublicUser(userRes.rows[0], rank);

    return {
      coinsEarned: 150,
      xpEarned: 100,
      room: await formatCoopRoom(client, updatedRoom.rows[0]),
      user: formattedUser
    };
  });

  response.json(payload);
}
