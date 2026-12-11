import { resolve } from 'node:path';
import { fileURLToPath, pathToFileURL } from 'node:url';
import express from 'express';
import cors from 'cors';
import { corsOrigins, env, validateEnv } from './src/config/env.js';
import { closePool, query } from './src/config/db.js';
import { initializeDatabase } from './src/db/initDb.js';
import authRoutes from './src/routes/auth.routes.js';
import vocabularyRoutes from './src/routes/vocabulary.routes.js';
import userRoutes from './src/routes/user.routes.js';
import progressRoutes from './src/routes/progress.routes.js';
import minigameRoutes from './src/routes/minigame.routes.js';
import petRoutes from './src/routes/pet.routes.js';
import leaderboardRoutes from './src/routes/leaderboard.routes.js';
import battleRoutes from './src/routes/battle.routes.js';
import coopRoutes from './src/routes/coop.routes.js';
import adminRoutes from './src/routes/admin.routes.js';
import { notFoundHandler, errorHandler } from './src/middleware/errorHandler.js';
import { asyncHandler } from './src/utils/asyncHandler.js';
import { HttpError } from './src/utils/httpError.js';

export function createApp() {
  const app = express();
  app.disable('x-powered-by');

  app.use(cors({
    origin(origin, callback) {
      if (!origin || corsOrigins.length === 0 || corsOrigins.includes('*') || corsOrigins.includes(origin)) {
        callback(null, true);
        return;
      }
      callback(new HttpError(403, 'Origin is not allowed by CORS.', 'cors_origin_denied'));
    },
    credentials: false
  }));

  app.use(express.json({ limit: '2mb' }));

  const adminDir = fileURLToPath(new URL('./admin/', import.meta.url));
  const adminIndex = fileURLToPath(new URL('./admin/index.html', import.meta.url));
  app.use('/admin', express.static(adminDir));
  app.get('/admin.html', (_request, response) => {
    response.sendFile(adminIndex);
  });

  app.get('/', (_request, response) => {
    response.json({
      name: 'Kids English Adventure API',
      status: 'running',
      health: '/health',
      admin: '/admin',
      endpoints: [
        '/api/auth/register',
        '/api/auth/login',
        '/api/v1/vocabulary',
        '/api/v1/vocabulary/levels',
        '/api/v1/users/me',
        '/api/v1/progress',
        '/api/v1/progress/complete',
        '/api/v1/minigames/score',
        '/api/v1/minigames/records',
        '/api/v1/pets/state',
        '/api/v1/pets/eggs/buy',
        '/api/v1/pets/incubator/start',
        '/api/v1/pets/incubator/hatch',
        '/api/v1/leaderboard',
        '/api/v1/battles/quick-match'
      ]
    });
  });

  app.get('/health', asyncHandler(async (_request, response) => {
    await query('SELECT 1');
    response.json({ status: 'ok' });
  }));

  app.use('/api/auth', authRoutes);
  app.use('/api/v1/vocabulary', vocabularyRoutes);
  app.use('/api/v1/users', userRoutes);
  app.use('/api/v1/progress', progressRoutes);
  app.use('/api/v1/minigames', minigameRoutes);
  app.use('/api/v1/pets', petRoutes);
  app.use('/api/v1/leaderboard', leaderboardRoutes);
  app.use('/api/v1/battles', battleRoutes);
  app.use('/api/v1/coop', coopRoutes);
  app.use('/api/admin', adminRoutes);

  app.use(notFoundHandler);
  app.use(errorHandler);
  return app;
}

export async function startServer() {
  validateEnv();
  await query('SELECT 1');
  await initializeDatabase();

  const app = createApp();
  const server = await new Promise((resolvePromise, rejectPromise) => {
    const instance = app.listen(env.PORT, () => resolvePromise(instance));
    instance.once('error', rejectPromise);
  });

  console.log(`Kids English API listening on port ${env.PORT}`);

  let shuttingDown = false;
  const shutdown = async (signal) => {
    if (shuttingDown) return;
    shuttingDown = true;
    console.log(`Received ${signal}; shutting down.`);
    await new Promise((done) => server.close(done));
    await closePool();
    process.exit(0);
  };

  process.once('SIGINT', () => shutdown('SIGINT'));
  process.once('SIGTERM', () => shutdown('SIGTERM'));
  return server;
}

if (process.argv[1] && import.meta.url === pathToFileURL(resolve(process.argv[1])).href) {
  startServer().catch(async (error) => {
    console.error('Server startup failed:', error);
    await closePool();
    process.exit(1);
  });
}
