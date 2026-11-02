# 06 — Hợp đồng API tối thiểu

Đây là hợp đồng để ứng dụng Android (Khách, Nhân viên, Admin), NestJS và WebUI làm song song. Tiền tố `/api/v1`, JSON UTF-8, ID dạng UUID, tiền VND số nguyên. Ngày phòng `YYYY-MM-DD` theo `Asia/Ho_Chi_Minh`; thời điểm dùng ISO 8601 có offset. Mọi endpoint trừ `register/login`, danh mục phòng/dịch vụ công khai đều cần `Authorization: Bearer <token>`.

## Quy ước phản hồi

Trả object trực tiếp hoặc danh sách `{ items: [...] }`. Không bọc nhiều tầng `data`. Thành công tạo dùng `201`, cập nhật `200`, không có nội dung dùng `204`. Lỗi thống nhất:

```json
{ "error": { "code": "ROOM_UNAVAILABLE", "message": "Phòng không còn trống trong khoảng ngày đã chọn", "details": {} } }
```

`400 VALIDATION_ERROR`, `401 UNAUTHENTICATED`, `403 FORBIDDEN`, `404 NOT_FOUND`, `409` cùng mã nghiệp vụ (`ROOM_UNAVAILABLE`, `INVALID_STATE`, `SERVICE_FULL`, `SERVICE_ALREADY_STARTED`, `REQUEST_ALREADY_CLAIMED`, `PAYMENT_REQUIRED`, `IDEMPOTENCY_KEY_REUSED`). UI dựa vào `code`, không so khớp tiếng Việt trong `message`. Danh sách trả `items` dù rỗng. Các field không có giá trị dùng `null` có chủ ý, không đổi kiểu tùy response.

## Endpoint theo luồng

| Vai trò | Method và path | Input chính | Output / lưu ý |
|---|---|---|---|
| Công khai | `POST /auth/register` | email, password, fullName | user `GUEST` |
| Công khai | `POST /auth/login` | email, password | `accessToken`, `user {id,role,fullName}` |
| Đã đăng nhập | `GET /auth/me` | — | thông tin phiên |
| Công khai | `GET /room-types` | — | danh mục đang kinh doanh |
| Công khai | `GET /rooms/available?checkIn=&checkOut=&guests=` | ngày và số khách | phòng cụ thể, giá hiện tại, tổng tạm tính |
| Khách | `POST /bookings` | `roomId`, `checkIn`, `checkOut`, `guests` | booking chốt giá; header `Idempotency-Key` bắt buộc |
| Khách | `GET /bookings/mine` | — | lịch sử của mình |
| Khách/nhân viên | `GET /bookings/{id}` | — | chi tiết kèm `room {id,number,status}`; khách chỉ được xem của mình |
| Khách | `POST /bookings/{id}/cancel` | — | booking `CANCELLED` |
| Nhân viên | `GET /staff/rooms` | — | mọi phòng kèm loại phòng, trạng thái hiện tại |
| Nhân viên | `GET /staff/bookings?date=&status=` | bộ lọc tùy chọn | danh sách vận hành |
| Nhân viên | `POST /staff/bookings/{id}/check-in` | — | booking `CHECKED_IN`, room `OCCUPIED` |
| Khách sở hữu/nhân viên | `GET /bookings/{id}/invoice` | — | items, totalVnd, paidVnd, balanceVnd |
| Nhân viên | `POST /staff/bookings/{id}/record-payment` | `method: CASH/TRANSFER` | ghi toàn bộ `balanceVnd`, header `Idempotency-Key` bắt buộc |
| Nhân viên | `POST /staff/bookings/{id}/check-out` | — | booking `CHECKED_OUT`, room `DIRTY`, request dọn phòng |
| Công khai | `GET /services` | — | dịch vụ đang mở |
| Công khai | `GET /services/{id}/slots?date=` | ngày | khung giờ, capacity/remaining |
| Khách | `POST /bookings/{id}/services` | `slotId` | service booking + invoice item; header `Idempotency-Key` bắt buộc |
| Khách/nhân viên | `GET /bookings/{id}/services` | — | lịch sử dịch vụ của booking |
| Khách | `POST /service-bookings/{id}/cancel` | — | `CANCELLED` |
| Nhân viên | `GET /staff/service-bookings?date=&status=` | bộ lọc tùy chọn | danh sách xử lý |
| Nhân viên | `POST /staff/service-bookings/{id}/complete` | — | `DONE` |
| Khách | `POST /bookings/{id}/requests` | `type`, `description` | request `NEW`; header `Idempotency-Key` bắt buộc |
| Khách/nhân viên | `GET /bookings/{id}/requests` | — | khách sở hữu hoặc nhân viên; mỗi item có `history` |
| Khách | `POST /requests/{id}/cancel` | — | `CANCELLED` nếu còn `NEW` |
| Nhân viên | `GET /staff/requests?status=` | bộ lọc tùy chọn | yêu cầu mới/đang xử lý |
| Nhân viên | `POST /staff/requests/{id}/claim` | — | gán người nhận, `IN_PROGRESS` |
| Nhân viên đã nhận | `POST /staff/requests/{id}/complete` | — | `DONE`, dọn phòng thì room `AVAILABLE` |
| Nhân viên/Admin | `PATCH /rooms/{id}/status` | `status: MAINTENANCE/AVAILABLE` | chỉ `AVAILABLE ↔ MAINTENANCE`; không dùng để bỏ qua việc dọn |

Admin CRUD dùng `/admin/room-types`, `/admin/rooms`, `/admin/services`, `/admin/service-slots`, `/admin/staff`: `GET` danh sách, `POST` tạo, `PATCH /{id}` cập nhật. **Admin trên Android và Waku WebUI dùng đúng các endpoint/DTO này**, không có API riêng cho từng giao diện. `active=false` thay cho `DELETE` với bản ghi đã dùng. Dữ liệu nhân viên trả ra không bao giờ gồm `passwordHash`. Các endpoint Admin chỉ nhận vai trò `ADMIN`, bất kể request đến từ mobile hay WebUI.

### Contract Admin CRUD (chốt Sprint 1)

`GET` luôn trả `{ "items": [...] }`, kể cả khi rỗng. `POST` nhận body tạo và trả object mới với `201`; `PATCH /{id}` nhận một hoặc nhiều field **có thể sửa** bên dưới và trả object sau cập nhật với `200`. Chuỗi ngày giờ `startsAt`, `createdAt`, `updatedAt`, `changedAt` là ISO 8601 có offset (ví dụ `2026-10-28T09:00:00+07:00`); các field tiền `*Vnd` là số nguyên VND, không phải chuỗi hoặc số thực. Mọi `id` và khóa quan hệ là UUID.

| Resource | Response bắt buộc | POST bắt buộc | Field PATCH có thể sửa | Null/enum và quy tắc |
|---|---|---|---|---|
| `room-types` | `id`, `name`, `description`, `capacity`, `nightlyPriceVnd`, `active` | `name`, `description`, `capacity`, `nightlyPriceVnd`, `active` | cùng field POST | `description` có thể `null`; `capacity > 0`, `nightlyPriceVnd > 0` |
| `rooms` | `id`, `number`, `roomTypeId`, `status`, `active` | `number`, `roomTypeId`, `status`, `active` | cùng field POST | `status`: `AVAILABLE`, `OCCUPIED`, `DIRTY`, `MAINTENANCE`; không dùng PATCH để bỏ qua quy trình dọn phòng |
| `services` | `id`, `name`, `description`, `priceVnd`, `active` | `name`, `description`, `priceVnd`, `active` | cùng field POST | `description` có thể `null`; `priceVnd > 0` |
| `service-slots` | `id`, `serviceId`, `startsAt`, `capacity`, `remaining`, `active` | `serviceId`, `startsAt`, `capacity`, `active` | cùng field POST trừ `remaining` | `capacity > 0`, `0 ≤ remaining ≤ capacity`; server tự tính `remaining` |
| `staff` | `id`, `fullName`, `email`, `active` | `fullName`, `email`, `initialPassword`, `active` | `fullName`, `active` | Không trả `passwordHash` hay `initialPassword`; email không đổi bằng PATCH trong Sprint 1 |

Input chứa field không thuộc bảng trên bị từ chối bằng `400 VALIDATION_ERROR`. Phòng đang `OCCUPIED` hoặc `DIRTY` chuyển `MAINTENANCE` trả `409 INVALID_STATE`; giảm `capacity` của slot thấp hơn lượt đã xác nhận cũng trả `409 INVALID_STATE`. Các enum chốt thêm: request `type` là `HOUSEKEEPING`, `AMENITY`, `MAINTENANCE`, `OTHER`; request `source` là `GUEST` hoặc `CHECKOUT`.

## Shape dữ liệu hai phía dùng chung

| Object | Field bắt buộc trong response |
|---|---|
| `AvailableRoom` | `id`, `number`, `roomType {id,name,capacity}`, `nightlyPriceVnd`, `totalVnd`, `checkIn`, `checkOut` |
| `Booking` | `id`, `code`, `guestId`, `roomId`, `checkIn`, `checkOut`, `guests`, `status`, `nightlyPriceSnapshotVnd`, `totalAmountVnd` |
| `Service` | `id`, `name`, `description`, `priceVnd`, `active` |
| `ServiceSlot` | `id`, `serviceId`, `startsAt`, `capacity`, `remaining` |
| `ServiceBooking` | `id`, `bookingId`, `slotId`, `status`, `priceSnapshotVnd` |
| `Invoice` | `bookingId`, `items [{id,type,referenceId,amountVnd,active}]`, `totalVnd`, `paidVnd`, `balanceVnd` |
| `SupportRequest` | `id`, `bookingId`, `roomId`, `type`, `source`, `description`, `status`, `assignedTo` (có thể `null`), `createdAt`, `updatedAt`, `history [{id,fromStatus,toStatus,actorId,changedAt}]` |

Các response có thể có thêm field, nhưng không được bỏ hoặc đổi kiểu những field trên khi chưa cập nhật contract. `fromStatus`/`actorId` của history có thể `null` khi hệ thống tạo yêu cầu. Input không chấp nhận `guestId`, `amountVnd`, `status` hay `recordedBy` do client tự chọn cho các thao tác nghiệp vụ: server lấy từ phiên và tự tính. `POST /staff/bookings/{id}/record-payment` không nhận số tiền từ client; server ghi đúng số dư khi chưa thanh toán và từ chối nếu đã thanh toán đủ. `Idempotency-Key` là UUID do client tạo một lần cho một ý định ghi và dùng lại nếu phải retry cùng request.

## Ví dụ tạo booking

```http
POST /api/v1/bookings
Authorization: Bearer <token>
Idempotency-Key: 6ce3c20d-3d40-4e40-a343-91d7e2f750df
Content-Type: application/json

{"roomId":"b2fe92c3-0408-421f-a3d5-e2733b04df22","checkIn":"2026-10-20","checkOut":"2026-10-22","guests":2}
```

```json
{"id":"65914f1e-197e-446a-870f-199d7189bfc3","code":"BK-0001","roomId":"b2fe92c3-0408-421f-a3d5-e2733b04df22","status":"CONFIRMED","checkIn":"2026-10-20","checkOut":"2026-10-22","nightlyPriceSnapshotVnd":900000,"totalAmountVnd":1800000}
```

## Quy trình chốt contract

Tuần 1, nhóm chốt tên field/path, enum, ví dụ JSON và fixture để làm **UI tương tác trước**; chưa cần triển khai nghiệp vụ server. Ứng dụng Android và WebUI tạo fake repository theo đúng shape response, không hardcode dữ liệu trong Screen. Từ tuần 3, NestJS dựng DTO và xuất OpenAPI bằng `@nestjs/swagger`; file xuất từ server (hoặc endpoint Swagger của môi trường demo) là đặc tả máy đọc được. Bảng endpoint và quy tắc trong trang này là mốc phạm vi; khi thay tên field/path, sửa DTO, ví dụ request/response và trang này trong cùng PR. Mỗi endpoint có một fixture thành công và ít nhất một fixture lỗi nghiệp vụ trong repo; không để client Android, server và WebUI tự đoán tên field hoặc enum.
