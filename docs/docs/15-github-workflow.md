# 15 — Cách làm việc trên GitHub cho nhóm 6 người

Nhóm có 5 thành viên Android và 1 thành viên NestJS + Admin WebUI.

## 1. Vai trò và ownership

| Vai trò                      | Khu vực chính                                                     |
| ---------------------------- | ----------------------------------------------------------------- |
| TV1 — Android nền/Auth       | `app`, navigation, Gradle, Ktor, Room nền, session/Keystore, auth |
| TV2 — Android booking        | Tìm/đặt/xem/hủy phòng, hóa đơn khách và cache catalog/booking     |
| TV3 — Android services       | Danh mục, slot và đặt/hủy dịch vụ của khách                       |
| TV4 — Android staff          | Check-in/out, thanh toán, bảo trì, dịch vụ/yêu cầu nhân viên      |
| TV5 — Android requests/admin | Yêu cầu khách và Admin Android                                    |
| TV6 — Backend/WebUI          | NestJS, Prisma/PostgreSQL, migration/seed, API test và Waku       |

TV1 sở hữu file tích hợp Android; TV6 sở hữu Prisma schema và contract server. Thay đổi DTO/enum cần trao đổi và cập nhật [API contract](06-api-contract.md) trong cùng PR.

Assignment:

- TV1: Sơn

- TV2: Tuấn

- TV3: Khoa

- TV4: Trung

- TV5 - TV6: Phúc

## 2. Issue trước khi code

Tạo Issue từ [Product Backlog](16-product-backlog.md). Mỗi Issue có một owner, đầu ra kiểm tra được, phụ thuộc, ảnh hưởng contract và checklist test. Việc lớn hơn hai ngày phải tách.

Nhãn tối thiểu: `area:android`, `area:server`, `area:web`, `feature:*`, `type:bug`, `type:docs`, `blocked`.

## 3. Branch và commit

Branch ngắn, tạo từ nhánh tích hợp mới nhất:

```text
feat/android-booking-search
feat/server-booking-create
fix/android-session-401
docs/android-architecture
```

Commit theo dạng `type(scope): mô tả`, ví dụ `feat(android-admin): thêm form sửa giá loại phòng`. Không trộn refactor rộng với thay đổi nghiệp vụ trong cùng commit.

## 4. Pull Request và review

PR cần có: Issue liên quan, thay đổi hành vi, cách thử, ảnh/video Android hoặc ví dụ request/response, thay đổi contract/migration và kết quả kiểm tra. Tác giả tự xem diff trước, sau đó nhờ ít nhất một người khác review.

Mọi PR Android chạy unit test và debug build; PR Compose có ảnh/video; PR Room có schema/migration test. PR backend chạy test liên quan; PR Waku chạy production build.

## 5. Giảm conflict khi làm song song

- TV1 ghép `AppNavHost`, `AppDatabase`, Gradle và DTO chung từ contract đã chốt.
- TV6 ghép Prisma schema, migration, seed và Nest module; migration đã merge không bị sửa lại.
- Owner feature tránh sửa file chung trong PR lớn; cung cấp route, repository và wiring đề xuất.
- Tuần 1–2 Android và Waku dùng fixture cùng shape; từ tuần 3 thay adapter theo từng lát cắt.
- Khi đổi endpoint/enum, sửa contract, DTO, fixture và test deserialize trong cùng PR.
