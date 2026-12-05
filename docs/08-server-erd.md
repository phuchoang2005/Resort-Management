# 08 — Sơ đồ CSDL quan hệ của NestJS/PostgreSQL

S2-02 triển khai migration nền cho User, RoomType, Room, Service và ServiceSlot. S2-07 thêm Booking và các bảng hỗ trợ; các migration sau đó hoàn thiện ERD MVP bên dưới.

Sơ đồ là **mô hình logic cho toàn bộ MVP** trong [phạm vi](01-pham-vi.md). Prisma model và migration khi triển khai phải giữ các khóa, quan hệ và ràng buộc dưới đây. PostgreSQL là nguồn dữ liệu nghiệp vụ chính; [Room/SQLite](10-android-sqlite.md) chỉ là bản sao đọc có thể xóa trên từng thiết bị. Quan hệ 1–n/1–1 dùng khóa ngoại thật, không chỉ là field ID trong JSON; điều này phù hợp với cách [Prisma mô hình hóa quan hệ](https://www.prisma.io/docs/orm/data-modeling/relational-databases).

## ERD

```mermaid
erDiagram
  USER {
    uuid id PK
    string email UK
    string password_hash
    string full_name
    string role
    boolean active
    datetime created_at
  }
CONVERSATION {
    uuid id PK
    uuid member_a FK
    uuid member_b FK
    uuid booking_id FK
    bigint last_seq
  }
  MESSAGE {
    uuid id PK
    uuid conversation_id FK
    uuid sender_id FK
    bigint seq
    string body
    datetime created_at
    uuid idempotency_key
  }
  ATTACHMENT {
    uuid id PK
    uuid conversation_id FK
    uuid uploader_id FK
    uuid message_id FK,UK
    uuid upload_key
    string content_hash
    string storage_key UK
    string mime_type
    bigint byte_size
    datetime created_at
  }
  CONVERSATION ||--o{ ATTACHMENT : scopes
  USER ||--o{ ATTACHMENT : uploads
  MESSAGE o|--o| ATTACHMENT : attaches
  PUSH_DEVICE {
    uuid installation_id PK
    uuid user_id FK
    string endpoint UK
  }
  PUSH_JOB {
    uuid id PK
    uuid message_id FK
    uuid installation_id FK
    uuid recipient_id FK
    string status
    datetime retry_at
  }
  USER ||--o{ CONVERSATION : member_a
  USER ||--o{ CONVERSATION : member_b
  BOOKING o|--o{ CONVERSATION : scopes
  CONVERSATION ||--o{ MESSAGE : contains
  USER ||--o{ MESSAGE : sends
  USER ||--o{ PUSH_DEVICE : registers
  USER ||--o{ PUSH_JOB : recipient
  MESSAGE ||--o{ PUSH_JOB : triggers
  PUSH_DEVICE ||--o{ PUSH_JOB : targets

  ROOM_TYPE {
    uuid id PK
    string name
    string description
    int capacity
    bigint nightly_price_vnd
    boolean active
  }
  ROOM {
    uuid id PK
    uuid room_type_id FK
    string number UK
    string status
    boolean active
  }
  BOOKING {
    uuid id PK
    string code UK
    uuid guest_id FK
    uuid room_id FK
    date check_in_date
    date check_out_date
    int guests
    string status
    bigint nightly_price_snapshot_vnd
    bigint total_amount_vnd
    datetime created_at
  }
  SERVICE {
    uuid id PK
    string name
    string description
    bigint price_vnd
    string category
    uuid meeting_place_id FK
    int max_participants
    boolean active
  }
  SERVICE_SLOT {
    uuid id PK
    uuid service_id FK
    datetime starts_at
    int capacity
  }
  SERVICE_BOOKING {
    uuid id PK
    uuid booking_id FK
    uuid slot_id FK
    string source
    datetime starts_at
    int participants
    string special_instructions
    string cancel_reason
    string status
    bigint price_snapshot_vnd
    datetime created_at
  }
  CUSTOM_SERVICE_REQUEST {
    uuid id PK
    uuid booking_id FK
    uuid service_id FK
    uuid service_booking_id FK,UK
    string description
    datetime preferred_at
    int participants
    string status
    string offer_description
    datetime offer_starts_at
    bigint offer_price_vnd
    datetime offer_expires_at
    string decline_reason
  }
  RESORT_PLACE {
    uuid id PK
    string name
    string category
    string description
    string address
    string opening_hours
    decimal latitude
    decimal longitude
    boolean active
  }
  INVOICE {
    uuid id PK
    uuid booking_id FK,UK
    datetime created_at
  }
  INVOICE_ITEM {
    uuid id PK
    uuid invoice_id FK
    uuid service_booking_id FK
    string type
    bigint amount_vnd
    boolean active
  }
  PAYMENT_RECORD {
    uuid id PK
    uuid invoice_id FK,UK
    uuid recorded_by_id FK
    bigint amount_vnd
    string method
    datetime created_at
  }
  SUPPORT_REQUEST {
    uuid id PK
    uuid booking_id FK
    uuid room_id FK
    uuid created_by_id FK
    uuid assigned_to_id FK
    string type
    string source
    string description
    string resolution_note
    string decline_reason
    string status
    datetime created_at
    datetime updated_at
  }
  REQUEST_HISTORY {
    uuid id PK
    uuid request_id FK
    uuid actor_id FK
    string from_status
    string to_status
    datetime changed_at
  }
  TRANSFER_DETAIL {
    uuid support_request_id PK,FK
    uuid from_place_id FK
    uuid to_place_id FK
    datetime requested_at
    int passengers
    string luggage_note
  }
  IDEMPOTENCY_RECORD {
    uuid id PK
    uuid user_id FK
    string endpoint
    string key
    string body_hash
    int response_status
    string response_json
    datetime created_at
  }

  USER ||--o{ BOOKING : guest
  ROOM_TYPE ||--o{ ROOM : has
  ROOM ||--o{ BOOKING : reserved_for
  BOOKING ||--o| INVOICE : opens_at_check_in
  SERVICE ||--o{ SERVICE_SLOT : offers
  RESORT_PLACE o|--o{ SERVICE : meeting_point
  SERVICE_SLOT o|--o{ SERVICE_BOOKING : selected_by_catalog
  BOOKING ||--o{ SERVICE_BOOKING : includes
  BOOKING ||--o{ CUSTOM_SERVICE_REQUEST : asks
  SERVICE o|--o{ CUSTOM_SERVICE_REQUEST : based_on
  CUSTOM_SERVICE_REQUEST o|--o| SERVICE_BOOKING : creates_on_accept
  INVOICE ||--|{ INVOICE_ITEM : contains
  SERVICE_BOOKING o|--o| INVOICE_ITEM : billed_by
  INVOICE ||--o| PAYMENT_RECORD : settled_by
  USER ||--o{ PAYMENT_RECORD : recorded_by
  BOOKING ||--o{ SUPPORT_REQUEST : has
  ROOM ||--o{ SUPPORT_REQUEST : concerns
  USER o|--o{ SUPPORT_REQUEST : created_by
  USER o|--o{ SUPPORT_REQUEST : assigned_to
  SUPPORT_REQUEST ||--|{ REQUEST_HISTORY : has
  SUPPORT_REQUEST ||--o| TRANSFER_DETAIL : transfer_data
  RESORT_PLACE ||--o{ TRANSFER_DETAIL : origin
  RESORT_PLACE ||--o{ TRANSFER_DETAIL : destination
  USER o|--o{ REQUEST_HISTORY : actor
  USER ||--o{ IDEMPOTENCY_RECORD : owns
```

`FK,UK` nghĩa là cùng một cột vừa là khóa ngoại vừa duy nhất. Các cột `service_booking_id`, `created_by_id`, `assigned_to_id`, `actor_id`, `meeting_place_id`, `custom_service_request.service_id` và `service_booking.slot_id` có thể `NULL`: lượt `CUSTOM` không dùng slot catalog; mục hóa đơn tiền phòng không gắn dịch vụ; việc dọn do hệ thống tạo không có người tạo; yêu cầu mới chưa được nhận; lịch sử do hệ thống tạo không có nhân viên. Các quan hệ có ký hiệu tùy chọn trong ERD biểu diễn điều đó.

## Ràng buộc cần hiện thực

| Nhóm | Khóa/chỉ mục/quy tắc |
|---|---|
| Người dùng | `email` duy nhất sau chuẩn hóa chữ thường; `role ∈ {GUEST,STAFF,ADMIN}`; không trả `password_hash` qua API |
| Phòng | `room.number` duy nhất; `room_type.capacity > 0`; `nightly_price_vnd ≥ 0`; phòng/loại phòng có lịch sử dùng `active=false` thay cho xóa |
| Đặt phòng | `booking.code` duy nhất; `check_out_date > check_in_date`; `guests > 0`; index `(room_id, status, check_in_date, check_out_date)` và `(guest_id, created_at)` |
| Chống đặt trùng | Không thể biểu diễn đầy đủ bằng unique key thông thường vì khoảng ngày; trong transaction khóa `ROOM`, kiểm tra giao nhau của booking `CONFIRMED/CHECKED_IN`, rồi insert. Hai khoảng `[a,b)` và `[b,c)` hợp lệ |
| Dịch vụ | unique `(service_id, starts_at)` cho `SERVICE_SLOT`; `capacity > 0`; `participants > 0`; index `(slot_id, status)`; khóa slot, cộng `participants` của lượt `BOOKED/DONE` khi kiểm tra sức chứa rồi tạo `SERVICE_BOOKING` và `INVOICE_ITEM` cùng transaction. Lượt `CUSTOM` không dùng slot catalog |
| Hóa đơn | `invoice.booking_id` unique; tối đa một item `ROOM`/invoice; `invoice_item.service_booking_id` unique khi khác `NULL`; `payment_record.invoice_id` unique vì bản đầu chỉ ghi thanh toán đủ một lần |
| Yêu cầu | Index `(status, created_at)` và `(assigned_to_id, status)`; unique có điều kiện trên `support_request.booking_id` **chỉ khi** `source='CHECKOUT'`, để vẫn cho phép nhiều yêu cầu khách trên cùng booking |
| Xe đưa đón | `TRANSFER_DETAIL.support_request_id` unique, chỉ có khi request `type=TRANSFER`; `from_place_id ≠ to_place_id`, `passengers > 0`, địa điểm còn hoạt động khi gửi |
| Dịch vụ riêng | `custom_service_request.service_booking_id` unique khi khác `NULL`; chỉ `OFFERED` chưa hết hạn và booking `CHECKED_IN` mới chấp nhận; trạng thái `ACCEPTED`, lượt `CUSTOM` và invoice item ghi trong một transaction; không tính tiền trước đó |
| Địa điểm | Tọa độ hợp lệ khi có cả hai trường; có thể thiếu cả hai và dùng địa chỉ; chỉ trả địa điểm `active=true` cho khách |
| Retry | unique `(user_id, endpoint, key)` trong `IDEMPOTENCY_RECORD`; cùng key và body hash trả lại response cũ, khác body trả `409 IDEMPOTENCY_KEY_REUSED` |

Các unique có điều kiện của PostgreSQL có thể đặt trong migration SQL nếu Prisma model không biểu diễn được trực tiếp. Migration là nguồn thực thi; sơ đồ chỉ là hợp đồng thiết kế. Không dựa vào khóa ngoại để thay thế kiểm tra quyền hay trạng thái nghiệp vụ.

Hai ID thành viên được sắp cố định với CHECK(member_a < member_b). Dùng hai unique index có điều kiện cho (member_a, member_b) khi booking_id NULL và (booking_id, member_a, member_b) khi có booking. Hai lệnh mở đồng thời phải nhận cùng conversationId. MESSAGE có UNIQUE(conversation_id, seq) và UNIQUE(conversation_id, sender_id, idempotency_key). ATTACHMENT có UNIQUE(conversation_id, uploader_id, upload_key). message_id có thể NULL trong thời gian chờ gửi. PUSH_JOB có UNIQUE(message_id, installation_id). Khi thu hồi bản cài, xóa các job của bản cài đó trong cùng transaction.

## Quy tắc toàn vẹn theo transaction

1. **Check-in:** booking `CONFIRMED`, đúng ngày hợp lệ và room `AVAILABLE`; đổi booking/room và tạo `INVOICE` + item `ROOM` trong một transaction.
2. **Đặt/hủy dịch vụ:** chỉ khi booking `CHECKED_IN` và invoice chưa thanh toán; cập nhật lượt dịch vụ và item hóa đơn cùng transaction, giữ `price_snapshot_vnd`. Lượt dịch vụ trừ chỗ theo `participants`; nhân viên hủy phải lưu lý do.
3. **Ghi nhận tiền:** server tính `balanceVnd`; chỉ ghi `PAYMENT_RECORD` khi không còn dịch vụ `BOOKED`, số dư dương và chưa có payment; số tiền bằng số dư.
4. **Check-out:** cần hóa đơn đã trả đủ; đổi booking thành `CHECKED_OUT`, room thành `DIRTY`, tạo `SUPPORT_REQUEST` `source=CHECKOUT` và lịch sử `NEW` trong một transaction.
5. **Dọn xong:** chỉ người đã nhận hoàn tất request dọn; đổi request thành `DONE` và room `DIRTY → AVAILABLE` cùng transaction.
6. **Chấp nhận dịch vụ riêng:** khóa yêu cầu/phương án, kiểm hạn và trạng thái booking, ghi `ACCEPTED` + lượt `CUSTOM` + item hóa đơn nguyên tử; retry cùng key không tạo lượt thứ hai.

Đối chiếu endpoint và mã lỗi tại [hợp đồng API](06-api-contract.md). Metadata media thuộc ATTACHMENT. Byte của tệp nằm trên volume riêng. Sơ đồ không bao gồm ca làm, điểm thưởng và các bảng ngoài phạm vi đồ án.
