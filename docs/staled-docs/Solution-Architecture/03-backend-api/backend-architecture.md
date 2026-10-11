# Backend Architecture

## Modular monolith

```mermaid
flowchart TB
  subgraph Adapters[Inbound adapters]
    HTTP[Ktor HTTP]
    Sync[Mobile sync]
    Hook[Payment webhook]
    Job[Scheduled jobs]
  end
  subgraph App[Application]
    CH[Command handlers]
    QH[Query handlers]
    AuthZ[Authorization policies]
    Ports[Ports]
  end
  subgraph Domain[Domain]
    Agg[Aggregates / Value Objects]
    Policy[Domain policies]
    Events[Domain events]
  end
  subgraph Infra[Infrastructure adapters]
    Repo[Aggregate repositories]
    Read[SQL read adapters]
    Pay[Payment adapter]
    Notify[Push adapter]
    Outbox[Outbox publisher]
  end
  DB[(PostgreSQL)]

  HTTP --> CH
  Sync --> CH
  Hook --> CH
  Job --> CH
  HTTP --> QH
  CH --> AuthZ --> Agg
  CH --> Ports --> Repo --> DB
  Agg --> Policy
  Agg --> Events
  QH --> Ports --> Read --> DB
  Outbox --> Notify
  Ports --> Pay
```

## Module boundary

Mỗi module nghiệp vụ có `domain`, `application`, `infrastructure`, `api`. Dependency chỉ hướng vào trong; module khác chỉ dùng public application contract/event. Shared chỉ chứa kỹ thuật hoặc value object thực sự ổn định, không trở thành “common business”.

Mỗi module sở hữu PostgreSQL schema, table, migration, repository, audit và outbox của mình. Module không truy cập schema/table của module khác; xem [Backend Relational Database Design](../02-domain-data/relational-database.md).

```text
backend/
├── bootstrap/                 # wiring, config, Ktor startup
├── modules/
│   ├── booking/
│   │   ├── domain/
│   │   ├── application/
│   │   ├── infrastructure/
│   │   └── api/
│   ├── billing/
│   ├── operations/
│   ├── loyalty/
│   ├── inventory/
│   └── ...
├── platform/                  # connection/auth/observability tooling; không business table
└── tests/                     # architecture + cross-module scenarios
```

## Command vs query

| Loại | Luồng | Transaction | Kết quả |
|---|---|---|---|
| Command | adapter → Application → Domain → repository port | Một transaction cho aggregate + audit + outbox | ID, trạng thái, version; không trả entity persistence |
| Query | adapter → Application query port → read adapter | Read-only; replica nếu chấp nhận trễ | DTO theo use case + cursor/freshness |

Authorization nằm trong Application trước khi thực hiện command/query; endpoint check chỉ là lớp chặn sớm. Domain vẫn bảo vệ invariant độc lập với actor transport.

## Transaction & integration

```mermaid
sequenceDiagram
  participant H as Command Handler
  participant D as Domain
  participant DB as PostgreSQL
  participant P as Outbox Publisher
  participant B as Broker

  H->>D: execute
  D-->>H: new state + events
  H->>DB: BEGIN; state + audit + outbox; COMMIT
  P->>DB: claim unpublished event
  P->>B: publish(eventId)
  B-->>P: ack
  P->>DB: mark published
  Note over P,B: At-least-once; consumer phải idempotent
```

- Network call tới payment/push không nằm trong database transaction.
- Payment intent dùng saga/process manager nhỏ: tạo intent → gọi provider → nhận webhook/poll → command xác nhận.
- Retry exponential + jitter; circuit breaker cho provider; DLQ có alert và replay có kiểm soát.

## Guardrails

- Architecture test cấm `api`/`infrastructure` được import bởi `domain`.
- Repository chỉ trả aggregate; query adapter chỉ trả DTO.
- Mọi command từ HTTP, sync, webhook và job dùng cùng handler; không có “luồng đặc biệt” bỏ qua domain.
- Correlation ID xuyên HTTP → transaction → event → log; idempotency key cho mọi command có thể retry.
