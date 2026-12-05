# 03 — Kiến trúc ứng dụng Android

## Quyết định kiến trúc

Ứng dụng di động chỉ nhắm **Android**. Toàn bộ giao diện được viết bằng Kotlin và Jetpack Compose theo mô hình một Activity. Ứng dụng có ba graph theo vai trò Khách, Nhân viên và Admin; mọi vai trò dùng chung theme, navigation, data layer và cơ chế phiên. [Rà soát mã và cây route đích](19-android-review-routing.md) chốt thứ tự nối các màn sau Sprint 1; tên file có sẵn không đồng nghĩa feature đã nối vào APK.

Kiến trúc ưu tiên luồng dữ liệu một chiều: `Route → ViewModel → Repository → API/Room`. `Screen` chỉ nhận `UiState` cùng callback, không gọi HTTP, DAO hoặc kho token. DTO mạng, entity Room, domain model và UI model là các kiểu riêng, chuyển đổi tại mapper có kiểm thử.

Tài liệu chính thức cần đối chiếu khi khởi tạo dự án:

- [Kiến trúc ứng dụng Android](https://developer.android.com/topic/architecture).
- [Jetpack Compose](https://developer.android.com/develop/ui/compose).
- [Navigation Compose](https://developer.android.com/develop/ui/compose/navigation).
- [Room](https://developer.android.com/training/data-storage/room).

## Stack chốt cho bản đầu

| Nhu cầu | Công nghệ | Quy tắc sử dụng |
|---|---|---|
| Ngôn ngữ và build | Kotlin, Android Gradle Plugin, Gradle Kotlin DSL, version catalog | Khóa một bộ phiên bản tương thích trong repo; không dùng version động |
| UI | Jetpack Compose, Material 3 | Mỗi màn tách `Route` và `Screen`; component dùng chung đặt trong `core:ui` |
| Điều hướng và vòng đời | Navigation Compose, AndroidX Lifecycle ViewModel, Coroutines, StateFlow | Thu thập state theo lifecycle; route chỉ truyền ID nhỏ, không truyền DTO |
| HTTP và JSON | Ktor Client, OkHttp engine, ContentNegotiation, kotlinx.serialization | Base URL theo build config; interceptor thêm bearer token; lỗi được map theo `error.code` |
| Cache | Room + SQLite | Chỉ cache response server đã xác nhận; không tạo outbox hoặc ghi nghiệp vụ offline |
| Phiên | `SecureSessionStore` dựa trên Android Keystore | Không lưu token trong Room, log hoặc source code |
| Thời gian và tiền | `java.time`, `Long` cho VND | Ngày API dùng `YYYY-MM-DD`; thời điểm dùng ISO 8601 có offset |
| Kiểm thử | JUnit, coroutine test, Room test, Compose UI test | Ưu tiên ViewModel/repository/mapper; UI test cho hành trình quan trọng |

Không thêm framework hoặc abstraction mới nếu chưa giải quyết một nhu cầu đã có. MVP dùng constructor injection qua `AppContainer`; chỉ thêm DI framework khi nhóm thống nhất và cập nhật tài liệu, cấu trúc dự án và cổng kiểm thử trong cùng PR.

## Module và ranh giới

Cây đầy đủ nằm ở [cấu trúc dự án Android](09-android-structure.md). Các module chính gồm `:app`, `:core`, `:feature:auth`, `:feature:booking`, `:feature:services`, `:feature:requests`, `:feature:staff` và `:feature:admin`.

Chiều phụ thuộc là `app → feature → core` và `app → core`. Feature không phụ thuộc feature khác. `app` là nơi duy nhất lắp navigation và dependency; `core` chứa model/DTO, HTTP, Room, session và UI dùng chung.

## Luồng dữ liệu của một màn hình

`Route` lấy ViewModel và điều hướng → `Screen` render `UiState` → callback gọi ViewModel → ViewModel gọi repository → repository chọn API/Room → mapper trả domain model → ViewModel phát state mới.

Mỗi màn có tối thiểu `Loading`, `Content`, `Empty` và `Error(retry)`. Mutation có trạng thái đang gửi để ngăn double tap. Thành công chỉ hiển thị sau response server; timeout không được tự suy đoán thành công.

Ba vai trò dùng chung hộp thư Android. HTTPS ghi tin và lấy lịch sử, WebSocket đưa tin mới vào Compose, ntfy do resort vận hành chuyển thông báo qua UnifiedPush khi người nhận ở nền. [Triển khai US-R01](18-android-implementation.md)

## Cấu hình Android

- Base URL được inject từ build configuration; emulator dùng địa chỉ phù hợp để truy cập máy phát triển, thiết bị thật dùng địa chỉ mạng LAN hoặc môi trường HTTPS.
- Token đặt sau `SecureSessionStore`; logout, đổi tài khoản hoặc `401` phải xóa token và cache của phiên cũ.
- Deep link, date picker, bàn phím, back gesture và quyền hệ thống được xử lý bằng API Android, không đưa `Context` vào ViewModel. Intent mở bản đồ chỉ được tạo ở lớp UI/app từ địa điểm công khai khi khách bấm; không gửi dữ liệu cá nhân ra app ngoài.
- Release build bật shrinker khi đã kiểm tra rule serialization/Room; secrets không được đóng gói trong APK.

## Kiểm thử bắt buộc

- Unit test mapper, validation, ViewModel và repository cho success/loading/empty/error/timeout.
- Database test cho schema, migration, transaction upsert và xóa cache khi đổi tài khoản.
- Compose UI test cho login, điều hướng theo vai trò và ít nhất một hành trình chính của mỗi feature.
- Smoke test trên emulator và ít nhất một thiết bị Android thật trước bản bàn giao.
- Backend và WebUI giữ bộ kiểm thử riêng theo [kế hoạch](07-ke-hoach.md); Android chỉ dựa vào API contract, không truy cập trực tiếp PostgreSQL.
