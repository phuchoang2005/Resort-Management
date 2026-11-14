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
