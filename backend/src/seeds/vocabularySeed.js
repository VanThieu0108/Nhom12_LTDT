import { readFileSync } from 'node:fs';
import { csvObjects } from '../utils/csv.js';

const CSV_PATH = new URL('../../data/vocabulary.csv', import.meta.url);

export function loadVocabularySeedFromCsv(csvPath = CSV_PATH) {
  const text = readFileSync(csvPath, 'utf8');
  const rows = csvObjects(text, ['word_en', 'meaning_vi', 'difficulty_level', 'category']);

  return rows.map((row, index) => {
    const wordEn = String(row.word_en ?? '').trim();
    const meaningVi = String(row.meaning_vi ?? '').trim();
    const category = String(row.category ?? '').trim();
    const difficultyLevel = Number(row.difficulty_level);

    if (!wordEn || !meaningVi || !category || !Number.isInteger(difficultyLevel) || difficultyLevel < 1 || difficultyLevel > 100) {
      throw new Error(`Invalid vocabulary CSV row ${index + 2}`);
    }

    return {
      word_en: wordEn,
      meaning_vi: meaningVi,
      phonetic: row.phonetic ? String(row.phonetic).trim() : null,
      audio_url: row.audio_url ? String(row.audio_url).trim() : null,
      image_url: row.image_url ? String(row.image_url).trim() : null,
      difficulty_level: difficultyLevel,
      category
    };
  });
}

export const VOCABULARY_SEED = loadVocabularySeedFromCsv();
