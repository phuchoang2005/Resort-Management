# 03 — Kiến trúc Android: đơn giản để làm song song

## Stack chốt cho bản đầu

Kotlin, Jetpack Compose + Material 3, Navigation Compose, ViewModel, Coroutines/StateFlow, Retrofit + JSON converter, OkHttp, **Room/SQLite cho cache đọc** và DataStore cho phiên đăng nhập. Chỉ thêm thư viện khi một màn hình MVP cần thật. Dùng Gradle version catalog và khóa phiên bản trong repo; chọn phiên bản tương thích qua một spike build ở tuần 1, sau đó tránh nâng cấp giữa kỳ. Hướng chọn UI/data layer này theo [hướng dẫn kiến trúc Android](https://developer.android.com/topic/architecture/recommendations).

Không cần WorkManager, Paging, Hilt, MVI framework hay một lớp use-case cho từng nút. Các màn hình đọc cache nếu đã có, rồi tải API khi mở/có nút tải lại; khi mất mạng hiển thị dữ liệu cũ với thời điểm tải và lỗi cùng hành động thử lại. Room **không có hàng đợi ghi offline**. Server giữ dữ liệu nghiệp vụ lâu dài. Nếu mạng yếu, thao tác ghi không được báo thành công khi chưa nhận xác nhận từ server.

## Ranh giới module

Xem [cây dự án đầy đủ](09-android-structure.md): `:app` lắp điều hướng và dependency, `:core` chứa network/session/Room, sáu module `:feature:*` chứa các luồng Khách, Nhân viên và Admin.

Dependency chỉ đi `app → feature → core`; `app → core`. Feature không import feature khác. `app` là nơi duy nhất lắp navigation và dependency. `core` chứa DTO/API dùng chung, session, cấu hình HTTP, Room cache và thành phần UI nhỏ; không đặt toàn bộ business logic vào core. Module được tạo từ đầu để mỗi người sửa feature độc lập.

| Chủ sở hữu | Được sửa chính | Chạm file chung bằng cách nào |
|---|---|---|
| Người phụ trách nền Android | `app/`, `core/network`, `core/session`, `core/database/AppDatabase.kt`, Gradle | Nhận đề xuất API/route/entity qua PR nhỏ; tự tích hợp sau review |
| Booking | `feature/booking/`, `core/database/booking`, `core/database/catalog` | Export `BookingScreen(...)` và route contract, không sửa `NavHost` |
| Services | `feature/services/`, `core/database/services` | Export screen/route riêng, dùng DTO đã chốt |
| Requests + Admin Android | `feature/requests/`, `core/database/requests`, `feature/admin/` | Hai module tách biệt, export route riêng; Admin dùng `/admin/*` |
| Staff | `feature/staff/` | Export các screen nhân viên, không import code feature khách |

Năm thành viên Android phụ trách: TV1 nền/auth, TV2 booking, TV3 services, TV4 staff, TV5 requests và Admin mobile. TV6 phụ trách NestJS + Waku WebUI; quyền Admin trên Android và WebUI dùng cùng contract, không nhân đôi quy tắc nghiệp vụ ở client.

## Mẫu luồng cho mỗi màn hình

`Screen` nhận `UiState` và callback → `ViewModel` gọi `Repository` → Room cache và Retrofit API → NestJS. Repository ánh xạ DTO sang Room entity/model hiển thị, chuyển lỗi HTTP thành lỗi có nghĩa. ViewModel giữ một `StateFlow<UiState>`; UI thu thập theo lifecycle. Tách `Route` (lấy ViewModel và điều hướng) khỏi `Screen` (UI thuần) để preview và kiểm thử dễ. Thao tác thành công ghi response server vào cache và tải lại aggregate cần thiết; không tự tăng số chỗ/trừ tiền tại UI.

Mỗi màn hình tối thiểu có bốn trạng thái: `Loading`, `Content`, `Empty`, `Error(retry)`. Nút gửi bị khóa khi request đang chạy để giảm gửi lặp; server vẫn chịu trách nhiệm chống ghi trùng. Tiền định dạng VND ở UI, truyền số nguyên qua API. Ngày đặt phòng dùng chuỗi `YYYY-MM-DD`; khung giờ dịch vụ dùng ISO 8601 kèm múi giờ do server trả.

## Phiên đăng nhập và cấu hình

Một endpoint đăng nhập trả token ngắn hạn, vai trò và thông tin tối thiểu. `core` thêm bearer token cho request cần xác thực; khi `401`, xóa phiên và đưa về đăng nhập. Không lưu mật khẩu. Token chỉ lưu trong vùng riêng của ứng dụng bằng DataStore, xóa khi logout; không log token hoặc nội dung nhạy cảm. Bản demo chạy HTTPS ở môi trường chung; URL API debug được cấu hình qua build config, không hardcode IP cá nhân trong source. Emulator Android truy cập server chạy trên máy bằng địa chỉ phù hợp emulator; thiết bị thật dùng địa chỉ mạng/deployment mà thiết bị truy cập được.

## Những chỗ cần kiểm thử

- ViewModel booking: loading, rỗng, `409 ROOM_UNAVAILABLE`, thành công đọc lại từ server.
- Điều hướng theo ba vai trò; Khách/Nhân viên không có route Admin, và server vẫn từ chối request vượt quyền. Kiểm tra Admin Android tạo/sửa một bản ghi rồi WebUI đọc lại được.
- Xoay màn hình không tạo thêm booking; back/forward không gửi lại POST.
- App mất mạng giữa thao tác ghi: hiện trạng thái chưa xác nhận và tải lại trước khi cho người dùng thử lần nữa.

Các quy tắc dữ liệu và endpoint tương ứng nằm ở [nghiệp vụ](02-nghiep-vu.md) và [hợp đồng API](06-api-contract.md). Xem [ERD SQLite](10-android-sqlite.md), [Sequence Diagram](11-android-sequence.md) và [Class Diagram](12-android-class.md) để triển khai.
