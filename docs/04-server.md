# 04 — NestJS: server là Single Source of Truth

## Trách nhiệm và stack

Một ứng dụng NestJS, một PostgreSQL, một API JSON chung cho ứng dụng Android (cả ba vai trò) và Admin WebUI. Nest module chia theo nghiệp vụ: `auth`, `catalog`, `bookings`, `services`, `requests`, `billing`, `admin`; địa điểm resort là phần đọc của catalog, dịch vụ riêng nằm trong services, xe đưa đón nằm trong requests. Mỗi module có controller nhận request, DTO được validate, service chứa quy tắc, và truy cập DB. Không cần CQRS/event bus, microservice, Redis, S3 hay worker. Nest hỗ trợ tổ chức theo [controller/provider](https://docs.nestjs.com/controllers), [ValidationPipe](https://docs.nestjs.com/application/validation) và sinh [OpenAPI](https://docs.nestjs.com/openapi/introduction).

Dùng Prisma với migration để nhóm cùng có schema và seed có thể lặp lại. Chỉ `apps/server/` đọc/ghi DB; Waku không truy cập DB trực tiếp. Dữ liệu nghiệp vụ được trả qua API, không lấy nguồn từ Room hoặc WebUI. Tắt/mở ứng dụng Android không làm mất đặt phòng, trạng thái hay khoản thanh toán.

## Mô hình dữ liệu tối thiểu

| Bảng | Trường chính | Ràng buộc quan trọng |
|---|---|---|
| `User` | id, email, passwordHash, role, fullName, active | email duy nhất; role `GUEST/STAFF/ADMIN` |
| `RoomType` | id, name, description, capacity, nightlyPriceVnd, active | giá không âm, capacity dương |
| `Room` | id, number, roomTypeId, status, active | number duy nhất; trạng thái như B2 |
| `Booking` | id, code, guestId, roomId, checkInDate, checkOutDate, status, nightlyPriceSnapshotVnd, totalAmountVnd | `checkOutDate > checkInDate`, code duy nhất |
| `Service` | id, name, description, priceVnd, category, meetingPlaceId, maxParticipants, active | giá không âm; trải nghiệm gắn điểm hẹn tùy chọn |
| `ServiceSlot` | id, serviceId, startsAt, capacity | `startsAt` UTC trong DB, capacity dương |
| `ServiceBooking` | id, bookingId, slotId nullable, source, startsAt, participants, specialInstructions, cancelReason, status, priceSnapshotVnd | booking đang lưu trú; slot catalog trừ theo số người; lượt CUSTOM không dùng slot catalog |
| `Invoice` / `InvoiceItem` | bookingId, type, serviceBookingId (nullable), amountVnd, active | một invoice/booking; một item `ROOM`; item dịch vụ tham chiếu lượt đặt |
| `PaymentRecord` | id, invoiceId, amountVnd, method, recordedBy, createdAt | ghi nhận tại quầy, không phải cổng thanh toán |
| `SupportRequest` / `RequestHistory` | bookingId, roomId, type, source, status, assignedTo, resolutionNote, declineReason, actorId, changedAt | `CHECKOUT` request duy nhất theo booking |
| `Conversation` / `Message` | hai thành viên, bookingId tùy cặp, seq, senderId, body tùy chọn, key | Chỉ thành viên truy cập, mỗi ý định gửi có một tin |
| `Attachment` | conversationId, uploaderId, messageId tùy chọn, storageKey, MIME, byteSize, createdAt | Tệp do NestJS đọc/ghi trên volume riêng bền vững, chỉ tải được sau khi gắn tin |
| `PushDevice` / `PushJob` | bản cài, userId, endpoint UnifiedPush, messageId, recipientId, trạng thái retry | Worker phát push theo bản cài sau commit |
| `TransferDetail` | supportRequestId, fromPlaceId, toPlaceId, requestedAt, passengers, luggageNote | một chi tiết/`TRANSFER`; không tự tính phí |
| `ResortPlace` | id, name, category, address, openingHours, latitude, longitude, active | seed server; địa điểm công khai cho bản đồ |
| `CustomServiceRequest` | bookingId, serviceId nullable, description, preferredAt, participants, status, offer, serviceBookingId nullable | offer có giá/giờ/hạn; chỉ accept mới tạo lượt và hóa đơn |

Các quan hệ bắt buộc dùng khóa ngoại. Không xóa cứng phòng, loại phòng, dịch vụ hoặc người dùng đã có lịch sử; chuyển `active=false`. Seed tạo Admin, nhân viên, hai khách demo, phòng và dịch vụ. Mật khẩu seed chỉ dùng môi trường demo và phải đổi nếu deploy công khai.

[ERD PostgreSQL đầy đủ](08-server-erd.md) nêu từng bảng, khóa, index và transaction. Sơ đồ này là mốc khi viết Prisma model/migration.

## Giao dịch và chống tranh chấp

- Đặt phòng: trong transaction, khóa hàng `Room` (ví dụ `SELECT ... FOR UPDATE` qua Prisma raw query trong transaction), kiểm tra khoảng ngày giao nhau rồi insert. Công thức giao nhau: `existing.checkInDate < new.checkOutDate && new.checkInDate < existing.checkOutDate`, chỉ tính `CONFIRMED/CHECKED_IN`. Nếu tranh chấp, trả `409 ROOM_UNAVAILABLE`. Chỉ `Room.active=false` hoặc `MAINTENANCE` mới cấm bán theo cấu hình; `OCCUPIED/DIRTY` phản ánh hiện tại và phải được xét khi check-in, không tự chặn toàn bộ ngày tương lai.
- Đặt dịch vụ: transaction khóa `ServiceSlot`, cộng `participants` của lượt `BOOKED/DONE` còn hiệu lực; chỉ insert khi chưa đạt capacity. Tạo mục hóa đơn trong cùng transaction. Hủy đổi status và vô hiệu hóa mục hóa đơn trong cùng transaction. Với dịch vụ riêng, chấp nhận offer còn hạn tạo một lượt `CUSTOM` và item hóa đơn nguyên tử; trước đó không ghi tiền.
- Tin nhắn khách–nhân viên và check-out cùng dùng khóa hàng booking. Hội thoại nội bộ chỉ khóa conversation. Server kiểm quyền, xử lý retry và kiểm trạng thái trước khi ghi tin mới. [Trình tự triển khai](18-android-implementation.md)
- Check-in/check-out: kiểm tra trạng thái và cập nhật booking, room, invoice/request trong transaction. Một booking có tối đa một việc dọn với khóa duy nhất `(bookingId, source=CHECKOUT)`.
- Nhận yêu cầu: cập nhật có điều kiện `status=NEW`; nếu không cập nhật được trả `409 REQUEST_ALREADY_CLAIMED`.
- Xe đưa đón: lưu chi tiết điểm đón/đến và giờ cùng request `TRANSFER`; staff có thể từ chối với lý do. `source=CHECKOUT` không đi qua luồng từ chối.

Gửi POST lặp do mạng chập chờn dùng `Idempotency-Key` cho tạo booking, đặt dịch vụ, tạo yêu cầu và ghi nhận thanh toán; server lưu key theo user + endpoint và trả lại kết quả cũ trong thời gian demo. Cùng key với body khác trả `409 IDEMPOTENCY_KEY_REUSED`. Các thao tác đổi trạng thái có điều kiện trạng thái hiện tại; gửi lặp không sinh dữ liệu phụ. Đây là phần cần kiểm thử bằng request song song, không chỉ kiểm thử UI.

## Quy tắc tiền và thời gian

VND là số nguyên, không dùng floating point. `nightlyPriceSnapshotVnd` và `priceSnapshotVnd` được chốt lúc tạo; tổng hóa đơn tính tại server từ item đang active. Sau khi đã ghi nhận đủ tiền, không nhận thêm hoặc hủy dịch vụ; nhân viên phải thanh toán sau khi dịch vụ đã hoàn thành. Ngày phòng dùng lịch địa phương `Asia/Ho_Chi_Minh`; khung dịch vụ lưu UTC, trả ISO 8601 có offset; server là nơi xác định "đã bắt đầu". Check-in chỉ trong ngày bắt đầu hoặc sau đó khi booking còn hiệu lực; không check-in trước ngày. Check-out chỉ từ ngày check-in trở đi.

## Xác thực và triển khai

Mật khẩu băm bằng thuật toán thích hợp (Argon2 hoặc bcrypt); JWT có hạn ngắn; `AuthGuard` và role/ownership guard trên từng endpoint. DTO nhận input phải whitelist/validate; lỗi trả mã ổn định trong [hợp đồng API](06-api-contract.md). CORS chỉ cho origin Admin WebUI khi deploy; HTTPS cho API/Waku. Secrets qua biến môi trường, không commit. Một `docker compose` cho NestJS + PostgreSQL và migration/seed chạy phần backend của demo. Triển khai thêm ntfy với TLS trên hạ tầng resort, volume bền vững cho PostgreSQL và media. Nghiệm thu push trên bản cài đã đăng ký với distributor Android của resort; Waku có thể chạy riêng và gọi cùng API. Có health endpoint và hướng dẫn khởi động lại DB/seed.
