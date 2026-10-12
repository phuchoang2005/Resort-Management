# 17 — Sprint Backlog Android trong 9 tuần

Kế hoạch gồm 4 sprint × 2 tuần và tuần 9 ổn định/bàn giao. ID `PB-xx` trỏ tới [Product Backlog](16-product-backlog.md). Mỗi Issue có một owner; việc quá hai ngày phải tách.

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

## Sprint 2 — Tuần 3–4: auth, catalog và booking thật

| Issue | Owner | PB | Đầu ra |
|---|---|---|---|
| S2-01 NestJS/Prisma/OpenAPI | TV6 | PB-10 | DB từ migration/seed; health/OpenAPI |
| S2-02 Auth API/RBAC | TV6 | PB-11 | Login ba role, ownership và 403 |
| S2-03 Ktor/Keystore/session | TV1 | PB-11 | Bearer auth; logout/401 xóa token/cache |
| S2-04 Room nền | TV1 | PB-14 | Schema/DAO, migration test và clear session |
| S2-05 Catalog/Admin API + Waku | TV6 | PB-12,19 | CRUD, validation/409 và form thật |
| S2-06 Admin Android thật | TV5 | PB-19 | Form `/admin/*`, hiện 400/409 và refresh |
| S2-07 Booking API/race test | TV6 | PB-13 | Tìm/đặt/xem/hủy; race chỉ một thành công |
| S2-08 Booking Android | TV2 | PB-13,14 | Ktor/Room, xử lý 409 và đọc sau restart |

**Cổng:** chứng minh `409 ROOM_UNAVAILABLE`; booking còn sau restart; Android sửa catalog rồi Waku tải lại thấy dữ liệu mới.

## Sprint 3 — Tuần 5–6: check-in, dịch vụ và yêu cầu

| Issue | Owner | PB | Đầu ra |
|---|---|---|---|
| S3-01 Check-in/invoice server | TV6 | PB-15 | Transaction booking/room/invoice |
| S3-02 Staff check-in Android | TV4 | PB-15 | Check-in thật và xử lý trạng thái phòng |
| S3-03 Hóa đơn khách Android | TV2 | PB-15 | API + cache, đọc lại được |
| S3-04 Service API/capacity | TV6 | PB-16 | Đặt/hủy/hoàn thành, giá chốt và race test |
| S3-05 Dịch vụ Android | TV3 | PB-16 | Đặt/hủy thật; không trừ slot dự đoán |
| S3-06 Request API/history | TV6 | PB-17 | Ownership, claim race và lịch sử |
| S3-07 Request Android | TV5 | PB-17 | Gửi/xem/hủy và tải lịch sử |
| S3-08 Hàng đợi staff | TV4 | PB-16,17 | Complete/claim và xử lý 409 |

**Cổng:** APK chạy trọn check-in → dịch vụ/yêu cầu; API race test và unit test feature xanh.

## Sprint 4 — Tuần 7–8: check-out, Admin và ổn định

| Issue | Owner | PB | Đầu ra |
|---|---|---|---|
| S4-01 Payment/check-out/dọn server | TV6 | PB-18 | Chặn còn nợ, tạo một việc dọn, DIRTY → AVAILABLE |
| S4-02 Staff hoàn tất vòng đời | TV4 | PB-18 | Thu tiền/check-out/dọn thật |
| S4-03 Admin slot/staff + Waku | TV6 | PB-12,19 | CRUD đủ năm nhóm và production build |
| S4-04 Admin Android hoàn tất | TV5 | PB-19 | Tạo/sửa/vô hiệu hóa; Waku refresh thấy |
| S4-05 Retry/401/cache | TV1 | PB-20 | Stable key, timeout an toàn và xóa phiên |
| S4-06 Ổn định feature | TV2–TV5 | PB-20,21 | Loading/rỗng/lỗi, 409 và test liên quan |
| S4-07 Test API | TV6 | PB-21 | Race, ownership, idempotency và checkout |
| S4-08 Release candidate | TV1 | PB-22 | APK cài được và README URL API rõ |

**Cổng:** seed mới → Admin cấu hình → Khách đặt → Staff check-in → dịch vụ/yêu cầu → thanh toán/check-out/dọn. Android chạy toàn bộ; Waku và API build/test xanh.

## Tuần 9 — Ổn định và bàn giao

Không nhận feature mới. TV1 bàn giao APK và hướng dẫn Android; TV2–TV5 bàn giao checklist feature; TV6 bàn giao seed, README NestJS/Waku, API test và WebUI build. Một người ngoài nhóm chạy theo README trên máy sạch; cả nhóm rehearsal và chuẩn bị video dự phòng.

## Nhịp làm việc

- Daily 10 phút: đầu ra, phụ thuộc contract và blocker.
- PR Android: unit test + debug build; Compose có ảnh/video; Room có migration test.
- Review tuần: TV1 ghép APK, TV6 trình diễn API/WebUI, owner feature trình diễn state và lỗi.
- Đổi phạm vi: cập nhật backlog và contract trước khi code.
