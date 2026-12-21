# Resort Admin WebUI

From the [repository root](../../README.md), run `task web:dev` after setup.

S2-06 connects room types and rooms to NestJS/PostgreSQL. Services, slots, and staff remain fixture previews for S4-06.

## Run

```sh
npm ci
npm run dev -- --port 3001
```

Use the demo Admin account:

```text
chi.admin@resort.demo / DemoPass123!
```

Start and seed the API using `../server/README.md` first. The browser uses `http://localhost:3000/api/v1` unless `VITE_API_BASE_URL` is set. Set `ADMIN_WEB_ORIGIN` in the server environment if Waku runs at a different origin. The token stays in memory, so reload requires login again. Change a room type price, reload, and log in again to confirm persistence.

`npm run build` validates shared fixtures, type-checks, and creates the Waku production output.

## Storybook

Run `npm run storybook` to view isolated admin catalog and record form stories at
`http://localhost:6006`. They use the shared demo fixtures, so the API server is
not required. Run `npm run build:storybook` to create a static Storybook in
`storybook-static/`.
