# Offline & Sync Architecture

## Mức hỗ trợ offline

| Nghiệp vụ | Offline read | Offline write |
|---|---|---|
| Catalog, booking đã xem, lịch lưu trú, task, inbox | Có, kèm thời điểm cập nhật | — |
| Ghi chú/yêu cầu, bắt đầu/hoàn tất task | Có | Queue nếu policy cho phép |
| Đặt phòng, check-in/out, payment/refund, đổi điểm, điều chỉnh tồn/tài chính | Cache để xem | **Không xác nhận offline**; cần server quyết định |

## Local-first read, server-authoritative write

```mermaid
flowchart LR
  UI --> Room[(Room observable data)]
  Network[Network response] --> Tx[Room transaction]
  Tx --> Room
  UI --> Cmd[Command]
  Cmd --> Outbox[(Context-owned sync outbox)]
  Outbox --> Sync[Context sync worker/coordinator]
  Sync --> API[Backend Domain command]
  API --> Result{Result}
  Result -->|Accepted| Tx
  Result -->|Conflict/Rejected| Attention[(Conflict record)]
  Result -->|Retryable| Outbox
  Attention --> UI
```

## Command envelope và state

`commandId`, `type`, `aggregateId`, `expectedVersion`, `createdAt`, `payload`, `attemptCount`, `state`. State: `PENDING → SENDING → ACKNOWLEDGED`; lỗi mạng về `PENDING`; lỗi nghiệp vụ thành `REJECTED`; version conflict thành `NEEDS_ATTENTION`.

Command ID và idempotency key giữ nguyên qua retry/restart. Mỗi bounded context có sync outbox riêng; outbox insert và optimistic local marker commit cùng transaction trong database context owner. Không có bảng outbox dùng chung.

## Conflict policy

| Dữ liệu | Policy |
|---|---|
| Draft chưa gửi | Client-owned; merge field đơn giản |
| Task transition | Server state machine; không last-write-wins |
| Booking/payment/loyalty/stock | Server authoritative; người dùng refresh/thực hiện command mới |
| Profile non-critical | Per-field latest accepted hoặc yêu cầu xác nhận nếu cùng field |

Không tự động retry `REJECTED/CONFLICT`. UI cho biết thao tác nào chưa áp dụng và không hiển thị pending như đã hoàn tất.

## Pull sync

- Mỗi context sở hữu cursor opaque theo collection/scope trong database của mình; server trả tombstone khi cần xóa local.
- Apply page + cursor trong cùng transaction; cursor chỉ advance sau apply thành công.
- Full resync khi cursor hết hạn/schema đổi; giới hạn theo account/tenant.
- Clock thiết bị không dùng để phân xử; server version/order là chuẩn.

## Account & security

Outbox gắn account + tenant. Khi logout/revoke: dừng worker, không gửi command cũ, xóa dữ liệu/token theo policy. Không cho account mới nhìn pending/data account trước.

Chi tiết table và database owner: [SQLite Relational Database](sqlite-relational-database.md). Event nội bộ giữa context dùng cơ chế riêng tại [Inter-module Communication](inter-module-communication.md); không trộn sync command với local integration event.

Sequence chi tiết cho write/outbox, WorkManager reconciliation và pull cursor nằm tại [Android Internal Sequence Diagrams](android-sequence-diagrams.md).
