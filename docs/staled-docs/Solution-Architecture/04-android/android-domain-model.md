# Android Domain Model

## Phạm vi quyết định trên thiết bị

Domain Model Android không sao chép toàn bộ Domain Model backend. Nó bảo vệ invariant có thể xác minh bằng dữ liệu hiện có trên thiết bị, tạo command/pending transition hợp lệ và giữ hành vi nhất quán khi offline. Backend vẫn là thẩm quyền cuối cùng đối với tồn phòng, giá, thanh toán, điểm thưởng, tồn kho, phân quyền và mọi xung đột giữa nhiều thiết bị.

```mermaid
flowchart LR
  UI[Presentation] --> UC[Application use case]
  UC --> AR[Aggregate Root]
  AR --> RP[Domain repository port]
  RP --> AD[Infrastructure adapter]
  AD --> DB[(Room DB của context)]
  AD --> API[Backend API]
  API --> RESULT[Authoritative result]
  RESULT --> AR
```

Quy tắc bắt buộc:

- Luồng ghi luôn đi qua Aggregate Root hoặc Domain Service trước khi repository lưu state và outbox trong cùng transaction.
- Luồng đọc đi `Application Query Port → Infrastructure Adapter → projection/DTO`; không cần dựng aggregate.
- Room Entity, API DTO, Compose state và integration-event payload không phải Domain Entity.
- Aggregate chỉ tham chiếu aggregate/context khác bằng ID hoặc immutable snapshot; không giữ object graph xuyên context.
- Từ chối cục bộ không hợp lệ ngay lập tức; chấp nhận cục bộ chỉ có nghĩa command hợp lệ để gửi, không phải nghiệp vụ toàn hệ thống đã thành công.

## Bounded Context trên Android

### Context map

```mermaid
flowchart LR
  Identity[Identity]
  Catalog[Catalog]
  Booking[Booking]
  Stay[Stay]
  Services[Services]
  Billing[Billing]
  Operations[Operations]
  Messaging[Messaging]
  Reviews[Reviews]
  Loyalty[Loyalty]
  Workforce[Workforce]
  Inventory[Inventory]
  Reporting[Reporting]

  Identity --> Booking
  Identity --> Stay
  Identity --> Operations
  Catalog --> Booking
  Catalog --> Services
  Booking --> Stay
  Stay --> Services
  Stay --> Billing
  Stay --> Operations
  Stay --> Messaging
  Stay --> Reviews
  Billing --> Loyalty
  Workforce --> Operations
  Operations --> Inventory
  Booking --> Reporting
  Stay --> Reporting
  Billing --> Reporting
  Operations --> Reporting
  Inventory --> Reporting
```

Mũi tên biểu diễn quan hệ upstream → downstream về dữ liệu/ngôn ngữ, không phải dependency vào implementation. Consumer dùng public port hoặc versioned integration event và có Anti-Corruption Layer để chuyển contract bên ngoài thành model của chính mình.

| Bounded Context | Trách nhiệm trên Android | Quan hệ chính | Kiểu model |
|---|---|---|---|
| `identity` | Phiên đăng nhập, account/tenant scope, re-auth | Upstream cho mọi context account-scoped | Aggregate + secure metadata |
| `catalog` | Danh mục phòng, dịch vụ, địa điểm dùng để tra cứu | Upstream của booking/services | Read-only projection |
| `booking` | Soạn yêu cầu đặt phòng, quote snapshot, pending confirmation | Nhận catalog; phát thay đổi cho stay/reporting | Aggregate + projection |
| `stay` | Chuẩn bị check-in/check-out, thông tin kỳ lưu trú | Nhận booking; upstream của services/billing/operations/reviews | Aggregate + projection |
| `services` | Soạn đơn dịch vụ và yêu cầu xe nội khu | Nhận catalog/stay | Aggregate + projection |
| `billing` | Hóa đơn snapshot và phiên thanh toán | Nhận stay; phát payment state cho loyalty | Aggregate giới hạn + projection |
| `operations` | Yêu cầu phục vụ, thực thi task, pending transition | Nhận stay/workforce; yêu cầu inventory | Aggregate + projection |
| `messaging` | Hội thoại, tin nhắn gửi chờ, thông báo | Nhận identity/stay/operations | Aggregate + projection |
| `reviews` | Soạn đánh giá đủ điều kiện, media chờ upload | Nhận stay completed | Aggregate + projection |
| `loyalty` | Soạn yêu cầu đổi quà; đọc điểm/hạng/voucher | Nhận payment state | Aggregate giới hạn + projection |
| `workforce` | Lịch ca và yêu cầu đổi ca/nghỉ | Upstream của operations | Aggregate + projection |
| `inventory` | Soạn nhập/xuất/kiểm kê; đọc tồn kho | Nhận yêu cầu từ operations | Aggregate + projection |
| `reporting` | KPI và dashboard đã tổng hợp | Downstream, không ghi ngược | Read-only projection |

`catalog` và `reporting` cố ý không có writable aggregate trên Android. Việc tạo aggregate giả chỉ để đồng nhất cấu trúc sẽ làm read model bị dùng nhầm như nguồn sự thật.

## Quy ước Tactical Design

### Aggregate Root, Entity và Value Object

- Aggregate Root là cổng duy nhất thay đổi aggregate, giữ version và phát domain event. Repository lưu theo root, không lưu từng child entity độc lập.
- Child Entity có ID ổn định trong aggregate và chứa hành vi cục bộ của chính nó; chỉ Root quyết định hành vi đó có được áp dụng vào toàn aggregate hay không.
- Value Object bất biến, equality theo giá trị và validate ngay khi tạo: `StayPeriod`, `Money`, `Rating`, `Quantity`, `ExpectedVersion`.
- Domain Service là Kotlin thuần cho quy tắc cần nhiều input nhưng không thuộc tự nhiên về một entity. Nó không gọi Room, HTTP, clock hệ thống hay WorkManager trực tiếp; các dependency cần thiết được truyền qua abstraction/value.
- Application Service điều phối repository, authorization context, network/sync và transaction; không chứa invariant thay cho domain.

```mermaid
classDiagram
  class BookingDraft {
    +DraftId id
    +DraftVersion version
    +DraftStatus status
    +changeStayPeriod(period)
    +selectRoom(room)
    +applyQuote(quote)
    +prepareConfirmation(now)
    +markPending(commandId)
    +reconcile(result)
  }
  class SelectedRoom {
    +RoomTypeId roomTypeId
    +RoomNameSnapshot displayName
    +GuestCount capacity
    +replaceOccupancy(guests)
  }
  class StayPeriod {
    +LocalDate checkIn
    +LocalDate checkOut
    +nights()
  }
  class QuoteSnapshot {
    +QuoteId quoteId
    +Money total
    +Instant expiresAt
    +isUsableAt(now)
  }
  class BookingDraftPolicy {
    +validate(draft, now)
  }
  class BookingDraftRepository {
    <<interface>>
    +get(id)
    +save(draft, events)
  }
  BookingDraft "1" *-- "1..*" SelectedRoom
  BookingDraft "1" *-- "1" StayPeriod
  BookingDraft "1" *-- "0..1" QuoteSnapshot
  BookingDraftPolicy ..> BookingDraft
  BookingDraftRepository ..> BookingDraft
```

## Aggregate catalog chi tiết

### Identity

| Thành phần | Thiết kế |
|---|---|
| Aggregate Root | `MobileSession` |
| Entity bên trong | `DeviceSession` — nhận biết installation/session ID, trạng thái thiết bị và lần xác thực gần nhất; không chứa raw access/refresh token |
| Value Object | `AccountId`, `TenantScope`, `SessionState`, `TokenExpiry`, `ReAuthRequirement`, `InstallationId` |
| Domain Repository | `SessionRepository` — load/save/revoke metadata phiên; secret storage được adapter triển khai riêng |
| Domain Service | `SessionExpiryPolicy`, `ReAuthenticationPolicy` |
| Hành vi Root | `activate`, `acceptRefreshMetadata`, `requireReAuth`, `lock`, `revoke`; cấm dùng session sai account/tenant hoặc đã hết hạn |
| Hành vi Entity | `DeviceSession.recordAuthentication`, `markRiskDetected`, `invalidate`; không tự phát hành token |

Backend xác thực credentials, role và scope. Android chỉ bảo đảm mọi command mang đúng session/account hiện hành và dừng worker khi session bị thu hồi.

### Catalog

| Thành phần | Thiết kế |
|---|---|
| Writable Aggregate | Không có trên Android |
| Read model | `RoomTypeSnapshot`, `RoomMediaSnapshot`, `ServiceSnapshot`, `ServiceCategorySnapshot`, `ResortLocationSnapshot` |
| Value Object | `RoomTypeId`, `ServiceId`, `LocalizedText`, `Money`, `GeoPoint`, `CatalogVersion` |
| Query Repository | `CatalogQueryRepository` |
| Domain Service | Không cần; filter/sort là query concern |
| Hành vi | Projection chỉ replace/upsert theo server version; không cho UI sửa giá, capacity hay availability |

### Booking

| Thành phần | Thiết kế |
|---|---|
| Aggregate Root | `BookingDraft` |
| Entity bên trong | `SelectedRoom` — room type snapshot và occupancy; `GuestDraft` — thông tin tối thiểu của khách đi cùng |
| Value Object | `DraftId`, `StayPeriod`, `GuestCount`, `QuoteSnapshot`, `PolicySnapshot`, `Money`, `DraftVersion`, `BookingStatus` |
| Domain Repository | `BookingDraftRepository`; read side dùng `BookingQueryRepository` |
| Domain Service | `BookingDraftPolicy`, `QuoteFreshnessPolicy` |
| Hành vi Root | Đổi ngày làm invalid quote; chọn/bỏ phòng; thêm/sửa guest; áp quote đúng draft/version; `prepareConfirmation`; `markPending`; reconcile kết quả server |
| Hành vi Entity | `SelectedRoom.replaceOccupancy` không vượt capacity snapshot; `GuestDraft.rename/updateDocumentRef` kiểm tra trường bắt buộc, không đọc file trực tiếp |

Invariant cục bộ: check-out sau check-in, có ít nhất một phòng/khách, quote chưa hết hạn và khớp ngày/phòng. Tồn phòng và giá cuối cùng luôn được backend kiểm tra lại.

### Stay

| Thành phần | Thiết kế |
|---|---|
| Aggregate Root | `CheckInPreparation`; `CheckoutPreparation` |
| Entity bên trong | `GuestVerification`, `RoomAssignmentProposal`; `ChargeDisputeDraft` |
| Value Object | `StayId`, `BookingRef`, `DocumentRef`, `VerificationStatus`, `RoomReadinessSnapshot`, `CheckoutReadinessSnapshot`, `StayStatus` |
| Domain Repository | `CheckInPreparationRepository`, `CheckoutPreparationRepository`; `StayQueryRepository` |
| Domain Service | `CheckInPreparationPolicy`, `CheckoutReadinessPolicy` |
| Hành vi Root | Ghi nhận guest verification; đề xuất phòng; chỉ tạo check-in command khi đủ hồ sơ; ghi dispute; chỉ tạo checkout request khi snapshot không còn blocking item |
| Hành vi Entity | `GuestVerification.accept/reject(reason)` giữ lịch sử quyết định cục bộ; `ChargeDisputeDraft.changeReason/attachEvidence` giữ reference app-private |

Android không tự chuyển stay sang `CheckedIn/Completed`; root chỉ tạo yêu cầu hợp lệ và reconcile authoritative result.

### Services

| Thành phần | Thiết kế |
|---|---|
| Aggregate Root | `ServiceOrderDraft`; `ShuttleRequestDraft` |
| Entity bên trong | `DraftOrderItem`, `PassengerStop` |
| Value Object | `ServiceId`, `Quantity`, `ServicePriceSnapshot`, `ScheduleSlot`, `PickupPoint`, `GuestCount`, `DraftStatus` |
| Domain Repository | `ServiceOrderDraftRepository`, `ShuttleRequestDraftRepository`; `ServiceOrderQueryRepository` |
| Domain Service | `ServiceOrderPolicy`, `ShuttleSchedulePolicy` |
| Hành vi Root | Thêm/đổi/xóa item; tính estimated total từ snapshot; khóa draft khi pending; hủy yêu cầu còn trong local policy window |
| Hành vi Entity | `DraftOrderItem.changeQuantity` chỉ nhận quantity dương và tuân max snapshot; `PassengerStop.reschedule` giữ thứ tự hợp lệ |

Availability, slot và cancellation fee cuối cùng do backend xác nhận.

### Billing

| Thành phần | Thiết kế |
|---|---|
| Aggregate Root | `PaymentSession` |
| Entity bên trong | `PaymentAttempt` — theo dõi attempt/idempotency key cục bộ, không lưu card data |
| Value Object | `InvoiceRef`, `Money`, `PaymentMethod`, `PaymentExpiry`, `PaymentState`, `ProviderReference` |
| Domain Repository | `PaymentSessionRepository`; `InvoiceQueryRepository` |
| Domain Service | `PaymentEligibilityPolicy` |
| Hành vi Root | Bắt đầu attempt nếu invoice snapshot còn payable; ngăn double-submit; hết hạn; reconcile redirect/webhook result; không tự đánh dấu paid |
| Hành vi Entity | `PaymentAttempt.markLaunched/markReturnObserved/markFailed`; transition tiến một chiều ở local state |

`InvoiceSnapshot`/`InvoiceLineSnapshot` là read model. Số tiền và trạng thái thanh toán chỉ authoritative khi nhận lại từ server.

### Operations

| Thành phần | Thiết kế |
|---|---|
| Aggregate Root | `ServiceRequestDraft`; `TaskExecution` |
| Entity bên trong | `RequestAttachmentDraft`; `PendingTaskTransition`, `TaskChecklistItem` |
| Value Object | `RequestCategory`, `Priority`, `DepartmentRef`, `TaskStatus`, `CompletionEvidence`, `ExpectedVersion` |
| Domain Repository | `ServiceRequestDraftRepository`, `TaskExecutionRepository`; `OperationsQueryRepository` |
| Domain Service | `RequestRoutingHintPolicy`, `TaskTransitionPolicy` |
| Hành vi Root | Soạn request; thêm evidence; đề xuất department; task nhận/bắt đầu/tạm dừng/hoàn tất theo transition graph và role snapshot; chỉ một pending transition/task |
| Hành vi Entity | `TaskChecklistItem.complete/reopen`; `PendingTaskTransition.replaceEvidence` trước khi enqueue, bất biến sau enqueue |

Assignment, permission hiện thời và optimistic version được backend kiểm tra lại.

### Messaging

| Thành phần | Thiết kế |
|---|---|
| Aggregate Root | `Conversation` |
| Entity bên trong | `OutgoingMessage`, `AttachmentDraft` |
| Value Object | `ConversationId`, `ClientMessageId`, `MessageBody`, `DeliveryState`, `AttachmentRef`, `ParticipantSnapshot` |
| Domain Repository | `ConversationRepository`; `MessagingQueryRepository` |
| Domain Service | `MessageCompositionPolicy` |
| Hành vi Root | Compose, queue, retry và reconcile acknowledgement theo `clientMessageId`; cấm gửi conversation đã đóng hoặc body/attachment rỗng |
| Hành vi Entity | `OutgoingMessage.markQueued/markSent/markFailed` transition một chiều; `AttachmentDraft.markUploaded` chỉ nhận remote ref khớp checksum |

### Reviews

| Thành phần | Thiết kế |
|---|---|
| Aggregate Root | `ReviewDraft` |
| Entity bên trong | `ReviewMediaDraft` |
| Value Object | `StayRef`, `Rating`, `ReviewComment`, `StayEligibilitySnapshot`, `MediaRef`, `DraftStatus` |
| Domain Repository | `ReviewDraftRepository`; `ReviewQueryRepository` |
| Domain Service | `ReviewEligibilityPolicy`, `ReviewContentPolicy` |
| Hành vi Root | Chọn rating, sửa comment, thêm/bỏ media, submit một lần cho stay snapshot đủ điều kiện, reconcile moderation/server result |
| Hành vi Entity | `ReviewMediaDraft.markCompressed/markUploaded/markRejected` không làm mất local source trước khi upload hoàn tất |

Backend quyết định điều kiện “stay hoàn tất, chưa review” và moderation cuối cùng.

### Loyalty

| Thành phần | Thiết kế |
|---|---|
| Aggregate Root | `RewardRedemptionDraft` |
| Entity bên trong | `SelectedReward` |
| Value Object | `RewardId`, `Points`, `RewardAvailabilitySnapshot`, `MemberTier`, `VoucherCode`, `RedemptionStatus` |
| Domain Repository | `RewardRedemptionDraftRepository`; `LoyaltyQueryRepository` |
| Domain Service | `RedemptionPrecheckPolicy` |
| Hành vi Root | Chọn reward/quantity; tính điểm ước tính; precheck snapshot; khóa pending; reconcile kết quả |
| Hành vi Entity | `SelectedReward.changeQuantity` không vượt per-order limit snapshot |

`LoyaltySummary`, ledger, tier và voucher là read model. Android không trừ/cộng điểm cục bộ như một giao dịch đã chốt.

### Workforce

| Thành phần | Thiết kế |
|---|---|
| Aggregate Root | `ShiftChangeRequestDraft` |
| Entity bên trong | `SwapCandidate` |
| Value Object | `ShiftRef`, `ShiftPeriod`, `ChangeType`, `ChangeReason`, `DepartmentScope`, `RequestStatus` |
| Domain Repository | `ShiftChangeRequestRepository`; `WorkforceQueryRepository` |
| Domain Service | `ShiftChangeDraftPolicy`, `LocalShiftOverlapPolicy` |
| Hành vi Root | Yêu cầu nghỉ/đổi ca; chọn ứng viên; phát hiện overlap từ snapshot; khóa sau submit; reconcile approval |
| Hành vi Entity | `SwapCandidate.accept/withdraw` chỉ là intent cục bộ, không tự sửa lịch ca |

Backend kiểm tra staffing level, quyền quản lý, xung đột toàn đội và phê duyệt.

### Inventory

| Thành phần | Thiết kế |
|---|---|
| Aggregate Root | `StockMovementDraft`; `StockCountDraft` |
| Entity bên trong | `MovementLine`, `CountLine` |
| Value Object | `ItemId`, `Quantity`, `UnitOfMeasure`, `MovementReason`, `StockBalanceSnapshot`, `ExpectedVersion`, `Variance` |
| Domain Repository | `StockMovementDraftRepository`, `StockCountDraftRepository`; `InventoryQueryRepository` |
| Domain Service | `MovementDraftPolicy`, `CountVariancePolicy` |
| Hành vi Root | Thêm/sửa line; không cho quantity bằng 0; yêu cầu source/reason; count tính variance; submit một pending command/version |
| Hành vi Entity | `MovementLine.changeQuantity/changeReason`; `CountLine.recordObservedQuantity` và tính variance so snapshot |

Local snapshot có thể cảnh báo “có nguy cơ âm” nhưng không được coi là stock allocation. Backend khóa/version và quyết định balance cuối.

### Reporting

| Thành phần | Thiết kế |
|---|---|
| Writable Aggregate | Không có trên Android |
| Read model | `MetricSnapshot`, `RevenueBucket`, `OccupancyBucket`, `OperationalKpi`, `ReportFilterSnapshot` |
| Value Object | `MetricKey`, `TimeBucket`, `Money`, `Percentage`, `ProjectionVersion` |
| Query Repository | `ReportingQueryRepository` |
| Domain Service | Không; aggregation authoritative được tạo ở backend |
| Hành vi | Replace/upsert projection theo version/checkpoint; filter và format cho UI; tuyệt đối không ghi ngược source context |

## Write path và Read path

```mermaid
sequenceDiagram
  participant UI
  participant UC as Command Use Case
  participant Repo as Domain Repository Port
  participant Root as Aggregate Root
  participant Adapter as Room Repository Adapter
  participant Sync as Sync Outbox
  participant API as Backend

  UI->>UC: intent + input
  UC->>Repo: load aggregate/draft
  Repo-->>UC: domain model + version
  UC->>Root: execute behavior
  Root-->>UC: new state + domain events or rejection
  UC->>Adapter: save(root, command, events)
  Adapter->>Sync: same Room transaction
  Sync->>API: idempotent command
  API-->>Sync: authoritative result/version
  Sync->>Adapter: reconcile through use case/domain behavior
```

```mermaid
flowchart LR
  Screen --> Query[Application Query Port]
  Query --> Adapter[Infrastructure Query Adapter]
  Adapter --> Room[(Context-owned projection)]
  Adapter --> DTO[Immutable Query DTO]
  DTO --> Screen
```

Không cho phép sync worker/DAO tự sửa trạng thái aggregate. Worker chỉ gọi Application Use Case; kết quả server được reconcile bằng behavior của root để state machine và event luôn nhất quán.

## Mẫu Kotlin

```kotlin
class BookingDraft private constructor(
    val id: DraftId,
    private var period: StayPeriod,
    private val rooms: MutableList<SelectedRoom>,
    private var quote: QuoteSnapshot?,
    private var status: DraftStatus,
) {
    fun changePeriod(newPeriod: StayPeriod) {
        require(status == DraftStatus.EDITING)
        period = newPeriod
        quote = null // thay input giá thì quote cũ không còn hợp lệ
    }

    fun prepareConfirmation(now: Instant): ConfirmBookingCommand {
        check(status == DraftStatus.EDITING)
        check(rooms.isNotEmpty())
        val usableQuote = requireNotNull(quote).also { check(it.isUsableFor(period, now)) }
        return ConfirmBookingCommand(id, period, rooms.toList(), usableQuote.id)
    }

    fun markPending(commandId: CommandId) {
        check(status == DraftStatus.EDITING)
        status = DraftStatus.PENDING(commandId)
    }
}

interface BookingDraftRepository {
    suspend fun get(id: DraftId): BookingDraft?
    suspend fun save(
        draft: BookingDraft,
        command: ConfirmBookingCommand,
        events: List<DomainEvent>,
    )
}
```

Repository adapter phải lưu draft + sync outbox + local integration outbox trong một transaction của `booking.db`. Network call xảy ra sau commit và ngoài transaction.

## Ownership và test bắt buộc

| Test | Mục tiêu |
|---|---|
| Value Object test | Boundary, normalization, equality, serialization boundary |
| Aggregate test | Mỗi behavior/state transition và invariant cục bộ |
| Domain Service test | Ma trận quyết định với snapshot/version/time rõ ràng |
| Repository contract test | Domain ↔ Room mapping, transaction state + outbox |
| Reconciliation test | Success, validation error, conflict, duplicate, stale response |
| Architecture test | Domain không import Android/Room/Ktor/Compose hay implementation context khác |

Mỗi invariant phải có một owner. Nếu cùng một quy tắc xuất hiện ở ViewModel, DAO và worker, đó là dấu hiệu hành vi chưa được gom về Aggregate/Domain Service.

## Liên kết thiết kế

- Luồng tương tác nội bộ giữa UI, use case, domain, Room và worker: [Android Internal Sequence Diagrams](android-sequence-diagrams.md).
- Mapping bounded context → Gradle module → database và ERD: [SQLite Relational Database](sqlite-relational-database.md).
- Cơ chế public port/event giữa context: [Inter-module Communication](inter-module-communication.md).
- Cấu trúc package/module: [Feature-first Clean Architecture](feature-first-structure.md).
