# Resort Admin WebUI

Sprint 1 Waku demonstration UI. It intentionally uses an in-memory `AdminApi` seeded from the shared `fixtures/api/v1/demo-read-models.json` read model; it does not call NestJS or a database.

## Run

```sh
npm install
npm run dev
```

Use the demo Admin account:

```text
admin@resort.demo / demo123
```

Open each of the five sidebar groups, add or edit a record, and confirm that it appears in the current tab. Reloading or signing out resets the fake store and asks for the sample login again.

`npm run build` validates the shared fixtures, type-checks, then creates the Waku production output. In Sprint 2, replace `createFakeAdminApi` with an HTTP implementation for `/api/v1/admin/*`; retain the `AdminApi` interface and the form components.
