import { after, before, test } from 'node:test';
import assert from 'node:assert/strict';

process.env.NODE_ENV = 'test';
process.env.DATABASE_URL = 'postgresql://test:test@localhost:5432/test';
process.env.JWT_SECRET = 'test-only-secret-with-at-least-32-characters';

const { createApp } = await import('../app.js');
const { env } = await import('../src/config/env.js');
const { signAccessToken, signAdminToken, verifyAccessToken } = await import('../src/utils/jwt.js');

let server;
let baseUrl;

before(async () => {
  const app = createApp();
  server = await new Promise((resolve) => {
    const s = app.listen(0, '127.0.0.1', () => resolve(s));
  });
  const addr = server.address();
  baseUrl = `http://127.0.0.1:${addr.port}`;
});

after(async () => {
  if (server) {
    await new Promise((resolve) => server.close(resolve));
  }
});

test('unknown route returns standard { error: { code, message } } JSON', async () => {
  const res = await fetch(`${baseUrl}/api/v1/does-not-exist`);
  assert.equal(res.status, 404);
  const body = await res.json();
  assert.equal(body.error.code, 'not_found');
  assert.equal(typeof body.error.message, 'string');
});

test('protected endpoints require Bearer token and return standard error JSON', async () => {
  const endpoints = [
    ['GET', '/api/v1/users/me'],
    ['GET', '/api/v1/progress'],
    ['POST', '/api/v1/progress/complete'],
    ['POST', '/api/v1/minigames/score'],
    ['GET', '/api/v1/minigames/records'],
    ['GET', '/api/v1/pets/state'],
    ['POST', '/api/v1/pets/eggs/buy'],
    ['POST', '/api/v1/pets/incubator/start'],
    ['POST', '/api/v1/pets/incubator/hatch'],
    ['POST', '/api/v1/battles/quick-match']
  ];

  for (const [method, path] of endpoints) {
    const res = await fetch(`${baseUrl}${path}`, {
      method,
      headers: method === 'POST' ? { 'Content-Type': 'application/json' } : {},
      body: method === 'POST' ? '{}' : undefined
    });
    assert.equal(res.status, 401, `Expected 401 for ${method} ${path}`);
    const body = await res.json();
    assert.equal(body.error.code, 'unauthorized');
    assert.equal(typeof body.error.message, 'string');
  }
});

test('auth register/login validation returns 400 standard error JSON before DB', async () => {
  const res = await fetch(`${baseUrl}/api/auth/register`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ explorerName: 'x', pin: 'abc' })
  });
  assert.equal(res.status, 400);
  const body = await res.json();
  assert.equal(body.error.code, 'validation_error');
  assert.equal(typeof body.error.message, 'string');
});

test('Web Admin static pages and assets are served at /admin and /admin.html', async () => {
  for (const path of ['/admin', '/admin/', '/admin.html']) {
    const res = await fetch(`${baseUrl}${path}`);
    assert.equal(res.status, 200, `Expected 200 for ${path}`);
    const html = await res.text();
    assert.match(html, /Adventure Admin/);
  }
  const cssRes = await fetch(`${baseUrl}/admin/styles.css`);
  assert.equal(cssRes.status, 200);
  const jsRes = await fetch(`${baseUrl}/admin/app.js`);
  assert.equal(jsRes.status, 200);
});

test('admin API routes enforce admin JWT role', async () => {
  const unauth = await fetch(`${baseUrl}/api/admin/overview`);
  assert.equal(unauth.status, 401);

  const playerToken = signAccessToken({
    id: '93e1af55-837a-4f20-8ea9-152d0dd5a990',
    explorer_name: 'Mia'
  });
  const forbidden = await fetch(`${baseUrl}/api/admin/overview`, {
    headers: { Authorization: `Bearer ${playerToken}` }
  });
  assert.equal(forbidden.status, 403);
  const forbiddenBody = await forbidden.json();
  assert.equal(forbiddenBody.error.code, 'forbidden');

  const adminToken = signAdminToken('admin');
  assert.equal(typeof adminToken, 'string');
});

test('POST /api/admin/login validates input and authenticates configured admin credentials', async () => {
  const badRes = await fetch(`${baseUrl}/api/admin/login`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ username: '', password: '' })
  });
  assert.equal(badRes.status, 400);
  const badBody = await badRes.json();
  assert.equal(badBody.error.code, 'validation_error');

  const prevUser = env.ADMIN_USERNAME;
  const prevPass = env.ADMIN_PASSWORD;
  env.ADMIN_USERNAME = 'admin';
  env.ADMIN_PASSWORD = 'test-admin-password';
  try {
    const okRes = await fetch(`${baseUrl}/api/admin/login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username: 'admin', password: 'test-admin-password' })
    });
    assert.equal(okRes.status, 200);
    const okBody = await okRes.json();
    assert.equal(okBody.tokenType, 'Bearer');
    const claims = verifyAccessToken(okBody.accessToken);
    assert.equal(claims.sub, 'admin');
    assert.equal(claims.role, 'admin');
  } finally {
    env.ADMIN_USERNAME = prevUser;
    env.ADMIN_PASSWORD = prevPass;
  }
});
