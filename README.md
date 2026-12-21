# Resort Management

Run [Go Task](https://taskfile.dev/) from the repository root. Each application owns its build configuration. The two Node projects have independent npm lockfiles, and Android uses its Gradle wrapper.

| Directory | Contents |
| --- | --- |
| [apps/server](apps/server/README.md) | NestJS API, Prisma migrations, PostgreSQL Compose service |
| [apps/admin-web-ui](apps/admin-web-ui/README.md) | Waku admin UI and Storybook |
| [apps/android](apps/android/README.md) | Android client and Gradle modules |
| [fixtures](fixtures/README.md) | Shared API examples |
| [docs](docs/) | Architecture and contracts |

## First run

Use Node.js 24 with npm, Docker with Compose v2 or newer, and Go Task v3. CI uses Task 3.45.4. Install it with `npm install --global @go-task/cli@3.45.4` or follow the [installation guide](https://taskfile.dev/installation/).

For Android and the full repository checks, use JDK 17 as in CI and set `ANDROID_HOME` to an SDK with platform-tools, platform android-37.0 and build-tools 36.0.0. On macOS the usual SDK path is `$HOME/Library/Android/sdk`.

```sh
task                 # Show available commands
task doctor          # Check tools for all three apps
task setup           # Prepare the local demo environment
task dev             # Start PostgreSQL, the API and admin UI
```

Setup creates `apps/server/.env` with a random JWT secret if missing, installs dependencies, generates Prisma Client, waits for PostgreSQL, applies migrations and seeds demo records. **Check DATABASE_URL before setup** if you have an existing environment. Setup writes to the configured database. Use a local development database only.

Open [the admin UI](http://localhost:3001), [API health](http://localhost:3000/api/v1/health) or [Swagger](http://localhost:3000/api/docs). See the [server guide](apps/server/README.md) for demo accounts. Ctrl+C stops the development servers. Run `task db:down` to stop PostgreSQL and retain its volume.

## Daily commands

| Command | Purpose |
| --- | --- |
| `task install` | Install both Node apps and generate Prisma Client without changing database data |
| `task web:dev`, `task server:dev` | Start one application |
| `task web:storybook`, `task web:storybook:build` | Preview components on port 6006 or build static stories |
| `task android:build`, `task android:install` | Assemble a debug APK or install it on a connected device |
| `task db:up`, `task db:status`, `task db:migrate`, `task db:seed` | Manage local PostgreSQL and Prisma |
| `task test`, `task lint`, `task build` | Run the corresponding checks across apps |
| `task check` | Run all three standard app checks, including builds |
| `task clean` | Remove generated builds and test outputs while retaining local data |

For a single app run `task web:check`, `task server:check` or `task android:check`. CI also runs `task db:migrate db:seed server:test:db` against an isolated PostgreSQL 17 service. Use a dedicated test database for that command because the integration tests write and delete records.

For a physical Android device, pass the API origin through Gradle, for example `task android:build -- -PresortApiBaseUrl=https://resort.example/api/v1`. The emulator defaults to the host API on port 3000.
