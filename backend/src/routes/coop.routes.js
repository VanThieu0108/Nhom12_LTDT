import { Router } from 'express';
import { asyncHandler } from '../utils/asyncHandler.js';
import { requireAuth } from '../middleware/auth.js';
import * as controller from '../controllers/coopController.js';

const router = Router();
router.post('/rooms', requireAuth, asyncHandler(controller.createRoom));
router.post('/rooms/join', requireAuth, asyncHandler(controller.joinRoom));
router.get('/rooms/:roomCode', requireAuth, asyncHandler(controller.getRoom));
router.post('/rooms/:roomCode/attack', requireAuth, asyncHandler(controller.attackBoss));
router.post('/rooms/:roomCode/assist', requireAuth, asyncHandler(controller.requestAssist));
router.post('/rooms/:roomCode/claim', requireAuth, asyncHandler(controller.claimReward));

export default router;
