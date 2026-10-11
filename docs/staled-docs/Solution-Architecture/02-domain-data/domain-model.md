# Domain Model — Tactical DDD

Strategic Design được giữ tối thiểu: các bounded context giúp tách ownership và ngôn ngữ; triển khai ban đầu vẫn là modular monolith.

## Context map tối giản

```mermaid
flowchart LR
  IAM[IAM]
  Catalog[Room & Service Catalog]
  Stay[Booking & Stay]
  Bill[Billing & Payment]
  Ops[Request & Task]
  Loyalty[Loyalty & Promotion]
  Workforce[Workforce]
  Inventory[Inventory]
  Comms[Messaging & Notification]
  Insight[Reporting]

  IAM --> Stay
  Catalog --> Stay
  Stay --> Bill
  Stay --> Ops
  Bill --> Loyalty
  Catalog --> Loyalty
  Workforce --> Ops
  Inventory --> Ops
  Stay --> Comms
  Ops --> Comms
  IAM --> Insight
  Stay --> Insight
  Bill --> Insight
  Ops --> Insight
  Inventory --> Insight
```

`Reporting` là downstream read model; không được ghi ngược vào nguồn nghiệp vụ. Context gọi context khác qua Application port hoặc integration event, không truy cập bảng nội bộ trực tiếp.

## Aggregate và invariant

| Context | Aggregate root | Invariant chính | BA |
|---|---|---|---|
| Booking & Stay | `Booking` | Ngày hợp lệ; snapshot giá/chính sách; không xác nhận nếu không còn phòng | R05–R09 |
| Booking & Stay | `Stay` | Chỉ check-in booking hợp lệ/phòng sẵn sàng; chỉ check-out khi hóa đơn đã thanh toán | R08–R09 |
| Billing | `Invoice` | Một invoice/stay; line điều chỉnh có lý do; không sửa giao dịch gốc | R17–R19, R40 |
| Payment | `Payment` | Idempotent theo provider reference/idempotency key; trạng thái tiến một chiều | R16, R18–R19 |
| Request & Task | `ServiceRequest` | Transition đúng vòng đời; assignee đúng bộ phận/ca | R20–R23 |
| Loyalty | `LoyaltyAccount` | Ledger bất biến; cùng source chỉ cộng/trừ một lần | R29–R30 |
| Promotion | `Promotion` | Đã chạy không sửa làm bất lợi giao dịch đã chốt | R31 |
| Inventory | `StockItem` | Không âm; mọi biến động có source/actor; cấp phát nguyên tử | R37–R39 |
| Workforce | `ShiftSchedule` | Không phân ca xung đột; thay đổi sau công bố được audit | R34–R36 |
| Review | `Review` | Chỉ stay hoàn tất được đánh giá một lần; phản hồi/ẩn có quyền | R27–R28 |

## Write path bắt buộc

```mermaid
sequenceDiagram
  participant C as HTTP/Sync adapter
  participant A as Application Command Handler
  participant R as Aggregate Repository port
  participant D as Domain Aggregate
  participant U as Unit of Work
  participant O as Outbox

  C->>A: Command(actor, idempotencyKey, expectedVersion)
  A->>R: load(id)
  R-->>A: aggregate + version
  A->>D: execute(command)
  D->>D: validate invariant + transition
  D-->>A: domain events / rejection
  A->>U: save(aggregate) + append audit + outbox
  U->>O: same transaction
  U-->>A: commit(newVersion)
  A-->>C: result + version
```

Không chấp nhận: controller gọi DAO, worker cập nhật bảng aggregate, stored procedure chứa luật nghiệp vụ riêng, hoặc sync adapter ghi thẳng local/server table.

## Read path

```mermaid
flowchart LR
  UI --> QH[Application Query Handler]
  QH --> QP[Query Port]
  QP --> IA[Infrastructure Adapter]
  IA --> RM[(Read model / SQL view / search)]
  IA --> DTO[Query DTO]
```

Query DTO được tối ưu theo use case, có filter quyền ngay trong truy vấn. Query không trả entity/aggregate, không gọi method tạo side effect.

## Tactical building blocks

- Entity dùng ID ổn định; Value Object (`Money`, `DateRange`, `RoomNumber`, `DepartmentScope`) bất biến và validate tại construction.
- Domain service chỉ dùng khi invariant thực sự vượt một aggregate; orchestration thuộc Application service.
- Domain event ở thì quá khứ (`BookingConfirmed`); integration event chỉ phát sau commit qua outbox.
- Repository theo aggregate, không phải theo từng table; transaction không ôm network call.
- Optimistic concurrency (`version`) là mặc định; constraint database là lớp bảo vệ cuối cho uniqueness/overlap.
