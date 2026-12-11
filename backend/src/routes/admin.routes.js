import { Router } from 'express';
import { asyncHandler } from '../utils/asyncHandler.js';
import { requireAdmin } from '../middleware/requireAdmin.js';
import * as controller from '../controllers/adminController.js';

const router = Router();

router.post('/login', asyncHandler(controller.login));
router.use(requireAdmin);
router.get('/overview', asyncHandler(controller.overview));
router.get('/users', asyncHandler(controller.listUsers));
router.put('/users/:id', asyncHandler(controller.updateUser));
router.delete('/users/:id', asyncHandler(controller.deleteUser));
router.get('/words', asyncHandler(controller.listWords));
router.post('/words', asyncHandler(controller.createWord));
router.put('/words/:id', asyncHandler(controller.updateWord));
router.delete('/words/:id', asyncHandler(controller.deleteWord));
router.get('/vocabulary', asyncHandler(controller.listVocabulary));
router.post('/vocabulary', asyncHandler(controller.createVocabulary));
router.put('/vocabulary/:id', asyncHandler(controller.updateVocabulary));
router.delete('/vocabulary/:id', asyncHandler(controller.deleteVocabulary));
router.get('/pets', asyncHandler(controller.listPets));
router.post('/pets', asyncHandler(controller.createPet));
router.put('/pets/:id', asyncHandler(controller.updatePet));
router.delete('/pets/:id', asyncHandler(controller.deletePet));

export default router;
