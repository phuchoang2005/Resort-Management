# Android Internal Sequence Diagrams

Tài liệu này chỉ mô tả luồng **bên trong ứng dụng Android**. Backend được xem như external boundary trả authoritative result; transaction và domain orchestration phía server nằm tại [Backend Sequence Diagrams](../03-backend-api/sequence-diagrams.md).

## Quy ước participant

| Participant | Vai trò |
|---|---|
| Compose UI | Render `UiState`, phát `UiAction`; không gọi DAO/client trực tiếp |
| ViewModel | Giữ screen state, gọi Application Use Case, phát effect một lần |
| Application Use Case | Điều phối quyền cục bộ, aggregate, repository port và transaction |
| Aggregate/Domain Service | Bảo vệ invariant mà thiết bị có đủ dữ liệu để xác minh |
| Repository Port | Interface thuộc domain/application của context owner |
| Room/Network Adapter | Infrastructure implementation; map persistence/API model |
| WorkManager | Kích hoạt công việc bền vững; không chứa business rule |
| Feature Contract | Typed route, public port hoặc versioned local integration event |

Các sequence đều tuân theo bốn nguyên tắc:

1. Write bắt buộc đi qua Application → Domain trước khi adapter ghi Room/outbox.
2. Read đi Application Query Port → Infrastructure Query Adapter → context-owned projection.
3. Không có transaction, DAO, entity hoặc implementation dependency xuyên bounded context.
4. UI chỉ hiển thị `Pending` như pending; không biến optimistic state thành authoritative success.

## 1. Cold start, session và mở database theo account

```mermaid
sequenceDiagram
  actor User
  participant App as Application
  participant Boot as Bootstrap Coordinator
  participant Session as Identity Session Use Case
  participant Secure as Keystore-backed Secure Store
  participant Factory as Database Factory
  participant Nav as Root Navigation

  User->>App: Launch
  App->>Boot: initialize process
  Boot->>Session: restoreSessionMetadata()
  Session->>Secure: read encrypted token reference
  alt Không có session hợp lệ
    Secure-->>Session: missing or expired
    Session-->>Boot: SignedOut
    Boot->>Nav: show Public or Sign-in graph
  else Có session có thể sử dụng
    Secure-->>Session: token + account scope
    Session-->>Boot: ActiveSession(accountKey, role snapshot)
    Boot->>Factory: register account scope
    Note over Factory: Chưa mở toàn bộ database
    Boot->>Nav: build role-scoped start destination
    Nav-->>User: Home
  end
```

Database được mở lazy khi feature đầu tiên truy cập. Không mở database của account trước khi session/account scope được xác định.

## 2. Local-first read và refresh

```mermaid
sequenceDiagram
  actor User
  participant UI as Compose UI
  participant VM as ViewModel
  participant Query as Application Query Port
  participant Local as Room Query Adapter
  participant Remote as Network Query Adapter
  participant DB as Context Room DB

  User->>UI: Open screen
  UI->>VM: Observe state
  VM->>Query: observe(query)
  Query->>Local: observeProjection(query)
  Local->>DB: Flow query
  DB-->>VM: Cached Query DTO
  VM-->>UI: Content + freshness
  par Refresh không chặn content cũ
    VM->>Query: refresh(query)
    Query->>Remote: fetch(cursor or ETag)
    alt Response mới hợp lệ
      Remote-->>Query: DTO + server version
      Query->>Local: transaction upsert + cache metadata
      DB-->>VM: Flow emits new projection
      VM-->>UI: Updated content
    else Network lỗi
      Remote-->>Query: Retryable problem
      Query-->>VM: Refresh failed, cache retained
      VM-->>UI: Content cũ + non-blocking error
    end
  end
```

Read path không dựng aggregate và không trả Room Entity cho UI. Refresh giữ content cũ, trừ lần tải đầu chưa có cache.

## 3. Write qua Domain Model và transactional outbox

```mermaid
sequenceDiagram
  actor User
  participant UI as Compose UI
  participant VM as ViewModel
  participant UC as Command Use Case
  participant Repo as Domain Repository Port
  participant Root as Aggregate Root
  participant Adapter as Room Repository Adapter
  participant DB as Context Room DB
  participant Scheduler as Sync Scheduler

  User->>UI: Submit action
  UI->>VM: UiAction(input)
  VM->>UC: ExecuteCommand(input, session)
  UC->>Repo: load(aggregateId)
  Repo->>Adapter: load domain model
  Adapter->>DB: read aggregate or draft rows
  DB-->>UC: Aggregate + version
  UC->>Root: execute behavior
  alt Vi phạm invariant cục bộ
    Root-->>UC: Domain rejection
    UC-->>VM: Field or business problem
    VM-->>UI: Error state, no persistence
  else Command hợp lệ để gửi
    Root-->>UC: New state + domain events + command
    UC->>Adapter: save atomically
    Adapter->>DB: state + sync outbox + integration outbox
    DB-->>UC: committed
    UC->>Scheduler: enqueue unique context sync
    UC-->>VM: PendingSync(commandId)
    VM-->>UI: Pending, prevent duplicate submit
  end
```

Room transaction kết thúc trước khi network call bắt đầu. `PendingSync` không được biểu diễn thành “đã hoàn tất”.

## 4. WorkManager gửi command và reconcile kết quả

```mermaid
sequenceDiagram
  participant WM as Context SyncWorker
  participant Sync as Sync Application Use Case
  participant Outbox as Context Outbox Adapter
  participant API as Backend Boundary
  participant Domain as Aggregate Reconciliation
  participant DB as Context Room DB

  WM->>Sync: run(accountKey)
  Sync->>Outbox: claimNextPending()
  Outbox->>DB: PENDING to SENDING atomically
  DB-->>Sync: command + expectedVersion
  Sync->>API: send(commandId, expectedVersion, payload)
  alt Accepted or duplicate already accepted
    API-->>Sync: authoritative representation + version
    Sync->>Domain: reconcileAccepted(result)
    Domain-->>Sync: reconciled state + events
    Sync->>DB: transaction state + ACKNOWLEDGED + event outbox
  else Business rejected
    API-->>Sync: REJECTED + problem
    Sync->>Domain: reconcileRejected(problem)
    Sync->>DB: transaction REJECTED + visible problem
  else Version conflict
    API-->>Sync: CONFLICT + current representation
    Sync->>Domain: reconcileConflict(current)
    Sync->>DB: transaction NEEDS_ATTENTION + current projection
  else Timeout or transport failure
    API--xSync: no authoritative answer
    Sync->>DB: SENDING to PENDING + nextAttemptAt
    Sync-->>WM: retry with backoff
  end
```

Retry giữ nguyên `commandId`. Chỉ lỗi transient được tự retry; `REJECTED` và `NEEDS_ATTENTION` cần phản hồi hoặc hành động của người dùng.

## 5. Pull sync, cursor và tombstone

```mermaid
sequenceDiagram
  participant Trigger as Foreground, Push or Worker
  participant UC as Pull Sync Use Case
  participant Cursor as Context Sync Cursor
  participant API as Backend Boundary
  participant Adapter as Projection Adapter
  participant DB as Context Room DB

  Trigger->>UC: syncCollection(scope)
  UC->>Cursor: getCursor(streamKey)
  Cursor->>DB: read cursor
  DB-->>UC: opaque cursor or empty
  loop Until nextCursor is empty
    UC->>API: pull(scope, cursor, pageSize)
    API-->>UC: upserts + tombstones + nextCursor
    UC->>Adapter: apply page
    Adapter->>DB: transaction upsert + delete tombstones + advance cursor
    DB-->>UC: committed
  end
  UC-->>Trigger: SyncCompleted
```

Cursor chỉ advance cùng transaction sau khi page được áp dụng hoàn chỉnh. Clock thiết bị không dùng để quyết định record mới hơn.

## 6. Durable integration event giữa hai Android module

```mermaid
sequenceDiagram
  participant SourceUC as Stay Application Use Case
  participant SourceDB as stay DB
  participant Dispatcher as Local Event Dispatcher
  participant Contract as Reviews Contract Handler
  participant ConsumerUC as Reviews Projection Use Case
  participant ConsumerDB as reviews DB

  SourceUC->>SourceDB: transaction state + StayCompleted.v1 outbox
  Dispatcher->>SourceDB: claim unpublished event
  SourceDB-->>Dispatcher: event envelope
  Dispatcher->>Contract: publish event
  Contract->>ConsumerUC: handle(event)
  ConsumerUC->>ConsumerDB: transaction inbox dedupe + eligibility projection
  alt Event mới
    ConsumerDB-->>ConsumerUC: handled
    ConsumerUC-->>Dispatcher: success
  else Event đã xử lý
    ConsumerDB-->>ConsumerUC: duplicate eventId
    ConsumerUC-->>Dispatcher: idempotent success
  end
  Dispatcher->>SourceDB: mark event published
```

Source và consumer không dùng chung transaction. Dispatcher giao ít nhất một lần; inbox của consumer bảo đảm idempotency. Event handler không điều hướng UI trực tiếp.

## 7. Deep link hoặc notification mở đúng feature

```mermaid
sequenceDiagram
  actor User
  participant Entry as Activity Entry Point
  participant Parser as Typed Route Parser
  participant Session as Identity Session Port
  participant Access as Route Access Policy
  participant Nav as Root Navigator
  participant Feature as Feature Contract

  User->>Entry: Tap deep link or notification
  Entry->>Parser: parse and validate URI payload
  alt Route không được hỗ trợ
    Parser-->>Entry: InvalidRoute
    Entry->>Nav: safe fallback
  else Typed route hợp lệ
    Parser-->>Entry: Route + minimal ID
    Entry->>Session: currentSession()
    alt Chưa đăng nhập
      Session-->>Entry: SignedOut
      Entry->>Nav: Sign-in with pending route token
    else Đã đăng nhập
      Session-->>Entry: Account + role scope
      Entry->>Access: authorize(route, scope)
      alt Không có quyền hoặc sai account
        Access-->>Entry: Denied
        Entry->>Nav: safe home + message
      else Được phép
        Access-->>Entry: Allowed
        Entry->>Feature: resolve typed destination
        Feature-->>Nav: destination
        Nav-->>User: Open screen and load by ID
      end
    end
  end
```

Notification payload chỉ chứa route type + opaque ID tối thiểu. UI luôn tải lại nội dung qua feature owner; không tin title/body/payload như authoritative business state.

## 8. Process death và khôi phục màn hình có pending command

```mermaid
sequenceDiagram
  actor User
  participant OS as Android OS
  participant App as New App Process
  participant Saved as SavedStateHandle
  participant VM as ViewModel
  participant Query as Application Query Port
  participant DB as Context Room DB
  participant WM as WorkManager

  OS-xApp: Kill previous process
  Note over DB,WM: Durable state và scheduled work còn tồn tại
  User->>App: Return through Recents or route
  App->>Saved: restore small UI keys
  Saved-->>VM: route ID, filter, selected tab
  VM->>Query: observe(route ID)
  Query->>DB: read projection + pending command state
  DB-->>VM: content + PendingSync
  VM-->>User: Reconstructed screen, not replayed effect
  WM->>DB: resume unique pending sync when constraints allow
  DB-->>VM: Flow emits reconciled state
  VM-->>User: Accepted, rejected or needs attention
```

`SavedStateHandle` không giữ aggregate, token, danh sách lớn hoặc kết quả thanh toán. Durable state phải đến từ database context owner.

## 9. Phiên thanh toán qua ứng dụng/provider bên ngoài

```mermaid
sequenceDiagram
  actor User
  participant UI as Billing UI
  participant VM as Billing ViewModel
  participant UC as Payment Session Use Case
  participant Domain as PaymentSession Aggregate
  participant DB as billing DB
  participant Launcher as Activity Result Launcher
  participant Provider as External Payment App
  participant Refresh as Payment Refresh Use Case
  participant API as Backend Boundary

  User->>UI: Pay invoice
  UI->>VM: StartPayment(method)
  VM->>UC: create or resume payment session
  UC->>Domain: startAttempt(idempotencyKey)
  Domain->>DB: persist session + attempt before launch
  UC-->>VM: LaunchSpec without card secrets
  VM->>Launcher: launch intent or verified HTTPS link
  Launcher->>Provider: transfer control
  Provider-->>Launcher: return URI or cancellation
  Launcher->>VM: sanitized activity result
  VM->>Refresh: refresh authoritative payment state
  Refresh->>API: GET payment session status
  API-->>Refresh: authoritative state
  Refresh->>Domain: reconcile(result)
  Domain->>DB: transaction session + invoice projection event
  DB-->>VM: Flow emits payment state
  VM-->>UI: Paid, pending, cancelled or failed
```

Return URI không chứng minh đã thanh toán. Android chỉ hiển thị `Paid` sau authoritative response; không lưu PAN/CVV hoặc raw provider payload.

## 10. Logout hoặc session bị thu hồi

```mermaid
sequenceDiagram
  actor Trigger as User or Revocation Signal
  participant Session as Identity Use Case
  participant Gate as Account Operation Gate
  participant Work as WorkManager Coordinator
  participant Events as Local Event Dispatcher
  participant Factory as Database Factory
  participant Files as App-private Storage
  participant Secure as Secure Store
  participant Nav as Root Navigator

  Trigger->>Session: logout or revoke(accountKey)
  Session->>Gate: block new account-scoped operations
  Gate->>Work: cancel account-tagged work
  Gate->>Events: stop account event delivery
  Gate->>Factory: close account databases
  Factory->>Files: purge DB, WAL, SHM and attachments
  Gate->>Secure: delete account token and key reference
  Session->>Nav: clear back stack and pending routes
  Nav-->>Trigger: Public or Sign-in graph
```

Thứ tự bảo vệ việc worker/event cũ chạy trong lúc dữ liệu đang bị xóa. Toàn bộ thao tác phải idempotent để có thể tiếp tục sau crash.

## Review checklist cho sequence mới

- Mỗi write có `Application Use Case → Aggregate/Domain Service → Repository Port` trước Room/API.
- Diagram ghi rõ state nào durable, state nào chỉ là UI/effect.
- Không có ViewModel/Composable/Worker gọi DAO business để thay đổi trạng thái trực tiếp.
- Không có transaction hoặc foreign key xuyên database context.
- Retry có idempotency key, backoff và terminal state rõ ràng.
- Process death, duplicate event, stale response, logout và account switch đều có đường xử lý.
- Backend response được gọi là authoritative ở các nghiệp vụ có cạnh tranh hoặc giá trị tài chính.

## Liên kết thiết kế

- Domain behavior và write/read path: [Android Domain Model](android-domain-model.md).
- Room database/outbox theo context: [SQLite Relational Database](sqlite-relational-database.md).
- Event giữa feature: [Inter-module Communication](inter-module-communication.md).
- Lifecycle/process death: [App Lifecycle](app-lifecycle.md).
- Route/deep link: [Navigation Architecture](navigation-architecture.md).
- Worker/retry: [Background Processing](background-processing.md).
