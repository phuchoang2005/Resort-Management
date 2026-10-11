# Inter-module Communication trên Android

Không module nào đọc table, DAO, repository implementation hoặc internal model của module khác. Giao tiếp được chọn theo độ bền và ý nghĩa nghiệp vụ.

## Decision table

| Nhu cầu | Cơ chế | Ví dụ |
|---|---|---|
| Mở màn hình | Typed navigation contract | `BookingRoute.Detail(bookingId)` |
| Đọc tức thời, caller cần kết quả | Public query port | Shell đọc unread count |
| Yêu cầu một module thực hiện use case | Public command port | Checkout coordinator yêu cầu billing refresh |
| Thông báo state đã đổi, có thể mất khi process chết | Ephemeral `SharedFlow` | đổi tab/refresh UI đang mở |
| Thay đổi phải được xử lý sau process death | Durable local integration event | `SessionRevoked`, `StayCompleted` |
| Đồng bộ giữa thiết bị/backend | OpenAPI command/sync result | `CompleteTaskCommand` |

`SharedFlow` không dùng cho sự kiện nghiệp vụ bắt buộc xử lý. Navigation event không được giả làm domain event.

## Contract module

```text
feature/booking/
├── contract/                 # Gradle module nhỏ, public
│   ├── BookingRoute.kt
│   ├── BookingQueryPort.kt
│   ├── BookingCommandPort.kt
│   └── BookingEvents.kt
└── impl/                     # Gradle module implementation
    └── src/main/.../booking/
        ├── domain/           # không phụ thuộc contract của context khác
        ├── application/
        ├── data/             # booking.db, DAO, sync
        └── presentation/
```

Consumer phụ thuộc `:feature:booking:contract`, không phụ thuộc `:feature:booking:data` hoặc `:feature:booking:presentation`. Contract chỉ chứa ID/value nhỏ, sealed event/version; không chứa Room Entity, API DTO, Aggregate hay ViewModel.

## Durable event flow giữa database riêng

```mermaid
sequenceDiagram
  participant S as Source use case
  participant SDB as source-context.db
  participant D as Event dispatcher
  participant C as Consumer contract handler
  participant CDB as consumer-context.db

  S->>SDB: transaction: state + integration_outbox
  D->>SDB: claim unpublished event
  D->>C: publish LocalIntegrationEvent
  C->>CDB: transaction: inbox dedupe + projection
  CDB-->>D: handled(eventId)
  D->>SDB: mark published
  Note over D,C: at-least-once, consumer idempotent
```

SQLite không có atomic transaction xuyên nhiều database module. Source commit và outbox của source là atomic; consumer cập nhật eventual consistency và dedupe bằng inbox của **consumer**.

## Event envelope

```kotlin
data class LocalIntegrationEvent(
    val eventId: EventId,
    val type: String,              // StayCompleted.v1
    val sourceContext: String,     // stay
    val aggregateId: String,
    val aggregateVersion: Long,
    val occurredAt: Instant,
    val accountId: AccountId,
    val payload: JsonObject,
)
```

| Field | Quy tắc |
|---|---|
| `eventId` | UUID duy nhất, là idempotency key ở inbox |
| `type` | Past tense + version; breaking payload tạo `.v2` |
| `aggregateVersion` | Consumer bỏ event cũ hơn projection hiện tại |
| `accountId` | Bắt buộc chống rò dữ liệu khi đổi tài khoản |
| `payload` | Tối thiểu; không chứa token, raw payment, PII không cần thiết |

## Event catalog tối thiểu

| Producer | Event | Consumer điển hình | Mục đích |
|---|---|---|---|
| `identity` | `SessionRevoked.v1` | tất cả | dừng worker, purge database scoped |
| `booking` | `BookingCacheChanged.v1` | stay, reporting | refresh projection theo ID/version |
| `stay` | `ActiveStayChanged.v1` | services, billing, messaging | cập nhật quyền/entry point cục bộ |
| `stay` | `StayCompleted.v1` | reviews, reporting | mở review và làm mới KPI |
| `billing` | `PaymentStateChanged.v1` | booking, stay, loyalty | refresh authoritative state |
| `operations` | `TaskStateChanged.v1` | inventory, reporting | refresh dependent projection |
| `workforce` | `ShiftScheduleChanged.v1` | operations | đánh dấu assignment view stale |

Event chỉ yêu cầu consumer refresh/recompute từ port/backend; không ra lệnh consumer sửa aggregate bằng payload.

## Ordering, retry và lỗi

- Bảo đảm thứ tự theo `(sourceContext, aggregateId, aggregateVersion)`, không hứa global ordering.
- Consumer ghi inbox trước/cùng transaction với projection; duplicate trả success.
- Lỗi transient retry backoff; lỗi schema/logic đưa dead-letter cục bộ và telemetry, không loop vô hạn.
- Logout/revoke khóa dispatcher trước khi purge; không deliver event của account cũ sang account mới.
- Event handler không điều hướng UI trực tiếp; state cập nhật làm UI phản ứng qua Flow.

## Cấm

- Một `AppDatabase` chứa table nghiệp vụ của nhiều bounded context.
- `core:database` export DAO/entity dùng chung.
- Module A query file SQLite hoặc table của module B.
- Global event bus không type/version, sticky event hoặc singleton mutable state.
- Event chain dùng để mô phỏng transaction cốt lõi trên server.
