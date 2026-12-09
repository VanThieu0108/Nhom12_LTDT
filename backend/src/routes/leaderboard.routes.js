import { Router } from 'express';
import { asyncHandler } from '../utils/asyncHandler.js';
import { optionalAuth } from '../middleware/auth.js';
import * as controller from '../controllers/leaderboardController.js';

const router = Router();
router.get('/', optionalAuth, asyncHandler(controller.getLeaderboard));

export default router;
