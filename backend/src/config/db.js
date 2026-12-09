import pg from 'pg';
import { env } from './env.js';

const { Pool } = pg;

function resolveSslConfig() {
  if (env.DATABASE_SSL === 'true') {
    return { rejectUnauthorized: false };
  }
  if (env.DATABASE_SSL === 'false') {
    return undefined;
  }
  if (env.NODE_ENV === 'production' || /sslmode=require/i.test(env.DATABASE_URL)) {
    return { rejectUnauthorized: false };
  }
  return undefined;
}

let poolInstance = null;

export function getPool() {
  if (!poolInstance) {
    if (!env.DATABASE_URL) {
      throw new Error('DATABASE_URL environment variable is not configured.');
    }
    poolInstance = new Pool({
      connectionString: env.DATABASE_URL,
      ssl: resolveSslConfig(),
      max: 20,
      idleTimeoutMillis: 30_000,
      connectionTimeoutMillis: 5_000,
      application_name: 'kids-english-api'
    });

    poolInstance.on('error', (error) => {
      console.error('Unexpected PostgreSQL idle client error', error);
    });
  }
  return poolInstance;
}

export async function query(text, values) {
  return getPool().query(text, values);
}

export async function withTransaction(work) {
  const client = await getPool().connect();
  try {
    await client.query('BEGIN');
    const result = await work(client);
    await client.query('COMMIT');
    return result;
  } catch (error) {
    await client.query('ROLLBACK');
    throw error;
  } finally {
    client.release();
  }
}

export async function closePool() {
  if (poolInstance) {
    await poolInstance.end();
    poolInstance = null;
  }
}
