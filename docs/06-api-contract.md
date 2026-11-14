# 06 — Hợp đồng API tối thiểu

Đây là hợp đồng để ứng dụng Android (Khách, Nhân viên, Admin), NestJS và WebUI làm song song. Tiền tố `/api/v1`, JSON UTF-8, ID dạng UUID, tiền VND số nguyên. Ngày phòng `YYYY-MM-DD` theo `Asia/Ho_Chi_Minh`; thời điểm dùng ISO 8601 có offset. Mọi endpoint trừ `register/login`, danh mục phòng/dịch vụ công khai đều cần `Authorization: Bearer <token>`.

## Quy ước phản hồi

Trả object trực tiếp hoặc danh sách `{ items: [...] }`. Không bọc nhiều tầng `data`. Thành công tạo dùng `201`, cập nhật `200`, không có nội dung dùng `204`. Lỗi thống nhất:

```json
{ "error": { "code": "ROOM_UNAVAILABLE", "message": "Phòng không còn trống trong khoảng ngày đã chọn", "details": {} } }
```

`400 VALIDATION_ERROR`, `401 UNAUTHENTICATED`, `403 FORBIDDEN`, `404 NOT_FOUND`, `409` cùng mã nghiệp vụ (`ROOM_UNAVAILABLE`, `INVALID_STATE`, `SERVICE_FULL`, `SERVICE_ALREADY_STARTED`, `REQUEST_ALREADY_CLAIMED`, `OFFER_EXPIRED`, `PAYMENT_REQUIRED`, `IDEMPOTENCY_KEY_REUSED`). UI dựa vào `code`, không so khớp tiếng Việt trong `message`. Danh sách trả `items` dù rỗng. Các field không có giá trị dùng `null` có chủ ý, không đổi kiểu tùy response.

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
| Công khai | `GET /services` | `category?` | dịch vụ đang mở; lọc `EXPERIENCE` khi cần |
| Công khai | `GET /services/{id}/slots?date=` | ngày | khung giờ, capacity/remaining |
| Khách | `POST /bookings/{id}/services` | `slotId`, `participants` (mặc định 1), `specialInstructions?` | service booking + invoice item; header `Idempotency-Key` bắt buộc |
| Khách/nhân viên | `GET /bookings/{id}/services` | — | lịch sử dịch vụ của booking |
| Khách | `POST /service-bookings/{id}/cancel` | — | `CANCELLED` |
| Nhân viên | `GET /staff/service-bookings?date=&status=` | bộ lọc tùy chọn | danh sách xử lý |
| Nhân viên | `POST /staff/service-bookings/{id}/complete` | — | `DONE` |
| Nhân viên | `POST /staff/service-bookings/{id}/cancel` | `reason` | hủy `BOOKED` trước giờ bắt đầu, vô hiệu invoice item trong transaction |
| Khách | `POST /bookings/{id}/requests` | `type`, `description`; với `TRANSFER`: `transfer {fromPlaceId,toPlaceId,requestedAt,passengers,luggageNote?}` | request `NEW`; header `Idempotency-Key` bắt buộc |
| Khách/nhân viên | `GET /bookings/{id}/requests` | — | khách sở hữu hoặc nhân viên; mỗi item có `history` |
| Khách | `POST /requests/{id}/cancel` | — | `CANCELLED` nếu còn `NEW` |
| Nhân viên | `GET /staff/requests?status=` | bộ lọc tùy chọn | yêu cầu mới/đang xử lý |
| Nhân viên | `POST /staff/requests/{id}/claim` | — | gán người nhận, `IN_PROGRESS` |
| Nhân viên đã nhận | `POST /staff/requests/{id}/complete` | `resolutionNote?` | `DONE`, dọn phòng thì room `AVAILABLE` |
| Nhân viên | `POST /staff/requests/{id}/decline` | `reason` | `DECLINED`; request `source=CHECKOUT` bị từ chối bởi endpoint này |
| Công khai | `GET /resort/places` | `category?` | địa điểm đang hiển thị, gồm tọa độ/địa chỉ/giờ mở cửa |
| Khách | `POST /bookings/{id}/custom-service-requests` | `serviceId?`, `description`, `preferredAt`, `participants` | `PENDING_REVIEW`, chưa ghi invoice; `Idempotency-Key` bắt buộc |
| Khách | `GET /bookings/{id}/custom-service-requests` | — | các yêu cầu và phương án của mình |
| Nhân viên | `GET /staff/custom-service-requests?status=` | — | hàng đợi và chi tiết tùy chỉnh |
| Nhân viên | `POST /staff/custom-service-requests/{id}/offer` | `description`, `startsAt`, `priceVnd`, `expiresAt` | `OFFERED`, chỉ một phương án; staff xác nhận khả năng phục vụ trước khi gửi |
| Nhân viên | `POST /staff/custom-service-requests/{id}/decline` | `reason` | `DECLINED` khi chưa có phương án được chấp nhận |
| Khách | `POST /custom-service-requests/{id}/accept` | — | `ACCEPTED`, tạo một service booking + invoice item trong transaction; `Idempotency-Key` bắt buộc |
| Khách | `POST /custom-service-requests/{id}/decline` | — | `DECLINED` khi còn `OFFERED` |
| Nhân viên/Admin | `PATCH /rooms/{id}/status` | `status: MAINTENANCE/AVAILABLE` | chỉ `AVAILABLE ↔ MAINTENANCE`; không dùng để bỏ qua việc dọn |

Admin CRUD dùng `/admin/room-types`, `/admin/rooms`, `/admin/services`, `/admin/service-slots`, `/admin/staff`: `GET` danh sách, `POST` tạo, `PATCH /{id}` cập nhật. **Admin trên Android và Waku WebUI dùng đúng các endpoint/DTO này**, không có API riêng cho từng giao diện. `active=false` thay cho `DELETE` với bản ghi đã dùng. Dữ liệu nhân viên trả ra không bao giờ gồm `passwordHash`. Các endpoint Admin chỉ nhận vai trò `ADMIN`, bất kể request đến từ mobile hay WebUI.

### Contract Admin CRUD (chốt Sprint 1)

`GET` luôn trả `{ "items": [...] }`, kể cả khi rỗng. `POST` nhận body tạo và trả object mới với `201`; `PATCH /{id}` nhận một hoặc nhiều field **có thể sửa** bên dưới và trả object sau cập nhật với `200`. Chuỗi ngày giờ `startsAt`, `createdAt`, `updatedAt`, `changedAt` là ISO 8601 có offset (ví dụ `2026-10-28T09:00:00+07:00`); các field tiền `*Vnd` là số nguyên VND, không phải chuỗi hoặc số thực. Mọi `id` và khóa quan hệ là UUID.

| Resource | Response bắt buộc | POST bắt buộc | Field PATCH có thể sửa | Null/enum và quy tắc |
|---|---|---|---|---|
| `room-types` | `id`, `name`, `description`, `capacity`, `nightlyPriceVnd`, `active` | `name`, `description`, `capacity`, `nightlyPriceVnd`, `active` | cùng field POST | `description` có thể `null`; `capacity > 0`, `nightlyPriceVnd > 0` |
| `rooms` | `id`, `number`, `roomTypeId`, `status`, `active` | `number`, `roomTypeId`, `status`, `active` | cùng field POST | `status`: `AVAILABLE`, `OCCUPIED`, `DIRTY`, `MAINTENANCE`; không dùng PATCH để bỏ qua quy trình dọn phòng |
| `services` | `id`, `name`, `description`, `priceVnd`, `active`, `category`, `meetingPlaceId`, `maxParticipants` | `name`, `description`, `priceVnd`, `active`, `category`, `maxParticipants` | cùng field POST và `meetingPlaceId` | `description`/`meetingPlaceId` có thể `null`; `priceVnd > 0`, `maxParticipants > 0`; `category` là `STANDARD/EXPERIENCE` |
| `service-slots` | `id`, `serviceId`, `startsAt`, `capacity`, `remaining`, `active` | `serviceId`, `startsAt`, `capacity`, `active` | cùng field POST trừ `remaining` | `capacity > 0`, `0 ≤ remaining ≤ capacity`; server tự tính `remaining` |
| `staff` | `id`, `fullName`, `email`, `active` | `fullName`, `email`, `initialPassword`, `active` | `fullName`, `active` | Không trả `passwordHash` hay `initialPassword`; email không đổi bằng PATCH trong Sprint 1 |

Input chứa field không thuộc bảng trên bị từ chối bằng `400 VALIDATION_ERROR`. Phòng đang `OCCUPIED` hoặc `DIRTY` chuyển `MAINTENANCE` trả `409 INVALID_STATE`; giảm `capacity` của slot thấp hơn lượt đã xác nhận cũng trả `409 INVALID_STATE`. Các enum chốt thêm: request `type` là `HOUSEKEEPING`, `AMENITY`, `MAINTENANCE`, `TRANSFER`, `OTHER`; request `source` là `GUEST` hoặc `CHECKOUT`. `Service.category` là `STANDARD` hoặc `EXPERIENCE`; giá catalog `priceVnd` tính cho **một lượt đặt**, còn `participants` dùng để tính chỗ. Dịch vụ một lần sinh từ yêu cầu tùy chỉnh lưu nguồn `CUSTOM`, không cần slot catalog.

## Shape dữ liệu hai phía dùng chung

| Object | Field bắt buộc trong response |
|---|---|
| `AvailableRoom` | `id`, `number`, `roomType {id,name,capacity}`, `nightlyPriceVnd`, `totalVnd`, `checkIn`, `checkOut` |
| `Booking` | `id`, `code`, `guestId`, `roomId`, `checkIn`, `checkOut`, `guests`, `status`, `nightlyPriceSnapshotVnd`, `totalAmountVnd` |
| `Service` | `id`, `name`, `description`, `priceVnd`, `active`, `category`, `meetingPlaceId` (có thể `null`), `maxParticipants` |
| `ServiceSlot` | `id`, `serviceId`, `startsAt`, `capacity`, `remaining` |
| `ServiceBooking` | `id`, `bookingId`, `slotId` (có thể `null` cho `CUSTOM`), `startsAt`, `status`, `priceSnapshotVnd`, `participants`, `specialInstructions` (có thể `null`), `cancelReason` (có thể `null`) |
| `Invoice` | `bookingId`, `items [{id,type,referenceId,amountVnd,active}]`, `totalVnd`, `paidVnd`, `balanceVnd` |
| `SupportRequest` | `id`, `bookingId`, `roomId`, `type`, `source`, `description`, `transfer` (có thể `null`), `status`, `assignedTo` (có thể `null`), `resolutionNote` (có thể `null`), `declineReason` (có thể `null`), `createdAt`, `updatedAt`, `history [{id,fromStatus,toStatus,actorId,changedAt}]` |
| `ResortPlace` | `id`, `name`, `category`, `description`, `address`, `openingHours`, `latitude` (có thể `null`), `longitude` (có thể `null`), `active` |
| `CustomServiceRequest` | `id`, `bookingId`, `serviceId` (có thể `null`), `description`, `preferredAt`, `participants`, `status`, `offer` (có thể `null`: `description`, `startsAt`, `priceVnd`, `expiresAt`), `declineReason` (có thể `null`), `serviceBookingId` (có thể `null`) |

Các response có thể có thêm field, nhưng không được bỏ hoặc đổi kiểu những field trên khi chưa cập nhật contract. `fromStatus`/`actorId` của history có thể `null` khi hệ thống tạo yêu cầu. Input không chấp nhận `guestId`, `amountVnd`, `status` hay `recordedBy` do client tự chọn cho các thao tác nghiệp vụ: server lấy từ phiên và tự tính. `POST /staff/bookings/{id}/record-payment` không nhận số tiền từ client; server ghi đúng số dư khi chưa thanh toán và từ chối nếu đã thanh toán đủ. `Idempotency-Key` là UUID do client tạo một lần cho một ý định ghi và dùng lại nếu phải retry cùng request.

### Quy tắc hợp đồng cho phần mở rộng sau Sprint 1

- `specialInstructions`/`description` tự do tối đa 500 ký tự; server trim và giữ nguyên nội dung hợp lệ. Với `TRANSFER`, `fromPlaceId ≠ toPlaceId`, `requestedAt` là thời điểm tương lai có offset, `passengers > 0`; hai địa điểm phải đang hoạt động. `luggageNote` tối đa 200 ký tự. `resolutionNote` của `complete` là field tùy chọn, tối đa 500 ký tự.
- `participants` mặc định 1 với dịch vụ catalog và phải `≤ maxParticipants` cùng số người của booking; `remaining` của slot giảm theo `participants`. Giá catalog chốt cho **lượt đặt**, không nhân theo số người. Một offer tùy chỉnh có giá trọn gói `priceVnd` do nhân viên nhập và khách nhìn thấy trước khi chấp nhận.
- `CustomServiceRequest`: `PENDING_REVIEW → OFFERED → ACCEPTED/DECLINED/EXPIRED` hoặc `PENDING_REVIEW → DECLINED`. Server tự chuyển `EXPIRED` khi quá `expiresAt`; `accept` chỉ thành công khi offer còn hạn, booking vẫn `CHECKED_IN`, hóa đơn chưa ghi nhận thanh toán và chưa có `serviceBookingId`. Chấp nhận lặp cùng key trả cùng kết quả; key khác sau khi đã chấp nhận trả 409. Lượt `CUSTOM` không dùng sức chứa slot catalog; nhân viên chịu trách nhiệm xác nhận nguồn lực trước khi báo giá.
- Chỉ nhân viên đang được giao mới từ chối request `IN_PROGRESS`; request `NEW` có thể được nhân viên từ chối với reason nếu chưa ai nhận, theo cập nhật có điều kiện. `source=CHECKOUT` không được từ chối. `DONE`/`DECLINED` không thể hủy. `ServiceBooking` bị nhân viên hủy phải `BOOKED`, chưa đến giờ bắt đầu và hóa đơn chưa thanh toán; lưu `cancelReason` và vô hiệu invoice item cùng transaction.
- `ResortPlace` là dữ liệu công khai do seed/server quản lý trong bản 9 tuần; không thêm form Admin nếu chưa hoàn tất luồng chính. App tự tạo `geo:` URI từ tọa độ/nhãn, API không trả URL Intent tùy ý. Các POST tạo yêu cầu, tạo offer và chấp nhận offer mới đều yêu cầu `Idempotency-Key`; các lệnh đổi trạng thái còn lại có điều kiện trạng thái để không ghi lặp.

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
