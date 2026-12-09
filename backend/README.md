# Kids English Adventure Backend

Node.js 20+, Express, and PostgreSQL REST API (`pg`, `bcryptjs`, `jsonwebtoken`, `cors`, `dotenv`).

## Quick Start

<<<<<<< HEAD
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
=======
1. Copy `.env.example` to `.env` and set a unique `JWT_SECRET` (at least 32 characters).
2. Run `docker compose up -d` to start local PostgreSQL and Redis, then run `npm install`.
3. Run `npm run migrate` to create the schema and seed sample vocabulary, pets, and the bundled vocabulary dictionary. The dictionary import is safe to repeat and skips existing entries.
4. Run `npm run dev`. `GET /health` checks PostgreSQL and Redis.
>>>>>>> TrongMinh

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
<<<<<<< HEAD
=======

The Android debug build connects to the development backend through the
emulator's `10.0.2.2` host alias. For a physical phone, build with
`-PVOCABULARY_API_BASE_URL=http://<computer-LAN-IP>:3000` while both devices are
on the same trusted network. Release builds should use an HTTPS API URL.

`word_en` and `meaning_vi` are stored as vocabulary dictionary entries, separate
from quiz questions in `vocabulary`. Quiz-question levels also include category,
phonetic, and image metadata, so existing lesson routes keep working.
The Word Match trail requests eight unique words per stage using the global
difficulty order (dictionary tier, then word length), with an offset of
`(stage - 1) * 8`. The migration command imports the bundled 1,000-word CSV,
providing enough distinct short words for all 50 stages; each stage uses its
own non-overlapping section of the ordered dictionary. The Android app also
bundles the 921 eligible unique entries and uses the matching stage locally if
the API is unavailable. Re-run `npm run migrate` after deploying this change
so existing databases receive the bundled words.
Listening uses the same global tier/length difficulty order and requests ten
unique words or phrases per lesson with `offset=(level - 1) * 20`. The 20-row
stride spreads 50 lessons across the dictionary's three difficulty tiers while
keeping each lesson's ten answers unique. Its ordering accepts English words
and space/hyphen-separated phrases up to 60 characters.
Speaking uses the same 20-row difficulty stride and requests ten unique prompts
per lesson. Levels 1–30 practice the vocabulary directly, levels 31–40 wrap
items in short spoken phrases, and levels 41–50 use longer sentence prompts.
Reading uses the same 20-row stride and ten unique words or phrases per lesson.
The Android lesson adds progressively longer context from single-word reading
at levels 1–15 to phrases at 16–30, sentence context at 31–40, and short
paragraph context at 41–50. Reading completion is tracked independently on the
device; learners need at least 8 correct answers out of 10 to unlock the next
level.
Writing uses the same 20-row stride and ten unique spelling prompts per lesson.
The ordered vocabulary progresses from shorter words toward longer and more
complex entries; levels 41–50 practice a short sentence assembled from each
entry. Writing progress is stored separately on the device, and 8 correct
answers out of 10 unlock the next level.

### Word Match 50-level trail

The Android Match level map is opened from the arcade or the home-screen Match
shortcut. Level 1 is initially available; completing its eight pairs unlocks
Level 2, continuing sequentially through Level 50. Completion state is stored
on the device with Android `SharedPreferences`, so it survives app restarts but
is not synchronized between devices or accounts. No database migration is
needed for this local progression.

Restart the backend after updating its source, then verify the first and last
stage with `GET /api/v1/vocabulary?limit=8&order=difficulty&offset=0` and
`GET /api/v1/vocabulary?limit=8&order=difficulty&offset=392`. Build and install
the updated Android app; every stage uses an offset of `(level - 1) * 8`.

Study levels unlock in order within each learning zone. Level 1 is open by
default; the learner must answer at least 80% correctly to pass and unlock the
next level. Failed attempts can be retried, but do not grant gold or trophy
points. The study-zone response includes an `unlocked` flag for each available
zone/level, and progress entries include `passed`.

## Admin website

Open `http://localhost:3000/admin` to manage the app. Configure `ADMIN_USERNAME`
and a unique `ADMIN_PASSWORD` (at least 16 characters) in `.env` before signing
in. The admin session is a short-lived bearer token stored for the current browser
tab. The dashboard shows app usage and lets administrators view players and
imported dictionary entries, create/edit/delete quiz questions and pets. A pet
cannot be deleted while it is in a player's collection.

Level completion body: `{ "answers": [{ "questionId": "uuid", "answer": "Apple" }] }`.
Minigame score body: `{ "gameType": "word_match", "score": 80, "distance": 0, "metadata": {} }`.
Egg incubation body: `{ "eggType": "common" }`. Hatch time is checked against the
database clock and cannot be shortened by a client.

Minigame submissions are stored as untrusted client-reported scores. They do not
grant coins or trophy points; only server-graded study completion and battle
results affect the rewards leaderboard. To award minigame prizes, add server-side
game sessions/event verification rather than trusting a final score from the app.

## Battles

Socket events: `find_match`, `battle:answer`, `battle:leave`. Server responses:
`match_found`, `battle:question`, `battle:answer_result`, `battle:finished`,
`battle:opponent_disconnected`, `match_waiting`, and `battle:error`.
Answers are graded on the server. Redis atomically reserves matchmaking entries
and stores battle state; the Socket.IO Redis adapter distributes private-room
events between backend instances.
>>>>>>> TrongMinh
