# Sequence Diagrams

## Đặt phòng và giữ chỗ

```mermaid
sequenceDiagram
  actor Guest
  participant App as Android
  participant API as Booking API
  participant Q as Availability Query
  participant D as Booking Domain
  participant DB as PostgreSQL
  participant Pay as Payment Provider

  Guest->>App: Chọn ngày/số khách
  App->>API: GET /room-types/availability
  API->>Q: query(scope, date range)
  Q->>DB: read projection/capacity
  DB-->>App: giá + policy + availability
  Guest->>App: Xác nhận
  App->>API: POST /bookings (Idempotency-Key)
  API->>D: createHold(snapshot price/policy)
  D->>DB: commit hold + outbox
  alt Còn khả dụng
    DB-->>App: HELD + expiresAt
    App->>API: POST /payments/intents
    API->>Pay: create payment intent
    Pay-->>App: QR/deep link
  else Cạnh tranh hết phòng
    DB-->>App: 409 ROOM_NO_LONGER_AVAILABLE
  end
```

## Webhook thanh toán và xác nhận booking

```mermaid
sequenceDiagram
  participant Pay as Payment Provider
  participant Edge
  participant API as Payment adapter
  participant App as Application handler
  participant Domain as Payment + Booking domain
  participant DB as PostgreSQL
  participant Outbox

  Pay->>Edge: signed webhook
  Edge->>API: event
  API->>API: verify signature/time/event ID
  API->>App: ConfirmPayment command
  App->>Domain: apply provider result
  Domain->>Domain: idempotency + state transition
  App->>DB: payment + booking + audit + outbox
  DB-->>Pay: 2xx after durable commit
  Outbox-->>Outbox: notify + projection asynchronously
```

Webhook lặp lại trả 2xx cùng kết quả; webhook cũ không được hạ trạng thái đã hoàn tất.

## Check-out

```mermaid
sequenceDiagram
  actor Receptionist
  participant App as Android
  participant API
  participant Invoice as Invoice Domain
  participant Stay as Stay Domain
  participant DB
  participant Worker

  Receptionist->>App: Kiểm tra và xác nhận hóa đơn
  App->>API: POST /invoices/{id}/settle
  API->>Invoice: settle(payment, voucher)
  Invoice->>Invoice: amount, voucher, idempotency
  Invoice->>Stay: request checkout after paid
  Stay->>Stay: verify no blocking service
  API->>DB: payment + invoice + stay + room WAITING_CLEAN + task + outbox
  DB-->>App: COMPLETED + receipt
  Worker-->>Worker: push, points, review invitation
```

Nếu không thể duy trì transaction đơn do aggregate ownership, Application process manager thực hiện các command bù có trạng thái; không báo check-out thành công trước khi các invariant cốt lõi đã commit.

## Offline task update

```mermaid
sequenceDiagram
  actor Staff
  participant UI
  participant Room
  participant Sync as WorkManager Sync
  participant API
  participant Domain

  Staff->>UI: Hoàn tất công việc
  UI->>Room: enqueue command UUID + expectedVersion
  Room-->>UI: trạng thái Pending
  Sync->>API: POST /sync/commands
  API->>Domain: CompleteTask(command)
  alt Hợp lệ
    Domain-->>API: version mới
    API-->>Sync: ACCEPTED + representation
    Sync->>Room: transaction apply + remove outbox
  else Xung đột/quyền hết hiệu lực
    API-->>Sync: REJECTED/CONFLICT + current state
    Sync->>Room: mark NEEDS_ATTENTION
    Room-->>UI: giải thích và hành động tiếp theo
  end
```

## Read path và pagination

```mermaid
sequenceDiagram
  participant UI
  participant VM as ViewModel
  participant Repo as Repository
  participant DB as Room
  participant Med as RemoteMediator
  participant API as Query API

  UI->>VM: observe screen
  VM->>Repo: Flow<QueryModel>
  Repo->>DB: observe cached rows
  DB-->>UI: render immediately
  Med->>API: GET cursor + filters
  API-->>Med: items + nextCursor + serverTime
  Med->>DB: transaction replace/upsert + remote keys
  DB-->>UI: reactive update
```
