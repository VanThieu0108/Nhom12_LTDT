import { Router } from 'express';
import { asyncHandler } from '../utils/asyncHandler.js';
import { requireAuth } from '../middleware/auth.js';
import * as controller from '../controllers/petController.js';

const router = Router();
router.get('/state', requireAuth, asyncHandler(controller.getState));
router.post('/eggs/buy', requireAuth, asyncHandler(controller.buyEgg));
router.post('/incubator/start', requireAuth, asyncHandler(controller.startIncubator));
router.post('/incubator/hatch', requireAuth, asyncHandler(controller.hatchIncubator));

export default router;
