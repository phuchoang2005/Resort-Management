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
| Đã đăng nhập | `POST /auth/logout` | Bearer của phiên hiện tại | 204, thu hồi token và đăng ký push của phiên, đóng socket của phiên |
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
| Nhân viên | `POST /staff/bookings/{id}/record-payment` | `method: CASH/TRANSFER` | trả trực tiếp `Invoice` sau khi thu đủ, header `Idempotency-Key` bắt buộc |
| Nhân viên | `POST /staff/bookings/{id}/check-out` | — | trả `{ booking, room, request }` với `CHECKED_OUT`, `DIRTY`, `NEW` |
| Đã đăng nhập | `GET /messaging/contacts?bookingId=` | booking tùy theo cặp | `items[{id,fullName,role}]` gồm người có thể nhắn trong ngữ cảnh đã chọn |
| Đã đăng nhập | `POST /conversations` | `peerId, bookingId?` | mở lại cặp đã có (200) hoặc tạo (201), trả Conversation |
| Thành viên | `GET /conversations` | — | danh sách hội thoại của phiên hiện tại |
| Thành viên | `GET /conversations/{id}/messages` | `beforeSeq?` hoặc `afterSeq?` | `items[Message]` theo seq tăng dần, tối đa 50 tin/trang |
| Thành viên | `POST /conversations/{id}/messages` | `{body?,attachmentIds?}`, header `Idempotency-Key` | 201 Message đã commit |
| Thành viên | `POST /conversations/{id}/attachments` | multipart gồm một file, header `Idempotency-Key` | 201 Attachment đã lưu tạm theo người gửi và hội thoại |
| Thành viên | `GET /conversations/{id}/attachments/{attachmentId}/content` | Bearer, hỗ trợ Range | 200 hoặc 206, chỉ trả tệp đã gắn tin thuộc hội thoại |
| Đã đăng nhập | `PUT /me/push-devices/{installationId}` | `{endpoint}` | 204, đăng ký/cập nhật endpoint UnifiedPush của bản cài Android cho phiên |
| Chủ thiết bị | `DELETE /me/push-devices/{installationId}` | — | 204, chỉ xóa đăng ký của phiên đang gọi cùng các job của bản cài |
| Công khai | `GET /services` | `category?` | dịch vụ đang mở; lọc `EXPERIENCE` khi cần |
| Công khai | `GET /services/{id}/slots?date=` | ngày | khung giờ, capacity/remaining |
| Khách | `POST /bookings/{id}/services` | `slotId`, `participants` (mặc định 1), `specialInstructions?` | service booking + invoice item; header `Idempotency-Key` bắt buộc |
| Khách/nhân viên | `GET /bookings/{id}/services` | — | lịch sử dịch vụ của booking, kèm `source`, `serviceId`, `serviceName` |
| Khách | `POST /service-bookings/{id}/cancel` | — | `CANCELLED` |
| Nhân viên | `GET /staff/service-bookings?date=&status=` | bộ lọc tùy chọn | danh sách xử lý, kèm `guestName`, `roomNumber` |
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
| Nhân viên | `GET /staff/custom-service-requests?status=` | mặc định `PENDING_REVIEW` và `OFFERED` | hàng đợi, kèm `guestName`, `roomNumber` |
| Nhân viên | `POST /staff/custom-service-requests/{id}/offer` | `description`, `startsAt`, `priceVnd`, `expiresAt` | `OFFERED`, chỉ một phương án; staff xác nhận khả năng phục vụ trước khi gửi; `Idempotency-Key` bắt buộc |
| Nhân viên | `POST /staff/custom-service-requests/{id}/decline` | `reason` | `DECLINED` khi chưa có phương án được chấp nhận |
| Khách | `POST /custom-service-requests/{id}/accept` | — | `ACCEPTED`, tạo một service booking + invoice item trong transaction; `Idempotency-Key` bắt buộc |
| Khách | `POST /custom-service-requests/{id}/decline` | — | `DECLINED` khi còn `OFFERED` |
| Nhân viên/Admin | `PATCH /rooms/{id}/status` | `status: MAINTENANCE/AVAILABLE` | chỉ `AVAILABLE ↔ MAINTENANCE`; không dùng để bỏ qua việc dọn |

Admin CRUD dùng `/admin/room-types`, `/admin/rooms`, `/admin/services`, `/admin/service-slots`, `/admin/staff`: `GET` danh sách, `POST` tạo, `PATCH /{id}` cập nhật. **Admin trên Android và Waku WebUI dùng đúng các endpoint/DTO này**, không có API riêng cho từng giao diện. `active=false` thay cho `DELETE` với bản ghi đã dùng. Dữ liệu nhân viên trả ra không bao giờ gồm `passwordHash`. Các endpoint Admin chỉ nhận vai trò `ADMIN`, bất kể request đến từ mobile hay WebUI.

### Contract Admin CRUD (chốt Sprint 1)

`GET` luôn trả `{ "items": [...] }`, kể cả khi rỗng. `POST` nhận body tạo và trả object mới với `201`; `PATCH /{id}` nhận một hoặc nhiều field **có thể sửa** bên dưới và trả object sau cập nhật với `200`. Chuỗi ngày giờ `startsAt`, `createdAt`, `updatedAt`, `changedAt` là ISO 8601 có offset (ví dụ `2026-10-28T09:00:00+07:00`); các field tiền `*Vnd` là số nguyên VND, không phải chuỗi hoặc số thực. Mọi `id` và khóa quan hệ là UUID.

| Resource | Response bắt buộc | POST bắt buộc | Field PATCH có thể sửa | Null/enum và quy tắc |
|---|---|---|---|---|
| `room-types` | `id`, `name`, `description`, `capacity`, `nightlyPriceVnd`, `photo`, `active` | `name`, `description`, `capacity`, `nightlyPriceVnd`, `active` | cùng field POST | `description` có thể `null`; `capacity > 0`, `nightlyPriceVnd > 0` |
| `rooms` | `id`, `number`, `roomTypeId`, `status`, `active` | `number`, `roomTypeId`, `status`, `active` | cùng field POST | `status`: `AVAILABLE`, `OCCUPIED`, `DIRTY`, `MAINTENANCE`; không dùng PATCH để bỏ qua quy trình dọn phòng |
| `services` | `id`, `name`, `description`, `priceVnd`, `photo`, `active`, `category`, `meetingPlaceId`, `maxParticipants` | `name`, `description`, `priceVnd`, `active`, `category`, `maxParticipants` | cùng field POST và `meetingPlaceId` | `description`/`meetingPlaceId` có thể `null`; `priceVnd > 0`, `maxParticipants > 0`; `category` là `STANDARD/EXPERIENCE` |
| `service-slots` | `id`, `serviceId`, `startsAt`, `capacity`, `remaining`, `active` | `serviceId`, `startsAt`, `capacity`, `active` | cùng field POST trừ `remaining` | `capacity > 0`, `0 ≤ remaining ≤ capacity`; server tự tính `remaining` |
| `staff` | `id`, `fullName`, `email`, `active` | `fullName`, `email`, `initialPassword`, `active` | `fullName`, `active` | Không trả `passwordHash` hay `initialPassword`; email không đổi bằng PATCH trong Sprint 1 |

**Ảnh loại phòng và dịch vụ.** `POST /admin/room-types/{id}/photo` và `POST /admin/services/{id}/photo` nhận multipart field `file` (JPEG, PNG hoặc WebP, tối đa 10 MiB) và trả object sau cập nhật; ảnh cũ bị xóa. `photo` là tên file hoặc `null`, không sửa bằng `PATCH`. Ai cũng xem được ảnh tại `GET /photos/{photo}`. `AvailableRoom.roomType` có thêm `photo`.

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
| `Conversation` | `id, memberIds[2], bookingId` (nullable), `lastSeq`. Danh sách và POST dùng cùng shape. |
| `Message` | `id, conversationId, seq, senderId, body, attachments[], createdAt`. Server cấp số thứ tự và thời điểm. |
| `Attachment` | `id, mimeType, byteSize`. Client lấy nội dung qua GET có xác thực. |
| `ResortPlace` | `id`, `name`, `category`, `description`, `address`, `openingHours`, `latitude` (có thể `null`), `longitude` (có thể `null`), `active` |
| `CustomServiceRequest` | `id`, `bookingId`, `serviceId` (có thể `null`), `description`, `preferredAt`, `participants`, `status`, `offer` (có thể `null`: `description`, `startsAt`, `priceVnd`, `expiresAt`), `declineReason` (có thể `null`), `serviceBookingId` (có thể `null`) |

Các response có thể có thêm field, nhưng không được bỏ hoặc đổi kiểu những field trên khi chưa cập nhật contract. `fromStatus`/`actorId` của history có thể `null` khi hệ thống tạo yêu cầu. Input không chấp nhận `guestId`, `amountVnd`, `status` hay `recordedBy` do client tự chọn cho các thao tác nghiệp vụ: server lấy từ phiên và tự tính. `POST /staff/bookings/{id}/record-payment` không nhận số tiền từ client; server ghi đúng số dư khi chưa thanh toán và từ chối nếu đã thanh toán đủ. `Idempotency-Key` là UUID do client tạo một lần cho một ý định ghi và dùng lại nếu phải retry cùng request.

Các phản hồi yêu cầu từ đường dẫn `/staff/requests` bổ sung `guestName`, `roomNumber`, `assignedStaffName` (có thể `null`), và `fromPlaceName` / `toPlaceName` trong `transfer` khi có chuyến. Danh sách mặc định trả `NEW` và `IN_PROGRESS`. Truyền `status` để đọc từng trạng thái, kể cả trạng thái đã kết thúc.

### Quy tắc hợp đồng cho phần mở rộng sau Sprint 1

- `specialInstructions`/`description` tự do tối đa 500 ký tự; server trim và giữ nguyên nội dung hợp lệ. Với `TRANSFER`, `fromPlaceId ≠ toPlaceId`, `requestedAt` là thời điểm tương lai có offset, `passengers > 0`; hai địa điểm phải đang hoạt động. `luggageNote` tối đa 200 ký tự. `resolutionNote` của `complete` là field tùy chọn, tối đa 500 ký tự.
- `participants` mặc định 1 với dịch vụ catalog và phải `≤ maxParticipants` cùng số người của booking; `remaining` của slot giảm theo `participants`. Giá catalog chốt cho **lượt đặt**, không nhân theo số người. Một offer tùy chỉnh có giá trọn gói `priceVnd` do nhân viên nhập và khách nhìn thấy trước khi chấp nhận.
- `CustomServiceRequest`: `PENDING_REVIEW → OFFERED → ACCEPTED/DECLINED/EXPIRED` hoặc `PENDING_REVIEW → DECLINED`. Server tự chuyển `EXPIRED` khi quá `expiresAt`; `accept` chỉ thành công khi offer còn hạn, booking vẫn `CHECKED_IN`, hóa đơn chưa ghi nhận thanh toán và chưa có `serviceBookingId`. Chấp nhận lặp cùng key trả cùng kết quả; key khác sau khi đã chấp nhận trả 409. Lượt `CUSTOM` không dùng sức chứa slot catalog; nhân viên chịu trách nhiệm xác nhận nguồn lực trước khi báo giá.
- Chỉ nhân viên đang được giao mới từ chối request `IN_PROGRESS`; request `NEW` có thể được nhân viên từ chối với reason nếu chưa ai nhận, theo cập nhật có điều kiện. `source=CHECKOUT` không được từ chối. `DONE`/`DECLINED` không thể hủy. `ServiceBooking` bị nhân viên hủy phải `BOOKED`, chưa đến giờ bắt đầu và hóa đơn chưa thanh toán; lưu `cancelReason` và vô hiệu invoice item cùng transaction.
- `ResortPlace` là dữ liệu công khai do seed/server quản lý trong bản 9 tuần; không thêm form Admin nếu chưa hoàn tất luồng chính. App tự tạo `geo:` URI từ tọa độ/nhãn, API không trả URL Intent tùy ý. Các POST tạo yêu cầu, tạo offer và chấp nhận offer mới đều yêu cầu `Idempotency-Key`; các lệnh đổi trạng thái còn lại có điều kiện trạng thái để không ghi lặp.

Chi tiết PB-27 cho Sprint 4 có trong [sơ đồ và quy tắc](pb-27-custom-service.md) và [OpenAPI riêng](pb-27-custom-service.openapi.json).

### Quyền hội thoại, WebSocket và push nội bộ

Áp dụng ma trận cặp ở [UC-R01](20-resort-usecases.md) cho cả hai chiều. Với booking, danh bạ của khách sở hữu trả nhân viên đang hoạt động, danh bạ của STAFF trả chủ kỳ ở. Khi mở hội thoại mới, server kiểm booking đang CHECKED_IN và đúng khách. Trong danh bạ nội bộ, STAFF thấy STAFF khác và ADMIN, ADMIN chỉ thấy STAFF. Cặp nội bộ phải bỏ bookingId. Server kiểm lại hai tài khoản và ngữ cảnh ở POST.

GET lịch sử kiểm tư cách thành viên. POST tin mới còn kiểm hai tài khoản hoạt động và trạng thái kỳ ở nếu có. Tin cần văn bản đã trim từ 1–500 ký tự Unicode hoặc ít nhất một tệp. Tin chỉ có media trả body=null. Sai dữ liệu trả 400, phiên hết hạn trả 401, sai cặp hoặc người ngoài trả 403, kỳ ở đóng trả 409 INVALID_STATE. Sau kiểm quyền, retry cùng khóa và nội dung trả tin cũ kể cả sau check-out. Đổi văn bản hoặc danh sách ID tệp có thứ tự với khóa cũ trả 409 IDEMPOTENCY_KEY_REUSED.

Client mở `WSS /ws/messages` với bearer token trong header handshake. Server gắn socket với tài khoản đã xác thực. Sau commit, server gửi frame JSON `{event:"message.created",data:Message}` tới các socket của đúng hai thành viên. Socket đóng khi phiên hết hạn hoặc bị thu hồi. Reconnect dùng phiên hợp lệ, mở socket trước rồi GET lịch sử sau seq liên tục cuối cùng, hợp nhất theo message ID. POST vẫn là đường ghi duy nhất.

`POST /auth/login` cấp token có ID phiên riêng cho từng lần đăng nhập. `POST /auth/logout` thu hồi phiên đó, trả 204 với body rỗng và đóng đúng các socket của phiên bằng mã 1008. Socket hết hạn cũng đóng bằng mã 1008. Token thiếu, hết hạn hoặc đã bị thu hồi nhận HTTP 401 khi handshake. Token phát hành trước Phase 2 vẫn hoạt động với API HTTP cũ đến khi hết hạn. Hãy đăng nhập lại để dùng đăng xuất phía server, WSS hoặc đăng ký push. [Fixture đăng xuất](../fixtures/api/v1/auth/logout.json)

Hội thoại có thể mở lại sau khi kỳ ở kết thúc. Người đã tham gia vẫn đọc lịch sử và gửi lại đúng yêu cầu đã commit với cùng khóa. Tin mới khi kỳ ở đã đóng trả `409 INVALID_STATE`. Lịch sử mặc định trả 50 tin mới nhất theo chiều tăng của `seq`. `afterSeq=0` đọc từ tin đầu tiên và có thể lặp cho đến khi trang rỗng. [Danh bạ](../fixtures/api/v1/messaging/contacts.json), [hội thoại](../fixtures/api/v1/messaging/conversations.json), [tin nhắn](../fixtures/api/v1/messaging/messages.json)

Worker POST tới endpoint ntfy đã đăng ký của resort, chỉ chấp nhận HTTPS đúng origin, đường dẫn UnifiedPush hợp lệ và không theo redirect. Push gửi riêng tới bản cài của người nhận với data gồm `conversationId, messageId, recipientId`. Client so phiên đang hoạt động trước khi hiển thị. Khi chạm thông báo, Android mở route bằng conversationId rồi tải lại theo quyền hiện tại. Mất push hoặc từ chối quyền hiển thị vẫn khôi phục được tin bằng API.

`installationId` là UUID ổn định cho mỗi bản cài. PUT chỉ nhận endpoint HTTPS đúng `UNIFIED_PUSH_ORIGIN` với một đường dẫn topic ntfy duy nhất bắt đầu bằng `up`. Nếu chưa cấu hình origin thì trả `503 PUSH_UNAVAILABLE`. Khi bản cài chuyển chủ, server xóa job của chủ cũ trong cùng giao dịch trước khi lưu đăng ký mới. DELETE lặp hoặc DELETE bằng phiên cũ trả 204 và không tác động đến đăng ký của phiên mới. [Fixture đăng ký bản cài](../fixtures/api/v1/push/devices.json), [cấu hình ntfy và TLS](../apps/server/deploy/README.md)

### Media và lịch sử

Mỗi tin nhận tối đa một tệp cho MVP. Ảnh JPEG/PNG tối đa 10 MiB, video MP4 tối đa 30 MiB, âm thanh M4A (audio/mp4) hoặc Ogg tối đa 10 MiB. Server kiểm định dạng qua nội dung và giới hạn byte khi stream. Trả 413 nếu quá lớn, 415 nếu sai định dạng. Kiểm quyền và trạng thái khi upload và khi gửi tin.

POST upload lặp cùng khóa, cùng người và hội thoại với cùng byte trả lại attachmentId ban đầu, đổi byte trả 409. POST tin chỉ nhận tệp đang chờ của chính người gửi trong hội thoại. Trong một transaction, gắn tệp vào đúng một tin, cấp seq và tạo job push. File còn chờ không xuất hiện trong lịch sử. Push và WebSocket chỉ mang ID hoặc metadata. Tệp được tải qua API theo yêu cầu.

Upload dùng part `file`. GET nội dung hỗ trợ một khoảng byte và trả `416 RANGE_NOT_SATISFIABLE` nếu khoảng không hợp lệ. Fixture biểu diễn nội dung nhị phân bằng base64. [Tải lên](../fixtures/api/v1/messaging/attachments.json), [tải nội dung](../fixtures/api/v1/messaging/attachment-content.json)

Lần đầu mở hội thoại, GET lịch sử không có cursor trả tối đa 50 tin gần nhất theo seq tăng dần. Dùng `beforeSeq` để lấy tối đa 50 tin liền trước, hoặc `afterSeq` để lấy tối đa 50 tin kế tiếp. Hai cursor loại trừ nhau. Client lặp đến trang rỗng khi tải bù và hợp nhất theo ID. Sau check-out vẫn đọc tin và media theo quyền thành viên.

## Check-in, hóa đơn và địa điểm

- `GET /staff/bookings` trả `{ "items": [...] }`. Mỗi phần tử dùng shape `Booking` và thêm `guestName`, `roomNumber`. Bộ lọc `date=YYYY-MM-DD` chọn các kỳ ở có `checkIn ≤ date < checkOut` theo múi giờ `Asia/Ho_Chi_Minh`. Có thể kết hợp với `status=CONFIRMED|CHECKED_IN|CHECKED_OUT|CANCELLED`. [Fixture danh sách booking](../fixtures/api/v1/staff/bookings.json)
- `GET /staff/rooms` trả `{ "items": [...] }`. Mỗi phòng có thêm `roomType {id,name,capacity}`. [Fixture danh sách phòng](../fixtures/api/v1/staff/rooms.json)
- `POST /staff/bookings/{id}/check-in` dùng token STAFF và không yêu cầu body. Thành công trả `200` với `{ booking, room: { id, number, status } }`. Sau đó có thể tải lại hai danh sách. Nếu booking không còn `CONFIRMED`, phòng không trống hoặc đã ngừng hoạt động, hoặc ngày nhận phòng nằm ngoài kỳ ở, API trả `409 INVALID_STATE`. [Fixture check-in và lỗi 409](../fixtures/api/v1/staff/check-in.json)
- `GET /bookings/{id}/invoice` dùng token của khách sở hữu hoặc STAFF. Nếu booking chưa có hóa đơn, API trả `404 NOT_FOUND`. Dòng `ROOM` dùng ID booking làm `referenceId` và giữ tổng tiền lúc đặt. `items` gồm cả dòng đã vô hiệu để hiển thị lịch sử. `totalVnd` chỉ cộng dòng đang hiệu lực. Trong Phase 1, `paidVnd = 0` và `balanceVnd = totalVnd`. [Fixture hóa đơn](../fixtures/api/v1/bookings/invoice.json)
- `GET /resort/places` trả `{ "items": [...] }` với các địa điểm đang hoạt động. Bộ lọc `category` là mã chữ hoa, có thể chứa chữ số và dấu gạch dưới sau chữ cái đầu. Seed cung cấp `WELLNESS`, `DINING` và một điểm `RECREATION` đã ngừng hoạt động. Mã hợp lệ không khớp trả danh sách rỗng. Tọa độ thiếu được trả là `null`, địa chỉ vẫn có giá trị để hiển thị. [Fixture địa điểm](../fixtures/api/v1/resort/places.json)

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

### S4-01 · Bàn giao TV3 và TV4 (Sprint 4)

[OpenAPI và ví dụ 200, 400, 403, 409 cho từng POST](s4-01.openapi.json). Tại `e546888`, Prisma có ServiceSlot nhưng còn thiếu ServiceBooking và liên kết phí. Tách nền S3-03 trước PB-27. TV3 xác nhận ngày có thể chạy trên PostgreSQL và TV4 xác nhận payload trước khi tích hợp.

1. TV3 merge migration PB-16 tạo ServiceBooking, index (slotId, status), FK unique nullable InvoiceItem.serviceBookingId và API đọc lượt. Kiểm tra một lượt BOOKED liên kết đúng một phí trên cùng booking, sau khi hủy phí chuyển active=false. Cho phép slotId null cho CUSTOM.
2. TV6 merge migration PaymentRecord unique theo invoice và khóa retry, sau đó migration giới hạn một request CHECKOUT mỗi booking. TV3 thêm migration PB-27 sau nền PB-16, dùng lại lượt và liên kết phí khi nhận báo giá.
3. TV3 và TV6 khóa phòng trước booking nếu cần cả hai. Mọi thay đổi phí, hoàn tất lượt, thu tiền và trả phòng đều khóa cùng hàng booking trong transaction, đọc lại trạng thái kỳ ở, lượt và thanh toán trước khi ghi. Khi cần slot, khóa slot sau booking rồi tính lại sức chứa. Tạo lượt và phí hoặc hủy lượt và vô hiệu phí cùng transaction. Từ chối thay đổi phí sau thu tiền.

TV4 sửa `DefaultStaffRepositoryTest.checkOut_blockedWhenUnpaidOrPendingServicesExist` và mock tương ứng theo [quy tắc thu tiền](08-server-erd.md#L273). Với b-002, kiểm tra CASH thất bại và số dư giữ nguyên khi còn hai lượt BOOKED và sau khi hoàn thành lượt đầu. Hoàn thành lượt thứ hai, kiểm tra trả phòng còn bị chặn khi chưa trả tiền, sau đó thu đủ và trả phòng thành công.

Khi mất phản hồi thu tiền, gửi lại cùng UUID và method để nhận lại Invoice. Đổi method với khóa cũ trả 409 IDEMPOTENCY_KEY_REUSED. Khi mất phản hồi trả phòng, lần gọi lại trả 409 INVALID_STATE nếu đã đóng. Tải lại booking, phòng và yêu cầu, đối chiếu CHECKED_OUT và request CHECKOUT theo bookingId kể cả khi phòng đã dọn xong.

### S4-01 · TV4 kiểm tra hàng đợi sau trả phòng

Dùng token STAFF và booking CHECKED_IN đã thu đủ, không còn lượt BOOKED. Xem [ví dụ trả phòng](s4-01.openapi.json) và [ca kiểm thử PostgreSQL](../apps/server/test/check-in.db-spec.ts).

1. Gọi `POST /staff/bookings/{id}/check-out` không body. Lưu `request.id` từ 200. Đối chiếu `GET /staff/requests?status=NEW` theo ID đó và `GET /staff/rooms` theo `room.id` (DIRTY).
2. Gọi `POST /staff/requests/{id}/claim` bằng ID việc dọn. Người khác gọi `complete` nhận 403. Gọi `decline` kèm lý do trả 409 cho việc CHECKOUT.
3. Người nhận gọi `POST /staff/requests/{id}/complete`. Tải lại `GET /staff/requests?status=DONE` và `GET /staff/rooms` để đối chiếu DONE và AVAILABLE.
4. Nếu còn lượt dịch vụ `BOOKED`, 409 INVALID_STATE. Nếu còn nợ, 409 PAYMENT_REQUIRED. Nếu trả lại phòng đã đóng, 409 INVALID_STATE và tải lại dữ liệu như hướng dẫn trên.
