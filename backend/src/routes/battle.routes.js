import { Router } from 'express';
import { asyncHandler } from '../utils/asyncHandler.js';
import { requireAuth } from '../middleware/auth.js';
import * as controller from '../controllers/battleController.js';

const router = Router();
router.post('/quick-match', requireAuth, asyncHandler(controller.quickMatch));

export default router;
