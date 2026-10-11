# 15 — Cách làm việc trên GitHub cho nhóm 6 người

Nhóm có **5 thành viên KMP/CMP (TV1–TV5)** và **1 thành viên NestJS + Admin WebUI (TV6)**. Mỗi phần việc đi theo **Issue → branch ngắn → Pull Request → review → merge** để giảm xung đột. [Sprint Backlog](17-sprint-backlog.md) dùng các vai trò dưới đây để giao việc.

## 1. Vai trò và ownership

| Người                       | Tuần 1–2: demo UI                                                          | Từ tuần 3: chức năng thật                                          | Vùng code chính                                                                |
| --------------------------- | -------------------------------------------------------------------------- | ------------------------------------------------------------------ | ------------------------------------------------------------------------------ |
| TV1 — KMP integrator/auth   | App shell, Android Activity, iOS wrapper, ba graph và fake repository      | Auth/session, Ktor/Room boundary, navigation, build hai nền tảng   | `composeApp`, `iosApp`, `feature/auth`, `core/network`, `core/session`, Gradle |
| TV2 — KMP booking           | UI dùng chung tìm/đặt/xem/hủy phòng, hóa đơn khách                         | Booking, catalog đọc và hóa đơn khách                              | `feature/booking`, cache booking/catalog                                       |
| TV3 — KMP services          | UI dùng chung xem slot, đặt/hủy dịch vụ của khách                          | Service phía khách, giá và trạng thái lượt dịch vụ                 | `feature/services`, cache services                                             |
| TV4 — KMP staff             | UI dùng chung check-in/out, thanh toán, bảo trì, dịch vụ và việc nhân viên | Toàn bộ luồng vận hành staff                                       | `feature/staff`                                                                |
| TV5 — KMP requests/admin    | UI yêu cầu khách và Admin mobile                                           | Request và toàn bộ màn quản trị Admin mobile                       | `feature/requests`, `feature/admin`, cache requests                            |
| TV6 — Backend + Admin WebUI | Waku/Ant Design mẫu, fixture và chốt API contract cùng nhóm                | Toàn bộ NestJS, Prisma/migration/seed, test server và Waku nối API | `server/`, `admin-web/`                                                        |

Tên TV1–TV6 là vai trò, thay bằng tên thật trên GitHub Project. TV6 là owner duy nhất của schema/migration và server; TV1 là owner các file tích hợp KMP cùng adapter Android/iOS. TV2–TV5 không sửa server để tránh hai người chạm cùng backend nhỏ. Khi TV6 bị chặn, cả nhóm ưu tiên rà contract, fixture và test case. Admin mobile và Waku dùng **cùng** `/admin/*` API.

TV1: Sơn

TV2: Tuấn

TV3: Khoa

TV4: Trung

TV5 - TV6: Phúc

## 2. Issue trước khi code

Tạo Issue từ [Product Backlog](16-product-backlog.md). Một Issue nên đủ nhỏ để một người hoàn thành trong khoảng 1–2 ngày; tách khi có nhiều tiêu chí độc lập. Tiêu đề ví dụ: `[KMP][Admin] Form sửa giá loại phòng`, `[KMP][iOS] Database builder`, `[NestJS][Booking] Chặn đặt trùng`, `[Waku][Admin] Danh sách dịch vụ`.

```text
Backlog: PB-xx | Sprint: Sx | Owner: TVx
Mục tiêu người dùng: ...
Phạm vi file/module: ...
Tiêu chí chấp nhận: 1) ... 2) ...
Phụ thuộc: #... / không có
Cách kiểm tra: ...
```

Dùng nhãn `area:kmp`, `platform:android`, `platform:ios`, `area:server`, `area:admin-web`, `area:docs`; `type:feature`, `type:bug`, `type:chore`; `priority:p0`, `priority:p1`; `sprint:s1`…`sprint:s4`. Tạo milestone **UI Demo — cuối tuần 2** và **Final MVP — cuối tuần 9**. Issue vào sprint khi có owner, tiêu chí chấp nhận và phụ thuộc rõ.

## 3. Branch và commit

Tạo branch ngắn từ nhánh tích hợp mới nhất cho từng Issue:

```text
ui/123-admin-mobile
feat/124-booking-api
fix/125-room-conflict
docs/126-api-contract
chore/127-ci
```

Tiền tố: `ui/`, `feat/`, `fix/`, `docs/`, `test/`, `chore/`; số là Issue GitHub. Không dùng một branch cho cả sprint. Chỉ rebase branch của riêng mình; branch chia sẻ thì phối hợp trước khi viết lại lịch sử. Xóa branch sau merge.

Commit nhỏ theo mẫu `type(scope): mô tả hành động`:

```text
feat(admin-kmp): thêm form sửa giá loại phòng
fix(booking-api): chặn hai booking giao ngày
docs(api): chốt response lỗi ROOM_UNAVAILABLE
test(requests): kiểm tra hai nhân viên cùng nhận việc
```

`type`: `feat`, `fix`, `docs`, `refactor`, `test`, `chore`, `build`; `scope` là module/feature. Không commit `.env`, token, database, APK, Xcode DerivedData, file build hoặc SVG sinh từ PlantUML. Thay đổi contract, enum, schema hay navigation chung nên có Issue/PR nhỏ trước các feature phụ thuộc.

## 4. Pull Request và review

Mở Draft PR sớm để owner liên quan xem hướng sửa. Một PR tập trung một Issue, có mô tả ngắn:

```text
Closes #123
Thay đổi: ...
Ảnh/GIF Android/iOS hoặc ví dụ request/response: ...
Đã kiểm tra: common test, Android build và iOS build/smoke test liên quan
Ảnh hưởng API/schema/migration: có/không, link Issue/PR liên quan
Rủi ro/cách thử lại: ...
```

Tác giả tự xem diff và nhờ một người khác review tiêu chí Issue, quyền, trạng thái và file chung. Nhóm nên chờ build/test phần bị đổi chạy được, comment quan trọng được xử lý và hết conflict trước khi merge. Dùng Squash merge để lịch sử gọn. PR đổi DTO/enum phải cập nhật [API contract](06-api-contract.md) và báo owner KMP/WebUI đang dùng trong ngày.

## 5. Giảm conflict khi làm song song

- TV1 tích hợp `AppNavHost`, `AppDatabase`, Gradle, iOS wrapper và DTO chung. Feature xuất `Route`/repository rồi TV1 ghép qua PR nhỏ; không để nhiều PR sửa cùng file tích hợp.
- TV6 tích hợp Prisma schema, migration và Nest `AppModule`; migration đã merge thì tạo migration mới, không sửa lịch sử. Mỗi PR backend ghi rõ seed và contract còn chạy được.
- TV5 sở hữu `feature/admin` và `feature/requests`; TV6 sở hữu `admin-web`. Hai giao diện Admin dùng chung DTO và endpoint, không chia sẻ code UI giữa Kotlin và Waku.
- Trong Sprint 1, Android/iOS và Waku dùng fixture/fake repository cùng shape API. Không đặt dữ liệu mẫu trực tiếp trong `Screen`.
- Khi branch bị conflict, tác giả cập nhật từ nhánh tích hợp, chạy lại phần kiểm tra liên quan và nhờ review lại phần vừa thay đổi.
