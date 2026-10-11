# Architectural Decision Records

| ADR | Trạng thái | Quyết định |
|---|---|---|
| [ADR-001](ADR-001-modular-monolith-and-cqrs.md) | Accepted | Modular monolith, write qua Domain Model, read port-adapter |
| [ADR-002](ADR-002-android-stack.md) | Accepted | Android Compose/Coroutines/Hilt/Ktor/Room stack |
| [ADR-003](ADR-003-backend-data-and-events.md) | Accepted | Ktor backend, PostgreSQL, outbox và managed integrations |
| [ADR-004](ADR-004-offline-first-read.md) | Accepted | Local-first read, server-authoritative write và WorkManager sync |
| [ADR-005](ADR-005-openapi-redoc-contract.md) | Accepted | OpenAPI single source + ReDoc SPA |
| [ADR-006](ADR-006-bounded-context-persistence.md) | Accepted | Persistence riêng cho từng bounded context ở backend và Android |

Trạng thái hợp lệ: `Proposed`, `Accepted`, `Superseded`, `Deprecated`. ADR đã accepted không sửa lý do/hệ quả theo hướng đổi quyết định; tạo ADR mới và liên kết `Supersedes`.

## Template

```text
# ADR-xxx — Tiêu đề
Date / Status / Owners / Supersedes
## Context
## Decision
## Consequences
## Guardrails / Verification
```

[← Solution Architecture](../README.md)
