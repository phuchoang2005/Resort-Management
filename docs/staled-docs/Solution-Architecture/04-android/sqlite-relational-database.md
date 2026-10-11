# SQLite Relational Database Design trên Android

## Mapping Bounded Context → Feature-First module

Mỗi bounded context có đúng một top-level feature owner. `contract` là Gradle module public nhỏ; `impl` chứa các package `domain`, `application`, `data`, `presentation`, `di`. Khi quy mô tăng, các package này có thể tách tiếp thành Gradle submodule mà không đổi ownership.

```mermaid
flowchart TB
  App[app composition root]
  Contract[feature context contract]
  subgraph Impl[feature context impl]
    Presentation[presentation]
    Application[application]
    Domain[domain]
    Data[data]
  end
  DB[(context account DB)]

  App --> Contract
  App --> Impl
  Presentation --> Application
  Application --> Domain
  Data --> Domain
  Data --> DB
  Impl -. implements .-> Contract
```

| Bounded Context | Gradle modules | Room database owner | Upstream input | Public output |
|---|---|---|---|---|
| Identity | `:feature:identity:contract`, `:feature:identity:impl` | `identity_{accountKey}.db` | Authentication API/device security | `SessionRevoked.v1`, session query port |
| Catalog | `:feature:catalog:contract`, `:feature:catalog:impl` | `catalog_public.db` | Catalog API | Catalog query port/change signal |
| Booking | `:feature:booking:contract`, `:feature:booking:impl` | `booking_{accountKey}.db` | Identity, catalog | `BookingCacheChanged.v1` |
| Stay | `:feature:stay:contract`, `:feature:stay:impl` | `stay_{accountKey}.db` | Booking | `ActiveStayChanged.v1`, `StayCompleted.v1` |
| Services | `:feature:services:contract`, `:feature:services:impl` | `services_{accountKey}.db` | Catalog, stay | `ServiceOrderStateChanged.v1` |
| Billing | `:feature:billing:contract`, `:feature:billing:impl` | `billing_{accountKey}.db` | Stay | `PaymentStateChanged.v1` |
| Operations | `:feature:operations:contract`, `:feature:operations:impl` | `operations_{accountKey}.db` | Stay, workforce | `TaskStateChanged.v1` |
| Messaging | `:feature:messaging:contract`, `:feature:messaging:impl` | `messaging_{accountKey}.db` | Identity, stay, operations | Unread/query port; message state event |
| Reviews | `:feature:reviews:contract`, `:feature:reviews:impl` | `reviews_{accountKey}.db` | Stay | `ReviewStateChanged.v1` |
| Loyalty | `:feature:loyalty:contract`, `:feature:loyalty:impl` | `loyalty_{accountKey}.db` | Billing | Loyalty query port/change event |
| Workforce | `:feature:workforce:contract`, `:feature:workforce:impl` | `workforce_{accountKey}.db` | Identity | `ShiftScheduleChanged.v1` |
| Inventory | `:feature:inventory:contract`, `:feature:inventory:impl` | `inventory_{accountKey}.db` | Operations | `StockStateChanged.v1` |
| Reporting | `:feature:reporting:contract`, `:feature:reporting:impl` | `reporting_{accountKey}.db` | Booking/stay/billing/operations/inventory | Read-only query port |

`accountKey` là hash/HMAC ổn định của account + tenant, không phải email/số điện thoại. `catalog_public.db` chỉ chứa nội dung công khai; nếu catalog có giá/entitlement theo account thì tách `catalog_{accountKey}.db` hoặc lưu projection account-scoped, không pha vào public cache.

## Quy tắc ownership vật lý

```mermaid
flowchart LR
  FeatureA[feature A data] --> ADB[(A DB)]
  FeatureB[feature B data] --> BDB[(B DB)]
  Core[core database] -. factory migration telemetry .-> ADB
  Core -. factory migration telemetry .-> BDB
  ADB -. no FK join DAO .- BDB
```

- Không có `app.db`, `shared_business.db`, generic `entity` table hoặc DAO dùng chung.
- Mỗi table business, DAO, RoomDatabase, migration và schema test có đúng một feature owner.
- Foreign key chỉ tồn tại trong cùng database/context. ID context khác là logical reference + snapshot tối thiểu, không phải FK.
- Mỗi database có technical tables của riêng nó; không có global sync/outbox database.
- Một Room transaction không vượt context. Cross-context consistency dùng durable event/inbox hoặc backend workflow.
- Table là persistence model, không phải Aggregate/Entity trong domain; repository adapter chịu trách nhiệm mapping.

## ERD theo từng module

Các ERD dưới đây mô tả business tables. Cột `server_version` dùng chống response/event cũ ghi đè projection mới; `local_version` dùng cho draft cục bộ. Tất cả timestamp là epoch milliseconds nếu không ghi khác.

### 1. Identity — `identity_{accountKey}.db`

```mermaid
erDiagram
  IDENTITY_PROFILE ||--o{ IDENTITY_DEVICE_SESSION : owns
  IDENTITY_PROFILE ||--o| IDENTITY_ACCOUNT_KEY_META : protects

  IDENTITY_PROFILE {
    TEXT account_id PK
    TEXT tenant_id
    TEXT display_name
    TEXT role_snapshot
    TEXT department_scope
    INTEGER server_version
    INTEGER updated_at_ms
  }
  IDENTITY_DEVICE_SESSION {
    TEXT session_id PK
    TEXT account_id FK
    TEXT installation_id
    TEXT state
    INTEGER token_expires_at_ms
    INTEGER authenticated_at_ms
    INTEGER reauth_required
  }
  IDENTITY_ACCOUNT_KEY_META {
    TEXT account_id PK, FK
    TEXT keystore_alias
    INTEGER key_version
    INTEGER created_at_ms
  }
```

Không lưu raw access/refresh token, password, PIN hoặc biometric material trong Room. `keystore_alias` chỉ trỏ tới key trong Android Keystore; secret/token nằm trong secure storage được mã hóa.

### 2. Catalog — `catalog_public.db`

```mermaid
erDiagram
  CATALOG_ROOM_TYPE ||--o{ CATALOG_ROOM_MEDIA : has
  CATALOG_SERVICE_CATEGORY ||--o{ CATALOG_SERVICE : groups
  CATALOG_RESORT_LOCATION ||--o{ CATALOG_RESORT_LOCATION : contains

  CATALOG_ROOM_TYPE {
    TEXT room_type_id PK
    TEXT name
    TEXT description
    INTEGER capacity
    INTEGER base_amount_minor
    TEXT currency
    INTEGER server_version
    INTEGER visible
  }
  CATALOG_ROOM_MEDIA {
    TEXT media_id PK
    TEXT room_type_id FK
    TEXT remote_url
    TEXT content_hash
    INTEGER sort_order
  }
  CATALOG_SERVICE_CATEGORY {
    TEXT category_id PK
    TEXT name
    INTEGER sort_order
  }
  CATALOG_SERVICE {
    TEXT service_id PK
    TEXT category_id FK
    TEXT name
    INTEGER amount_minor
    TEXT currency
    INTEGER active
    INTEGER server_version
  }
  CATALOG_RESORT_LOCATION {
    TEXT location_id PK
    TEXT parent_location_id FK
    TEXT name
    TEXT location_type
    REAL latitude
    REAL longitude
  }
```

Availability không nằm trong catalog tĩnh; booking/services lấy quote/slot từ backend và giữ snapshot tại context của mình.

### 3. Booking — `booking_{accountKey}.db`

```mermaid
erDiagram
  BOOKING_SUMMARY ||--o| BOOKING_DETAIL : expands
  BOOKING_DRAFT ||--|{ BOOKING_DRAFT_ROOM : contains
  BOOKING_DRAFT ||--o{ BOOKING_DRAFT_GUEST : includes
  BOOKING_DRAFT ||--o| BOOKING_QUOTE_SNAPSHOT : validates_against

  BOOKING_SUMMARY {
    TEXT booking_id PK
    TEXT account_id
    TEXT status
    TEXT check_in_date
    TEXT check_out_date
    INTEGER total_minor
    TEXT currency
    INTEGER server_version
    TEXT sync_status
  }
  BOOKING_DETAIL {
    TEXT booking_id PK, FK
    TEXT policy_snapshot
    TEXT contact_name
    TEXT contact_phone_masked
    INTEGER fetched_at_ms
  }
  BOOKING_DRAFT {
    TEXT draft_id PK
    TEXT account_id
    TEXT check_in_date
    TEXT check_out_date
    TEXT status
    INTEGER local_version
    TEXT pending_command_id UK
  }
  BOOKING_DRAFT_ROOM {
    TEXT draft_room_id PK
    TEXT draft_id FK
    TEXT room_type_id
    TEXT room_name_snapshot
    INTEGER guest_count
    INTEGER capacity_snapshot
  }
  BOOKING_DRAFT_GUEST {
    TEXT guest_id PK
    TEXT draft_id FK
    TEXT display_name
    TEXT document_ref
    INTEGER primary_guest
  }
  BOOKING_QUOTE_SNAPSHOT {
    TEXT quote_id PK
    TEXT draft_id FK, UK
    INTEGER total_minor
    INTEGER deposit_minor
    TEXT currency
    INTEGER expires_at_ms
    TEXT input_fingerprint
  }
```

`room_type_id` là logical reference đến Catalog. `input_fingerprint` buộc quote khớp ngày/phòng/guest hiện tại; đổi input phải xóa quote trong cùng transaction.

### 4. Stay — `stay_{accountKey}.db`

```mermaid
erDiagram
  STAY_SUMMARY ||--o{ STAY_ROOM_SNAPSHOT : occupies
  STAY_SUMMARY ||--o{ STAY_GUEST_SNAPSHOT : includes
  STAY_SUMMARY ||--o| STAY_CHECKIN_DRAFT : prepares
  STAY_CHECKIN_DRAFT ||--o{ STAY_GUEST_VERIFICATION : verifies
  STAY_SUMMARY ||--o| STAY_CHECKOUT_DRAFT : closes
  STAY_CHECKOUT_DRAFT ||--o{ STAY_CHARGE_DISPUTE_DRAFT : disputes

  STAY_SUMMARY {
    TEXT stay_id PK
    TEXT booking_id
    TEXT account_id
    TEXT status
    INTEGER started_at_ms
    INTEGER expected_end_at_ms
    INTEGER server_version
  }
  STAY_ROOM_SNAPSHOT {
    TEXT assignment_id PK
    TEXT stay_id FK
    TEXT room_id
    TEXT room_number_snapshot
    TEXT readiness
  }
  STAY_GUEST_SNAPSHOT {
    TEXT stay_guest_id PK
    TEXT stay_id FK
    TEXT guest_ref
    TEXT display_name
    TEXT verification_status
  }
  STAY_CHECKIN_DRAFT {
    TEXT draft_id PK
    TEXT stay_id FK, UK
    TEXT status
    TEXT pending_command_id UK
    INTEGER local_version
  }
  STAY_GUEST_VERIFICATION {
    TEXT verification_id PK
    TEXT draft_id FK
    TEXT guest_ref
    TEXT document_ref
    TEXT status
    TEXT rejection_reason
  }
  STAY_CHECKOUT_DRAFT {
    TEXT draft_id PK
    TEXT stay_id FK, UK
    TEXT readiness_snapshot
    TEXT status
    INTEGER local_version
  }
  STAY_CHARGE_DISPUTE_DRAFT {
    TEXT dispute_id PK
    TEXT checkout_draft_id FK
    TEXT invoice_line_ref
    TEXT reason
    TEXT evidence_ref
  }
```

`booking_id` và `invoice_line_ref` là logical reference. Stay không đọc Booking/Billing DB để quyết định; nó dùng snapshot/event hoặc public port.

### 5. Services — `services_{accountKey}.db`

```mermaid
erDiagram
  SERVICES_ORDER ||--|{ SERVICES_ORDER_ITEM : contains
  SERVICES_ORDER_DRAFT ||--|{ SERVICES_DRAFT_ITEM : contains
  SERVICES_SHUTTLE_REQUEST ||--|{ SERVICES_PASSENGER_STOP : schedules

  SERVICES_ORDER {
    TEXT order_id PK
    TEXT stay_id
    TEXT status
    INTEGER total_minor
    TEXT currency
    INTEGER server_version
    INTEGER scheduled_at_ms
  }
  SERVICES_ORDER_ITEM {
    TEXT order_item_id PK
    TEXT order_id FK
    TEXT service_id
    TEXT service_name_snapshot
    INTEGER quantity
    INTEGER unit_amount_minor
  }
  SERVICES_ORDER_DRAFT {
    TEXT draft_id PK
    TEXT stay_id
    TEXT status
    TEXT pending_command_id UK
    INTEGER local_version
  }
  SERVICES_DRAFT_ITEM {
    TEXT draft_item_id PK
    TEXT draft_id FK
    TEXT service_id
    TEXT service_name_snapshot
    INTEGER quantity
    INTEGER unit_amount_minor
    TEXT currency
  }
  SERVICES_SHUTTLE_REQUEST {
    TEXT request_id PK
    TEXT stay_id
    TEXT status
    INTEGER passenger_count
    INTEGER requested_at_ms
    TEXT pending_command_id UK
  }
  SERVICES_PASSENGER_STOP {
    TEXT stop_id PK
    TEXT request_id FK
    TEXT location_id
    TEXT location_name_snapshot
    INTEGER stop_order
    INTEGER scheduled_at_ms
  }
```

### 6. Billing — `billing_{accountKey}.db`

```mermaid
erDiagram
  BILLING_INVOICE ||--|{ BILLING_INVOICE_LINE : contains
  BILLING_INVOICE ||--o{ BILLING_PAYMENT_SESSION : pays
  BILLING_PAYMENT_SESSION ||--o{ BILLING_PAYMENT_ATTEMPT : attempts

  BILLING_INVOICE {
    TEXT invoice_id PK
    TEXT stay_id
    TEXT status
    INTEGER total_minor
    INTEGER outstanding_minor
    TEXT currency
    INTEGER server_version
    INTEGER issued_at_ms
  }
  BILLING_INVOICE_LINE {
    TEXT line_id PK
    TEXT invoice_id FK
    TEXT source_type
    TEXT source_id
    TEXT description
    INTEGER amount_minor
    TEXT adjustment_reason
  }
  BILLING_PAYMENT_SESSION {
    TEXT payment_session_id PK
    TEXT invoice_id FK
    TEXT method
    TEXT state
    INTEGER payable_minor_snapshot
    INTEGER expires_at_ms
    TEXT provider_session_ref
  }
  BILLING_PAYMENT_ATTEMPT {
    TEXT attempt_id PK
    TEXT payment_session_id FK
    TEXT idempotency_key UK
    TEXT state
    INTEGER launched_at_ms
    TEXT provider_reference
  }
```

Không lưu PAN/CVV/raw QR payload. Invoice line là immutable projection; điều chỉnh xuất hiện dưới dạng line mới từ backend.

### 7. Operations — `operations_{accountKey}.db`

```mermaid
erDiagram
  OPERATIONS_REQUEST ||--o{ OPERATIONS_REQUEST_ATTACHMENT : has
  OPERATIONS_REQUEST ||--o{ OPERATIONS_TASK : produces
  OPERATIONS_TASK ||--o{ OPERATIONS_TASK_CHECKLIST_ITEM : contains
  OPERATIONS_TASK ||--o| OPERATIONS_TASK_PENDING_TRANSITION : has

  OPERATIONS_REQUEST {
    TEXT request_id PK
    TEXT stay_id
    TEXT category
    TEXT priority
    TEXT department_id
    TEXT status
    INTEGER server_version
  }
  OPERATIONS_REQUEST_ATTACHMENT {
    TEXT attachment_id PK
    TEXT request_id FK
    TEXT local_ref
    TEXT remote_ref
    TEXT upload_state
  }
  OPERATIONS_TASK {
    TEXT task_id PK
    TEXT request_id FK
    TEXT department_id
    TEXT assignee_id
    TEXT title
    TEXT status
    INTEGER due_at_ms
    INTEGER server_version
  }
  OPERATIONS_TASK_CHECKLIST_ITEM {
    TEXT item_id PK
    TEXT task_id FK
    TEXT label
    INTEGER completed
    INTEGER sort_order
  }
  OPERATIONS_TASK_PENDING_TRANSITION {
    TEXT command_id PK
    TEXT task_id FK, UK
    TEXT from_status
    TEXT intended_status
    TEXT completion_note
    INTEGER expected_version
    INTEGER created_at_ms
  }
```

Unique `task_id` ở pending transition ngăn hai intent đồng thời. DAO không tự đổi `status`; Application Use Case gọi `TaskExecution` rồi repository persist state + command.

### 8. Messaging — `messaging_{accountKey}.db`

```mermaid
erDiagram
  MESSAGING_CONVERSATION ||--o{ MESSAGING_PARTICIPANT_SNAPSHOT : has
  MESSAGING_CONVERSATION ||--o{ MESSAGING_MESSAGE : contains
  MESSAGING_CONVERSATION ||--o{ MESSAGING_OUTGOING_MESSAGE : queues
  MESSAGING_OUTGOING_MESSAGE ||--o{ MESSAGING_ATTACHMENT_DRAFT : attaches

  MESSAGING_CONVERSATION {
    TEXT conversation_id PK
    TEXT context_type
    TEXT context_ref
    TEXT title
    TEXT state
    INTEGER unread_count
    INTEGER server_version
  }
  MESSAGING_PARTICIPANT_SNAPSHOT {
    TEXT participant_id PK
    TEXT conversation_id FK
    TEXT display_name
    TEXT participant_type
  }
  MESSAGING_MESSAGE {
    TEXT message_id PK
    TEXT conversation_id FK
    TEXT sender_id
    TEXT body
    INTEGER sent_at_ms
    INTEGER server_sequence
  }
  MESSAGING_OUTGOING_MESSAGE {
    TEXT client_message_id PK
    TEXT conversation_id FK
    TEXT body
    TEXT delivery_state
    INTEGER created_at_ms
    INTEGER attempt_count
  }
  MESSAGING_ATTACHMENT_DRAFT {
    TEXT attachment_id PK
    TEXT client_message_id FK
    TEXT local_ref
    TEXT content_hash
    TEXT remote_ref
    TEXT upload_state
  }
```

`client_message_id` là idempotency key. Notification có thể dùng table độc lập `messaging_notification(notification_id PK, route, title, read_at_ms, server_version)` vì lifecycle không thuộc Conversation aggregate.

### 9. Reviews — `reviews_{accountKey}.db`

```mermaid
erDiagram
  REVIEWS_REVIEW ||--o| REVIEWS_RESPONSE_SNAPSHOT : receives
  REVIEWS_DRAFT ||--o{ REVIEWS_MEDIA_DRAFT : attaches

  REVIEWS_REVIEW {
    TEXT review_id PK
    TEXT stay_id UK
    INTEGER rating
    TEXT comment
    TEXT moderation_state
    INTEGER server_version
    INTEGER submitted_at_ms
  }
  REVIEWS_RESPONSE_SNAPSHOT {
    TEXT response_id PK
    TEXT review_id FK, UK
    TEXT responder_name
    TEXT body
    INTEGER responded_at_ms
  }
  REVIEWS_DRAFT {
    TEXT draft_id PK
    TEXT stay_id UK
    INTEGER rating
    TEXT comment
    TEXT eligibility_snapshot
    TEXT status
    TEXT pending_command_id UK
    INTEGER local_version
  }
  REVIEWS_MEDIA_DRAFT {
    TEXT media_id PK
    TEXT draft_id FK
    TEXT local_ref
    TEXT content_hash
    TEXT upload_state
    TEXT remote_ref
  }
```

### 10. Loyalty — `loyalty_{accountKey}.db`

```mermaid
erDiagram
  LOYALTY_SUMMARY ||--o{ LOYALTY_ENTRY : projects
  LOYALTY_REWARD ||--o{ LOYALTY_REDEMPTION_DRAFT : selected_by
  LOYALTY_REWARD ||--o{ LOYALTY_VOUCHER : grants
  LOYALTY_PROMOTION ||--o{ LOYALTY_REWARD : offers

  LOYALTY_SUMMARY {
    TEXT account_id PK
    INTEGER available_points
    TEXT tier
    INTEGER server_version
    INTEGER updated_at_ms
  }
  LOYALTY_ENTRY {
    TEXT entry_id PK
    TEXT account_id FK
    INTEGER points_delta
    TEXT source_type
    TEXT source_id
    INTEGER occurred_at_ms
    INTEGER server_version
  }
  LOYALTY_REWARD {
    TEXT reward_id PK
    TEXT promotion_id FK
    TEXT name
    INTEGER points_cost
    INTEGER per_order_limit
    INTEGER available
    INTEGER server_version
  }
  LOYALTY_REDEMPTION_DRAFT {
    TEXT draft_id PK
    TEXT reward_id FK
    INTEGER quantity
    INTEGER points_cost_snapshot
    INTEGER balance_snapshot
    TEXT status
    TEXT pending_command_id UK
  }
  LOYALTY_VOUCHER {
    TEXT voucher_id PK
    TEXT reward_id FK
    TEXT code_masked
    TEXT state
    INTEGER expires_at_ms
  }
  LOYALTY_PROMOTION {
    TEXT promotion_id PK
    TEXT name
    INTEGER starts_at_ms
    INTEGER ends_at_ms
    TEXT state
  }
```

Không update `available_points` khi draft submit. Chỉ authoritative response/event được phép thay projection.

### 11. Workforce — `workforce_{accountKey}.db`

```mermaid
erDiagram
  WORKFORCE_DEPARTMENT_SNAPSHOT ||--o{ WORKFORCE_SHIFT : scopes
  WORKFORCE_SHIFT ||--o{ WORKFORCE_CHANGE_REQUEST : targets
  WORKFORCE_CHANGE_REQUEST ||--o{ WORKFORCE_SWAP_CANDIDATE : proposes

  WORKFORCE_DEPARTMENT_SNAPSHOT {
    TEXT department_id PK
    TEXT name
    INTEGER server_version
  }
  WORKFORCE_SHIFT {
    TEXT shift_id PK
    TEXT department_id FK
    TEXT employee_id
    INTEGER starts_at_ms
    INTEGER ends_at_ms
    TEXT status
    INTEGER server_version
  }
  WORKFORCE_CHANGE_REQUEST {
    TEXT request_id PK
    TEXT shift_id FK
    TEXT request_type
    TEXT reason
    TEXT status
    TEXT pending_command_id UK
    INTEGER expected_version
  }
  WORKFORCE_SWAP_CANDIDATE {
    TEXT candidate_id PK
    TEXT request_id FK
    TEXT employee_id
    TEXT display_name_snapshot
    TEXT response_state
  }
```

### 12. Inventory — `inventory_{accountKey}.db`

```mermaid
erDiagram
  INVENTORY_ITEM ||--o{ INVENTORY_MOVEMENT : projects
  INVENTORY_MOVEMENT_DRAFT ||--|{ INVENTORY_MOVEMENT_LINE : contains
  INVENTORY_STOCK_COUNT_DRAFT ||--|{ INVENTORY_COUNT_LINE : contains
  INVENTORY_ITEM ||--o{ INVENTORY_MOVEMENT_LINE : references
  INVENTORY_ITEM ||--o{ INVENTORY_COUNT_LINE : references

  INVENTORY_ITEM {
    TEXT item_id PK
    TEXT sku UK
    TEXT name
    TEXT unit
    INTEGER on_hand_scaled
    INTEGER reorder_level_scaled
    INTEGER server_version
  }
  INVENTORY_MOVEMENT {
    TEXT movement_id PK
    TEXT item_id FK
    INTEGER quantity_delta_scaled
    TEXT reason
    TEXT source_type
    TEXT source_id
    INTEGER occurred_at_ms
    INTEGER server_version
  }
  INVENTORY_MOVEMENT_DRAFT {
    TEXT draft_id PK
    TEXT source_type
    TEXT source_id
    TEXT status
    TEXT pending_command_id UK
    INTEGER expected_version
  }
  INVENTORY_MOVEMENT_LINE {
    TEXT line_id PK
    TEXT draft_id FK
    TEXT item_id FK
    INTEGER quantity_delta_scaled
    TEXT reason
  }
  INVENTORY_STOCK_COUNT_DRAFT {
    TEXT count_id PK
    TEXT location_id
    TEXT status
    TEXT pending_command_id UK
    INTEGER started_at_ms
  }
  INVENTORY_COUNT_LINE {
    TEXT count_line_id PK
    TEXT count_id FK
    TEXT item_id FK
    INTEGER expected_scaled
    INTEGER observed_scaled
    INTEGER expected_item_version
  }
```

Đại lượng phân số dùng scaled integer + unit, không dùng `REAL`. Android cảnh báo balance dự kiến nhưng backend quyết định allocation và tồn cuối.

### 13. Reporting — `reporting_{accountKey}.db`

```mermaid
erDiagram
  REPORTING_FILTER_SNAPSHOT ||--o{ REPORTING_METRIC : filters
  REPORTING_METRIC ||--o{ REPORTING_REVENUE_BUCKET : details
  REPORTING_PROJECTION_CHECKPOINT ||--o{ REPORTING_METRIC : versions

  REPORTING_FILTER_SNAPSHOT {
    TEXT filter_id PK
    TEXT date_from
    TEXT date_to
    TEXT resort_scope
    TEXT department_scope
    INTEGER updated_at_ms
  }
  REPORTING_METRIC {
    TEXT metric_id PK
    TEXT filter_id FK
    TEXT metric_key
    INTEGER value_scaled
    TEXT unit
    INTEGER projection_version
    INTEGER calculated_at_ms
  }
  REPORTING_REVENUE_BUCKET {
    TEXT bucket_id PK
    TEXT metric_id FK
    TEXT bucket_date
    INTEGER amount_minor
    TEXT currency
    TEXT dimension_key
  }
  REPORTING_PROJECTION_CHECKPOINT {
    TEXT source_context PK
    INTEGER last_source_version
    TEXT last_event_id
    INTEGER updated_at_ms
  }
```

Reporting chỉ là downstream projection. Không có repository command ghi ngược Booking/Billing/Operations/Inventory.

## Technical tables lặp trong từng database

Mỗi context tạo bộ table có prefix riêng, ví dụ Booking:

```mermaid
erDiagram
  BOOKING_SYNC_OUTBOX {
    TEXT command_id PK
    TEXT aggregate_id
    TEXT command_type
    TEXT payload_json
    INTEGER expected_version
    TEXT state
    INTEGER attempt_count
    INTEGER next_attempt_at_ms
  }
  BOOKING_SYNC_CURSOR {
    TEXT stream_key PK
    TEXT cursor
    INTEGER updated_at_ms
  }
  BOOKING_INTEGRATION_OUTBOX {
    TEXT event_id PK
    TEXT event_type
    TEXT aggregate_id
    INTEGER aggregate_version
    TEXT payload_json
    INTEGER published_at_ms
  }
  BOOKING_INTEGRATION_INBOX {
    TEXT event_id PK
    TEXT source_context
    TEXT event_type
    INTEGER handled_at_ms
  }
  BOOKING_CACHE_META {
    TEXT cache_key PK
    INTEGER fetched_at_ms
    INTEGER expires_at_ms
    TEXT etag
  }
```

Thay `BOOKING` bằng prefix context owner. JSON chỉ dùng cho opaque command/event payload; dữ liệu cần query hoặc constraint phải có cột chuẩn hóa.

## Kiểu dữ liệu, constraint và index

| Concept | SQLite representation |
|---|---|
| ID/UUID | Canonical lowercase `TEXT`; Value Object validate tại boundary |
| Money | `INTEGER amount_minor` + ISO `TEXT currency`; không dùng floating point |
| Quantity phân số | `INTEGER quantity_scaled` + unit/scale cố định theo item |
| Instant | Epoch milliseconds `INTEGER`; convert timezone ở presentation |
| Business date | ISO `YYYY-MM-DD TEXT`; không phụ thuộc timezone thiết bị |
| Enum | `TEXT`; mapper tolerant đưa giá trị server lạ về `Unknown(raw)` |
| Boolean | `INTEGER NOT NULL CHECK(value IN (0,1))` |
| Version | `INTEGER NOT NULL`; tách `server_version` và `local_version` |

Index phải xuất phát từ query màn hình thật:

- Booking: `(status, check_in_date)`; Room/child FK columns.
- Operations: `(status, due_at_ms)`, `(assignee_id, status)`.
- Messaging: `(conversation_id, sent_at_ms)`, unique `client_message_id`.
- Workforce: `(employee_id, starts_at_ms)`, `(department_id, starts_at_ms)`.
- Inventory: unique `sku`, movement `(item_id, occurred_at_ms)`.
- Outbox: `(state, next_attempt_at_ms)`; Inbox: primary key `event_id` để dedupe.

`CHECK` bảo vệ shape cơ bản như amount/quantity/rating/date presence. Không dùng trigger để tái tạo invariant phức tạp; invariant thuộc Aggregate/Domain Service và backend kiểm tra lại.

## Transaction boundary

```mermaid
flowchart LR
  UseCase --> Aggregate
  Aggregate --> RepoPort[Repository port]
  RepoPort --> Tx[Room transaction]
  Tx --> State[Aggregate or draft tables]
  Tx --> Sync[Context sync outbox]
  Tx --> Event[Context integration outbox]
```

- Ghi state + sync command + local integration event của cùng context trong một transaction.
- Network call luôn ngoài transaction.
- Event consumer ghi inbox dedupe + projection của consumer trong một transaction khác.
- Kết quả server phải quay lại Application Use Case/Domain behavior; worker không update business table trực tiếp.

## Migration, kiểm thử và vận hành

- Mỗi RoomDatabase có version, exported schema JSON, migration và migration test riêng trong module owner.
- Test upgrade từ mọi app version còn hỗ trợ; cấm destructive migration production khi có outbox pending.
- Thay ownership dùng export/import use case có checkpoint và release chuyển tiếp; module mới không đọc table/file cũ trực tiếp.
- Bật foreign key cho quan hệ nội context và kiểm tra orphan trong migration test.
- Database mở lazy; đóng/purge theo account. Logout/revoke: dừng dispatcher → đóng DB → xóa file DB/WAL/SHM + attachment → xóa key/token, tất cả idempotent.
- Loại trừ database nhạy cảm, WAL/SHM, attachment, token và key khỏi Auto Backup/device transfer; public catalog có thể giữ lại theo policy.

Xem thêm [Android Domain Model](android-domain-model.md) để biết table nào lưu aggregate/draft và table nào chỉ là read projection; xem [Inter-module Communication](inter-module-communication.md) cho luồng event giữa các database độc lập.
