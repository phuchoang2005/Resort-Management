# Backend Relational Database Design

## Ownership rule bắt buộc

Backend có thể dùng cùng PostgreSQL cluster/instance trong giai đoạn modular monolith, nhưng mỗi bounded context sở hữu **schema và table riêng**. Một context có nhiều table chuẩn hóa; mỗi table có đúng một owner và không có business table dùng chung cho toàn hệ thống.

```mermaid
flowchart TB
  PG[(PostgreSQL cluster)]
  PG --> IAM[iam schema]
  PG --> Catalog[catalog schema]
  PG --> Booking[booking schema]
  PG --> Stay[stay schema]
  PG --> Services[services schema]
  PG --> Billing[billing schema]
  PG --> Operations[operations schema]
  PG --> Messaging[messaging schema]
  PG --> Reviews[reviews schema]
  PG --> Loyalty[loyalty schema]
  PG --> Workforce[workforce schema]
  PG --> Inventory[inventory schema]
  PG --> Reporting[reporting schema]
```

- Module chỉ đọc/ghi schema của mình qua repository/query adapter của mình.
- Không cross-schema foreign key, trigger, write, ORM relation hoặc domain query join.
- Context consumer giữ foreign ID và snapshot tối thiểu trong table do chính nó sở hữu.
- Cross-context consistency dùng Application orchestration cho synchronous port hoặc outbox/integration event.
- Reporting sở hữu projection riêng; không join trực tiếp table nguồn trong request production.
- Mỗi context có `audit_log` và `outbox_event` riêng; không dùng audit/outbox business table toàn cục.

Platform database module chỉ cung cấp connection pool, transaction abstraction, migration runner, type mapping và observability. Nó không sở hữu table nghiệp vụ.

## Schema ownership catalog

| Backend module | PostgreSQL schema | Table chính |
|---|---|---|
| IAM | `iam` | `user_account`, `role`, `user_role`, `department`, `session`, `audit_log`, `outbox_event` |
| Catalog | `catalog` | `room_type`, `room`, `service`, `resort_location`, `price_configuration`, `audit_log`, `outbox_event` |
| Booking | `booking` | `booking`, `booking_room`, `booking_hold`, `booking_policy_snapshot`, `idempotency_record`, `audit_log`, `outbox_event` |
| Stay | `stay` | `stay`, `stay_room_assignment`, `stay_guest_snapshot`, `audit_log`, `outbox_event` |
| Services | `services` | `service_order`, `shuttle_request`, `driver_assignment`, `audit_log`, `outbox_event` |
| Billing | `billing` | `invoice`, `invoice_line`, `payment`, `refund`, `transaction_adjustment`, `audit_log`, `outbox_event` |
| Operations | `operations` | `service_request`, `task`, `task_assignment`, `task_transition`, `audit_log`, `outbox_event` |
| Messaging | `messaging` | `conversation`, `participant_snapshot`, `message`, `notification`, `delivery_attempt`, `outbox_event` |
| Reviews | `reviews` | `review`, `review_response`, `moderation_action`, `audit_log`, `outbox_event` |
| Loyalty | `loyalty` | `loyalty_account`, `loyalty_entry`, `reward`, `redemption`, `voucher`, `promotion`, `audit_log`, `outbox_event` |
| Workforce | `workforce` | `employee_profile`, `shift_template`, `shift_assignment`, `shift_change_request`, `audit_log`, `outbox_event` |
| Inventory | `inventory` | `inventory_item`, `stock_balance`, `stock_movement`, `issuance`, `audit_log`, `outbox_event` |
| Reporting | `reporting` | `revenue_fact`, `operations_metric`, `projection_checkpoint`, `report_definition` |

Table trùng tên như `audit_log`, `outbox_event` là table **riêng trong schema owner**, có retention/migration/permission riêng.

## Context relationship — không phải database FK

```mermaid
flowchart LR
  IAM[iam.user_account]
  Catalog[catalog.room / service]
  Booking[booking.booking]
  Stay[stay.stay]
  Billing[billing.invoice / payment]
  Ops[operations.task]
  Loyalty[loyalty.loyalty_entry]
  Inventory[inventory.stock_movement]
  Reporting[reporting projections]

  IAM -. userId + snapshot/event .-> Booking
  Catalog -. roomTypeId + price snapshot .-> Booking
  Booking -. BookingConfirmed .-> Stay
  Stay -. StayOpened / Completed .-> Billing
  Stay -. operational event .-> Ops
  Billing -. PaymentSucceeded .-> Loyalty
  Ops -. StockIssueRequested .-> Inventory
  Booking -. events .-> Reporting
  Billing -. events .-> Reporting
  Ops -. events .-> Reporting
```

Đường nét đứt là application contract/event, không phải FK/join. Ví dụ `booking.booking.customer_id` là opaque IAM ID; Booking lưu `customer_name_snapshot` khi nghiệp vụ cần lịch sử, IAM đổi tên không rewrite booking cũ.

## Booking schema ERD

```mermaid
erDiagram
  BOOKING ||--|{ BOOKING_ROOM : reserves
  BOOKING ||--o| BOOKING_HOLD : has
  BOOKING ||--|| BOOKING_POLICY_SNAPSHOT : fixes_terms
  BOOKING ||--o{ BOOKING_IDEMPOTENCY_RECORD : deduplicates
  BOOKING ||--o{ BOOKING_AUDIT_LOG : records
  BOOKING ||--o{ BOOKING_OUTBOX_EVENT : publishes

  BOOKING {
    UUID id PK
    UUID tenant_id
    UUID customer_id
    DATE check_in
    DATE check_out
    TEXT status
    BIGINT total_amount_minor
    CHAR currency
    BIGINT version
  }
  BOOKING_ROOM {
    UUID id PK
    UUID booking_id FK
    UUID room_id
    DATERANGE stay_period
    TEXT status
  }
  BOOKING_POLICY_SNAPSHOT {
    UUID booking_id PK
    JSONB deposit_policy
    JSONB cancellation_policy
    TIMESTAMPTZ captured_at
  }
```

`room_id` tham chiếu logic tới Catalog nhưng không FK. Availability adapter nhận room/capacity contract từ Catalog và Booking vẫn có constraint chống overlap cho reservation do mình sở hữu.

```sql
-- Trong schema booking; mô tả logic cần kiểm thử migration PostgreSQL.
EXCLUDE USING gist (
  room_id WITH =,
  stay_period WITH &&
) WHERE (status IN ('HELD', 'CONFIRMED', 'CHECKED_IN'));
```

## Billing schema ERD

```mermaid
erDiagram
  INVOICE ||--|{ INVOICE_LINE : contains
  INVOICE ||--o{ PAYMENT : settled_by
  PAYMENT ||--o{ REFUND : refunds
  PAYMENT ||--o{ TRANSACTION_ADJUSTMENT : adjusts
  INVOICE ||--o{ BILLING_AUDIT_LOG : records
  INVOICE ||--o{ BILLING_OUTBOX_EVENT : publishes

  INVOICE {
    UUID id PK
    UUID stay_id UK
    UUID customer_id
    TEXT status
    BIGINT total_minor
    BIGINT paid_minor
    CHAR currency
    BIGINT version
  }
  PAYMENT {
    UUID id PK
    UUID invoice_id FK
    TEXT provider
    TEXT provider_reference UK
    TEXT idempotency_key UK
    BIGINT amount_minor
    TEXT status
  }
  TRANSACTION_ADJUSTMENT {
    UUID id PK
    UUID original_payment_id FK
    BIGINT amount_minor
    TEXT reason
    UUID actor_id
  }
```

`stay_id`, `customer_id`, `actor_id` là cross-context ID không FK. Billing xác minh quyền/trạng thái cần thiết qua Application port/snapshot event; không query schema Stay/IAM.

## Operations và Inventory tách ownership

```mermaid
erDiagram
  SERVICE_REQUEST ||--o{ TASK : produces
  TASK ||--o{ TASK_ASSIGNMENT : assigned
  TASK ||--o{ TASK_TRANSITION : histories
  INVENTORY_ITEM ||--|| STOCK_BALANCE : balances
  INVENTORY_ITEM ||--o{ STOCK_MOVEMENT : changes
  STOCK_MOVEMENT ||--o| ISSUANCE : details
```

Phần bên trái thuộc schema `operations`, phần bên phải thuộc `inventory`; không có FK giữa `TASK` và `STOCK_MOVEMENT`. Nếu hoàn tất task cần xuất kho, Operations phát `StockIssueRequested`; Inventory chạy Domain Model, chấp nhận/từ chối và phát kết quả. Task không được đánh dấu “đã xuất kho” chỉ vì gửi event.

## Quy tắc table và transaction

- Repository theo aggregate và chỉ mở transaction trong schema owner.
- Aggregate state + context audit + context outbox commit cùng transaction.
- Không network call hoặc synchronous cross-context callback bên trong database transaction.
- Workflow cần nhiều context dùng process manager ở Application; trạng thái workflow do context coordinator sở hữu, có command bù và idempotency.
- Không tạo bảng `master_entity`, `global_status`, `common_lookup`, `generic_transaction` dùng chung. Enum/reference thuộc owner hoặc được copy/version qua contract.

## Kiểu dữ liệu và lịch sử

- Money: `amount_minor BIGINT` + `currency CHAR(3)`; không floating point.
- Instant: `timestamptz` UTC; business date: `date` theo timezone IANA của resort.
- Aggregate: `version`, `created_at`, `updated_at`; optimistic concurrency mặc định.
- Ledger/audit/outbox append-only; sửa sai bằng adjustment/reversal, không update/delete lịch sử.
- JSONB chỉ cho snapshot/event payload có schema version; field query/ràng buộc phải là column typed.

## Database permission

Trong modular monolith, mỗi module adapter dùng database role hoặc transaction guard chỉ có quyền schema owner khi khả thi. Migration role tách runtime role. Reporting role chỉ ghi schema `reporting` và đọc event stream/projection input, không `SELECT` toàn cluster.

```mermaid
flowchart LR
  BookingRuntime[booking runtime role] -->|RW| BookingSchema[booking schema]
  BookingRuntime -. denied .-> BillingSchema[billing schema]
  BillingRuntime[billing runtime role] -->|RW| BillingSchema
  ReportingWorker[reporting projector] -->|RW| ReportingSchema[reporting schema]
```

## Migration

- Migration/version riêng theo schema và module; bootstrap chạy lock + dependency order rõ.
- Expand → backfill → switch → contract; event/API compatibility giữ cho mobile/backend version đang hỗ trợ.
- Chuyển ownership phải qua integration contract và migration có kiểm chứng; không để hai module cùng ghi một table.
- Tách service sau này bằng replication/event backfill từ schema owner; schema boundary giúp không đổi semantic ownership.

## Đối chiếu với Android

Backend dùng PostgreSQL schema-per-context; Android dùng Room database-file-per-context. Cùng nguyên tắc ownership nhưng schema không cần giống nhau: backend lưu aggregate/ledger authoritative, Android chỉ lưu draft/pending command/cache/projection cần cho trải nghiệm. Xem [SQLite Relational Database trên Android](../04-android/sqlite-relational-database.md).
