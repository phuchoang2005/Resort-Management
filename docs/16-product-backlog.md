# 16 — Product Backlog cho MVP 9 tuần

**D2** là baseline demo UI đã xong ở Sprint 1; **F9** là bắt buộc cho bản bàn giao tuần 9. Android là ứng dụng mobile duy nhất. Backend NestJS/PostgreSQL và Admin WebUI Waku vẫn nằm trong sản phẩm. Các PB-23–27 là phạm vi thêm sau khi rà soát mã, được chia trong [Sprint Backlog](17-sprint-backlog.md).

## Trách nhiệm sản phẩm

| Owner | Android | Backend/WebUI |
|---|---|---|
| TV1 | Nền app, auth, navigation, Ktor, Room, session | Phối hợp contract |
| TV2 | Booking và hóa đơn khách | Phối hợp booking DTO |
| TV3 | Dịch vụ khách | Phối hợp service DTO |
| TV4 | Các luồng nhân viên | Phối hợp staff DTO |
| TV5 | Yêu cầu, tin nhắn khách và Admin Android | API hội thoại, phối hợp Admin/request DTO |
| TV6 | Fixture và review contract | NestJS nền, Prisma, seed, API test và Waku; review endpoint do owner feature triển khai |

## Backlog

| ID | Mốc/cỡ | Hạng mục | Tiêu chí chấp nhận ngắn | Owner |
|---|---|---|---|---|
| PB-00 | D2/M | Nền dự án Android | Module, version catalog, Activity, theme, unit test; app chạy emulator | TV1 |
| PB-01 | D2/M | App shell | Navigation Khách/Nhân viên/Admin; loading/rỗng/lỗi; route guard | TV1 |
| PB-02 | D2/S | UI auth | Validate form; ba role mẫu vào đúng graph; logout xóa state | TV1 |
| PB-03 | D2/L | UI booking | Tìm → đặt → xem → hủy và hóa đơn trên fixture | TV2 |
| PB-04 | D2/M | UI dịch vụ khách | Xem slot, đặt/hủy và cập nhật trạng thái trên fixture | TV3 |
| PB-05 | D2/M | UI yêu cầu/hóa đơn | Gửi yêu cầu, xem tiến độ và tổng tiền mẫu | TV5 + TV2 |
| PB-06 | D2/L | UI lễ tân | Check-in, thanh toán, check-out và phản hồi cho mọi CTA | TV4 |
| PB-07 | D2/M | UI công việc nhân viên | Dịch vụ, yêu cầu và bảo trì trên fixture | TV4 |
| PB-08 | D2/L | Admin Android và Waku mẫu | List/form loại phòng, phòng, dịch vụ, slot, nhân viên | TV5 + TV6 |
| PB-09 | D2/M | Gói demo UI | APK và Waku chạy script 5–8 phút; fixture sau repository; không có nút chết | Cả nhóm |
| PB-10 | F9/L | Nền NestJS/PostgreSQL | Migration/seed/OpenAPI/health và module nghiệp vụ | TV6 |
| PB-11 | F9/M | Auth/RBAC thật | Register/login, ownership; Ktor auth; Keystore; logout/401 xóa phiên/cache | TV6 + TV1 |
| PB-12 | F9/M | Catalog/Admin API | Android/Waku CRUD cùng endpoint; refresh thấy thay đổi | TV6 + TV5 |
| PB-13 | F9/L | Booking thật | Giá chốt; race chỉ một thành công; Android xử lý 409 | TV6 + TV2 |
| PB-14 | F9/M | Room cache | Entity/DAO/schema; chỉ upsert response; đổi tài khoản xóa cache | TV1 + TV2 |
| PB-15 | F9/M | Check-in và hóa đơn | Transaction OCCUPIED/invoice; staff và guest đọc được | TV6 + TV4 + TV2 |
| PB-16 | F9/L | Dịch vụ thật | Capacity/giá, đặt/hủy/hoàn thành và invoice item đúng; hỗ trợ số người/ghi chú | TV3 + TV4; TV6 review |
| PB-17 | F9/L | Yêu cầu thật | Ownership, claim race, history, mô tả tự do và các chuyển trạng thái đúng | TV5 + TV4; TV6 review |
| PB-18 | F9/L | Thanh toán/check-out/dọn | Chặn còn nợ/BOOKED; một việc dọn; phòng trở lại AVAILABLE | TV6 + TV4 |
| PB-19 | F9/M | Admin thật | Android/Waku hiện validation/409; sửa một nơi, nơi kia tải lại thấy | TV6 + TV5 |
| PB-20 | F9/M | Mạng yếu và lỗi UI | Timeout không tạo success; giữ idempotency key; đủ state/Retry | TV1–TV5 |
| PB-21 | F9/L | Test | API test; Android unit/Room/Compose UI test; WebUI production build | Cả nhóm |
| PB-22 | F9/M | Bàn giao | Seed/README máy mới, APK release candidate, Waku build, rehearsal/video | Cả nhóm |
| PB-23 | F9/M | Refactor routing/session | Bootstrap, ba role graph, route feature thật, back/deep link guard, bỏ singleton demo runtime | TV1 |
| PB-24 | F9/L | Nhắn tức thì và push (US-R01) | Khách–STAFF, STAFF–STAFF, ADMIN–STAFF. Tin tự hiện, push nội bộ mở đúng hội thoại, lịch sử và media còn sau restart, reconnect và retry không trùng | TV5 + TV4, TV1 tích hợp, TV6 phụ trách push server |
| PB-25 | F9/M | Xe đưa đón | Request `TRANSFER` có điểm đón/đến, giờ, số người, chi tiết tự do; staff nhận/hoàn thành/từ chối | TV5 + TV4; TV6 review |
| PB-26 | F9/S | Địa điểm và chỉ đường | Seed + `GET /resort/places`; danh mục/chi tiết; ACTION_VIEW `geo:` và fallback không có app | TV1; TV6 review |
| PB-27 | F9/L | Dịch vụ tùy chỉnh | Preset có `specialInstructions`; dịch vụ riêng có yêu cầu → một phương án → khách chấp nhận → lượt/hóa đơn, idempotency | TV3 + TV4; TV6 review |

## Hai Definition of Done

**Qua cổng demo UI:** APK có đủ ba vai trò và chạy không cần NestJS; dữ liệu mẫu nằm sau repository; Waku có list/form mẫu; mọi CTA trong script có phản hồi.

**Hoàn tất MVP:** Android/Waku → NestJS → PostgreSQL → đọc lại kết quả; server kiểm tra quyền/trạng thái/transaction; Room chỉ nhận dữ liệu đã xác nhận; test xanh và bản bàn giao không dùng fake repository.

## Đường găng và cắt phạm vi

Sprint 1 (`PB-00 → PB-09`) là baseline đã hoàn thành. Đường găng còn lại: `PB-23 → PB-11/10 → PB-13/14 → PB-15 → PB-16/17/24/25 → PB-18/27 → PB-22`; `PB-26` phụ thuộc catalog địa điểm và có thể làm song song. Nếu trễ, cắt trang trí, bộ lọc phụ và form Admin nâng cao trước; giữ hành trình cốt lõi và tiêu chí an toàn của dịch vụ tùy chỉnh. Không thay dữ liệu thật bằng fixture trong bản cuối.
