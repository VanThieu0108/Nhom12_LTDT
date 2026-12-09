import { Router } from 'express';
import { asyncHandler } from '../utils/asyncHandler.js';
import { requireAuth } from '../middleware/auth.js';
import * as controller from '../controllers/userController.js';

const router = Router();
router.get('/me', requireAuth, asyncHandler(controller.me));

export default router;
