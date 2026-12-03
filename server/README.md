# Resort API — S2-02 handoff

NestJS and PostgreSQL share one API for Android and Waku. This stage contains the database foundation and health/OpenAPI endpoints. Login, booking, and Admin CRUD follow in S2-03, S2-07, and S2-06.

## Run from a clean database

Requires Node 24, npm, and Docker Compose. From `server/`:

```bash
cp .env.example .env
docker compose up -d db
npm ci
npx prisma generate
npx prisma migrate deploy
npm run db:seed
npm run start:dev
```

The API listens on `http://localhost:3000`. Check `GET /api/v1/health` for `{ "status": "ok" }`. Open Swagger at `/api/docs`; machine-readable JSON is at `/api/docs-json`. Health returns 503 if PostgreSQL is unavailable. To reset the demo database, run `docker compose down -v`, then repeat the startup steps. This deletes local demo data.

`npm run db:seed` can run repeatedly without duplicate records. It creates one Admin, one Staff, two Guests, one room type, two rooms, one service, and one service slot. The account emails are `chi.admin@resort.demo`, `binh.staff@resort.demo`, `an.guest@resort.demo`, and `mai.guest@resort.demo`. Their local demo password is `DemoPass123!`. The seed stores a bcrypt hash; use different credentials before any public deployment. Auth endpoints are not yet implemented.

## Contract handoff

- API prefix: `/api/v1`; IDs are UUIDs, money fields are integer VND, slot instants are ISO 8601 with offsets at the API boundary.
- The Prisma schema currently covers `User`, `RoomType`, `Room`, `Service`, and `ServiceSlot`. Booking and its supporting tables belong to TV2's S2-07 migration. The full logical target is `docs/08-server-erd.md`.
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
```
