# 14 — Use Case Diagram cho toàn bộ MVP

Ranh giới hệ thống gồm **một ứng dụng Kotlin Multiplatform chạy trên Android/iOS cho Khách, Nhân viên và Admin**, **Waku WebUI cho Admin**, và **NestJS API** kiểm tra quyền, nghiệp vụ, lưu PostgreSQL. Use case biểu thị mục tiêu của người dùng; các bước kiểm tra dùng `<<include>>` khi luôn xảy ra, `<<extend>>` khi chỉ xảy ra theo điều kiện. NestJS/PostgreSQL không được vẽ thành actor vì thuộc hệ thống triển khai.

Git chỉ lưu các file `.puml`. Nếu xem trực tiếp Markdown trên GitHub, dùng liên kết **Nguồn PlantUML** dưới từng sơ đồ; chạy `npm --prefix docs/util run dev` hoặc `build` để tạo SVG và xem hình trong bộ đọc tài liệu.

Ba sơ đồ theo vai trò giúp thành viên phát triển song song mà vẫn thấy đủ phạm vi. Use case chỉ có quyền theo [phạm vi MVP](01-pham-vi.md); chat, điểm thưởng, đặt cọc, bản đồ, báo cáo và cổng thanh toán không thuộc bản đầu.

## UC01 — Khách dùng ứng dụng mobile

![Use Case Diagram UC01: toàn bộ chức năng Khách trên ứng dụng Android và iOS](diagrams/usecase/UC01-guest.svg)

[Nguồn PlantUML UC01](diagrams/usecase/UC01-guest.puml). Khách có thể tự đăng ký, đặt và hủy phòng, dùng dịch vụ trong kỳ lưu trú, xem hóa đơn, gửi và theo dõi yêu cầu. Kiểm tra chủ sở hữu được lặp tại server cho từng resource riêng tư.

## UC02 — Nhân viên dùng ứng dụng mobile

![Use Case Diagram UC02: toàn bộ chức năng Nhân viên trên ứng dụng Android và iOS](diagrams/usecase/UC02-staff.svg)

[Nguồn PlantUML UC02](diagrams/usecase/UC02-staff.puml). Nhân viên vận hành check-in/out, ghi nhận tiền tại quầy, xử lý dịch vụ/yêu cầu và bảo trì. Use case **đưa phòng về AVAILABLE** mở rộng **hoàn thành yêu cầu** chỉ khi đó là việc dọn `source=CHECKOUT`; yêu cầu hỗ trợ thông thường không đổi trạng thái phòng.

## UC03 — Admin dùng ứng dụng mobile hoặc Waku WebUI

![Use Case Diagram UC03: toàn bộ chức năng Admin trên Android, iOS và Waku WebUI](diagrams/usecase/UC03-admin.svg)

[Nguồn PlantUML UC03](diagrams/usecase/UC03-admin.puml). Admin quản lý loại phòng, phòng, dịch vụ, slot và tài khoản nhân viên qua **Android, iOS hoặc WebUI** trên cùng API. Dữ liệu demo ban đầu được tạo bằng seed script của server; không có nút reset cơ sở dữ liệu công khai. Admin không xử lý check-in/out hằng ngày.

## Ma trận quyền và đường đi thực hiện

| Nhóm use case | Khách mobile | Nhân viên mobile | Admin mobile/WebUI | Activity Diagram |
|---|:---:|:---:|:---:|---|
| Đăng ký/đăng nhập | ✓ | Đăng nhập | Đăng nhập | [AD01](13-activity-diagrams.md#ad01), [AD08](13-activity-diagrams.md#ad08) |
| Tìm/đặt/xem/hủy phòng | ✓ | Xem booking | — | [AD02](13-activity-diagrams.md#ad02), [AD03](13-activity-diagrams.md#ad03) |
| Check-in, hóa đơn, tiền, check-out | Xem hóa đơn | ✓ | — | [AD04](13-activity-diagrams.md#ad04), [AD07](13-activity-diagrams.md#ad07) |
| Dịch vụ theo slot | Xem/đặt/hủy | Xem/hoàn thành | Cấu hình | [AD05](13-activity-diagrams.md#ad05), [AD08](13-activity-diagrams.md#ad08) |
| Yêu cầu hỗ trợ và dọn phòng | Gửi/xem/hủy NEW | Nhận/hoàn thành | — | [AD06](13-activity-diagrams.md#ad06), [AD07](13-activity-diagrams.md#ad07) |
| Phòng, giá, slot, tài khoản nhân viên | — | Bảo trì phòng | Quản lý dữ liệu nền | [AD08](13-activity-diagrams.md#ad08), [AD09](13-activity-diagrams.md#ad09) |

`—` nghĩa là vai trò không có use case đó trong MVP. Mọi thao tác ghi đi qua NestJS; server tiếp tục kiểm tra quyền ngay cả khi UI không hiển thị nút. Đối chiếu chi tiết lỗi/trạng thái tại [nghiệp vụ](02-nghiep-vu.md) và [API contract](06-api-contract.md).
