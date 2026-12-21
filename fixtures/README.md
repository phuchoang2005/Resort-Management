# Sprint 1 shared API fixtures

This directory is the versioned source of truth for the Sprint 1 demo contract. Android and Waku adapters may copy these records into an in-memory store, but must not invent field names, enum values, or identifiers outside this set.

- Every file under `api/v1/` uses an `endpoint` and one or more `cases`.
- A case has an HTTP-like `request` and `response`; success responses use 2xx status codes, errors use `{ "error": { "code", "message", "details" } }`.
- `demo-read-models.json` owns the stable cross-resource IDs and relationships. Endpoint cases reference those IDs.
- Dates that represent a stay use `YYYY-MM-DD` in `Asia/Ho_Chi_Minh`; timestamps are ISO 8601 with offsets; money is an integer number of VND.

Run `npm run check:fixtures` from `apps/admin-web-ui/` to parse and validate the shared fixture set. `npm run build` performs this check before the Waku production build.
