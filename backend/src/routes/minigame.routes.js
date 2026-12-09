import { Router } from 'express';
import { asyncHandler } from '../utils/asyncHandler.js';
import { requireAuth } from '../middleware/auth.js';
import * as controller from '../controllers/minigameController.js';

const router = Router();
router.post('/score', requireAuth, asyncHandler(controller.saveScore));
router.get('/records', requireAuth, asyncHandler(controller.getRecords));

export default router;
