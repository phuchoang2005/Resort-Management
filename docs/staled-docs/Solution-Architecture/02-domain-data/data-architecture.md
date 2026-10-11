# Data Architecture

## Ownership và dòng dữ liệu

```mermaid
flowchart LR
  CMD[Commands] --> Domain[Domain aggregates]
  Domain --> OLTP[(PostgreSQL schema owned by context)]
  Domain --> Outbox[(Context-owned transactional outbox)]
  Outbox --> Bus[Event broker]
  Bus --> Proj[Projection workers]
  Proj --> Read[(Read models)]
  Bus --> Notify[Notification]
  Bus --> Analytics[(Analytics store - later)]
  Query[Application query ports] --> Read
  Query -. strong read .-> OLTP
  OLTP --> CDC[Backup/CDC]
```

## System of record

| Dữ liệu | Nguồn sự thật | Bản sao/Projection |
|---|---|---|
| Booking, stay, room status | `booking` / `stay` / `catalog` schema owner | Context-specific Room cache, dashboard projection |
| Invoice, payment, refund | `billing` schema | Billing Room projection, finance report |
| Loyalty, voucher | `loyalty` schema | Loyalty Room projection |
| Task/request, shifts, stock | `operations` / `workforce` / `inventory` schema owner | Từng context Room cache |
| Message/notification | `messaging` schema + broker delivery state | Messaging Room cache |
| Ảnh/hóa đơn file | Object storage; metadata PostgreSQL | CDN/signed URL cache |
| Báo cáo | Projection có watermark | Không được làm nguồn ghi ngược |

## Consistency map

| Luồng | Mức nhất quán |
|---|---|
| Giữ/xác nhận phòng, check-in/out, thanh toán, đổi điểm, xuất kho | Strong trong một transaction/domain command |
| Notification, email/push, analytics, dashboard | Eventual; hiển thị `lastUpdatedAt` khi có ý nghĩa |
| Mobile offline command | Pending cục bộ; chỉ `SYNCED` sau server acceptance |
| Payment webhook | Idempotent, có thể đến trễ/đảo thứ tự; server state machine quyết định |

## Event envelope

```json
{
  "eventId": "uuid",
  "eventType": "BookingConfirmed.v1",
  "aggregateId": "uuid",
  "aggregateVersion": 7,
  "occurredAt": "2026-10-10T08:30:00Z",
  "tenantId": "uuid",
  "correlationId": "uuid",
  "actorId": "uuid",
  "payload": {}
}
```

Consumer lưu `eventId` đã xử lý. Schema event chỉ thêm field tương thích; breaking change tạo version mới. Event không chứa secret, token, payment payload đầy đủ hoặc PII không cần thiết.

Mỗi bounded context có table state, audit, outbox và projection riêng trong schema owner. Không có cross-schema FK/join/write hoặc bảng nghiệp vụ dùng chung. Android áp dụng tương tự bằng database file riêng cho từng context; xem [backend relational design](relational-database.md) và [Android SQLite design](../04-android/sqlite-relational-database.md).

## Data classification & lifecycle

| Lớp | Ví dụ | Quy định |
|---|---|---|
| Restricted | Token, credential, payment secret | Không log; mã hóa; quyền tối thiểu; không sync xuống local trừ token trong secure storage |
| Confidential | CCCD/hộ chiếu, điện thoại, hóa đơn | Mã hóa khi truyền/lưu; masking; audit truy cập |
| Internal | Lịch ca, tồn kho, báo cáo | Scope theo bộ phận/vai trò |
| Public | Thông tin resort, catalog công khai | Cache được; vẫn kiểm soát integrity |

Retention chính xác phải được PO/pháp chế phê duyệt theo địa bàn. Thiết kế hỗ trợ policy theo loại dữ liệu: xóa/ẩn danh PII nhưng giữ ledger tài chính và audit tối thiểu cần thiết bằng ID giả danh.

## Data quality

- Mỗi KPI có owner, công thức, timezone, freshness và drill-down về dữ liệu nguồn.
- Reconciliation job đối chiếu payment provider ↔ payment ledger; stock balance ↔ movement; loyalty balance ↔ entry.
- Vi phạm invariant được đưa vào quarantine/alert, không tự động “sửa” bằng cập nhật mất lịch sử.
