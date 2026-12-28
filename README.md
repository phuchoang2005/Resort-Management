# Resort Management

One resort, three roles, one system. Guests book rooms and services from an Android app, staff run the day from the same app, and admins keep the catalog up to date on Android or the web.

<p>
  <img src="docs/images/guest-home.jpg" width="24%" alt="Guest home with the next stay and room types">
  <img src="docs/images/guest-services.jpg" width="24%" alt="Services a guest can book">
  <img src="docs/images/staff-today.jpg" width="24%" alt="Staff overview of arrivals and current stays">
  <img src="docs/images/admin-home.jpg" width="24%" alt="Admin menu on Android">
</p>

## Tech stack

| Part | Built with |
| --- | --- |
| [Android app](apps/android/README.md) | Kotlin, Jetpack Compose, Material 3, Ktor, Room, Coil |
| [API server](apps/server/README.md) | NestJS, Prisma, PostgreSQL 17, WebSocket |
| [Admin web](apps/admin-web-ui/README.md) | Waku, React, Ant Design, Tailwind CSS, Storybook |
| Tooling | Go Task, Docker Compose, GitHub Actions |

The Android app and the admin web share the same API. PostgreSQL holds the business data, and Room only caches it on the phone.

## Project structure

| Folder | Contents |
| --- | --- |
| `apps/` | Android app, API server and admin web |
| [`docs/`](docs/README.md) | Scope, business rules, architecture, API contract and diagrams (Vietnamese) |
| [`fixtures/`](fixtures/README.md) | Shared API examples |

## Quick start

You need Node.js 24, Docker with Compose v2 and [Go Task](https://taskfile.dev/installation/) v3 (`npm install --global @go-task/cli@3.45.4`). The Android app also needs JDK 17 and an Android SDK; see [Android setup](#android-setup).

```sh
task setup                                  # Dependencies, .env, database and base accounts
npm --prefix apps/server run db:seed:demo   # Rooms, services and bookings dated around today
task dev                                    # PostgreSQL, API and admin web
task android:install                        # In another terminal, with an emulator running
```

> [!WARNING]
> `task setup` writes to the database in `apps/server/.env`. Use a local development database only.

| Open | Address |
| --- | --- |
| Admin web | http://localhost:3001 |
| API docs (Swagger) | http://localhost:3000/api/docs |
| API health | http://localhost:3000/api/v1/health |

Sign in with a demo account. The password is `DemoPass123!` for all of them.

| Role | Email |
| --- | --- |
| Guest | `an.guest@resort.demo`, `mai.guest@resort.demo` |
| Staff | `binh.staff@resort.demo` |
| Admin | `chi.admin@resort.demo` |

## Features by role

| Role | What they can do |
| --- | --- |
| **Guest** | Find and book a room, follow the stay and invoice, book services, ask for a custom service and accept or decline the offer, send support requests, chat with staff |
| **Staff** | Check guests in and out, record payments, handle service bookings, custom offers and support requests, track housekeeping, chat |
| **Admin** | Manage room types, rooms, services, time slots, photos and staff accounts |

![Room list in the admin web](docs/images/admin-web.png)

## Development

| Command | Purpose |
| --- | --- |
| `task` | List every command |
| `task doctor` | Check that the required tools are installed |
| `task server:dev`, `task web:dev` | Start one app |
| `task web:storybook` | Preview web components on port 6006 |
| `task android:build` | Build the debug APK |
| `task db:up`, `task db:down` | Start or stop PostgreSQL and keep its data |
| `task db:migrate`, `task db:seed` | Apply migrations or add the base accounts |
| `task format` | Format code in all three apps |
| `task check` | Run the standard checks and builds for all three apps |

Use `task server:check`, `task web:check` or `task android:check` for a single app. Database integration tests (`task server:test:db`) write and delete records, so point them at a separate database.

### Android setup

Set `ANDROID_HOME` to an SDK with platform-tools, platform android-37.0 and build-tools 36.0.0. The emulator reaches the API on your computer without extra configuration.

For a real phone, connect it to the same Wi-Fi and build with your computer's address:

```sh
task android:build -- -PresortApiBaseUrl=http://<computer-ip>:3000/api/v1
```

The APK is written to `apps/android/app/build/outputs/apk/debug/`.

## Production

1. **Configure the server.** In `apps/server/.env`, set `DATABASE_URL`, `ADMIN_WEB_ORIGIN` and a random `JWT_SECRET` of at least 32 bytes. Set `MEDIA_ROOT` to a persistent folder for uploads.
2. **Start the API.** The seed commands create accounts with a public password, so skip them here.

   ```sh
   task server:install db:migrate server:build
   task server:start
   ```

   To create the first admin, register an account in the app, then promote it in the database:

   ```sql
   UPDATE users SET role = 'ADMIN' WHERE email = 'you@resort.example';
   ```

3. **Start the admin web.** The API address is fixed at build time.

   ```sh
   task web:install
   VITE_API_BASE_URL=https://resort.example/api/v1 task web:build
   task web:start
   ```

4. **Build the app** with `-PresortApiBaseUrl=https://resort.example/api/v1`. The repository has no release signing key, so use the debug APK or sign a release build with your own.

Serve the API and admin web over HTTPS through a reverse proxy that allows WebSocket upgrades on `/ws/messages`. The [deployment guide](apps/server/deploy/README.md) covers push delivery and backups.
