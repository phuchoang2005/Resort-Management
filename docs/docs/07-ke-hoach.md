# 07 — Kế hoạch 9 tuần và cách làm việc nhóm

Thời lượng mục tiêu là 9 tuần. Cuối tuần 2 demo UI Android tương tác; từ tuần 3 nối backend. Mỗi tuần kết thúc bằng một APK cài được, WebUI build được và một kịch bản kiểm tra ngắn.

## Mốc giao hàng

| Tuần | Kết quả cần nhìn thấy | Điều kiện qua mốc |
|---:|---|---|
| 1 | Android app shell, navigation ba vai trò, fake repository; Waku shell và contract | APK mở được, route chính bấm được, dữ liệu mẫu không nằm trong composable |
| 2 | UI booking, dịch vụ, yêu cầu, staff, Admin Android và Waku | Demo 5–8 phút, không có nút chết, nhóm nói rõ dữ liệu mô phỏng |
| 3 | NestJS/PostgreSQL/Prisma/OpenAPI, auth/RBAC, Ktor và Keystore | DB tạo được từ migration/seed; login thật và guard vai trò chạy |
| 4 | Catalog/Admin API, booking thật và Room cache | Race đặt trùng chỉ một thành công; Android/Waku cùng thấy dữ liệu mới |
| 5 | Check-in và hóa đơn | Booking, room và invoice cập nhật đúng transaction |
| 6 | Dịch vụ và yêu cầu hỗ trợ | Capacity, giá chốt, ownership và claim race đúng |
| 7 | Thanh toán, check-out, dọn phòng và Admin đầy đủ | Hành trình chính chạy bằng dữ liệu thật |
| 8 | Retry/401, loading/rỗng/lỗi, test và release candidate | APK cài được trên emulator và thiết bị thật; Waku production build xanh |
| 9 | Đóng scope, seed, README, rehearsal và video dự phòng | Người ngoài nhóm chạy được mà không sửa DB bằng tay |

Tuần 1–2 dùng fake repository khớp [contract](06-api-contract.md). Fake chỉ phục vụ demo UI và phải được thay bằng adapter thật trong bản cuối.

## Phân công để giảm conflict

TV1–TV5 phụ trách Android theo feature; TV6 phụ trách NestJS và Waku. TV1 tích hợp file dùng chung, navigation, DTO, Room và session; TV6 sở hữu Prisma schema/migration/seed và API contract phía server.

| Khu vực thường conflict | Quy tắc |
|---|---|
| `app`, navigation, Gradle/version catalog | TV1 tích hợp bằng PR nhỏ; feature cung cấp route và dependency cần đăng ký |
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
