# 03 — Kiến trúc Kotlin và Compose Multiplatform

## Quyết định kiến trúc

Ứng dụng di động nhắm **Android và iOS**. Kotlin Multiplatform chia sẻ model, validation, repository, cache, ViewModel và nghiệp vụ; Compose Multiplatform chia sẻ màn hình, theme và điều hướng. Android giữ `Activity` làm entry point, iOS giữ Xcode project và `UIViewController`/SwiftUI wrapper tối thiểu để khởi tạo cùng `App()` từ common code.

Mục tiêu của bản đầu là cùng một hành vi nghiệp vụ và cùng hợp đồng API trên hai nền tảng, không phải đạt 100% mã dùng chung. Mã nền tảng chỉ xuất hiện khi API hệ điều hành khác nhau: HTTP engine, đường dẫn database, kho token an toàn, cấu hình ứng dụng và entry point. Không sao chép ViewModel, repository hoặc screen riêng cho Android và iOS.

Tài liệu chính thức để kiểm tra khi khởi tạo dự án:

- [Cấu trúc dự án Kotlin Multiplatform](https://kotlinlang.org/docs/multiplatform/multiplatform-project-configuration.html).
- [Hành vi Compose theo nền tảng](https://kotlinlang.org/docs/multiplatform/compose-platform-specifics.html).
- [Ktor Client đa nền tảng](https://ktor.io/docs/client-engines.html).
- [Room cho Kotlin Multiplatform](https://developer.android.com/kotlin/multiplatform/room).

## Stack chốt cho bản đầu

| Nhu cầu | Công nghệ | Quy tắc sử dụng |
|---|---|---|
| Ngôn ngữ và build | Kotlin Multiplatform, Gradle Kotlin DSL, version catalog | Chọn một bộ phiên bản tương thích bằng spike tuần 1, khóa trong repo và không nâng giữa sprint nếu không có lỗi chặn |
| UI | Compose Multiplatform, Material 3 | Screen và component đặt trong `commonMain`; dùng hành vi mặc định phù hợp từng nền tảng |
| Điều hướng và vòng đời | Navigation Compose Multiplatform, Lifecycle ViewModel, Coroutines/StateFlow | Route/graph dùng chung; thu thập state theo lifecycle; không truyền DTO qua route |
| HTTP và JSON | Ktor Client, ContentNegotiation, kotlinx.serialization | Cấu hình chung trong `commonMain`; Android dùng engine phù hợp JVM/Android, iOS dùng Darwin/default engine |
| Cache | Room KMP + SQLite bundled driver | Entity/DAO/schema dùng chung; chỉ builder và đường dẫn file là `androidMain`/`iosMain` |
| Phiên | `SecureSessionStore` dạng `expect/actual` | Android dùng kho mã hóa dựa trên Keystore; iOS dùng Keychain; không lưu token trong Room hoặc log |
| Thời gian và tiền | kotlinx-datetime, số nguyên 64-bit cho VND | API dùng ngày `YYYY-MM-DD`, thời điểm ISO 8601; UI định dạng theo locale nhưng không đổi giá trị nghiệp vụ |
| Kiểm thử | `commonTest`, Android unit/UI test, iOS simulator smoke test | Ưu tiên test ViewModel/repository ở common; chỉ test riêng phần tích hợp nền tảng |

Không thêm DI framework, Paging, background scheduler, MVI framework hoặc lớp use-case cho từng nút trong MVP. Có thể dùng constructor injection và `AppContainer`. Chỉ bổ sung thư viện khi cả Android lẫn iOS đều hỗ trợ ổn định hoặc đã có adapter nền tảng được kiểm thử.

## Source set và ranh giới module

Cây đầy đủ nằm ở [cấu trúc dự án](09-android-structure.md). Tám Gradle module KMP gồm `:composeApp`, `:core`, `:feature:auth`, `:feature:booking`, `:feature:services`, `:feature:requests`, `:feature:staff`, `:feature:admin`; `iosApp/` là Xcode wrapper, không phải nơi viết lại feature.

Chiều phụ thuộc là `composeApp → feature → core` và `composeApp → core`. Feature không import feature khác. `composeApp` là nơi duy nhất lắp navigation và dependency. `core` chứa model/DTO, Ktor, session, Room KMP và component UI nhỏ; business rule thuộc repository/ViewModel của feature hoặc server, không gom toàn bộ vào `core`.

| Source set | Được đặt ở đây | Không được đặt ở đây |
|---|---|---|
| `commonMain` | Screen, ViewModel, repository, model, DTO, Ktor config chung, Room entity/DAO, validation | `android.*`, `java.*`, UIKit trực tiếp, đường dẫn file hoặc secret |
| `androidMain` | `Activity`, Android HTTP engine nếu cần, Room builder, Keystore-backed session, cấu hình Android | Bản sao screen/repository của common |
| `iosMain` | `MainViewController`, Darwin/default HTTP engine, Room builder, Keychain session, bridge nhỏ cho iOS | Business logic hoặc UI feature viết lại |
| `commonTest` | Test reducer/ViewModel/repository/mapper với fake API và in-memory boundary | Test phụ thuộc emulator/simulator |
| `androidUnitTest`/`androidInstrumentedTest` | Keystore, database builder, navigation và UI Android | Lặp lại toàn bộ common test |
| iOS test/smoke | Khởi động framework, login, navigation, database và request thật | Kiểm thử nghiệp vụ đã được common test bao phủ |

## Luồng dữ liệu của một màn hình

`Route` lấy ViewModel và điều hướng → `Screen` nhận `UiState` cùng callback → ViewModel gọi repository → repository phối hợp Room KMP và Ktor Client → NestJS. Repository ánh xạ DTO sang entity/model hiển thị và chuyển lỗi HTTP thành lỗi có nghĩa. Mỗi ViewModel công khai một `StateFlow<UiState>`; screen không biết Ktor, Room hoặc token.

Mỗi màn hình có tối thiểu `Loading`, `Content`, `Empty` và `Error(retry)`. Nút gửi bị khóa trong khi request chạy để giảm gửi lặp; server vẫn chịu trách nhiệm idempotency và kiểm tra trạng thái. Thao tác ghi chỉ được coi là thành công sau response server; sau đó repository upsert response và tải lại aggregate khi cần. UI không tự tăng số chỗ, đổi trạng thái phòng hoặc tính lại số dư để thay quyết định server.

## Khác biệt nền tảng được phép

- Back gesture, status bar, bàn phím, safe area và accessibility semantics được điều chỉnh ở layer nền tảng nhưng không làm đổi luồng nghiệp vụ.
- Android có thể dùng intent cho liên kết ngoài; iOS dùng API tương ứng qua một interface chung.
- Base URL được truyền từ build configuration của từng app. Không hardcode IP cá nhân trong `commonMain`.
- iOS simulator truy cập server trên máy phát triển theo địa chỉ macOS; thiết bị thật của cả hai nền tảng dùng URL HTTPS mà thiết bị truy cập được.
- Tính năng không có adapter tương đương trên hai nền tảng phải được ghi rõ trong ADR/Issue trước khi đưa vào sprint.

## Phiên và an toàn dữ liệu

Endpoint đăng nhập trả token ngắn hạn, vai trò và thông tin tối thiểu. Ktor thêm bearer token cho request cần xác thực. Khi nhận `401`, `SessionManager` xóa token an toàn, xóa cache theo tài khoản và đưa ứng dụng về đăng nhập. Không lưu mật khẩu; không log token, header xác thực hoặc payload nhạy cảm.

`SecureSessionStore` là interface chung với triển khai nền tảng. Room chỉ chứa cache nghiệp vụ đã tải. Khi đổi tài khoản, logout hoặc `401`, cache phải được xóa trước khi mở phiên mới để không lộ dữ liệu người dùng trước.

## Kiểm thử bắt buộc

- `commonTest`: ViewModel booking có loading, rỗng, thành công và `409 ROOM_UNAVAILABLE`; mutation timeout không tạo success giả.
- `commonTest`: route guard theo GUEST/STAFF/ADMIN và logout xóa state phiên.
- Database test: schema/migration và upsert aggregate chạy trên Android; iOS smoke test mở database, ghi/đọc và khởi động lại app.
- UI smoke test: cùng một kịch bản đăng nhập → tìm phòng → xem chi tiết chạy trên Android emulator và iOS simulator mỗi tuần.
- Contract test thủ công: Admin sửa một bản ghi trên app hoặc WebUI, giao diện còn lại tải lại và thấy dữ liệu mới.

Các quy tắc dữ liệu và endpoint nằm ở [nghiệp vụ](02-nghiep-vu.md) và [hợp đồng API](06-api-contract.md). Xem [Room KMP](10-android-sqlite.md), [Sequence Diagram](11-android-sequence.md) và [Class Diagram](12-android-class.md) để triển khai.
