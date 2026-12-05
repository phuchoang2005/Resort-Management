# 18 — Hướng dẫn bắt đầu phát triển ứng dụng Android

Tài liệu này ghi thứ tự khởi tạo đã dùng cho Sprint 1. Sau khi Sprint 1 hoàn thành, dùng [19 — Rà soát và routing](19-android-review-routing.md) cùng [Sprint Backlog cập nhật](17-sprint-backlog.md) để hoàn thiện các stub, nối route và thay fixture bằng API từ Sprint 2; không làm lại phần nền đã hoàn thành.

## 1. Điều kiện máy phát triển

- Android Studio bản ổn định, Android SDK và emulator.
- JDK theo yêu cầu của Android Gradle Plugin đã chọn.
- Git và ít nhất một thiết bị Android thật để smoke test trước bàn giao.

Trong spike PB-00, TV1 chọn một bộ Kotlin, Android Gradle Plugin, Compose, KSP, Room, Ktor, coroutines, serialization, lifecycle và navigation tương thích, chạy build rồi khóa trong `libs.versions.toml`. Không dùng version động.

## 2. Thứ tự commit nền tảng

### Commit 1 — Project shell

Tạo project Android bằng Kotlin và Jetpack Compose, sau đó tách module theo [cấu trúc dự án](09-android-structure.md).

Điều kiện qua: app hiện màn Theme/Hello trên emulator; unit test chạy được; không có token hoặc base URL môi trường thật trong source.

### Commit 2 — Navigation và UI state

Tạo route cho login, guest home, staff home và admin home. `AppNavHost` quyết định graph từ session state. Tạo `LoadingView`, `EmptyView`, `ErrorView` và theme dùng chung. Route chỉ truyền ID nhỏ.

Điều kiện qua: fake GUEST/STAFF/ADMIN vào đúng graph; logout quay về login; test kiểm tra route guard.

### Commit 3 — AppContainer và fake repository

`AppContainer` dùng constructor injection. Mỗi feature nhận interface repository; fake implementation giữ fixture theo [API contract](06-api-contract.md). Screen nhận `UiState` và callback, Route sở hữu ViewModel.

```kotlin
interface BookingRepository {
    fun observeMine(): Flow<List<BookingSummary>>
    suspend fun refreshMine(): Result<Unit>
    suspend fun create(command: CreateBookingCommand, idempotencyKey: String): Result<Booking>
}

data class BookingUiState(
    val isLoading: Boolean = false,
    val items: List<BookingSummary> = emptyList(),
    val error: UiError? = null,
)
```

Điều kiện qua: thay fake bằng test fake mà không sửa Screen/ViewModel; dữ liệu mẫu không nằm trong composable.

### Commit 4 — Ktor Client

Tạo `ApiClientFactory` với OkHttp engine, base URL được inject, JSON, timeout, bearer auth và error mapping. Giữ phân biệt timeout, mất mạng, 400, 401, 403, 404 và 409.

Điều kiện qua: gọi health/login trên emulator; log không chứa token; `401` đi qua `SessionManager`; DTO fixture deserialize trong unit test.

### Commit 5 — SecureSessionStore

Interface chỉ có `read`, `save`, `clear`; implementation dùng kho mã hóa dựa trên Android Keystore. `SessionManager` chịu trách nhiệm xóa token/cache và phát trạng thái unauthenticated.

Điều kiện qua: token còn sau restart, mất sau logout và đổi user không thấy cache user trước.

### Commit 6 — Room

Tạo entity, DAO, database, converter và migration theo [tài liệu Room](10-android-sqlite.md). Repository phát cache trước, refresh API sau rồi upsert response server trong transaction.

Điều kiện qua: mapper/repository test xanh; migration test chạy trên emulator; đóng/mở app đọc lại được; logout xóa cache.

## 3. Lát cắt chức năng đầu tiên

```text
Login thật
  → tải catalog từ API
  → upsert Room
  → tìm phòng luôn qua API
  → POST booking với Idempotency-Key
  → xử lý 409 mà không sửa cache
  → success upsert response
  → GET /bookings/mine sau restart
```

Thứ tự triển khai: DTO/API interface → fixture deserialize test → entity/DAO/mapper → repository test → ViewModel state test → Screen/Route → wiring → Android smoke test. Chỉ sau khi lát cắt này xanh mới nhân mẫu sang services/requests.

## 4. Quy tắc code Android

- Tiền dùng `Long` VND; không dùng `Double`.
- DTO, entity và UI model là ba loại riêng; mapper có test.
- ViewModel không giữ `Activity`, `Context`, HTTP response hoặc DAO.
- Coroutine scope thuộc ViewModel/repository lifecycle; không tạo global scope cho mutation.
- Một ý định ghi có một idempotency key ổn định và dùng lại khi retry cùng payload.
- UI có semantics/content description, vùng bấm đủ lớn, hỗ trợ font scale và dark theme.

## 5. Cổng kiểm tra PR

| Loại thay đổi | Kiểm tra bắt buộc |
|---|---|
| Model/mapper/ViewModel/repository | Unit test + Android debug build |
| Compose screen/navigation | Unit test + Compose UI check + ảnh/video |
| Dependency/Gradle/KSP/Room/Ktor | Clean build + test liên quan |
| Room schema | Schema export + migration test |
| API contract/DTO | Fixture deserialize test + cập nhật [06](06-api-contract.md) |

## 6. Checklist sẵn sàng nối API

- [ ] APK chạy trên emulator và thiết bị thật.
- [ ] Navigation ba vai trò có guard test.
- [ ] Base URL inject theo build configuration.
- [ ] Ktor deserialize fixture và map lỗi chuẩn.
- [ ] Token lưu bằng Keystore, không log.
- [ ] Room schema/migration test chạy được.
- [ ] Fake và real repository cùng interface.
- [ ] Booking có loading/content/empty/error/submit-in-progress.
- [ ] Timeout mutation không tạo success giả.
- [ ] README ghi cách build và cài APK từ máy mới.

Khi checklist xanh, nhóm bắt đầu Sprint 2 theo [Sprint Backlog](17-sprint-backlog.md).

## 7. Triển khai instant messaging và push trên Android

**Kênh truyền.** Dùng Ktor Client với OkHttp cho HTTPS và plugin WebSockets cho WSS. NestJS dùng `@nestjs/platform-ws` với `WsAdapter` để nói cùng giao thức WebSocket chuẩn. Mỗi phiên Android foreground giữ một socket dùng chung cho ba graph. Màn Compose quan sát StateFlow theo lifecycle. Server chạy một instance trong MVP để định tuyến các socket theo userId. [Ktor WebSockets](https://ktor.io/docs/client-websockets.html) · [NestJS adapters](https://docs.nestjs.com/websockets/adapter)

**Ghi và phát tin.** POST chạy trong transaction Prisma. Với cặp có khách, khóa hàng booking trước, sau đó khóa conversation. Kiểm thành viên, kiểm khóa gửi đã xử lý, rồi kiểm điều kiện ghi mới. Tăng lastSeq, insert Message và tạo công việc push cho từng bản cài còn đăng ký của người nhận trong cùng transaction. Sau commit, phát sự kiện WebSocket và trả DTO xác nhận. Retry cùng khóa dùng lại tin cũ.

**Nhận trên Android.** Dùng chung MessagingRepository cho hộp thư và màn hội thoại của ba vai trò. Kết nối socket trước khi tải danh sách hoặc lịch sử để tránh khoảng trống khi mở màn. Hợp nhất response POST, GET và sự kiện theo messageId, sắp theo seq. Nếu có khoảng trống hoặc socket kết nối lại, tải bù từ seq liên tục cuối. Khi đổi tài khoản, hủy socket, bản nháp và state của phiên cũ.

**Push do resort vận hành.** Triển khai ntfy sau reverse proxy HTTPS trên máy chủ resort. Cấu hình base URL nội bộ, giới hạn quyền publish/subscribe theo topic UnifiedPush và giữ endpoint ngoài log. Điện thoại phải truy cập được máy chủ qua Wi-Fi resort hoặc đường mạng riêng đã cấp. Cài ntfy Android bản F-Droid, đặt máy chủ resort làm máy chủ UnifiedPush và bật kênh nhận nền của distributor. [Cấu hình ntfy](https://docs.ntfy.sh/config/) · [ntfy Android](https://unifiedpush.org/users/distributors/ntfy/)

**Đăng ký và phát.** App resort dùng connector UnifiedPush để đăng ký sau login. Khi được cấp hoặc đổi endpoint, PUT đăng ký theo installationId. Logout thu hồi đăng ký, hủy subscription và xóa thông báo. Worker đọc PushJob đã commit, kiểm người nhận hiện tại và gửi tín hiệu chứa các ID tới endpoint nội bộ. Retry lỗi tạm thời với backoff, gỡ endpoint đã hết hiệu lực. Nội dung tin và tệp ở server resort.

**Nhận nền.** Distributor chuyển tín hiệu cho receiver của app. Kiểm recipientId với phiên, dùng messageId làm tag chống hiển thị lặp, tạo notification channel và xin POST_NOTIFICATIONS trên Android 13+. Chạm thông báo mở conversationId sau khi kiểm quyền. Nếu đang xem hội thoại, cập nhật qua socket. Khi thiếu distributor, mất mạng hoặc hệ điều hành trì hoãn chạy nền, app lấy bù tin sau khi mở lại. [Instant delivery](https://docs.ntfy.sh/subscribe/phone/#instant-delivery) · [Android Doze](https://developer.android.com/training/monitoring-device-state/doze-standby)

**Chọn và gửi media.** Compose dùng Android Photo Picker cho ảnh/video và bộ chọn tài liệu cho audio. Repository stream từ content URI sang API multipart, giữ khóa upload ổn định nếu timeout. Khi có attachmentId, gửi tin bằng khóa riêng. UI phân biệt đang tải tệp, đã tải nhưng chưa gửi, và tin đã được server xác nhận. Ảnh, video và audio được đọc qua endpoint đã xác thực. Xóa file tạm theo phiên khi logout.

**Lưu lịch sử.** PostgreSQL lưu tin, seq và metadata. NestJS stream tệp vào volume riêng được mount ngoài vòng đời container, đặt tên theo ID do server sinh. Hoàn tất ghi file trước khi xác nhận upload. Dọn file ghi dở và upload chờ quá 24 giờ, kiểm lại trạng thái dưới khóa để tránh xóa tệp vừa gắn tin. Việc dọn upload tạm chỉ áp dụng cho tệp chưa gắn. Khi sao lưu, tạm dừng ghi và dọn tệp, sao lưu DB cùng volume tại cùng mốc rồi cho ghi lại.

**Nghiệm thu.** Chạy ba cặp quyền trên hai thiết bị trong mạng resort, ngắt Internet công cộng và xác minh tin trực tiếp, push nền, cold start, đổi endpoint và logout. Tắt distributor hoặc trì hoãn mạng để thử tải bù. Tạo hơn 50 tin, gửi đủ ba loại media, restart server và đăng nhập trên máy khác. Khôi phục DB cùng volume vào môi trường trống rồi đối chiếu thứ tự, checksum tệp, quyền sau check-out và quyền của tài khoản ngoài hội thoại.
