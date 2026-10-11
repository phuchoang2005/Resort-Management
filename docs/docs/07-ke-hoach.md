# 07 — Kế hoạch 9 tuần và cách làm việc nhóm

Thời lượng mục tiêu: **9 tuần kể từ ngày khởi động**. **Demo UI tương tác với giảng viên ở cuối tuần 2**; các chức năng NestJS/PostgreSQL nằm sau mốc này. Mỗi tuần kết thúc bằng một APK Android cài được, một bản iOS chạy trên simulator từ Xcode và một kịch bản kiểm tra ngắn dùng chung. Các mốc là thứ tự ưu tiên, không phụ thuộc ngày lịch cụ thể. Chi tiết Issue ở [Product Backlog](16-product-backlog.md), [Sprint Backlog](17-sprint-backlog.md) và [quy trình GitHub](15-github-workflow.md).

## Mốc giao hàng

| Tuần | Kết quả cần nhìn thấy | Điều kiện qua mốc |
|---:|---|---|
| 1 | KMP/CMP app shell, Android Activity, iOS wrapper, điều hướng ba vai trò và fake repository | Android/iOS cùng mở `App()`, route chính bấm được, common test chạy, dữ liệu mẫu không nằm trong `Screen` |
| 2 | Hoàn tất tương tác đặt phòng, dịch vụ, yêu cầu, staff và Admin trên mobile/WebUI; rehearsal UI | **Demo UI cuối tuần 2:** Android là bản trình chiếu chính, iOS chạy cùng luồng smoke test; không có nút chết và nhóm nói rõ dữ liệu mô phỏng |
| 3 | NestJS/PostgreSQL/Prisma/seed/OpenAPI, auth/RBAC và SecureSessionStore | Server tạo được DB mới; login thật, guard vai trò và kho token Android/iOS chạy được |
| 4 | Catalog/Admin API, tìm/đặt/xem/hủy booking thật; Room KMP cache catalog/booking | Hai request tranh cùng phòng chỉ một thành công; Admin mobile/WebUI cùng đọc được dữ liệu cấu hình mới |
| 5 | Check-in, invoice ROOM, bắt đầu dịch vụ thật | Hai thiết bị thấy check-in; phòng bẩn/bảo trì bị chặn; invoice tạo đúng một lần |
| 6 | Hoàn tất dịch vụ và yêu cầu hỗ trợ thật | Capacity, giá chốt và claim race đúng; khách chỉ thấy dữ liệu mình |
| 7 | Ghi nhận tiền, check-out, việc dọn, hoàn tất Admin mobile và WebUI nối API | Kịch bản từ booking tới phòng AVAILABLE chạy trên dữ liệu thật ở Android; iOS qua smoke test cùng API |
| 8 | Mất mạng/401/retry, loading/rỗng/lỗi, common test và kiểm tra nền tảng | Không còn lỗi chặn demo; APK release candidate cài được và iOS archive/simulator build thành công |
| 9 | Đóng băng scope, seed demo, hướng dẫn cài/chạy, rehearsal/video | Người ngoài nhóm làm theo README chạy được, không sửa DB bằng tay |

Trong tuần 1–2, `commonMain` dùng fake repository khớp [contract](06-api-contract.md) để ưu tiên demo UI; các quyết định nghiệp vụ thật chưa chạy ở client. Từ tuần 3, thay adapter theo từng luồng bằng API thật và xóa fake response khỏi **bản demo cuối kỳ**. Không nhầm demo UI tuần 2 với tính năng đã hoàn tất.

## Phân công để giảm conflict

Chia theo **owner của thư mục**: **TV1–TV5 đều làm KMP/CMP**, lần lượt nền/auth + tích hợp iOS, booking, services, staff, requests + Admin mobile. **TV6 làm toàn bộ NestJS server và Waku Admin WebUI**. Tuần 1–2, TV6 dựng WebUI tương tác bằng fixture và chốt API contract cùng nhóm; từ tuần 3 mới triển khai NestJS, schema/migration và nối WebUI vào API. TV1 tích hợp file dùng chung cùng adapter Android/iOS, TV6 tích hợp server.

| Khu vực thường conflict | Quy tắc |
|---|---|
| `composeApp`, `iosApp`, navigation, Gradle/version catalog | Một owner tích hợp; feature gửi screen API và route đề xuất; PR tích hợp nhỏ riêng |
| `core` DTO/Ktor/session và `AppDatabase` | Đổi cùng API contract; owner nền cập nhật DTO/đăng ký entity; entity/DAO trong `core/database/<feature>` do owner feature sửa |
| Prisma schema/migration | Một owner schema; mỗi thay đổi có migration riêng, không sửa migration đã merge |
| Nest `AppModule`, Prisma schema/migration, seed | TV6 là owner duy nhất; mọi thay đổi contract cần báo TV1–TV5 trước khi đổi DTO |
| Admin trên mobile và WebUI | TV5 sở hữu `feature/admin`, TV6 sở hữu `admin-web`; dùng cùng API/fixture, không chia sẻ file giao diện |

Task nên là **lát cắt nhỏ** trong một feature, ví dụ “KMP booking hiển thị lỗi `ROOM_UNAVAILABLE` trên Android/iOS” hoặc “server chống đặt trùng”. Mỗi PR tập trung một luồng, nhắm tối đa 1–2 ngày làm, có ảnh của nền tảng đã kiểm tra hoặc ví dụ request/response và ghi rõ cách thử. Không commit `.env`, DB, APK, Xcode DerivedData hay output build. Thay đổi endpoint/enum cần sửa [contract](06-api-contract.md), DTO và fixture trong cùng PR.

## Kiểm thử vừa đủ nhưng đúng chỗ

- Server: test quy tắc đặt trùng phòng, capacity dịch vụ, check-in/out, phân quyền chủ sở hữu, request tranh nhận việc, gửi lặp idempotency key.
- Common: test ViewModel/repository cho success/error/loading, mapper và timeout; fake clock/API/database boundary khi cần.
- Android: build debug và kiểm tra điều hướng, xoay màn hình, mất mạng trên emulator hoặc thiết bị thật.
- iOS: build framework/app, kiểm tra launch, safe area, back gesture, bàn phím, login, Room/Ktor trên simulator; PR chạm adapter nền tảng phải có kết quả này.
- Admin mobile/WebUI: tạo/sửa/vô hiệu hóa một bản ghi trên một giao diện, tải lại trên giao diện kia để xác nhận cùng dữ liệu; kiểm tra build production Waku.
- Trước demo UI tuần 2: chạy script tương tác Android và smoke test iOS không cần server. Trước demo cuối kỳ: chạy toàn bộ kịch bản [nghiệp vụ](02-nghiep-vu.md) với DB seed mới và ít nhất một hành trình đầy đủ trên mỗi nền tảng.

## Bàn giao cuối

Repo sản phẩm cần có `README` ghi bộ phiên bản Kotlin/Compose/Ktor/Room đã kiểm tra, yêu cầu Android Studio/Xcode, cách chạy PostgreSQL/NestJS/Waku, cách cấu hình URL API cho Android và iOS, cách seed, tài khoản demo, cách build/cài APK và chạy iOS simulator, ảnh hoặc video kịch bản demo và các giới hạn còn lại. Tài khoản demo chỉ dùng môi trường lớp học; không đăng bí mật môi trường thật. Dữ liệu seed phải đủ để trình diễn mà không sửa DB bằng tay.
