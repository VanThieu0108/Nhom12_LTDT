import { Router } from 'express';
import { asyncHandler } from '../utils/asyncHandler.js';
import { requireAuth } from '../middleware/auth.js';
import * as controller from '../controllers/progressController.js';

const router = Router();
router.get('/', requireAuth, asyncHandler(controller.getProgress));
router.post('/complete', requireAuth, asyncHandler(controller.completeProgress));

export default router;
