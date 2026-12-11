import { createHash, timingSafeEqual } from 'node:crypto';
import bcrypt from 'bcryptjs';
import { query } from '../config/db.js';
import { env } from '../config/env.js';
import { HttpError } from '../utils/httpError.js';
import { signAdminToken } from '../utils/jwt.js';
import { isUuid, parseIntInRange, validationError } from '../utils/validation.js';

const DUMMY_ADMIN_HASH = bcrypt.hashSync('not-a-real-admin-password', 10);

const ZONES = new Set(['listening', 'speaking', 'reading', 'writing']);
const RARITIES = new Set(['common', 'rare', 'epic', 'legendary']);

function secureEqual(left, right) {
  const leftHash = createHash('sha256').update(String(left)).digest();
  const rightHash = createHash('sha256').update(String(right)).digest();
  return timingSafeEqual(leftHash, rightHash);
}

function parseId(value) {
  if (!isUuid(value)) {
    throw new HttpError(400, 'Invalid resource ID.', 'invalid_id');
  }
  return value;
}

function optionalTrimmedString(value, maxLen, field) {
  if (value === undefined || value === null || String(value).trim() === '') return null;
  const text = String(value).trim();
  if (text.length > maxLen) {
    throw validationError(`${field} must be at most ${maxLen} characters.`);
  }
  return text;
}

function optionalUrl(value, field) {
  const text = optionalTrimmedString(value, 2048, field);
  if (!text) return null;
  try {
    const parsed = new URL(text);
    if (!['http:', 'https:'].includes(parsed.protocol)) {
      throw new Error('Invalid protocol');
    }
    return text;
  } catch {
    throw validationError(`${field} must be a valid HTTP/HTTPS URL.`);
  }
}

function parsePagination(queryObj) {
  const search = typeof queryObj.search === 'string' ? queryObj.search.trim().slice(0, 100) : '';
  const limit = parseIntInRange(queryObj.limit, { min: 1, max: 100, fallback: 50, field: 'limit' });
  const offset = parseIntInRange(queryObj.offset, { min: 0, max: 100_000, fallback: 0, field: 'offset' });
  return { search, limit, offset };
}

function parseWordBody(body) {
  const wordEn = typeof body?.word_en === 'string' ? body.word_en.trim() : '';
  const meaningVi = typeof body?.meaning_vi === 'string' ? body.meaning_vi.trim() : '';
  const category = typeof body?.category === 'string' ? body.category.trim() : '';
  if (!wordEn || wordEn.length > 100) {
    throw validationError('word_en must be 1 to 100 characters.');
  }
  if (!meaningVi || meaningVi.length > 100) {
    throw validationError('meaning_vi must be 1 to 100 characters.');
  }
  if (!category || category.length > 50) {
    throw validationError('category must be 1 to 50 characters.');
  }
  const difficultyLevel = parseIntInRange(body?.difficulty_level, { min: 1, max: 100, field: 'difficulty_level' });
  const phonetic = optionalTrimmedString(body?.phonetic, 100, 'phonetic');
  const audioUrl = optionalUrl(body?.audio_url, 'audio_url');
  const imageUrl = optionalUrl(body?.image_url, 'image_url');
  return { wordEn, meaningVi, difficultyLevel, category, phonetic, audioUrl, imageUrl };
}

function parseVocabularyBody(body) {
  const zone = typeof body?.zone === 'string' ? body.zone.trim().toLowerCase() : '';
  if (!ZONES.has(zone)) {
    throw validationError('zone must be one of: listening, speaking, reading, writing.');
  }
  const level = parseIntInRange(body?.level, { min: 1, max: 100, field: 'level' });
  const prompt = typeof body?.prompt === 'string' ? body.prompt.trim() : '';
  const answer = typeof body?.answer === 'string' ? body.answer.trim() : '';
  const translation = typeof body?.translation === 'string' ? body.translation.trim() : '';
  const category = typeof body?.category === 'string' ? body.category.trim() : '';

  if (!prompt || prompt.length > 500) throw validationError('prompt must be 1 to 500 characters.');
  if (!answer || answer.length > 100) throw validationError('answer must be 1 to 100 characters.');
  if (!translation || translation.length > 100) throw validationError('translation must be 1 to 100 characters.');
  if (!category || category.length > 50) throw validationError('category must be 1 to 50 characters.');

  if (!Array.isArray(body?.choices) || body.choices.length < 2 || body.choices.length > 8) {
    throw validationError('choices must be an array of 2 to 8 items.');
  }
  const choices = body.choices.map((item) => String(item ?? '').trim()).filter(Boolean);
  if (choices.length < 2 || choices.some((c) => c.length > 100)) {
    throw validationError('Each choice must be 1 to 100 characters.');
  }

  return {
    zone,
    level,
    prompt,
    answer,
    translation,
    category,
    phonetic: optionalTrimmedString(body?.phonetic, 100, 'phonetic'),
    choices,
    audioUrl: optionalUrl(body?.audioUrl, 'audioUrl'),
    imageUrl: optionalUrl(body?.imageUrl, 'imageUrl')
  };
}

function optionalImageData(value, field = 'image_data') {
  if (value === undefined || value === null || String(value).trim() === '') return null;
  const raw = String(value).trim();
  if (/^data:image\//i.test(raw)) {
    const compact = raw.replace(/\s+/g, '');
    if (!/^data:image\/(png|jpeg|jpg|webp|gif);base64,[A-Za-z0-9+/=]+$/i.test(compact)) {
      throw validationError(`${field} must be a valid base64 image Data URL.`);
    }
    if (compact.length > 1_500_000) {
      throw validationError(`${field} image is too large (max ~1MB).`);
    }
    return compact;
  }
  return optionalUrl(raw, field);
}

function parsePetBody(body) {
  const name = typeof body?.name === 'string' ? body.name.trim() : '';
  const species = typeof body?.species === 'string' && body.species.trim() ? body.species.trim() : 'spirit';
  const rarity = typeof body?.rarity === 'string' ? body.rarity.trim().toLowerCase() : '';
  if (!name || name.length > 48) throw validationError('name must be 1 to 48 characters.');
  if (species.length > 48) throw validationError('species must be at most 48 characters.');
  if (!RARITIES.has(rarity)) throw validationError('rarity must be common, rare, epic, or legendary.');

  const defaultCost = rarity === 'legendary' ? 500 : rarity === 'epic' ? 350 : rarity === 'rare' ? 150 : 50;
  const unlockCost = body?.unlock_cost === undefined && body?.unlockCost === undefined
    ? defaultCost
    : parseIntInRange(body?.unlock_cost ?? body?.unlockCost, { min: 0, max: 100_000, field: 'unlock_cost' });

  const imageData = optionalImageData(body?.image_data ?? body?.imageData ?? body?.imageUrl, 'image_data');

  return {
    name,
    species,
    rarity,
    title: optionalTrimmedString(body?.title, 64, 'title'),
    emoji: optionalTrimmedString(body?.emoji, 16, 'emoji'),
    description: optionalTrimmedString(body?.description, 500, 'description'),
    unlockCost,
    imageData,
    imageUrl: imageData && imageData.startsWith('http') ? imageData : null
  };
}

export async function login(request, response) {
  const rawUsername = request.body?.username ?? request.body?.explorerName;
  const rawPassword = request.body?.password ?? request.body?.pin;
  const username = typeof rawUsername === 'string' ? rawUsername.trim() : '';
  const password = typeof rawPassword === 'string' ? rawPassword : '';
  if (!username || username.length > 64 || !password || password.length > 256) {
    throw validationError('Username and password are required.');
  }

  const hasEnvAdmin = Boolean(env.ADMIN_USERNAME && env.ADMIN_PASSWORD);
  const matchesEnvAdmin = hasEnvAdmin
    && secureEqual(username.toLocaleLowerCase('en-US'), env.ADMIN_USERNAME.trim().toLocaleLowerCase('en-US'))
    && secureEqual(password, env.ADMIN_PASSWORD);

  if (matchesEnvAdmin) {
    response.json({
      accessToken: signAdminToken(env.ADMIN_USERNAME.trim()),
      tokenType: 'Bearer',
      expiresIn: env.JWT_TTL
    });
    return;
  }

  const normalizedName = username.toLocaleLowerCase('en-US');
  const dbRes = await query(
    `SELECT id, explorer_name, pin_hash
     FROM users
     WHERE explorer_name_normalized = $1
       AND COALESCE(role, 'player') = 'admin'
       AND deleted_at IS NULL
     LIMIT 1`,
    [normalizedName]
  );
  const adminUser = dbRes.rows[0] ?? null;
  const validPassword = await bcrypt.compare(password, adminUser?.pin_hash ?? DUMMY_ADMIN_HASH);

  if (!adminUser || !validPassword) {
    throw new HttpError(401, 'Incorrect admin username or password.', 'invalid_credentials');
  }

  response.json({
    accessToken: signAdminToken(adminUser.explorer_name),
    tokenType: 'Bearer',
    expiresIn: env.JWT_TTL
  });
}

export async function overview(_request, response) {
  const [counts, recentScores] = await Promise.all([
    query(`
      SELECT
        (SELECT COUNT(*)::int FROM users WHERE deleted_at IS NULL AND COALESCE(role, 'player') <> 'admin') AS users,
        (SELECT COUNT(*)::int FROM vocabulary) AS questions,
        (SELECT COUNT(*)::int FROM vocabulary_words) AS vocabulary_words,
        (SELECT COUNT(*)::int FROM pets) AS pets,
        (SELECT COUNT(*)::int FROM user_progress) AS completions,
        (SELECT COUNT(*)::int FROM minigame_scores) AS minigame_scores
    `),
    query(`
      SELECT s.id, s.game_type, s.score, s.distance, s.created_at,
             u.explorer_name
      FROM minigame_scores s
      JOIN users u ON u.id = s.user_id
      ORDER BY s.created_at DESC
      LIMIT 8
    `)
  ]);
  response.json({ counts: counts.rows[0], recentScores: recentScores.rows });
}

export async function listWords(request, response) {
  const { search, limit, offset } = parsePagination(request.query);
  const rawLevel = request.query.level;
  const level = rawLevel === undefined || rawLevel === ''
    ? null
    : parseIntInRange(rawLevel, { min: 1, max: 100, field: 'level' });

  const result = await query(
    `SELECT id, word_en, meaning_vi, difficulty_level, category,
            phonetic, audio_url, image_url, created_at
     FROM vocabulary_words
     WHERE ($1::int IS NULL OR difficulty_level = $1)
       AND ($2 = '' OR word_en ILIKE '%' || $2 || '%' OR meaning_vi ILIKE '%' || $2 || '%' OR category ILIKE '%' || $2 || '%')
     ORDER BY difficulty_level, category, word_en
     LIMIT $3 OFFSET $4`,
    [level, search, limit, offset]
  );
  response.json({ words: result.rows, limit, offset });
}

export async function createWord(request, response) {
  const data = parseWordBody(request.body);
  const result = await query(
    `INSERT INTO vocabulary_words
       (word_en, meaning_vi, difficulty_level, category, phonetic, audio_url, image_url)
     VALUES ($1, $2, $3, $4, $5, $6, $7)
     RETURNING id, word_en, meaning_vi, difficulty_level, category,
               phonetic, audio_url, image_url, created_at`,
    [data.wordEn, data.meaningVi, data.difficultyLevel, data.category, data.phonetic, data.audioUrl, data.imageUrl]
  );
  response.status(201).json({ word: result.rows[0] });
}

export async function updateWord(request, response) {
  const id = parseId(request.params.id);
  const data = parseWordBody(request.body);
  const result = await query(
    `UPDATE vocabulary_words
     SET word_en = $2, meaning_vi = $3, difficulty_level = $4, category = $5,
         phonetic = $6, audio_url = $7, image_url = $8
     WHERE id = $1
     RETURNING id, word_en, meaning_vi, difficulty_level, category,
               phonetic, audio_url, image_url, created_at`,
    [id, data.wordEn, data.meaningVi, data.difficultyLevel, data.category, data.phonetic, data.audioUrl, data.imageUrl]
  );
  if (!result.rowCount) throw new HttpError(404, 'Word not found.', 'word_not_found');
  response.json({ word: result.rows[0] });
}

export async function deleteWord(request, response) {
  const result = await query('DELETE FROM vocabulary_words WHERE id = $1', [parseId(request.params.id)]);
  if (!result.rowCount) throw new HttpError(404, 'Word not found.', 'word_not_found');
  response.status(204).end();
}

export async function listUsers(request, response) {
  const { search, limit, offset } = parsePagination(request.query);
  const result = await query(
    `SELECT u.id, u.explorer_name, u.coins, u.stamina, u.experience,
            u.streak_days, u.words_learned,
            COALESCE(u.is_locked, FALSE) AS is_locked,
            u.created_at,
            COUNT(p.id)::int AS completed_levels
     FROM users u
     LEFT JOIN user_progress p ON p.user_id = u.id
     WHERE u.deleted_at IS NULL
       AND COALESCE(u.role, 'player') <> 'admin'
       AND ($1 = '' OR u.explorer_name ILIKE '%' || $1 || '%')
     GROUP BY u.id
     ORDER BY u.created_at DESC
     LIMIT $2 OFFSET $3`,
    [search, limit, offset]
  );
  response.json({ users: result.rows, limit, offset });
}

export async function updateUser(request, response) {
  const id = parseId(request.params.id);
  const existingRes = await query(
    `SELECT id, explorer_name, coins, experience, streak_days,
            COALESCE(is_locked, FALSE) AS is_locked
     FROM users
     WHERE id = $1 AND deleted_at IS NULL AND COALESCE(role, 'player') <> 'admin'`,
    [id]
  );
  if (!existingRes.rowCount) {
    throw new HttpError(404, 'User not found.', 'user_not_found');
  }
  const existing = existingRes.rows[0];
  const body = request.body ?? {};

  const rawName = body.explorer_name ?? body.explorerName ?? body.username;
  let explorerName = existing.explorer_name;
  if (rawName !== undefined) {
    const trimmed = typeof rawName === 'string' ? rawName.trim() : '';
    if (trimmed.length < 2 || trimmed.length > 32 || !/^[\p{L}\p{N} _-]+$/u.test(trimmed)) {
      throw validationError('Tên đăng nhập phải từ 2 đến 32 ký tự hợp lệ.');
    }
    explorerName = trimmed;
  }
  const normalizedName = explorerName.toLocaleLowerCase('en-US');

  const rawPin = body.pin ?? body.newPassword ?? body.password;
  let pinHash = null;
  if (rawPin !== undefined && rawPin !== null && String(rawPin).trim() !== '') {
    const pinStr = String(rawPin).trim();
    if (!/^\d{4,12}$/.test(pinStr)) {
      throw validationError('Mã PIN mới phải gồm 4 đến 12 chữ số.');
    }
    pinHash = await bcrypt.hash(pinStr, 12);
  }

  const coins = body.coins !== undefined
    ? parseIntInRange(body.coins, { min: 0, max: 1_000_000_000, field: 'coins' })
    : Number(existing.coins);

  const rawXp = body.experience ?? body.xp;
  const experience = rawXp !== undefined
    ? parseIntInRange(rawXp, { min: 0, max: 1_000_000_000, field: 'experience' })
    : Number(existing.experience);

  const rawStreak = body.streak_days ?? body.streakDays ?? body.streak;
  const streakDays = rawStreak !== undefined
    ? parseIntInRange(rawStreak, { min: 0, max: 100_000, field: 'streak_days' })
    : Number(existing.streak_days);

  const rawLocked = body.is_locked ?? body.isLocked;
  const isLocked = rawLocked !== undefined ? Boolean(rawLocked) : Boolean(existing.is_locked);

  try {
    const result = await query(
      `UPDATE users
       SET explorer_name = $2,
           explorer_name_normalized = $3,
           pin_hash = COALESCE($4, pin_hash),
           coins = $5,
           experience = $6,
           streak_days = $7,
           is_locked = $8,
           updated_at = NOW()
       WHERE id = $1
       RETURNING id, explorer_name, coins, stamina, experience, streak_days,
                 words_learned, is_locked, created_at`,
      [id, explorerName, normalizedName, pinHash, coins, experience, streakDays, isLocked]
    );
    response.json({ user: result.rows[0] });
  } catch (error) {
    if (error?.code === '23505') {
      throw new HttpError(409, 'Tên đăng nhập đã được người chơi khác sử dụng.', 'duplicate_username');
    }
    throw error;
  }
}

export async function deleteUser(request, response) {
  const id = parseId(request.params.id);
  const result = await query(
    `DELETE FROM users WHERE id = $1 AND COALESCE(role, 'player') <> 'admin'`,
    [id]
  );
  if (!result.rowCount) {
    throw new HttpError(404, 'User not found.', 'user_not_found');
  }
  response.status(204).end();
}

export async function listVocabulary(request, response) {
  const { search, limit, offset } = parsePagination(request.query);
  const zone = typeof request.query.zone === 'string' ? request.query.zone.trim().toLowerCase() : '';
  if (zone && !ZONES.has(zone)) {
    throw new HttpError(400, 'Unknown learning zone.', 'invalid_zone');
  }
  const category = typeof request.query.category === 'string'
    ? request.query.category.trim().slice(0, 50)
    : '';
  const result = await query(
    `SELECT id, zone, level, category, prompt, answer, translation,
            phonetic, choices, audio_url, image_url, created_at
     FROM vocabulary
     WHERE ($1::text IS NULL OR zone = $1)
       AND ($2 = '' OR prompt ILIKE '%' || $2 || '%' OR answer ILIKE '%' || $2 || '%' OR translation ILIKE '%' || $2 || '%')
       AND ($3 = '' OR category ILIKE '%' || $3 || '%')
     ORDER BY zone, level, category, created_at DESC
     LIMIT $4 OFFSET $5`,
    [zone || null, search, category, limit, offset]
  );
  response.json({ questions: result.rows, limit, offset });
}

export async function createVocabulary(request, response) {
  const data = parseVocabularyBody(request.body);
  const result = await query(
    `INSERT INTO vocabulary (zone, level, prompt, answer, translation, category,
                             phonetic, choices, audio_url, image_url)
     VALUES ($1, $2, $3, $4, $5, $6, $7, $8::jsonb, $9, $10)
     RETURNING id, zone, level, category, prompt, answer, translation,
               phonetic, choices, audio_url, image_url, created_at`,
    [data.zone, data.level, data.prompt, data.answer, data.translation, data.category,
      data.phonetic, JSON.stringify(data.choices), data.audioUrl, data.imageUrl]
  );
  response.status(201).json({ question: result.rows[0] });
}

export async function updateVocabulary(request, response) {
  const id = parseId(request.params.id);
  const data = parseVocabularyBody(request.body);
  const result = await query(
    `UPDATE vocabulary
     SET zone = $2, level = $3, prompt = $4, answer = $5, translation = $6,
         category = $7, phonetic = $8, choices = $9::jsonb, audio_url = $10, image_url = $11
     WHERE id = $1
     RETURNING id, zone, level, category, prompt, answer, translation,
               phonetic, choices, audio_url, image_url, created_at`,
    [id, data.zone, data.level, data.prompt, data.answer, data.translation, data.category,
      data.phonetic, JSON.stringify(data.choices), data.audioUrl, data.imageUrl]
  );
  if (!result.rowCount) throw new HttpError(404, 'Question not found.', 'question_not_found');
  response.json({ question: result.rows[0] });
}

export async function deleteVocabulary(request, response) {
  const result = await query('DELETE FROM vocabulary WHERE id = $1', [parseId(request.params.id)]);
  if (!result.rowCount) throw new HttpError(404, 'Question not found.', 'question_not_found');
  response.status(204).end();
}

export async function listPets(_request, response) {
  const result = await query(
    `SELECT p.id, p.name, p.title, p.species, p.emoji, p.rarity, p.description,
            COALESCE(p.image_data, p.image_url) AS image_data, p.image_url, p.unlock_cost,
            p.created_at, COUNT(up.id)::int AS owners
     FROM pets p
     LEFT JOIN user_pets up ON up.pet_id = p.id
     GROUP BY p.id
     ORDER BY CASE p.rarity WHEN 'legendary' THEN 1 WHEN 'epic' THEN 2 WHEN 'rare' THEN 3 ELSE 4 END, p.name`
  );
  response.set('Cache-Control', 'no-store');
  response.json({ pets: result.rows });
}

export async function createPet(request, response) {
  const data = parsePetBody(request.body);
  const result = await query(
    `INSERT INTO pets (name, title, species, emoji, rarity, description, image_data, image_url, unlock_cost)
     VALUES ($1, $2, $3, $4, $5, $6, $7, $8, $9)
     RETURNING id, name, title, species, emoji, rarity, description, image_data, image_url, unlock_cost, created_at`,
    [data.name, data.title ?? data.name, data.species, data.emoji, data.rarity, data.description, data.imageData, data.imageUrl, data.unlockCost]
  );
  response.status(201).json({ pet: result.rows[0] });
}

export async function updatePet(request, response) {
  const id = parseId(request.params.id);
  const data = parsePetBody(request.body);
  const result = await query(
    `UPDATE pets
     SET name = $2,
         title = COALESCE($3, title),
         species = $4,
         emoji = COALESCE($5, emoji),
         rarity = $6,
         description = $7,
         image_data = $8,
         image_url = $9,
         unlock_cost = $10
     WHERE id = $1
     RETURNING id, name, title, species, emoji, rarity, description, image_data, image_url, unlock_cost, created_at`,
    [id, data.name, data.title, data.species, data.emoji, data.rarity, data.description, data.imageData, data.imageUrl, data.unlockCost]
  );
  if (!result.rowCount) throw new HttpError(404, 'Pet not found.', 'pet_not_found');
  response.json({ pet: result.rows[0] });
}

export async function deletePet(request, response) {
  const result = await query('DELETE FROM pets WHERE id = $1', [parseId(request.params.id)]);
  if (!result.rowCount) throw new HttpError(404, 'Pet not found.', 'pet_not_found');
  response.status(204).end();
}
