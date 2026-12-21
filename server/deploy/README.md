# Resort UnifiedPush

The Compose file exposes HTTPS through Caddy and keeps the ntfy HTTP listener inside Docker. Access to ntfy topics is denied by default. The NestJS server only registers endpoints and stores jobs. Delivery and retries belong to week 6.

1. Choose an internal DNS name and point it at the resort host. Set `RESORT_PUSH_HOST` to that name, `RESORT_PUSH_BIND` to its resort-network address, and `RESORT_PUSH_PORT` to the HTTPS port. Set `UNIFIED_PUSH_ORIGIN` to the resulting HTTPS origin, with the port if nonstandard and without a trailing slash. Set the same origin in the NestJS environment. The default Compose binding is loopback for local checks.
2. Run `docker compose -f deploy/compose.push.yaml up -d` from `server/`. If using the Compose file’s internal CA, obtain its root certificate from `/data/caddy/pki/authorities/local/root.crt` in the proxy and install it in the trust store used by the Android distributor. Keep the CA private key in the proxy volume. An existing resort certificate can also be mounted and configured in Caddy.
3. Provision authenticated ntfy readers with scoped topic rights. Use `docker compose -f deploy/compose.push.yaml exec ntfy ntfy user add DEVICE_USER` and grant read-write access for the specific topic with `ntfy access DEVICE_USER upTOPIC rw` inside the ntfy container. Provision the topic for the distributor before accepting the endpoint, or use a dedicated authenticated distributor account with access to the `up*` namespace during controlled enrollment, then narrow the grant to its assigned topic. Where the eventual publisher uses the endpoint without credentials, grant write-only anonymous access to the enrolled topic with `ntfy access '*' upTOPIC write-only`. Leave anonymous reads disabled.
4. On the resort network, configure the Android ntfy distributor with the internal HTTPS URL and account. Register the resulting endpoint with `PUT /api/v1/me/push-devices/{installationId}`. Verify from the resort network that the registered origin is trusted, the authenticated reader can subscribe to its topic, and an unauthenticated reader is denied. Keep actual topic URLs out of logs and issue reports.

The API gateway listens on `/ws/messages` and shares the server HTTP listener with REST. Route it through the resort API’s HTTPS proxy with WebSocket upgrades enabled. Keep `Authorization` on the upgrade request. On a server with multiple NestJS instances, socket delivery and immediate session revocation require coordination across instances. The current implementation uses one instance.

## Media and database backup

Set `MEDIA_ROOT` to a private persistent directory for the server process. Attachment files are stored under their IDs. The `.staging` subdirectory holds temporary uploads and must be on the same filesystem.

For the week 6 restore rehearsal, stop or drain NestJS and pause any other writers before taking a PostgreSQL dump and a copy of `MEDIA_ROOT`. Capture both before resuming writes. Include the ntfy auth data and Caddy CA volume when preserving the distributor configuration. Verify the restored database and media directory together on an isolated host before enabling writes.

References. [ntfy UnifiedPush access control](https://docs.ntfy.sh/config/#example-unifiedpush), [Caddy internal TLS](https://caddyserver.com/docs/caddyfile/directives/tls), [UnifiedPush ntfy distributor](https://unifiedpush.org/users/distributors/ntfy/).
