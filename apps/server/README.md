# Resort API — S2-07 handoff

From the [repository root](../../README.md), run `task server:dev` after setup.

NestJS and PostgreSQL share one API for Android and Waku. It exposes Guest registration, three-role login, `/auth/me`, public room type and service catalogs, and Admin room type/room CRUD.

## Run from a clean database

Requires Node 24, npm, and Docker Compose. From `apps/server/`:

```bash
cp .env.example .env
# Replace JWT_SECRET with at least 32 random bytes in .env.
docker compose up -d db
npm ci
npx prisma generate
npx prisma migrate deploy
npm run db:seed
npm run start:dev
```

The API listens on `http://localhost:3000`. Check `GET /api/v1/health` for `{ "status": "ok" }`. Open Swagger at `/api/docs`; machine-readable JSON is at `/api/docs-json`. Health returns 503 if PostgreSQL is unavailable. To reset the demo database, run `docker compose down -v`, then repeat the startup steps. This deletes local demo data.

`npm run db:seed` can run repeatedly without duplicate records. It creates one Admin, one Staff, two Guests, one room type, two rooms, one service, and one service slot. The account emails are `chi.admin@resort.demo`, `binh.staff@resort.demo`, `an.guest@resort.demo`, and `mai.guest@resort.demo`. Their local demo password is `DemoPass123!`. The seed stores a bcrypt hash; use different credentials before any public deployment.

For demo data, run `npm run db:seed:demo` after `db:seed`: rooms, places, services, four more guests (same password), bookings in every status, requests and a chat, dated around today. Rerun it on the demo day to refresh the dates; it resets its own bookings, including anything done on them during a rehearsal.

Login at `POST /api/v1/auth/login` with `email` and `password`, then send `Authorization: Bearer <accessToken>` to `GET /api/v1/auth/me`. Tokens expire after 15 minutes. `POST /api/v1/auth/register` creates Guest accounts only. Missing, invalid, or expired tokens return `401 UNAUTHENTICATED`; a valid account with the wrong role returns `403 FORBIDDEN`.

TV1 can use the login token with Ktor now. Booking endpoints use the same bearer token and enforce Guest ownership. A Guest can search `GET /api/v1/rooms/available?checkIn=YYYY-MM-DD&checkOut=YYYY-MM-DD&guests=2`, create with `POST /api/v1/bookings` and a UUID `Idempotency-Key`, list `GET /api/v1/bookings/mine`, inspect `GET /api/v1/bookings/{id}`, and cancel with `POST /api/v1/bookings/{id}/cancel`. Staff can inspect booking details. Dates use Asia/Ho_Chi_Minh calendar days and checkout is exclusive.

Public reads: `GET /api/v1/room-types` and `GET /api/v1/services`. Admin-only `GET`/`POST`/`PATCH /{id}`: `/api/v1/admin/room-types` and `/api/v1/admin/rooms`. Admin status changes allow `AVAILABLE` to `MAINTENANCE` and back; occupied or dirty rooms cannot enter maintenance. Waku uses port 3001; change `ADMIN_WEB_ORIGIN` if its origin differs.

## Contract handoff

- API prefix: `/api/v1`; IDs are UUIDs, money fields are integer VND, slot instants are ISO 8601 with offsets at the API boundary.
- The Prisma schema covers core catalog and S2-07 Booking and BookingKey tables. Booking creation locks the room in a transaction before checking overlap. The full logical target remains `docs/08-server-erd.md`.
- The seed room type and room IDs match the fixtures in `fixtures/api/v1/`. The fixture login tokens are examples only, not server-issued tokens.
- `src/catalog/catalog.dto.ts` publishes the agreed response shapes in OpenAPI. No catalog CRUD endpoint is active in S2-02. TV1 and TV2 can use `docs/06-api-contract.md` and the OpenAPI schemas for field names and enums.
- `meetingPlaceId` is nullable in the service model. Its foreign key will be added when `ResortPlace` is introduced; do not populate it with an arbitrary ID.

## Checks

```bash
npm run build
npm test
npm run test:e2e
npx prisma validate
npx prisma migrate status
npm run test:booking
```
