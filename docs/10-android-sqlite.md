# 10 — Room và SQLite trên Android

Ứng dụng dùng một Room database `resort_cache.db` trên thiết bị Android. Đây là **read cache**, không phải nguồn quyết định nghiệp vụ: chỉ response thành công từ NestJS mới được ghi; mọi POST/PATCH phải gọi server. Không có outbox hoặc đồng bộ ghi offline trong MVP.

## ERD của cache

```mermaid
erDiagram
  CACHED_ROOM_TYPE {
    text id PK
    text name
    text description
    int capacity
    int nightly_price_vnd
    int active
  }
  CACHED_ROOM {
    text id PK
    text room_type_id FK
    text number
    text status
    int active
  }
  CACHED_BOOKING {
    text id PK
    text code
    text guest_id
    text room_id
    text check_in
    text check_out
    int guests
    text status
    int nightly_price_snapshot_vnd
    int total_amount_vnd
  }
  CACHED_SERVICE {
    text id PK
    text name
    text description
    int price_vnd
    text category
    text meeting_place_id
    int max_participants
    int active
  }
  CACHED_SERVICE_SLOT {
    text id PK
    text service_id FK
    int starts_at_ms
    int capacity
    int remaining
  }
  CACHED_SERVICE_BOOKING {
    text id PK
    text booking_id FK
    text slot_id
    text source
    int starts_at_ms
    int participants
    text special_instructions
    text cancel_reason
    text status
    int price_snapshot_vnd
  }
  CACHED_INVOICE {
    text booking_id PK,FK
    int total_vnd
    int paid_vnd
    int balance_vnd
  }
  CACHED_INVOICE_ITEM {
    text id PK
    text invoice_booking_id FK
    text service_booking_id
    text type
    int amount_vnd
    int active
  }
  CACHED_SUPPORT_REQUEST {
    text id PK
    text booking_id FK
    text room_id
    text type
    text source
    text description
    text resolution_note
    text decline_reason
    text status
    text assigned_to
    int created_at_ms
    int updated_at_ms
  }
  CACHED_REQUEST_HISTORY {
    text id PK
    text request_id FK
    text from_status
    text to_status
    text actor_id
    int changed_at_ms
  }
  CACHE_SYNC_STATE {
    text resource PK
    int refreshed_at_ms
  }

  CACHED_ROOM_TYPE ||--o{ CACHED_ROOM : categorizes
  CACHED_SERVICE ||--o{ CACHED_SERVICE_SLOT : offers
  CACHED_BOOKING ||--o{ CACHED_SERVICE_BOOKING : includes
  CACHED_BOOKING ||--o| CACHED_INVOICE : has
  CACHED_INVOICE ||--o{ CACHED_INVOICE_ITEM : contains
  CACHED_BOOKING ||--o{ CACHED_SUPPORT_REQUEST : has
  CACHED_SUPPORT_REQUEST ||--o{ CACHED_REQUEST_HISTORY : records
```

ID server lưu bằng `TEXT` UUID; ngày phòng lưu `TEXT` chuẩn `YYYY-MM-DD`; thời điểm lưu `INTEGER` epoch milliseconds UTC; VND lưu `INTEGER` 64-bit. Không lưu mật khẩu, JWT hoặc `passwordHash` trong SQLite. Token nằm trong kho mã hóa dựa trên Android Keystore.

## Khởi tạo và migration

`AppDatabase`, entity, DAO, converter và migration nằm trong `core/database`. Database được tạo bằng application context. Schema export phải commit để review; mỗi thay đổi schema tăng version và có migration test. Trong bản phát triển có thể xóa cache khi migration hỏng, nhưng bản release candidate không được dựa vào destructive migration ngoài chủ ý đã ghi rõ.

| PostgreSQL | SQLite cache | Ghi chú |
|---|---|---|
| `RoomType`, `Room` | `CACHED_ROOM_TYPE`, `CACHED_ROOM` | Không quyết định khả dụng từ cache |
| `Booking` | `CACHED_BOOKING` | Giữ trạng thái và giá chốt server trả |
| `Service`, `ServiceSlot`, `ServiceBooking` | ba bảng cache tương ứng | `remaining` chỉ là ảnh chụp lần tải cuối; ghi chú/số người/lý do hủy do server trả |
| `Invoice`, `InvoiceItem` | hai bảng cache tương ứng | Không tính lại để quyết định thanh toán |
| `SupportRequest`, `RequestHistory` | hai bảng cache tương ứng | Dùng để xem tiến độ đã tải |
| `Conversation`, `Message`, `Attachment`, `ResortPlace`, `CustomServiceRequest`, `TransferDetail` | Không cache trong bản 9 tuần | GET khi mở. Hội thoại nhận sự kiện WebSocket và tải bù theo seq khi kết nối lại |
| `User`, `PaymentRecord`, `IdempotencyRecord` | Không cache | Phiên ở Keystore; idempotency do server quản lý |

## Quy tắc ghi, đọc và xóa cache

| Sự kiện | Room/SQLite | UI |
|---|---|---|
| Mở dữ liệu đã từng tải | Phát `Flow` từ cache, đồng thời gọi GET; response thành công upsert trong transaction | Hiển thị thời điểm cập nhật và Retry khi lỗi |
| Tìm phòng hoặc xem chỗ dịch vụ | Luôn gọi API để quyết định | Không cho đặt dựa trên dữ liệu cache cũ |
| POST/PATCH thành công | Upsert response rồi tải lại aggregate liên quan | Chỉ hiển thị trạng thái server xác nhận |
| POST timeout hoặc mất mạng | Không ghi trạng thái dự đoán; giữ `Idempotency-Key` cho cùng ý định | Tải lại, rồi mới cho retry cùng key |
| Logout, đổi tài khoản hoặc `401` | Xóa cache và token trước khi vào phiên khác | Không lộ dữ liệu tài khoản cũ |

DAO chỉ expose `Flow` hoặc hàm `suspend` cho repository. Screen/ViewModel không sửa entity trực tiếp. Index tối thiểu đặt trên booking theo khách/ngày, slot theo dịch vụ/thời gian, service booking theo booking, request theo booking/trạng thái và invoice item theo invoice.

## Phạm vi có chủ ý

Cache cho phép xem lại dữ liệu đã mở khi mạng mất nhưng không bảo đảm mới nhất. Không cache mọi tổ hợp tìm phòng, không tạo booking/yêu cầu/dịch vụ offline và không xử lý đồng bộ hai chiều. Luồng chi tiết xem [Sequence Diagram](11-android-sequence.md); bảng chính thức của server xem [ERD PostgreSQL](08-server-erd.md).
