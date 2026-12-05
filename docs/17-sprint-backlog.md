# 17 — Sprint Backlog Android trong 9 tuần

Kế hoạch gồm 4 sprint × 2 tuần và tuần 9 ổn định/bàn giao. ID `PB-xx` trỏ tới [Product Backlog](16-product-backlog.md). Mỗi Issue có một owner chịu trách nhiệm tích hợp; TV6 review mọi migration/API do owner feature viết. Việc quá hai ngày phải tách. **Sprint 1 đã hoàn thành và giữ nguyên làm baseline**, không phân bổ lại hạng mục của Sprint 1. Các dòng Sprint 2–4 là kế hoạch cập nhật sau [rà soát Android](19-android-review-routing.md).

## Sprint 1 — Tuần 1–2: nền Android và demo UI

**Sprint Goal:** APK trình diễn ba vai trò bằng fixture; Waku có list/form mẫu.

| Issue | Owner | PB | Đầu ra |
|---|---|---|---|
| S1-01 Khởi tạo Android | TV1 | PB-00 | Module, version catalog, Activity, theme, unit test |
| S1-02 App shell/auth | TV1 | PB-01,02 | Navigation, login mẫu, logout và route guard |
| S1-03 UI booking | TV2 | PB-03 | Tìm/đặt/xem/hủy và hóa đơn mẫu |
| S1-04 UI dịch vụ | TV3 | PB-04 | Xem slot, đặt/hủy trên fixture |
| S1-05 UI staff | TV4 | PB-06,07 | Check-in, tiền, check-out, bảo trì và hàng đợi |
| S1-06 UI request/Admin | TV5 | PB-05,08 | Request và năm nhóm form Admin |
| S1-07 Contract/fixture/Waku | TV6 | PB-08 | JSON mẫu, enum và Waku list/form |
| S1-08 Tích hợp demo | TV1 | PB-09 | APK demo; fake repository sau interface; không nút chết |

**Cổng:** APK cài trên thiết bị khác máy phát triển; fixture không nằm trong composable; Waku production build được; rehearsal 5–8 phút.

## Sprint 2 — Tuần 3–4: nối route, auth, catalog và booking thật

**Sprint Goal:** Khách đăng nhập thật, tìm/đặt/xem phòng qua API và quay lại được từ mọi màn; Staff/Admin vào đúng graph. Tập trung refactor trước khi thêm màn mới.

| Issue | Owner | PB | Đầu ra |
|---|---|---|---|
| S2-01 Graph và route feature | TV1 | PB-23 | Bootstrap/auth/guest/staff/admin; nối booking/services/requests/staff đã có; Back và tab state |
| S2-02 NestJS/Prisma/OpenAPI | TV6 | PB-10 | DB từ migration/seed; health/OpenAPI; chốt DTO mở rộng trong [06](06-api-contract.md) |
| S2-03 Auth API/RBAC | TV6 | PB-11 | Login ba role, `/auth/me`, ownership và 403 |
| S2-04 Ktor/Keystore/session | TV1 | PB-11,23 | Bearer auth; khôi phục phiên; logout/401 xóa token/cache và back stack |
| S2-05 Room nền | TV1 | PB-14 | Schema/DAO, migration test, cache theo tài khoản |
| S2-06 Catalog/Admin API + Waku | TV6 | PB-12,19 | CRUD lõi, validation/409 và form thật |
| S2-07 Booking API/race test | TV2 | PB-13 | Tìm/đặt/xem/hủy; TV6 review transaction, race chỉ một thành công |
| S2-08 Booking Android | TV2 | PB-13,14 | Booking Ktor/Room, 409, đọc sau restart |
| S2-09 Admin Android wiring | TV5 | PB-19 | Form `/admin/*` thật, validation/409 và tải lại |
| S2-10 Staff route demo | TV4 | PB-23 | Bọc các màn staff đã có thành Route/UiState, nối CTA để graph không có đường chết |

**Cổng:** không còn đường chết trong route lõi; logout/401 không quay lại graph riêng tư; chứng minh `409 ROOM_UNAVAILABLE`; booking còn sau restart; Android sửa catalog rồi Waku tải lại thấy dữ liệu mới.

## Sprint 3 — Tuần 5–6: check-in, tin nhắn tức thì, hỗ trợ và địa điểm

**Sprint Goal:** Sau check-in, khách nhắn trực tiếp cho nhân viên và đặt được dịch vụ, tùy chỉnh ghi chú, gửi hỗ trợ/xe đưa đón; staff nhìn thấy và xử lý từ app. Nhân viên trao đổi với đồng nghiệp hoặc Admin. Cả ba cặp nhận push khi app ở nền. Địa điểm có thể mở bản đồ ngoài app.

| Issue | Owner | PB | Đầu ra |
|---|---|---|---|
| S3-01 Check-in/invoice server | TV6 | PB-15 | Transaction booking/room/invoice; TV2 nối hóa đơn khách |
| S3-02 Staff check-in Android | TV4 | PB-15,23 | Hàng đợi booking, check-in thật, hóa đơn và xử lý trạng thái phòng |
| S3-03 Service API | TV3 | PB-16 | `participants`, `specialInstructions`, capacity/race, hủy staff có lý do; TV6 review |
| S3-04 Dịch vụ Android | TV3 | PB-16 | Dịch vụ theo slot, ghi chú, lịch sử; không trừ slot dự đoán |
| S3-05 Request API/transfer | TV5 | PB-17,25 | Ownership, claim race/history, `TRANSFER`, decline/reason; TV6 review |
| S3-06 Request Android | TV5 | PB-17,25 | Form mô tả tự do, xe đưa đón, tiến độ, lỗi/refresh |
| S3-07 Hàng đợi staff | TV4 | PB-16,17,25 | Complete/claim/decline và xử lý 409; staff thấy ghi chú khách |
| S3-08 Địa điểm + bản đồ | TV1 | PB-26 | TV6 seed/API; TV1 danh mục, route chi tiết, ACTION_VIEW `geo:` và fallback |
| S3-09 Contract dịch vụ riêng | TV6 | PB-27 | Schema/DTO/fixture/trạng thái phương án, test quyền và idempotency trước Sprint 4 |
| S3-10 Hội thoại và lịch sử | TV5 | PB-24 | Tuần 5, API ba cặp, kiểm thành viên, khóa gửi và check-out. TV6 review migration |
| S3-11 Tin tức thì | TV5 | PB-24 | Gateway WsAdapter, socket theo phiên, phát sau commit và tải bù khi reconnect |
| S3-12 Hộp thư Android | TV4 | PB-24 | Ba graph dùng chung màn danh bạ, inbox và thread. Hai thiết bị trao đổi trực tiếp |
| S3-13 Push server | TV6 | PB-24 | ntfy tự host, endpoint bản cài, worker phát push qua mạng resort sau commit và xử lý retry |
| S3-14 Push Android | TV1 | PB-24 | Distributor ntfy Android, channel, quyền thông báo, đổi endpoint, deep link qua cold start và logout |
| S3-15 Media và lịch sử | TV3 | PB-24 | Upload/download có kiểm quyền, volume và metadata, thử khôi phục cùng TV6 |
| S3-16 Media Android | TV4 | PB-24 | Chọn/xem ảnh, video, audio, gửi lại an toàn và cuộn tải trang cũ |

**Cổng:** APK chạy check-in → khách nhắn → nhân viên trả lời → khách thấy tin tự hiện. Kiểm tra tương tự cho STAFF–STAFF và ADMIN–STAFF, đưa app về nền và chạm push để mở đúng hội thoại. Đăng nhập trên máy thứ hai sau khi khởi động lại server để đọc tin cũ và mở tệp. Kiểm tra thêm đặt dịch vụ có ghi chú và hỗ trợ/xe đưa đón; API race test và test quyền xanh; thiếu app bản đồ vẫn xem được địa chỉ. Dịch vụ riêng chỉ bắt đầu khi contract/fixture S3-09 được duyệt.

## Sprint 4 — Tuần 7–8: dịch vụ riêng, check-out và ổn định

**Sprint Goal:** Kết thúc kỳ ở bằng dữ liệu thật và hoàn tất một yêu cầu dịch vụ tùy chỉnh có khách chấp nhận phương án; khóa tính đúng và hành trình đa vai trò.

| Issue | Owner | PB | Đầu ra |
|---|---|---|---|
| S4-01 Payment/check-out/dọn server | TV6 | PB-18 | Chặn còn nợ/lượt chưa xong, tạo một việc dọn, DIRTY → AVAILABLE |
| S4-02 Staff hoàn tất vòng đời | TV4 | PB-18 | Thu tiền/check-out/dọn thật; queue và trạng thái cập nhật |
| S4-03 Dịch vụ riêng API | TV3 | PB-27 | Tạo yêu cầu, một offer/decline/expiry, accept nguyên tử + invoice, idempotency; TV6 review |
| S4-04 Dịch vụ riêng Android | TV3 | PB-27 | Khách gửi yêu cầu, xem giá/giờ, accept/decline; không báo đặt thành công trước response |
| S4-05 Staff xử lý phương án | TV4 | PB-27 | Queue, xác nhận năng lực, nhập giá/giờ/hạn, từ chối có lý do |
| S4-06 Admin hoàn tất | TV5 | PB-19 | Android/Waku đủ năm nhóm, validation/409 và production build; TV6 review |
| S4-07 Retry/401/cache và routing | TV1 | PB-20,23 | Stable key, timeout an toàn, deep link guard, xóa phiên và test Back |
| S4-08 Kiểm thử tích hợp | TV2 | PB-21 | TV2 điều phối test race, ownership, invoice, retry, reconnect, khôi phục DB và media, push sau đổi tài khoản, lịch sử sau check-out, nhiều user và smoke test Android; các owner sửa lỗi |
| S4-09 Release candidate | TV1 | PB-22 | APK cài được, README URL API/seed và kịch bản demo rõ |

**Cổng:** seed mới → Admin cấu hình → Khách đặt → Staff check-in → tin nhắn tức thì/xe đưa đón/yêu cầu tùy chỉnh → khách duyệt phương án → thanh toán/check-out/dọn. Android chạy toàn bộ; Waku và API build/test xanh. Nếu không qua cổng, tuần 9 sửa lỗi và tài liệu, không lén thay bằng fixture.

## Tuần 9 — Ổn định và bàn giao

Không nhận feature mới. TV1 bàn giao APK và hướng dẫn Android; TV2–TV5 bàn giao checklist feature; TV6 bàn giao seed, README NestJS/Waku, API test và WebUI build. Một người ngoài nhóm chạy theo README trên máy sạch; cả nhóm rehearsal và chuẩn bị video dự phòng. Demo phải nói rõ yêu cầu xe là điều phối và báo giá dịch vụ riêng cần khách chấp nhận; không trình bày chúng như đặt chỗ tức thì.

## Nhịp làm việc

- Daily 10 phút: đầu ra, phụ thuộc contract và blocker.
- PR Android: unit test + debug build; Compose có ảnh/video; Room có migration test.
- Review tuần: TV1 ghép APK, TV6 trình diễn API/WebUI, owner feature trình diễn state và lỗi.
- Đổi phạm vi: cập nhật backlog và contract trước khi code.
