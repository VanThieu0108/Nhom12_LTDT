import test from 'node:test';
import assert from 'node:assert/strict';
import { readFile } from 'node:fs/promises';
import { csvObjects, parseCsv } from '../src/utils/csv.js';
import { parseVocabularyCsv } from '../src/scripts/importVocabulary.js';

test('CSV parser supports quoted commas, escaped quotes, and CRLF rows', () => {
  assert.deepEqual(parseCsv('word,meaning\r\n"red, apple","A ""fruit"""\r\n'), [
    ['word', 'meaning'],
    ['red, apple', 'A "fruit"']
  ]);
});

test('CSV object parser strips BOM and validates required headers and row widths', () => {
  assert.deepEqual(csvObjects('\uFEFFword_en,meaning_vi\nCat,Con mèo\n', ['word_en', 'meaning_vi']), [
    { word_en: 'Cat', meaning_vi: 'Con mèo' }
  ]);
  assert.throws(() => csvObjects('word_en\nCat,Extra\n', ['word_en']), /expected 1/);
  assert.throws(() => csvObjects('word_en\nCat\n', ['word_en', 'meaning_vi']), /missing required columns/);
});

test('vocabulary CSV validates rows and normalizes optional media fields', () => {
  const rows = parseVocabularyCsv(
    'word_en,meaning_vi,difficulty_level,category,phonetic,audio_url,image_url\n' +
    'Apple,Quả táo,1,Fruits,/ˈæp.əl/,,\n'
  );
  assert.deepEqual(rows[0], {
    word_en: 'Apple',
    meaning_vi: 'Quả táo',
    difficulty_level: 1,
    category: 'Fruits',
    phonetic: '/ˈæp.əl/',
    audio_url: null,
    image_url: null
  });
  assert.throws(() => parseVocabularyCsv(
    'word_en,meaning_vi,difficulty_level,category\nDog,Con chó,0,Animals\n'
  ), /Invalid CSV row 2/);
});

test('default dictionary provides 50 disjoint eight-word Match stages in increasing difficulty order', async () => {
  const rows = parseVocabularyCsv(
    await readFile(new URL('../data/vocabulary.csv', import.meta.url), 'utf8')
  );
  const matchWords = rows
    .filter(({ word_en }) => /^[A-Za-z]{2,12}$/.test(word_en))
    .sort((left, right) =>
      left.difficulty_level - right.difficulty_level ||
      left.word_en.length - right.word_en.length ||
      left.word_en.toLowerCase().localeCompare(right.word_en.toLowerCase())
    );

  assert.ok(matchWords.length >= 50 * 8);
  const stages = Array.from({ length: 50 }, (_, stage) =>
    matchWords.slice(stage * 8, stage * 8 + 8)
  );
  assert.ok(stages.every((stage) => stage.length === 8));

  const stageWords = stages.flat().map(({ word_en }) => word_en.toLowerCase());
  assert.equal(new Set(stageWords).size, stageWords.length);
  for (let stage = 1; stage < stages.length; stage += 1) {
    assert.ok(
      stages[stage][0].difficulty_level >= stages[stage - 1][0].difficulty_level,
      `Stage ${stage + 1} should not be easier than stage ${stage}`
    );
  }
});
