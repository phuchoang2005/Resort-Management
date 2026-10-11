# 10 — Room KMP và SQLite trên Android và iOS

Ứng dụng dùng **một Room KMP database (`resort_cache.db`) trên SQLite cho mỗi thiết bị**. Entity, DAO, database class và repository nằm trong `commonMain`; chỉ database builder và đường dẫn file nằm trong `androidMain` và `iosMain`. Dùng bundled SQLite driver để cùng một phiên bản SQLite chạy trên hai nền tảng theo [hướng dẫn Room KMP](https://developer.android.com/kotlin/multiplatform/room).

Đây là **read cache**, không phải nguồn quyết định nghiệp vụ: chỉ response thành công từ NestJS mới được ghi; mọi POST/PATCH phải gọi server. Màn Admin dùng cùng cache catalog khi đọc phòng/dịch vụ, nhưng danh sách tài khoản nhân viên chỉ giữ trong state và không tạo bảng cache chứa thông tin tài khoản. Không có outbox hay đồng bộ ghi offline trong MVP.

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
    text room_number_snapshot
    text room_type_name_snapshot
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

Các ID server lưu bằng `TEXT` (UUID). Ngày phòng lưu `TEXT` chuẩn `YYYY-MM-DD`; thời điểm lưu `INTEGER` epoch milliseconds UTC; VND lưu `INTEGER` 64-bit. `active` lưu 0/1. `assigned_to`, `room_number_snapshot`, `room_type_name_snapshot`, `service_booking_id`, `actor_id`, `from_status` có thể `NULL`. Không lưu `password`, JWT hoặc `passwordHash` trong SQLite. Phiên nằm sau `SecureSessionStore`: Android dùng kho mã hóa dựa trên Keystore, iOS dùng Keychain.

## Khởi tạo theo nền tảng

`AppDatabase`, entity, DAO, migration và cấu hình driver dùng chung. Android lấy đường dẫn bằng application context; iOS lấy đường dẫn trong thư mục ứng dụng qua `NSFileManager`. Hai `actual` builder cùng trả về `RoomDatabase.Builder<AppDatabase>`, sau đó common code gắn bundled driver và coroutine context.

| Thành phần | `commonMain` | `androidMain` | `iosMain` |
|---|---|---|---|
| Schema/entity/DAO | Có | Không lặp lại | Không lặp lại |
| Database builder | Khai báo boundary chung | Context + database path | `NSFileManager` + database path |
| SQLite driver | Cấu hình bundled driver dùng chung | Dùng cấu hình chung | Dùng cấu hình chung |
| Test | Mapper/repository và schema contract | Migration/instrumented test | Mở DB, CRUD và restart smoke test |

Schema export phải được commit để review migration. Vì database chỉ là cache, migration không tương thích có thể xóa và tải lại trong giai đoạn phát triển; bản release vẫn phải tăng version có chủ ý và kiểm tra cả Android lẫn iOS.

| PostgreSQL | SQLite cache | Ghi chú |
|---|---|---|
| `RoomType`, `Room` | `CACHED_ROOM_TYPE`, `CACHED_ROOM` | Room có thể chỉ được tải một phần; không quyết định khả dụng từ cache |
| `Booking` | `CACHED_BOOKING` | Giữ status và giá chốt server trả |
| `Service`, `ServiceSlot`, `ServiceBooking` | `CACHED_SERVICE`, `CACHED_SERVICE_SLOT`, `CACHED_SERVICE_BOOKING` | `remaining` chỉ là ảnh chụp lần tải cuối |
| `Invoice`, `InvoiceItem` | `CACHED_INVOICE`, `CACHED_INVOICE_ITEM` | Tổng/đã trả/số dư lấy từ server, không tính lại để quyết định thanh toán |
| `SupportRequest`, `RequestHistory` | `CACHED_SUPPORT_REQUEST`, `CACHED_REQUEST_HISTORY` | Dùng để xem tiến độ đã tải |
| `User`, `PaymentRecord`, `IdempotencyRecord` | Không có bảng tương ứng | Phiên nằm trong Keystore/Keychain; thanh toán thể hiện qua invoice; idempotency do server quản lý |

## Vì sao cache không sao chép mọi FK của server?

Response của ứng dụng được tải **theo màn hình**, nên dữ liệu có thể chỉ gồm một booking mà chưa có record room, hoặc một lượt dịch vụ mà chưa có slot trong cache. `room_id`, `slot_id`, `service_booking_id` và `room_id` của request là ID tham chiếu logic, **không đặt foreign key SQLite**. Khi bảng liên quan đã có, DAO có thể join để bổ sung tên/số phòng; màn hình vẫn hiển thị được snapshot hoặc ID khi chưa có. Những quan hệ chắc chắn tải cùng một aggregate (`booking → invoice/items`, `booking → service booking/request`, `request → history`, `service → slot`, `room type → room`) dùng foreign key thật. Danh sách hàng đợi của nhân viên (`GET /staff/service-bookings`, `GET /staff/requests`) có thể hiển thị trực tiếp từ response; chỉ upsert vào cache nếu booking cha đã có.

## Quy tắc ghi, đọc và xóa cache

| Sự kiện | Room/SQLite | UI |
|---|---|---|
| Mở danh mục/phòng/booking/dịch vụ/yêu cầu | Repository phát dữ liệu cache nếu có, đồng thời GET API; response thành công upsert trong `@Transaction` và cập nhật `CACHE_SYNC_STATE` | Hiển thị cache với dấu “Cập nhật lúc …” cho đến khi server trả; lỗi mạng có Retry |
| Tìm phòng trống / xem số chỗ dịch vụ | Luôn gọi API để quyết định; cache chỉ lưu danh mục/slot lần tải gần nhất | Không cho đặt dựa trên `CACHED_ROOM.status` hoặc `CACHED_SERVICE_SLOT.remaining` cũ |
| POST/PATCH thành công | Upsert response server rồi GET lại aggregate liên quan (booking, invoice, request hoặc slot) | Hiển thị trạng thái server đã xác nhận |
| POST timeout / mất mạng | Không ghi trạng thái dự đoán; giữ `Idempotency-Key` của thao tác đang chờ xác minh | Tải lại từ server, sau đó mới cho retry với cùng key nếu chưa có kết quả |
| Đăng xuất, đổi tài khoản, `401` | Xóa toàn bộ Room database/cache trước khi vào phiên mới; xóa token trong Keystore/Keychain | Không lộ dữ liệu tài khoản trước |
| Migration cache | Schema version được lưu/export; nếu thay đổi không tương thích trong đồ án, có thể xóa cache và tải lại vì server giữ dữ liệu thật | Hiển thị trạng thái cần tải lại, không coi xóa cache là xóa booking |

DAO chỉ expose `Flow`/`suspend` read cho feature. Hàm `upsertFromServer(...)` và `clearAll()` nằm ở repository/session boundary, không cho Screen/ViewModel sửa entity trực tiếp. `AppDatabase` có một version và bật foreign keys; index tối thiểu trên `CACHED_BOOKING(guest_id, check_in)`, `CACHED_SERVICE_SLOT(service_id, starts_at_ms)`, `CACHED_SERVICE_BOOKING(booking_id)`, `CACHED_SUPPORT_REQUEST(booking_id, status)`, `CACHED_INVOICE_ITEM(invoice_booking_id)`. Tất cả bảng cache nằm trong một DB để xóa phiên và upsert aggregate bằng transaction đơn giản. Kiểu thời gian, UUID và enum trong entity phải là kiểu KMP hoặc có converter dùng chung, không dùng `java.time` trong `commonMain`.

## Phạm vi có chủ ý

Cache cho phép xem lại dữ liệu đã mở khi mạng mất, nhưng **không bảo đảm dữ liệu mới nhất**. Không cache danh sách tìm phòng theo mọi ngày, không tạo booking/yêu cầu/dịch vụ offline, không xử lý conflict đồng bộ hai chiều. Nếu chưa từng tải một màn, màn đó hiện trạng thái rỗng/lỗi mạng thay vì dựng dữ liệu giả. Luồng chi tiết xem [Sequence Diagram](11-android-sequence.md); bảng chính thức của server xem [ERD PostgreSQL](08-server-erd.md).
