import * as vocabularyModel from '../models/vocabularyModel.js';
import { HttpError } from '../utils/httpError.js';
import { parseIntInRange, validationError } from '../utils/validation.js';

const ALLOWED_ORDERS = new Set([
  'random',
  'difficulty',
  'listening',
  'speaking',
  'reading',
  'writing'
]);

export async function levels(_request, response) {
  const data = await vocabularyModel.listVocabularyLevels(null);
  response.json({ success: true, data });
}

export async function categories(request, response) {
  const rawLevel = request.query.level;
  const level = rawLevel === undefined || rawLevel === ''
    ? undefined
    : parseIntInRange(rawLevel, { min: 1, max: 100, field: 'level' });

  const data = await vocabularyModel.listVocabularyCategories(null, level);
  response.json({ success: true, data });
}

export async function list(request, response) {
  const rawOrder = request.query.order;
  const order = rawOrder === undefined || rawOrder === '' ? 'random' : String(rawOrder).trim();
  if (!ALLOWED_ORDERS.has(order)) {
    throw validationError('Invalid order parameter.');
  }

  const rawLevel = request.query.level;
  const level = rawLevel === undefined || rawLevel === ''
    ? undefined
    : parseIntInRange(rawLevel, { min: 1, max: 100, field: 'level' });

  if (order === 'random' && level === undefined) {
    throw validationError('A vocabulary level is required for random ordering.');
  }

  const rawCategory = request.query.category;
  let category;
  if (rawCategory !== undefined && String(rawCategory).trim() !== '') {
    category = String(rawCategory).trim();
    if (category.length > 50) {
      throw validationError('Category must be 50 characters or fewer.');
    }
  }

  const limit = parseIntInRange(request.query.limit, { min: 1, max: 50, fallback: 10, field: 'limit' });
  const offset = parseIntInRange(request.query.offset, { min: 0, max: 5000, fallback: 0, field: 'offset' });

  const data = await vocabularyModel.searchVocabulary(null, { level, category, limit, offset, order });
  if (!data.length) {
    throw new HttpError(404, 'No vocabulary is available for these filters.', 'vocabulary_not_found');
  }
  response.json({ success: true, data });
}
