# 13 — Activity Diagram cho các luồng MVP

Sơ đồ mô tả quyết định nghiệp vụ từ giao diện Jetpack Compose đến NestJS và PostgreSQL. Client chỉ ghi Room cache khi server đã xác nhận; NestJS kiểm tra quyền, trạng thái và tính nguyên tử của từng thao tác. Các trạng thái và điều kiện ở [nghiệp vụ MVP](02-nghiep-vu.md) và endpoint ở [API contract](06-api-contract.md) là nguồn đối chiếu khi hiện thực.

Git chỉ lưu các file `.puml`. Nếu xem trực tiếp Markdown trên GitHub, dùng liên kết **Nguồn PlantUML** dưới từng sơ đồ; chạy `npm --prefix docs/util run dev` hoặc `build` để tạo SVG và xem hình trong bộ đọc tài liệu.

Các làn **Khách, Nhân viên, Admin** là người thao tác. **Ứng dụng Android/Waku** hiển thị và gửi yêu cầu. **NestJS** ra quyết định nghiệp vụ. **PostgreSQL** lưu trạng thái chính. Nhánh kết thúc sau lỗi nghĩa là người dùng ở lại màn hình và có thể sửa/tải lại, không phải ứng dụng đóng.

| ID | Luồng | Chủ sở hữu gợi ý |
|---|---|---|
| AD01 | Đăng ký, đăng nhập, tạo phiên mobile | Android auth + NestJS auth |
| AD02–03 | Tìm/đặt phòng và hủy đặt phòng | Android booking + NestJS booking |
| AD04 | Check-in và tạo hóa đơn | Android staff + NestJS booking/billing |
| AD05 | Đặt, hủy, hoàn thành dịch vụ | Android service + NestJS service |
| AD06 | Gửi, hủy, nhận, hoàn thành yêu cầu | Android request/staff + NestJS request |
| AD07 | Thanh toán, check-out, dọn phòng | Android staff + NestJS billing/request |
| AD08 | Admin quản lý dữ liệu nền | Android Admin/Waku + NestJS catalog/auth |
| AD09 | Bật/tắt bảo trì phòng | Android staff + NestJS room |
| AD10 | Offline, retry, xóa phiên | Android core + NestJS idempotency |
| AD11 | Tin tức thì và thông báo đẩy | Android + NestJS + ntfy nội bộ |
| AD12 | Yêu cầu xe đưa đón | Android request/staff + NestJS request |
| AD13 | Khám phá địa điểm, Intent bản đồ và fallback | Android explore + NestJS catalog |
| AD14 | Dịch vụ riêng: yêu cầu, báo phương án, chấp nhận | Android service/staff + NestJS service |

<span id="ad01"></span>

## AD01 — Đăng ký, đăng nhập và phiên mobile

![Activity Diagram AD01: đăng ký, đăng nhập và điều hướng theo vai trò](diagrams/activity/AD01-auth.svg)

[Nguồn PlantUML AD01](diagrams/activity/AD01-auth.puml). Admin có graph dùng chung trên Android và có thể đăng nhập Waku WebUI. Đổi tài khoản trên ứng dụng phải xóa cache của phiên cũ trước khi hiển thị dữ liệu mới.

<span id="ad02"></span>

## AD02 — Tìm và đặt phòng

![Activity Diagram AD02: tìm phòng, kiểm tra lại và đặt phòng](diagrams/activity/AD02-booking.svg)

[Nguồn PlantUML AD02](diagrams/activity/AD02-booking.puml). Kết quả tìm kiếm là ảnh chụp; transaction của `POST /bookings` quyết định phòng còn trống và giá chốt. Khoảng ngày là `[check-in, check-out)`.

<span id="ad03"></span>

## AD03 — Xem và hủy đặt phòng

![Activity Diagram AD03: xem và hủy booking trước ngày check-in](diagrams/activity/AD03-cancel-booking.svg)

[Nguồn PlantUML AD03](diagrams/activity/AD03-cancel-booking.puml). Khách chỉ thao tác trên booking của mình; client không tự đổi trạng thái `CANCELLED` trước response thành công.

<span id="ad04"></span>

## AD04 — Check-in và mở hóa đơn

![Activity Diagram AD04: nhân viên check-in, đổi trạng thái phòng và mở hóa đơn](diagrams/activity/AD04-check-in.svg)

[Nguồn PlantUML AD04](diagrams/activity/AD04-check-in.puml). Booking, room, invoice và item tiền phòng cùng được ghi trong một transaction để không có check-in thiếu hóa đơn.

<span id="ad05"></span>

## AD05 — Đặt, hủy và hoàn thành dịch vụ

![Activity Diagram AD05: đặt, hủy hoặc hoàn thành lượt dịch vụ](diagrams/activity/AD05-service.svg)

[Nguồn PlantUML AD05](diagrams/activity/AD05-service.puml). Khóa slot chống vượt sức chứa; hủy trước giờ bắt đầu vô hiệu mục hóa đơn thay vì xóa lịch sử. Sau khi hóa đơn đã thanh toán, không cho đặt/hủy thêm.

<span id="ad06"></span>

## AD06 — Yêu cầu hỗ trợ

![Activity Diagram AD06: khách gửi yêu cầu, nhân viên nhận và hoàn thành](diagrams/activity/AD06-support.svg)

[Nguồn PlantUML AD06](diagrams/activity/AD06-support.puml). Nhận việc phải dùng cập nhật có điều kiện để hai nhân viên không cùng nhận. Mỗi chuyển trạng thái ghi một hàng lịch sử. Nhánh khách hủy chỉ hợp lệ khi `NEW`.

<span id="ad07"></span>

## AD07 — Thanh toán, check-out và dọn phòng

![Activity Diagram AD07: ghi nhận thanh toán, check-out và làm sạch phòng](diagrams/activity/AD07-check-out.svg)

[Nguồn PlantUML AD07](diagrams/activity/AD07-check-out.puml). `CHECKED_OUT`, `DIRTY` và việc dọn `CHECKOUT` được tạo cùng transaction; ràng buộc unique ngăn tạo việc dọn thứ hai khi retry. Chỉ hoàn tất việc dọn mới đưa phòng về `AVAILABLE`.

<span id="ad08"></span>

## AD08 — Admin cấu hình dữ liệu nền

![Activity Diagram AD08: Admin quản lý phòng, dịch vụ, slot và tài khoản nhân viên](diagrams/activity/AD08-admin.svg)

[Nguồn PlantUML AD08](diagrams/activity/AD08-admin.puml). Admin thao tác trên Android hoặc WebUI Waku + Ant Design, cùng đi qua API NestJS. Bản ghi đã có lịch sử được ngừng dùng bằng `active=false` để không mất liên kết cũ.

<span id="ad09"></span>

## AD09 — Bảo trì phòng

![Activity Diagram AD09: nhân viên bật hoặc tắt bảo trì phòng](diagrams/activity/AD09-room-maintenance.svg)

[Nguồn PlantUML AD09](diagrams/activity/AD09-room-maintenance.puml). Chỉ `AVAILABLE ↔ MAINTENANCE` là thao tác thủ công hợp lệ; phòng `DIRTY` phải qua việc dọn.

<span id="ad10"></span>

## AD10 — Offline, retry và thoát phiên

![Activity Diagram AD10: đọc cache khi mất mạng, retry có khóa và xóa phiên](diagrams/activity/AD10-offline-retry.svg)

[Nguồn PlantUML AD10](diagrams/activity/AD10-offline-retry.puml). Khi không có response xác nhận, UI không báo thành công. Retry một ý định ghi giữ cùng key và payload; logout/401 xóa token lẫn Room cache.

<span id="ad11"></span>

## AD11 — Nhắn tức thì và nhận push

![Activity Diagram AD11 — Tin trực tiếp và thông báo Android](diagrams/activity/AD11-instant-messaging.svg)

[Nguồn PlantUML AD11](diagrams/activity/AD11-instant-messaging.puml). WebSocket cập nhật hội thoại đang mở và ntfy nội bộ chuyển thông báo tới thiết bị nhận. Hội thoại nội bộ dùng cùng luồng. Khi cần chốt giá hoặc giờ phục vụ, khách mở luồng dịch vụ riêng ở [AD14](#ad14).

<span id="ad12"></span>

## AD12 — Yêu cầu xe đưa đón

![Activity Diagram AD12: yêu cầu xe, nhân viên nhận hoặc từ chối](diagrams/activity/AD12-transfer.svg)

[Nguồn PlantUML AD12](diagrams/activity/AD12-transfer.puml). `NEW` là yêu cầu đã được ghi nhận, chưa bảo đảm có xe. Nhân viên không thể cùng nhận một yêu cầu.

<span id="ad13"></span>

## AD13 — Địa điểm và chỉ đường

![Activity Diagram AD13: xem địa điểm và mở ứng dụng bản đồ ngoài](diagrams/activity/AD13-places-map.svg)

[Nguồn PlantUML AD13](diagrams/activity/AD13-places-map.puml). Khi không có tọa độ hoặc app bản đồ, địa chỉ và hướng dẫn vẫn dùng được trong ứng dụng.

<span id="ad14"></span>

## AD14 — Đặt dịch vụ riêng theo phương án

![Activity Diagram AD14: dịch vụ riêng từ yêu cầu đến chấp nhận và hóa đơn](diagrams/activity/AD14-custom-service.svg)

[Nguồn PlantUML AD14](diagrams/activity/AD14-custom-service.puml). Chỉ bước chấp nhận phương án còn hiệu lực mới tạo lượt dịch vụ và mục hóa đơn trong cùng transaction.

Các luồng thông điệp chi tiết và lớp Android tương ứng nằm ở [Sequence Diagram](11-android-sequence.md) và [Class Diagram](12-android-class.md).
