import { test } from 'node:test';
import assert from 'node:assert/strict';

process.env.NODE_ENV = 'test';
process.env.DATABASE_URL = 'postgresql://test:test@localhost:5432/test';
process.env.JWT_SECRET = 'test-only-secret-with-at-least-32-characters';

const { isLevelPassed, computeUnlockedLevel } = await import('../src/controllers/progressController.js');
const { pickRarityByDropRates } = await import('../src/services/petService.js');
const { signAccessToken, verifyAccessToken } = await import('../src/utils/jwt.js');
const { VOCABULARY_SEED } = await import('../src/seeds/vocabularySeed.js');
const { EGG_TYPES_SEED, PETS_SEED } = await import('../src/db/initDb.js');

test('progress passing rule requires >= 0.8 for study zones and 8/8 for match', () => {
  assert.equal(isLevelPassed('listening', 8, 10), true);
  assert.equal(isLevelPassed('listening', 7, 10), false);
  assert.equal(isLevelPassed('speaking', 4, 5), true);
  assert.equal(isLevelPassed('reading', 8, 10), true);
  assert.equal(isLevelPassed('writing', 7, 10), false);

  assert.equal(isLevelPassed('match', 8, 8), true);
  assert.equal(isLevelPassed('match', 7, 8), false);
  assert.equal(isLevelPassed('match', 6, 6), false);
});

test('computeUnlockedLevel advances sequentially through completed levels', () => {
  assert.equal(computeUnlockedLevel([]), 1);
  assert.equal(computeUnlockedLevel([1]), 2);
  assert.equal(computeUnlockedLevel([1, 2, 3]), 4);
  assert.equal(computeUnlockedLevel([1, 3]), 2);
  assert.equal(computeUnlockedLevel(Array.from({ length: 50 }, (_, i) => i + 1)), 50);
});

test('weighted drop_rates picker respects probability buckets', () => {
  const dropRates = { common: 70, rare: 25, epic: 4, legendary: 1 };
  const available = ['common', 'rare', 'epic', 'legendary'];

  assert.equal(pickRarityByDropRates(dropRates, available, () => 0.0), 'common');
  assert.equal(pickRarityByDropRates(dropRates, available, () => 0.69), 'common');
  assert.equal(pickRarityByDropRates(dropRates, available, () => 0.70), 'rare');
  assert.equal(pickRarityByDropRates(dropRates, available, () => 0.949), 'rare');
  assert.equal(pickRarityByDropRates(dropRates, available, () => 0.95), 'epic');
  assert.equal(pickRarityByDropRates(dropRates, available, () => 0.99), 'legendary');
});

test('JWT signing and verification round-trips user claims via jsonwebtoken', () => {
  const user = { id: '93e1af55-837a-4f20-8ea9-152d0dd5a990', explorer_name: 'Mia Explorer' };
  const token = signAccessToken(user);
  const payload = verifyAccessToken(token);
  assert.equal(payload.sub, user.id);
  assert.equal(payload.name, user.explorer_name);
});

test('vocabulary seed has >= 50 unique valid words distributed across multiple levels', () => {
  assert.ok(VOCABULARY_SEED.length >= 50, `Expected >= 50 words, got ${VOCABULARY_SEED.length}`);
  const levels = new Set(VOCABULARY_SEED.map((w) => w.difficulty_level));
  assert.ok(levels.size >= 3, 'Expected words distributed across at least 3 levels');

  const uniqueLower = new Set();
  for (const item of VOCABULARY_SEED) {
    assert.match(item.word_en, /^[A-Za-z]{2,12}$/);
    assert.ok(item.meaning_vi.trim().length > 0);
    assert.ok(item.category.trim().length > 0);
    const key = item.word_en.toLowerCase();
    assert.equal(uniqueLower.has(key), false, `Duplicate seed word: ${item.word_en}`);
    uniqueLower.add(key);
  }
});

test('egg types and pets seeds are valid', () => {
  assert.equal(EGG_TYPES_SEED.length, 3);
  for (const egg of EGG_TYPES_SEED) {
    const sum = Object.values(egg.dropRates).reduce((a, b) => a + b, 0);
    assert.equal(sum, 100, `Expected dropRates sum to be 100 for ${egg.type}`);
  }
  assert.ok(PETS_SEED.length >= 7);
});
