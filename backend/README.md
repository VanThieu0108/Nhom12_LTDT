# Kids English Adventure Backend

Node.js 20+, Express, and PostgreSQL REST API (`pg`, `bcryptjs`, `jsonwebtoken`, `cors`, `dotenv`).

## Quick Start

1. Copy `.env.example` to `.env` and configure:
   - `DATABASE_URL` (PostgreSQL connection string)
   - `JWT_SECRET` (secret key for signing JWT access tokens)
   - `PORT` (defaults to `3000`)
   - `ADMIN_USERNAME` and `ADMIN_PASSWORD` (required to log into `/admin`)
2. Install dependencies:
   ```bash
   npm install
   ```
3. Start the server:
   ```bash
   npm start
   ```
   On startup, `app.js` automatically initializes required PostgreSQL tables, seeds egg types and pets, and seeds 90 sample English vocabulary words across levels 1–3 into `vocabulary_words` if the table is empty.

## Endpoints

- `GET /health` -> `{ "status": "ok" }`
- `POST /api/auth/register`
- `POST /api/auth/login`
- `GET /api/auth/me`
- `GET /api/v1/users/me`
- `GET /api/v1/vocabulary/levels`
- `GET /api/v1/vocabulary/categories`
- `GET /api/v1/vocabulary`
- `GET /api/v1/progress`
- `POST /api/v1/progress/complete`
- `POST /api/v1/minigames/score`
- `GET /api/v1/minigames/records`
- `GET /api/v1/pets/state`
- `POST /api/v1/pets/eggs/buy`
- `POST /api/v1/pets/incubator/start`
- `POST /api/v1/pets/incubator/hatch`
- `GET /api/v1/leaderboard`
- `POST /api/v1/battles/quick-match`
- Web Admin UI: `GET /admin` and `GET /admin.html`
- Admin APIs: `POST /api/admin/login`, `GET /api/admin/overview`, `/api/admin/users`, `/api/admin/words`, `/api/admin/vocabulary`, `/api/admin/pets`

## Tests

```bash
npm test
```
