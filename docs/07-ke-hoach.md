# 07 — Kế hoạch 9 tuần và cách làm việc nhóm

Thời lượng mục tiêu là 9 tuần. **Sprint 1 (tuần 1–2) đã hoàn thành**; bảng dưới giữ mốc đó làm baseline. Từ Sprint 2, ưu tiên nối các màn đã có vào route, thay fixture bằng API rồi mới mở rộng use case resort. Mỗi tuần kết thúc bằng một APK cài được, WebUI build được và một kịch bản kiểm tra ngắn.

## Mốc giao hàng

| Tuần | Kết quả cần nhìn thấy | Điều kiện qua mốc |
|---:|---|---|
| 1 | Android app shell, navigation ba vai trò, fake repository; Waku shell và contract | APK mở được, route chính bấm được, dữ liệu mẫu không nằm trong composable |
| 2 | UI booking, dịch vụ, yêu cầu, staff, Admin Android và Waku | Demo 5–8 phút, không có nút chết, nhóm nói rõ dữ liệu mô phỏng |
| 3 | Refactor routing; NestJS/PostgreSQL/Prisma/OpenAPI, auth/RBAC, Ktor và Keystore | Ba role vào đúng graph; DB từ migration/seed; login thật, logout/401 không lộ dữ liệu cũ |
| 4 | Catalog/Admin API, booking thật và Room cache | Race đặt trùng chỉ một thành công; booking đọc lại sau restart; Android/Waku cùng thấy dữ liệu mới |
| 5 | Check-in/hóa đơn; dịch vụ có ghi chú và API hội thoại, WebSocket và đăng ký UnifiedPush và lưu media | Booking/room/invoice transaction; slot trừ theo participants |
| 6 | Tin tức thì và push Android cho ba cặp quyền, yêu cầu tùy chỉnh, xe đưa đón, danh mục địa điểm và Intent bản đồ | Tin hiện trực tiếp, push mở đúng hội thoại, retry không trùng, đọc lại được tin và tệp sau restart. Ownership/claim race đúng; chi tiết tùy chỉnh không mất; thiếu app bản đồ có fallback |
| 7 | Báo phương án dịch vụ riêng; thanh toán, check-out/dọn và Admin đầy đủ | Khách chấp nhận mới phát sinh lượt/hóa đơn; hành trình chính chạy dữ liệu thật |
| 8 | Luồng nhiều vai trò, retry/401, lỗi UI, test và release candidate | APK cài được trên emulator và thiết bị thật; Waku production build xanh |
| 9 | Đóng scope, seed, README, rehearsal và video dự phòng | Người ngoài nhóm chạy được mà không sửa DB bằng tay |

Tuần 1–2 dùng fake repository khớp [contract](06-api-contract.md). Fake chỉ phục vụ demo UI và phải được thay bằng adapter thật trong bản cuối. Ba use case resort và routing đích nằm ở [20](20-resort-usecases.md) và [19](19-android-review-routing.md).

## Phân công để giảm conflict

TV1 tích hợp navigation/core/session; TV2 sở hữu booking, TV3 dịch vụ và đề xuất dịch vụ tùy chỉnh, TV4 luồng nhân viên, TV5 messaging/yêu cầu/xe đưa đón/Admin Android, TV6 giữ Prisma schema/migration/seed và review API contract, đồng thời phụ trách nền NestJS/Waku. Từ Sprint 3, owner feature TV2–TV5 có thể triển khai endpoint của feature cùng TV6 review để không dồn toàn bộ phần server vào một người.

| Khu vực thường conflict | Quy tắc |
|---|---|
| `app`, navigation, Gradle/version catalog | TV1 tích hợp bằng PR nhỏ; feature cung cấp route và callback, không tự giữ `NavController` |
| DTO, Ktor, Room và `AppDatabase` | Đổi theo contract; owner feature sửa mapper/entity/DAO thuộc feature |
| Prisma schema/migration/seed | TV6 là owner; không sửa migration đã merge |
| Admin Android và WebUI | TV5 sở hữu Android, TV6 sở hữu Waku; dùng cùng API/fixture |

Mỗi task là một lát cắt tối đa 1–2 ngày, có tiêu chí chấp nhận và cách thử. Không commit `.env`, database, APK, build output hoặc secrets.

## Kiểm thử theo khu vực

- Backend: đặt trùng, capacity, check-in/out, ownership, claim race và idempotency.
- Android unit: ViewModel/repository/mapper cho loading, success, empty, error và timeout.
- Android instrumented/UI: Room migration, navigation, xoay màn hình, back, mất mạng và hành trình chính.
- Admin Android/WebUI: sửa một bản ghi ở một giao diện, tải lại giao diện kia và thấy cùng dữ liệu.
- Trước demo cuối kỳ: chạy toàn bộ [kịch bản nghiệp vụ](02-nghiep-vu.md) từ seed mới.

## Bàn giao cuối

README sản phẩm phải ghi bộ phiên bản đã khóa, yêu cầu Android Studio/JDK/Node/PostgreSQL, cách cấu hình URL API cho emulator và thiết bị thật, cách seed, tài khoản demo, cách build APK/Waku, ảnh hoặc video demo và giới hạn còn lại. Tài khoản demo chỉ dùng cho môi trường lớp học.
