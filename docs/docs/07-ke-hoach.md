# 07 — Kế hoạch 9 tuần và cách làm việc nhóm

Thời lượng mục tiêu: **9 tuần kể từ ngày khởi động** (hơn hai tháng). **Demo UI tương tác với giảng viên ở cuối tuần 2**; các chức năng NestJS/PostgreSQL nằm sau mốc này. Mỗi tuần kết thúc bằng một bản Android cài được và một kịch bản kiểm tra ngắn. Các mốc là thứ tự ưu tiên, không phụ thuộc ngày lịch cụ thể. Chi tiết Issue ở [Product Backlog](16-product-backlog.md), [Sprint Backlog](17-sprint-backlog.md) và [quy trình GitHub](15-github-workflow.md).

## Mốc giao hàng

| Tuần | Kết quả cần nhìn thấy | Điều kiện qua mốc |
|---:|---|---|
| 1 | App shell Android, điều hướng ba vai trò, fake repository; các màn Khách/Nhân viên/Admin làm song song; Admin WebUI mẫu | APK cài được, đường đi màn hình chính bấm được, dữ liệu mẫu không nằm trong `Screen` |
| 2 | Hoàn tất tương tác đặt phòng, dịch vụ, yêu cầu, staff và Admin trên Android/WebUI; rehearsal UI | **Demo UI cuối tuần 2:** APK có đủ ba vai trò, chạy không cần server, không có nút chết; nhóm nói rõ dữ liệu đang mô phỏng |
| 3 | NestJS/PostgreSQL/Prisma/seed/OpenAPI, auth/RBAC và Android session | Server tạo được DB mới; login thật và guard vai trò chạy được |
| 4 | Catalog/Admin API, tìm/đặt/xem/hủy booking thật; cache catalog/booking | Hai request tranh cùng phòng chỉ một thành công; Admin Android/WebUI cùng đọc được dữ liệu cấu hình mới |
| 5 | Check-in, invoice ROOM, bắt đầu dịch vụ thật | Hai thiết bị thấy check-in; phòng bẩn/bảo trì bị chặn; invoice tạo đúng một lần |
| 6 | Hoàn tất dịch vụ và yêu cầu hỗ trợ thật | Capacity, giá chốt và claim race đúng; khách chỉ thấy dữ liệu mình |
| 7 | Ghi nhận tiền, check-out, việc dọn, hoàn tất Admin Android và WebUI nối API | Kịch bản từ booking tới phòng AVAILABLE chạy trên dữ liệu thật |
| 8 | Mất mạng/401/retry, loading/rỗng/lỗi, test cạnh tranh/quyền, CI đầy đủ | Không còn lỗi chặn demo cuối kỳ; APK release candidate cài được |
| 9 | Đóng băng scope, seed demo, hướng dẫn cài/chạy, rehearsal/video | Người ngoài nhóm làm theo README chạy được, không sửa DB bằng tay |

Trong tuần 1–2, Android dùng fake repository khớp [contract](06-api-contract.md) để ưu tiên demo UI; các quyết định nghiệp vụ thật chưa chạy ở client. Từ tuần 3, thay adapter theo từng luồng bằng API thật và xóa fake response khỏi **bản demo cuối kỳ**. Không nhầm demo UI tuần 2 với tính năng đã hoàn tất.

## Phân công để giảm conflict

Chia theo **owner của thư mục**: **TV1–TV5 đều làm Android**, lần lượt nền/auth, booking, services, staff, requests + Admin mobile. **TV6 làm toàn bộ NestJS server và Waku Admin WebUI**. Tuần 1–2, TV6 dựng WebUI tương tác bằng fixture và chốt API contract cùng nhóm; từ tuần 3 mới triển khai NestJS, schema/migration và nối WebUI vào API. TV1 tích hợp các file Android dùng chung, TV6 tích hợp server. Chi tiết trách nhiệm ở [quy trình GitHub](15-github-workflow.md).

| Khu vực thường conflict | Quy tắc |
|---|---|
| `android/app` navigation, Gradle/version catalog | Một owner tích hợp; feature gửi screen API và route đề xuất; PR tích hợp nhỏ riêng |
| `android/core` DTO/HTTP/session và `AppDatabase` | Đổi cùng API contract; owner nền cập nhật DTO/đăng ký entity; entity/DAO trong `core/database/<feature>` do owner feature sửa |
| Prisma schema/migration | Một owner schema; mỗi thay đổi có migration riêng, không sửa migration đã merge |
| Nest `AppModule`, Prisma schema/migration, seed | TV6 là owner duy nhất; mọi thay đổi contract cần báo TV1–TV5 trước khi đổi DTO |
| Admin trên Android và WebUI | TV5 sở hữu `feature/admin`, TV6 sở hữu `admin-web`; dùng cùng API/fixture, không chia sẻ file giao diện |

Task nên là **lát cắt nhỏ** trong một feature, ví dụ “Android hiển thị lỗi `ROOM_UNAVAILABLE`” hoặc “server chống đặt trùng”. Mỗi PR tập trung một luồng, nhắm tối đa 1–2 ngày làm, có ảnh màn hình hoặc ví dụ request/response và ghi rõ cách thử. Branch tách từ nhánh tích hợp mới nhất; tác giả cập nhật trước khi mở PR và nhờ một người khác review. Không commit file local như `.env`, DB, APK hay output build. Thay đổi endpoint/enum cần sửa [contract](06-api-contract.md), DTO và fixture trong cùng PR, báo các owner đang phụ thuộc.

## Kiểm thử vừa đủ nhưng đúng chỗ

- Server: test quy tắc đặt trùng phòng, capacity dịch vụ, check-in/out, phân quyền chủ sở hữu, request tranh nhận việc, gửi lặp idempotency key.
- Android: test ViewModel cho success/error/loading của booking và ít nhất một màn nhân viên; kiểm tra thủ công trên emulator hoặc thiết bị thật cho điều hướng, xoay màn hình và mất mạng.
- Admin Android/WebUI: tạo/sửa/vô hiệu hóa một bản ghi trên một giao diện, tải lại trên giao diện kia để xác nhận cùng dữ liệu; kiểm tra build production Waku.
- Trước merge: build phần bị đổi và chạy test liên quan. Trước demo UI tuần 2: chạy script tương tác trên APK không cần server. Trước demo cuối kỳ: chạy toàn bộ kịch bản [nghiệp vụ](02-nghiep-vu.md) với DB seed mới.

## Bàn giao cuối

Repo sản phẩm cần có `README` ghi phiên bản công cụ, cách chạy PostgreSQL/NestJS/Waku, cách cấu hình URL API Android, cách seed, tài khoản demo, cách build/cài APK, ảnh hoặc video kịch bản demo và các giới hạn còn lại. Các tài khoản/mật khẩu demo chỉ dùng môi trường lớp học; không đăng bí mật môi trường thật. Dữ liệu seed phải đủ để trình diễn mà không sửa DB bằng tay.
