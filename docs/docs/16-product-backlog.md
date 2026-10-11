# 16 — Product Backlog cho MVP 9 tuần

**Mốc 1: cuối tuần 2 demo UI tương tác.** Android là bản trình chiếu chính; iOS phải chạy cùng `App()` và qua luồng smoke test bằng fixture. Waku Admin WebUI có danh sách/form cơ bản. Đây là **prototype tương tác**, chưa phải chức năng nghiệp vụ hoàn tất. **Mốc 2: cuối tuần 9** là MVP dùng NestJS/PostgreSQL làm nguồn dữ liệu chính, Room KMP chỉ làm cache đọc. [Sprint Backlog](17-sprint-backlog.md) phân rã PBI cho **5 người KMP/CMP và 1 người NestJS/WebUI**.

## Cách đọc và quy tắc ưu tiên

`D2` = bắt buộc trước demo cuối tuần 2; `F9` = bắt buộc trước bàn giao cuối tuần 9. `S/M/L` là kích thước tương đối. Nếu thiếu thời gian, giảm trang trí/bộ lọc phụ trước; không bỏ kiểm tra quyền, chống đặt trùng, hóa đơn, check-out hoặc cổng build iOS.

## Trách nhiệm sản phẩm

| Thành viên | Phạm vi chính | Đầu ra demo UI | Đầu ra MVP |
|---|---|---|---|
| **TV1 — KMP nền/Auth** | `composeApp`, `iosApp`, `feature/auth`, `core/network/session`, tích hợp Room/Gradle | Android/iOS cùng mở app, điều hướng 3 vai trò, login mẫu, fake repository và common test | Auth/401/logout, Ktor, SecureSessionStore, Room KMP, retry, APK và iOS build |
| **TV2 — KMP Booking/Hóa đơn khách** | Tìm/đặt/xem/hủy phòng, hóa đơn khách, cache booking/catalog | Hành trình booking/hóa đơn mẫu dùng chung | Booking API, lỗi 409, hóa đơn/cache và ViewModel test |
| **TV3 — KMP Dịch vụ Khách** | Xem slot, đặt/hủy dịch vụ | Hành trình dịch vụ mẫu dùng chung | Service API, capacity/giá/trạng thái và test |
| **TV4 — KMP Nhân viên** | Check-in/out, thanh toán, bảo trì, dịch vụ/yêu cầu nhân viên | Luồng vận hành trên fixture | Staff API, toàn bộ vòng đời lưu trú và test |
| **TV5 — KMP Yêu cầu/Admin** | Yêu cầu khách và `feature/admin` mobile | Request và Admin list/form mẫu | Request API và Admin CRUD mobile dùng `/admin/*` |
| **TV6 — NestJS + Waku** | `server/`, `admin-web/`, contract, Prisma/seed | Contract/fixture và Waku list/form mẫu | Toàn bộ API, migration/seed/test và Waku gọi API thật |

TV6 cung cấp endpoint/DTO và quy tắc server; owner KMP gọi endpoint, hiển thị state/lỗi và kiểm tra common logic cùng hai platform. TV1 chỉ sửa file tích hợp chung khi nhận route/DTO từ TV2–TV5. Một PBI có thể tách thành nhiều Issue, nhưng mỗi Issue chỉ có một owner và một đầu ra kiểm tra được.

| ID | Mốc / cỡ | Product Backlog Item | Tiêu chí chấp nhận ngắn | Người phụ trách theo đầu ra | Phụ thuộc |
|---|---|---|---|---|---|
| PB-00 | D2 / M | Nền dự án KMP/CMP | Tám module KMP, Android Activity, iOS wrapper, version catalog, common test và tài liệu build; app Hello/Theme chạy trên emulator và simulator | **TV1:** repo/module/build; **TV6:** contract/fixture | — |
| PB-01 | D2 / M | App shell dùng chung | Theme, Navigation Compose, graph Khách/Nhân viên/Admin, loading/rỗng/lỗi; Android/iOS cùng gọi `App()` | **TV1** | PB-00 |
| PB-02 | D2 / S | UI đăng ký/đăng nhập | Form validate cơ bản; GUEST/STAFF/ADMIN mẫu vào đúng graph; logout xóa state | **TV1** | PB-01 |
| PB-03 | D2 / L | UI booking | Chọn ngày/số khách → phòng/giá mẫu → đặt → xem → hủy; state nhất quán | **TV2** | PB-01 |
| PB-04 | D2 / M | UI dịch vụ khách | Booking CHECKED_IN mẫu xem slot, đặt/hủy; số chỗ và trạng thái đổi trên màn | **TV3** | PB-01 |
| PB-05 | D2 / M | UI yêu cầu và hóa đơn khách | Gửi yêu cầu, xem tiến độ; xem hóa đơn phòng/dịch vụ và tổng tiền mẫu | **TV5:** request; **TV2:** invoice | PB-01 |
| PB-06 | D2 / L | UI lễ tân nhân viên | Tìm booking, check-in, hóa đơn, thanh toán, check-out; mỗi CTA có phản hồi | **TV4** | PB-01 |
| PB-07 | D2 / M | UI công việc nhân viên | Hoàn thành dịch vụ; nhận/hoàn thành yêu cầu; AVAILABLE ↔ MAINTENANCE trên fixture | **TV4** | PB-01 |
| PB-08 | D2 / L | Admin mobile và WebUI mẫu | Mobile Android/iOS và Waku có list/form loại phòng, phòng, dịch vụ, slot, nhân viên | **TV5:** mobile; **TV6:** Waku | PB-01 |
| PB-09 | D2 / M | Gói demo UI hai nền tảng | Fixture sau repository; Android chạy script 5–8 phút; iOS smoke test cùng graph/feature; WebUI build; không có nút chết | **TV1–TV6 theo vùng** | PB-02…08 |
| PB-10 | F9 / L | Nền NestJS/PostgreSQL | Server, Prisma migration/seed, OpenAPI, health endpoint và module nghiệp vụ | **TV6** | PB-00 |
| PB-11 | F9 / M | Xác thực/phân quyền thật | Register/login, RBAC/ownership; Ktor auth; Keystore/Keychain; logout/401 xóa token/cache | **TV6:** API; **TV1:** KMP | PB-10, PB-02 |
| PB-12 | F9 / M | Catalog và Admin API | Admin mobile/WebUI CRUD cùng endpoint; giao diện còn lại refresh thấy thay đổi | **TV6:** API/Waku; **TV5:** mobile | PB-10, PB-08 |
| PB-13 | F9 / L | Đặt phòng thật | Tìm/đặt/xem/hủy; giá chốt; hai request trùng chỉ một thành công; client xử lý 409 | **TV6:** API; **TV2:** KMP | PB-11, PB-12, PB-03 |
| PB-14 | F9 / M | Room KMP cache | Entity/DAO/schema chung; builder Android/iOS; chỉ upsert response server; đổi tài khoản xóa cache | **TV1:** nền DB; **TV2:** mapper | PB-11, PB-13 |
| PB-15 | F9 / M | Check-in và hóa đơn | Transaction đổi OCCUPIED/tạo invoice một lần; staff/guest đọc được trên client | **TV6:** API; **TV4/TV2:** KMP | PB-13, PB-06 |
| PB-16 | F9 / L | Dịch vụ thật | Giữ capacity/giá, đặt/hủy/hoàn thành và invoice item đúng | **TV6:** API; **TV3/TV4:** KMP | PB-15, PB-12, PB-04 |
| PB-17 | F9 / L | Yêu cầu hỗ trợ thật | Khách gửi/xem/hủy; staff claim/complete; lịch sử và claim race đúng | **TV6:** API; **TV5/TV4:** KMP | PB-15, PB-05, PB-07 |
| PB-18 | F9 / L | Thanh toán, check-out và dọn | Chặn còn nợ/BOOKED; tạo việc dọn; hoàn tất đưa room AVAILABLE | **TV6:** API; **TV4:** KMP | PB-15…17, PB-06 |
| PB-19 | F9 / M | Admin mobile và WebUI thật | Form gọi cùng API, hiện validation/conflict; sửa một nơi, tải lại nơi kia thấy thay đổi | **TV6:** Waku; **TV5:** KMP | PB-12, PB-08 |
| PB-20 | F9 / M | Mạng yếu, retry và lỗi UI | Timeout không tạo success; giữ Idempotency-Key; 401 xóa phiên/cache; đủ loading/rỗng/lỗi/Retry | **TV1–TV5 theo vùng** | PB-11…18 |
| PB-21 | F9 / L | Test và ma trận nền tảng | API test nghiệp vụ/quyền; common test ViewModel/repository; Android UI check; iOS launch/Ktor/Room/navigation smoke test | **TV1–TV6 theo vùng** | PB-13…20 |
| PB-22 | F9 / M | Bàn giao | Seed/README máy mới, APK release candidate, iOS simulator/archive build, rehearsal trọn luồng, video dự phòng | **TV1:** mobile; **TV2–TV5:** checklist; **TV6:** server/WebUI | PB-18…21 |

## Hai Definition of Done

**Qua cổng demo UI (PB-00…09):** Android có đủ ba vai trò và chạy không cần NestJS; iOS khởi động cùng app, điều hướng và chạy ít nhất login → home → một màn feature; dữ liệu mẫu nằm sau repository; mọi CTA trong script có phản hồi; Waku có list/form mẫu. Nhóm nói rõ đây là dữ liệu mô phỏng.

**Hoàn tất MVP (PB-10…22):** Android/iOS → NestJS → PostgreSQL → GET lại kết quả; server kiểm tra quyền/trạng thái/transaction; Room KMP chỉ nhận dữ liệu đã xác nhận; common test và ma trận smoke test xanh; không dùng fake repository trong bản bàn giao.

## Đường găng và cắt phạm vi

`PB-00 → PB-01 → PB-03/04/05/06/07/08 → PB-09` quyết định demo tuần 2. `PB-10 → PB-11/12 → PB-13 → PB-15 → PB-16/17 → PB-18 → PB-22` quyết định MVP. Khi trễ, cắt trang trí và luồng phụ; không cắt platform build, tính đúng server hoặc thay bằng dữ liệu giả trong bản cuối.
