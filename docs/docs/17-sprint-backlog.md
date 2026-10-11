# 17 — Sprint Backlog KMP/CMP trong 9 tuần

Kế hoạch gồm **4 sprint × 2 tuần**, rồi **tuần 9 ổn định và bàn giao**. Demo UI tương tác là cuối tuần 2. ID `PB-xx` trỏ tới [Product Backlog](16-product-backlog.md). Mỗi Issue có đúng một owner; việc quá 2 ngày cần tách.

| Thành viên | Trách nhiệm xuyên suốt | Bàn giao chính |
|---|---|---|
| **TV1 — KMP nền/Auth** | App shell, Android Activity, iOS wrapper, navigation, session, Ktor/Room boundary, tích hợp | Build Android/iOS, factory, route và nền test |
| **TV2 — Booking/Hóa đơn khách** | Tìm/đặt/xem/hủy phòng, hóa đơn và cache booking/catalog | Screen/repository/mapper dùng chung |
| **TV3 — Dịch vụ Khách** | Xem slot, đặt/hủy dịch vụ | Screen/repository dùng chung |
| **TV4 — Nhân viên** | Check-in/out, tiền, bảo trì, dịch vụ/yêu cầu/dọn phòng | Luồng staff dùng chung |
| **TV5 — Yêu cầu/Admin** | Yêu cầu khách và Admin mobile | Request/Admin screen/repository dùng chung |
| **TV6 — NestJS + Waku** | API, Prisma/migration/seed, test backend, Admin WebUI | Endpoint/DTO/fixture và WebUI |

## Sprint 1 — Tuần 1–2: nền KMP và demo UI

**Sprint Goal:** Android trình diễn được ba vai trò bằng fixture; iOS chạy cùng `App()` và qua smoke test feature; Waku có list/form mẫu. Chưa coi nghiệp vụ server là hoàn tất.

| Issue | Tuần | Owner | PB | Đầu ra và điều kiện hoàn thành |
|---|---|---|---|---|
| S1-01 Khởi tạo KMP/CMP | W1 | **TV1** | PB-00 | Tám module, version catalog, Android Activity, iOS wrapper; theme mẫu chạy trên emulator và simulator |
| S1-02 App shell và ba role graph | W1 | **TV1** | PB-01,02 | `App()`/Navigation Compose dùng chung; login mẫu, logout, loading/rỗng/lỗi; common test route guard |
| S1-03 UI booking | W1–2 | **TV2** | PB-03 | Tìm/đặt/xem/hủy và hóa đơn mẫu trong `commonMain` |
| S1-04 UI dịch vụ Khách | W1–2 | **TV3** | PB-04 | Xem slot, đặt/hủy trên fixture |
| S1-05 UI staff | W1–2 | **TV4** | PB-06,07 | Check-in, tiền, check-out, bảo trì, dịch vụ và yêu cầu mẫu |
| S1-06 UI yêu cầu/Admin | W1–2 | **TV5** | PB-05,08 | Gửi/theo dõi yêu cầu; Admin list/form đủ năm nhóm dữ liệu |
| S1-07 Contract và fixture | W1 | **TV6** | PB-00 | JSON mẫu/enum thống nhất cho KMP và Waku |
| S1-08 Waku Admin mẫu | W1–2 | **TV6** | PB-08 | Ant Design list/form mẫu; production build được |
| S1-09 Tích hợp demo | W2 | **TV1** | PB-09 | Fake repository sau interface; APK demo; iOS login → home → booking smoke test; không có nút chết |

**Cổng Sprint 1:** APK thử được trên thiết bị khác máy phát triển; iOS app chạy trên simulator từ Xcode; common UI không import Android/UIKit; fixture không nằm trong Screen; nhóm rehearsal script 5–8 phút và nói rõ dữ liệu mô phỏng.

## Sprint 2 — Tuần 3–4: auth, catalog và booking thật

**Sprint Goal:** dựng dữ liệu thật; hoàn thiện Ktor, SecureSessionStore và Room KMP boundary trước khi nối booking.

| Issue | Tuần | Owner | PB | Đầu ra và điều kiện hoàn thành |
|---|---|---|---|---|
| S2-01 NestJS/Prisma/OpenAPI | W3 | **TV6** | PB-10 | DB tạo từ đầu; migration/seed/health/OpenAPI chạy lặp lại |
| S2-02 Auth API/RBAC | W3 | **TV6** | PB-11 | Register GUEST, login ba role, 403 sai quyền/chủ sở hữu |
| S2-03 Ktor và phiên an toàn | W3 | **TV1** | PB-11 | Auth plugin; Keystore/Keychain; logout/401 xóa token/cache; test boundary |
| S2-04 Room KMP nền | W3–4 | **TV1** | PB-14 | Schema/DAO chung; bundled driver; builder Android/iOS; CRUD/restart smoke test |
| S2-05 Catalog/Admin API lõi | W3–4 | **TV6** | PB-12 | Room type/room/service GET/POST/PATCH và validation/409 |
| S2-06 Waku catalog thật | W4 | **TV6** | PB-19 | Form gọi API, sửa giá rồi GET thấy giá mới |
| S2-07 Admin mobile catalog thật | W4 | **TV5** | PB-19 | KMP form gọi `/admin/*`, hiện 400/409, refresh thấy thay đổi Waku |
| S2-08 Booking API và race test | W4 | **TV6** | PB-13 | Tìm/đặt/xem/hủy; hai POST trùng chỉ một thành công |
| S2-09 Booking KMP nối API/cache | W4 | **TV2** | PB-13,14 | Màn cũ dùng Ktor/Room, xử lý 409, đọc lại sau restart |
| S2-10 Chuẩn bị repository dịch vụ | W4 | **TV3** | PB-16 | Interface/DTO/state theo contract; fake adapter còn hoạt động |
| S2-11 Chuẩn bị repository staff | W4 | **TV4** | PB-15,18 | Interface và state lỗi check-in/invoice/payment/check-out |
| S2-12 Chuẩn bị repository yêu cầu | W4 | **TV5** | PB-17 | Interface gửi/hủy/claim/complete/history |

**Cổng Sprint 2:** chứng minh `409 ROOM_UNAVAILABLE`; booking còn sau restart trên Android và iOS; mobile sửa catalog rồi Waku tải lại thấy dữ liệu mới; cache không ghi dự đoán.

## Sprint 3 — Tuần 5–6: check-in, dịch vụ và yêu cầu

| Issue | Tuần | Owner | PB | Đầu ra và điều kiện hoàn thành |
|---|---|---|---|---|
| S3-01 Server check-in/invoice | W5 | **TV6** | PB-15 | Booking CHECKED_IN, room OCCUPIED, invoice/item ROOM cùng transaction |
| S3-02 Staff check-in KMP | W5 | **TV4** | PB-15 | Check-in thật, lỗi phòng bẩn/bảo trì và reload state |
| S3-03 Hóa đơn khách KMP | W5 | **TV2** | PB-15 | Invoice API + cache, đọc được trên thiết bị khác |
| S3-04 Server dịch vụ/capacity | W5–6 | **TV6** | PB-16 | Đặt/hủy/hoàn thành, giá chốt, invoice item và race test |
| S3-05 Dịch vụ Khách KMP | W5–6 | **TV3** | PB-16 | Đặt/hủy thật; không trừ slot dự đoán |
| S3-06 Server yêu cầu/history | W6 | **TV6** | PB-17 | Ownership, claim race và lịch sử đúng |
| S3-07 Yêu cầu Khách KMP | W6 | **TV5** | PB-17 | Gửi/xem/hủy NEW, tải lại thấy lịch sử |
| S3-08 Hàng đợi staff KMP | W5–6 | **TV4** | PB-16,17 | Hoàn thành dịch vụ; claim/complete yêu cầu; xử lý 409 |
| S3-09 Cache aggregate | W5–6 | **TV1** | PB-14 | Booking/invoice/service/request xem lại được; logout xóa cache |

**Cổng Sprint 3:** Android chạy trọn check-in → dịch vụ/yêu cầu; iOS chạy login, đọc booking/invoice, đặt dịch vụ và gửi yêu cầu; API race test xanh; common tests feature xanh.

## Sprint 4 — Tuần 7–8: check-out, Admin và ổn định

| Issue | Tuần | Owner | PB | Đầu ra và điều kiện hoàn thành |
|---|---|---|---|---|
| S4-01 Server payment/check-out/dọn | W7 | **TV6** | PB-18 | Chặn còn nợ/BOOKED, tạo một việc dọn, DIRTY → AVAILABLE |
| S4-02 Staff hoàn tất vòng đời | W7 | **TV4** | PB-18 | Thu tiền/check-out/dọn thật, không báo success trước response |
| S4-03 Admin slot/staff API + Waku | W7–8 | **TV6** | PB-12,19 | CRUD đủ năm nhóm, validation/409, production build |
| S4-04 Admin mobile hoàn tất | W7–8 | **TV5** | PB-19 | Android/iOS tạo/sửa/vô hiệu hóa; Waku refresh thấy thay đổi |
| S4-05 Retry/401/cache chung | W7 | **TV1** | PB-20 | Stable Idempotency-Key; timeout không success; 401 xóa phiên/cache |
| S4-06 Ổn định booking/invoice | W7–8 | **TV2** | PB-20,21 | Timeout/409/loading/rỗng/lỗi và common tests |
| S4-07 Ổn định dịch vụ | W7–8 | **TV3** | PB-20,21 | Retry không trừ slot dự đoán; common tests |
| S4-08 Ổn định staff | W7–8 | **TV4** | PB-20,21 | Mutation timeout an toàn; thử APK trọn luồng |
| S4-09 Ổn định request/Admin | W7–8 | **TV5** | PB-20,21 | Form giữ dữ liệu khi 400/409; kiểm tra chéo Waku |
| S4-10 Test API nghiệp vụ/quyền | W8 | **TV6** | PB-21 | Race, ownership, idempotency và checkout test xanh |
| S4-11 Release candidate mobile | W8 | **TV1** | PB-22 | APK cài được; iOS simulator/archive build; README API URL rõ |

**Cổng Sprint 4:** seed mới → Admin cấu hình → Khách đặt → Staff check-in → dịch vụ/yêu cầu → thanh toán/check-out/dọn. Android chạy toàn bộ; iOS chạy ít nhất hành trình Khách đầy đủ và các màn Staff/Admin smoke test. Không sửa DB bằng tay hoặc dùng fake response.

## Tuần 9 — Ổn định và bàn giao

| Owner | Bàn giao |
|---|---|
| **TV1** | APK, iOS build/simulator instructions, cấu hình API URL, README mobile và log smoke test |
| **TV2** | Checklist booking/invoice, lỗi 409 và dữ liệu sau restart trên hai nền tảng |
| **TV3** | Checklist slot, đặt/hủy dịch vụ và invoice item sau refresh |
| **TV4** | Checklist check-in, công việc, tiền, check-out, dọn và room state |
| **TV5** | Checklist request và Admin mobile ↔ Waku |
| **TV6** | Seed/README NestJS + Waku, API tests, WebUI build và tài khoản demo |

Không nhận feature mới. Một người ngoài nhóm làm theo README trên máy sạch; cả nhóm rehearsal và chuẩn bị video dự phòng. Hoàn thành khi PB-22 đạt tiêu chí và có tag bản nộp.

## Nhịp làm việc

- Planning: Issue có một assignee, tiêu chí chấp nhận và nền tảng cần kiểm tra.
- Daily 10 phút: báo đầu ra, phụ thuộc contract/DTO và lỗi build Android/iOS đang chặn.
- PR common code: chạy common test + Android build; PR chạm `iosMain`, dependency, Room hoặc Ktor phải kèm iOS build/smoke test.
- Review mỗi tuần: TV1 ghép hai app, TV6 trình diễn API/WebUI; owner feature demo state và lỗi phần mình.
- Đổi phạm vi: cập nhật [Product Backlog](16-product-backlog.md) và [API contract](06-api-contract.md); không thêm feature làm trễ đường găng.
