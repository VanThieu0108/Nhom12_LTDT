import bcrypt from 'bcryptjs';
import { query, withTransaction } from '../config/db.js';
import { env } from '../config/env.js';
import { VOCABULARY_SEED } from '../seeds/vocabularySeed.js';

export const EGG_TYPES_SEED = [
  {
    type: 'common',
    name: 'Trứng Thường',
    price: 50,
    hatchDurationSeconds: 300,
    dropRates: { common: 70, rare: 25, epic: 4, legendary: 1 },
    description: 'Trứng cỏ mùa xuân tươi tắn, thích hợp cho các nhà thám hiểm mới.'
  },
  {
    type: 'rare',
    name: 'Trứng Hiếm',
    price: 150,
    hatchDurationSeconds: 1800,
    dropRates: { common: 20, rare: 55, epic: 20, legendary: 5 },
    description: 'Trứng hoàng gia lấp lánh ánh kim, tỏa ra hào quang ấm áp.'
  },
  {
    type: 'epic',
    name: 'Trứng Sử Thi',
    price: 400,
    hatchDurationSeconds: 7200,
    dropRates: { common: 5, rare: 20, epic: 55, legendary: 20 },
    description: 'Trứng ma thuật vũ trụ huyền bí, mang linh hồn rồng thần & kỳ lân.'
  }
];

export const PETS_SEED = [
  {
    name: 'Sunny Bunny',
    title: 'Thỏ Mặt Trời',
    species: 'bunny',
    emoji: '🐰',
    rarity: 'common',
    unlockCost: 50,
    description: 'Chú thỏ năng động mang ánh nắng ấm áp đến hòn đảo từ vựng.'
  },
  {
    name: 'Milo Fox',
    title: 'Cáo Tinh Anh',
    species: 'fox',
    emoji: '🦊',
    rarity: 'common',
    unlockCost: 50,
    description: 'Cáo nhỏ nhanh nhẹn giúp bạn ghi nhớ từ mới cực nhanh.'
  },
  {
    name: 'Cloud Cat',
    title: 'Miêu Bạch Vân',
    species: 'cat',
    emoji: '🐱',
    rarity: 'common',
    unlockCost: 50,
    description: 'Mèo mây trắng dịu dàng đồng hành cùng bạn mỗi ngày.'
  },
  {
    name: 'Golden Fox',
    title: 'Hồ Ly Kim Quang',
    species: 'fox',
    emoji: '🦊',
    rarity: 'rare',
    unlockCost: 150,
    description: 'Hồ ly lông vàng lấp lánh biểu tượng của sự thông minh.'
  },
  {
    name: 'Moon Panda',
    title: 'Nguyệt Dạ Hùng',
    species: 'panda',
    emoji: '🐼',
    rarity: 'rare',
    unlockCost: 150,
    description: 'Gấu trúc ánh trăng yêu thích những thử thách đọc hiểu.'
  },
  {
    name: 'Star Dragon',
    title: 'Long Thần Tinh Tú',
    species: 'dragon',
    emoji: '🐲',
    rarity: 'epic',
    unlockCost: 350,
    description: 'Rồng nhỏ canh giữ bầu trời sao và những câu đố hóc búa.'
  },
  {
    name: 'Crystal Phoenix',
    title: 'Phượng Hoàng Pha Lê',
    species: 'phoenix',
    emoji: '🦅',
    rarity: 'epic',
    unlockCost: 350,
    description: 'Phượng hoàng rực sáng truyền cảm hứng cho chuỗi ngày học tập.'
  },
  {
    name: 'Rainbow Unicorn',
    title: 'Kỳ Lân Cầu Vồng',
    species: 'unicorn',
    emoji: '🦄',
    rarity: 'legendary',
    unlockCost: 500,
    description: 'Linh thú huyền thoại mang phép màu cầu vồng và tri thức vô tận.'
  }
];

const SCHEMA_SQL = `
CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE IF NOT EXISTS users (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  explorer_name VARCHAR(32) NOT NULL,
  explorer_name_normalized VARCHAR(32) NOT NULL UNIQUE,
  pin_hash TEXT NOT NULL,
  coins INTEGER NOT NULL DEFAULT 150 CHECK (coins >= 0),
  stamina INTEGER NOT NULL DEFAULT 5 CHECK (stamina >= 0),
  last_stamina_update TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  experience INTEGER NOT NULL DEFAULT 0 CHECK (experience >= 0),
  trophy_points INTEGER NOT NULL DEFAULT 0 CHECK (trophy_points >= 0),
  words_learned INTEGER NOT NULL DEFAULT 0 CHECK (words_learned >= 0),
  streak_days INTEGER NOT NULL DEFAULT 0 CHECK (streak_days >= 0),
  last_activity_date DATE,
  perfect_scores INTEGER NOT NULL DEFAULT 0 CHECK (perfect_scores >= 0),
  role VARCHAR(16) NOT NULL DEFAULT 'player',
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  deleted_at TIMESTAMPTZ
);

ALTER TABLE users ADD COLUMN IF NOT EXISTS words_learned INTEGER NOT NULL DEFAULT 0;
ALTER TABLE users ADD COLUMN IF NOT EXISTS streak_days INTEGER NOT NULL DEFAULT 0;
ALTER TABLE users ADD COLUMN IF NOT EXISTS last_activity_date DATE;
ALTER TABLE users ADD COLUMN IF NOT EXISTS perfect_scores INTEGER NOT NULL DEFAULT 0;
ALTER TABLE users ADD COLUMN IF NOT EXISTS role VARCHAR(16) NOT NULL DEFAULT 'player';

CREATE INDEX IF NOT EXISTS users_trophy_points_idx ON users (trophy_points DESC, experience DESC, id);

CREATE TABLE IF NOT EXISTS vocabulary_words (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  word_en VARCHAR(100) NOT NULL,
  meaning_vi VARCHAR(100) NOT NULL,
  phonetic VARCHAR(100),
  audio_url TEXT,
  image_url TEXT,
  difficulty_level INTEGER NOT NULL CHECK (difficulty_level BETWEEN 1 AND 100),
  category VARCHAR(50) NOT NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE UNIQUE INDEX IF NOT EXISTS vocabulary_words_unique_idx
  ON vocabulary_words (difficulty_level, category, lower(word_en), lower(meaning_vi));
CREATE INDEX IF NOT EXISTS vocabulary_words_level_category_idx
  ON vocabulary_words (difficulty_level, category);

CREATE TABLE IF NOT EXISTS vocabulary (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  zone VARCHAR(16) NOT NULL CHECK (zone IN ('listening', 'speaking', 'reading', 'writing')),
  level INTEGER NOT NULL CHECK (level > 0),
  prompt TEXT NOT NULL,
  answer TEXT NOT NULL,
  translation TEXT NOT NULL,
  choices JSONB NOT NULL CHECK (jsonb_typeof(choices) = 'array'),
  category VARCHAR(50) NOT NULL DEFAULT 'General',
  phonetic VARCHAR(100),
  audio_url TEXT,
  image_url TEXT,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

ALTER TABLE vocabulary ADD COLUMN IF NOT EXISTS category VARCHAR(50) NOT NULL DEFAULT 'General';
ALTER TABLE vocabulary ADD COLUMN IF NOT EXISTS phonetic VARCHAR(100);
ALTER TABLE vocabulary ADD COLUMN IF NOT EXISTS image_url TEXT;
CREATE INDEX IF NOT EXISTS vocabulary_zone_level_idx ON vocabulary (zone, level);
CREATE INDEX IF NOT EXISTS vocabulary_level_category_idx ON vocabulary (level, category);

CREATE TABLE IF NOT EXISTS user_progress (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  zone VARCHAR(16) NOT NULL,
  level INTEGER NOT NULL CHECK (level > 0),
  correct_answers INTEGER NOT NULL CHECK (correct_answers >= 0),
  total_questions INTEGER NOT NULL CHECK (total_questions > 0),
  points INTEGER NOT NULL DEFAULT 0 CHECK (points >= 0),
  passed BOOLEAN NOT NULL DEFAULT FALSE,
  completed_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  UNIQUE (user_id, zone, level)
);

ALTER TABLE user_progress ADD COLUMN IF NOT EXISTS passed BOOLEAN NOT NULL DEFAULT FALSE;

CREATE TABLE IF NOT EXISTS minigame_scores (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  game_type VARCHAR(24) NOT NULL CHECK (game_type IN ('word_match', 'runner', 'meteor')),
  score INTEGER NOT NULL CHECK (score >= 0),
  distance INTEGER NOT NULL DEFAULT 0 CHECK (distance >= 0),
  metadata JSONB NOT NULL DEFAULT '{}'::jsonb,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS minigame_scores_user_created_idx ON minigame_scores (user_id, created_at DESC);

CREATE TABLE IF NOT EXISTS egg_types (
  type VARCHAR(16) PRIMARY KEY,
  name VARCHAR(64) NOT NULL,
  price INTEGER NOT NULL CHECK (price >= 0),
  hatch_duration_seconds INTEGER NOT NULL CHECK (hatch_duration_seconds > 0),
  drop_rates JSONB NOT NULL,
  description TEXT
);

CREATE TABLE IF NOT EXISTS user_eggs (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  egg_type VARCHAR(16) NOT NULL REFERENCES egg_types(type),
  quantity INTEGER NOT NULL DEFAULT 0 CHECK (quantity >= 0),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  UNIQUE (user_id, egg_type)
);

CREATE TABLE IF NOT EXISTS pets (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  name VARCHAR(48) NOT NULL UNIQUE,
  title VARCHAR(64),
  species VARCHAR(48) NOT NULL DEFAULT 'spirit',
  emoji VARCHAR(16),
  rarity VARCHAR(16) NOT NULL CHECK (rarity IN ('common', 'rare', 'epic', 'legendary')),
  description TEXT,
  image_data TEXT,
  image_url TEXT,
  unlock_cost INTEGER NOT NULL DEFAULT 50 CHECK (unlock_cost >= 0),
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

ALTER TABLE pets ADD COLUMN IF NOT EXISTS title VARCHAR(64);
ALTER TABLE pets ADD COLUMN IF NOT EXISTS emoji VARCHAR(16);
ALTER TABLE pets ADD COLUMN IF NOT EXISTS description TEXT;
ALTER TABLE pets ADD COLUMN IF NOT EXISTS image_data TEXT;
ALTER TABLE pets ADD COLUMN IF NOT EXISTS unlock_cost INTEGER NOT NULL DEFAULT 50;
ALTER TABLE pets ALTER COLUMN species SET DEFAULT 'spirit';
UPDATE pets SET image_data = image_url WHERE image_data IS NULL AND image_url IS NOT NULL;

CREATE OR REPLACE VIEW pet_catalog AS
SELECT id,
       name,
       title,
       species,
       emoji,
       rarity,
       description,
       COALESCE(image_data, image_url) AS image_data,
       unlock_cost,
       created_at
FROM pets;

CREATE TABLE IF NOT EXISTS user_pets (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  pet_id UUID NOT NULL REFERENCES pets(id),
  quantity INTEGER NOT NULL DEFAULT 1 CHECK (quantity >= 1),
  acquired_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  source VARCHAR(24) NOT NULL DEFAULT 'incubator' CHECK (source IN ('incubator', 'reward', 'admin')),
  UNIQUE (user_id, pet_id)
);

ALTER TABLE user_pets ADD COLUMN IF NOT EXISTS quantity INTEGER NOT NULL DEFAULT 1;

CREATE TABLE IF NOT EXISTS incubators (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  egg_type VARCHAR(16) NOT NULL CHECK (egg_type IN ('common', 'rare', 'epic')),
  start_time TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  hatch_duration_seconds INTEGER NOT NULL CHECK (hatch_duration_seconds > 0),
  claimed_at TIMESTAMPTZ,
  pet_id UUID REFERENCES pets(id),
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

DROP INDEX IF EXISTS one_active_incubator_per_user;
CREATE INDEX IF NOT EXISTS incubators_user_created_idx ON incubators(user_id, created_at DESC);

CREATE TABLE IF NOT EXISTS battle_matches (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  opponent_id UUID REFERENCES users(id) ON DELETE SET NULL,
  opponent_name VARCHAR(64) NOT NULL,
  player_score INTEGER NOT NULL DEFAULT 0,
  opponent_score INTEGER NOT NULL DEFAULT 0,
  result VARCHAR(16) NOT NULL CHECK (result IN ('win', 'lose', 'draw')),
  coins_reward INTEGER NOT NULL DEFAULT 0,
  trophy_reward INTEGER NOT NULL DEFAULT 0,
  xp_reward INTEGER NOT NULL DEFAULT 0,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS battle_matches_user_created_idx ON battle_matches(user_id, created_at DESC);

CREATE TABLE IF NOT EXISTS coop_rooms (
  id SERIAL PRIMARY KEY,
  room_code VARCHAR(6) UNIQUE NOT NULL,
  host_user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  guest_user_id UUID REFERENCES users(id) ON DELETE SET NULL,
  boss_max_hp INTEGER NOT NULL DEFAULT 300 CHECK (boss_max_hp > 0),
  boss_current_hp INTEGER NOT NULL DEFAULT 300 CHECK (boss_current_hp >= 0),
  shared_score INTEGER NOT NULL DEFAULT 0 CHECK (shared_score >= 0),
  combo_count INTEGER NOT NULL DEFAULT 0 CHECK (combo_count >= 0),
  assist_word_id UUID REFERENCES vocabulary_words(id) ON DELETE SET NULL,
  assist_from_user_id UUID REFERENCES users(id) ON DELETE SET NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'waiting' CHECK (status IN ('waiting', 'playing', 'victory')),
  reward_claimed_host BOOLEAN NOT NULL DEFAULT FALSE,
  reward_claimed_guest BOOLEAN NOT NULL DEFAULT FALSE,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS coop_rooms_code_idx ON coop_rooms(room_code);

CREATE TABLE IF NOT EXISTS app_seeds (
  name TEXT PRIMARY KEY,
  applied_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
`;

const VOCABULARY_SEED_KEY = 'vocabulary_csv_1000_v1';

export async function seedVocabularyIfEmpty(client) {
  const [countResult, seedMarkerResult] = await Promise.all([
    client.query('SELECT COUNT(*)::int AS count FROM vocabulary_words'),
    client.query('SELECT 1 FROM app_seeds WHERE name = $1', [VOCABULARY_SEED_KEY])
  ]);

  const existingCount = countResult.rows[0].count;
  if (existingCount > 0 && seedMarkerResult.rowCount > 0) {
    return { seeded: false, count: existingCount, inserted: 0 };
  }

  let inserted = 0;
  const chunkSize = 250;
  for (let start = 0; start < VOCABULARY_SEED.length; start += chunkSize) {
    const chunk = VOCABULARY_SEED.slice(start, start + chunkSize);
    const values = [];
    const placeholders = chunk.map((word, index) => {
      const base = index * 7;
      values.push(
        word.word_en,
        word.meaning_vi,
        word.difficulty_level,
        word.category,
        word.phonetic ?? null,
        word.audio_url ?? null,
        word.image_url ?? null
      );
      return `($${base + 1}, $${base + 2}, $${base + 3}, $${base + 4}, $${base + 5}, $${base + 6}, $${base + 7})`;
    });

    const result = await client.query(
      `INSERT INTO vocabulary_words
         (word_en, meaning_vi, difficulty_level, category, phonetic, audio_url, image_url)
       VALUES ${placeholders.join(', ')}
       ON CONFLICT DO NOTHING`,
      values
    );
    inserted += result.rowCount;
  }

  await client.query(
    'INSERT INTO app_seeds (name) VALUES ($1) ON CONFLICT (name) DO NOTHING',
    [VOCABULARY_SEED_KEY]
  );

  return { seeded: true, count: existingCount + inserted, inserted };
}

export async function seedDefaultAdminIfMissing(client) {
  const existingAdmin = await client.query(
    `SELECT id FROM users WHERE role = 'admin' AND deleted_at IS NULL LIMIT 1`
  );
  if (existingAdmin.rowCount > 0) {
    return { seeded: false };
  }

  const adminUsername = (env.ADMIN_USERNAME || 'admin').trim() || 'admin';
  const adminPassword = env.ADMIN_PASSWORD || '123456';
  const normalizedName = adminUsername.toLocaleLowerCase('en-US');
  const pinHash = await bcrypt.hash(adminPassword, 10);

  await client.query(
    `INSERT INTO users (explorer_name, explorer_name_normalized, pin_hash, role)
     VALUES ($1, $2, $3, 'admin')
     ON CONFLICT (explorer_name_normalized) DO UPDATE
       SET role = 'admin',
           pin_hash = EXCLUDED.pin_hash,
           deleted_at = NULL,
           updated_at = NOW()`,
    [adminUsername, normalizedName, pinHash]
  );
  return { seeded: true, username: adminUsername };
}

export async function initializeDatabase() {
  await query(SCHEMA_SQL);

  await withTransaction(async (client) => {
    for (const egg of EGG_TYPES_SEED) {
      await client.query(
        `INSERT INTO egg_types (type, name, price, hatch_duration_seconds, drop_rates, description)
         VALUES ($1, $2, $3, $4, $5::jsonb, $6)
         ON CONFLICT (type) DO UPDATE
           SET name = EXCLUDED.name,
               price = EXCLUDED.price,
               hatch_duration_seconds = EXCLUDED.hatch_duration_seconds,
               drop_rates = EXCLUDED.drop_rates,
               description = EXCLUDED.description`,
        [egg.type, egg.name, egg.price, egg.hatchDurationSeconds, JSON.stringify(egg.dropRates), egg.description]
      );
    }

    const petCountRes = await client.query('SELECT COUNT(*)::int AS count FROM pets');
    if (petCountRes.rows[0].count === 0) {
      for (const pet of PETS_SEED) {
        await client.query(
          `INSERT INTO pets (name, title, species, emoji, rarity, description, unlock_cost)
           VALUES ($1, $2, $3, $4, $5, $6, $7)
           ON CONFLICT (name) DO NOTHING`,
          [pet.name, pet.title, pet.species, pet.emoji, pet.rarity, pet.description, pet.unlockCost]
        );
      }
    } else {
      for (const pet of PETS_SEED) {
        await client.query(
          `UPDATE pets
           SET title = COALESCE(title, $2),
               emoji = COALESCE(emoji, $3),
               description = COALESCE(description, $4),
               unlock_cost = CASE WHEN unlock_cost = 50 THEN $5 ELSE unlock_cost END
           WHERE name = $1`,
          [pet.name, pet.title, pet.emoji, pet.description, pet.unlockCost]
        );
      }
    }

    const adminResult = await seedDefaultAdminIfMissing(client);
    if (adminResult.seeded) {
      console.log(`Seeded default admin account "${adminResult.username}".`);
    }

    const vocabResult = await seedVocabularyIfEmpty(client);
    if (vocabResult.seeded) {
      console.log(`Seeded ${vocabResult.inserted} words into vocabulary_words (total ${vocabResult.count}).`);
    }

    const questionCountRes = await client.query('SELECT COUNT(*)::int AS count FROM vocabulary');
    if (questionCountRes.rows[0].count === 0) {
      await client.query(`
        INSERT INTO vocabulary (zone, level, prompt, answer, translation, choices, category) VALUES
          ('reading', 1, '🍎', 'Apple', 'Quả táo', '["Quả táo", "Quả chuối", "Quả cam", "Quả nho"]', 'Fruits'),
          ('reading', 1, '🐱', 'Cat', 'Con mèo', '["Con mèo", "Con chó", "Con chim", "Con cá"]', 'Animals'),
          ('reading', 1, '☀️', 'Sun', 'Mặt trời', '["Mặt trời", "Mặt trăng", "Ngôi sao", "Đám mây"]', 'Nature'),
          ('reading', 1, '🐶', 'Dog', 'Con chó', '["Con chó", "Con mèo", "Con vịt", "Con cáo"]', 'Animals'),
          ('writing', 1, 'Quả táo', 'Apple', 'Quả táo', '["Apple", "Banana", "Orange", "Grape"]', 'Fruits'),
          ('writing', 1, 'Con mèo', 'Cat', 'Con mèo', '["Cat", "Dog", "Bird", "Fish"]', 'Animals'),
          ('writing', 1, 'Mặt trời', 'Sun', 'Mặt trời', '["Sun", "Moon", "Star", "Cloud"]', 'Nature'),
          ('writing', 1, 'Con chó', 'Dog', 'Con chó', '["Dog", "Cat", "Duck", "Fox"]', 'Animals'),
          ('listening', 1, 'What is red and grows on a tree?', 'Apple', 'Quả táo', '["Apple", "Banana", "Orange", "Grape"]', 'Fruits'),
          ('listening', 1, 'Which pet says meow?', 'Cat', 'Con mèo', '["Cat", "Dog", "Bird", "Fish"]', 'Animals'),
          ('speaking', 1, 'Say the word: 🍎', 'Apple', 'Quả táo', '["Apple", "Banana", "Orange", "Grape"]', 'Fruits'),
          ('speaking', 1, 'Say the word: 🐱', 'Cat', 'Con mèo', '["Cat", "Dog", "Bird", "Fish"]', 'Animals')
      `);
    }
  });
}
