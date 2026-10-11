# 18 — Hướng dẫn bắt đầu phát triển ứng dụng KMP

Tài liệu này chuyển kiến trúc thành thứ tự triển khai có thể kiểm tra. Kết quả đầu tiên cần đạt không phải nhiều màn hình, mà là **cùng một `App()` chạy trên Android và iOS, có test common, có fake repository thay được và không để mã nền tảng rò vào feature**.

## 1. Điều kiện máy phát triển

- Android Studio bản ổn định có Kotlin Multiplatform plugin tương thích.
- JDK theo yêu cầu của Android Gradle Plugin đã chọn.
- macOS + Xcode cho người chịu trách nhiệm build iOS; iOS simulator đã cài.
- Android SDK/emulator và Git.

Không ghi phiên bản “mới nhất” vào code bằng dải động. Trong spike PB-00, TV1 chọn một bộ Kotlin, Compose Multiplatform, Android Gradle Plugin, KSP, Room, SQLite, Ktor, coroutines, serialization, lifecycle và navigation **cùng tương thích**, chạy build hai nền tảng rồi khóa trong `libs.versions.toml`. PR nâng phiên bản phải kèm lý do và kết quả build Android/iOS.

## 2. Thứ tự commit nền tảng

### Commit 1 — Project shell

Tạo project bằng Kotlin Multiplatform wizard với Android, iOS và shared UI. Đổi cấu trúc thành cây ở [09](09-android-structure.md), thêm `composeApp`, `iosApp`, `core` và sáu feature module. `composeApp` xuất static framework cho iOS và chứa `App()`.

Điều kiện qua:

- Android emulator và iOS simulator cùng hiện một màn Theme/Hello từ `commonMain`.
- `commonMain` không import `android.*`, `java.*` hoặc UIKit.
- `commonTest` có ít nhất một test chạy được.

### Commit 2 — Navigation và UI state

Tạo route typed/ổn định cho login, guest home, staff home và admin home. `AppNavHost` quyết định graph từ session state. Tạo `LoadingView`, `EmptyView`, `ErrorView` và theme dùng chung. Không truyền DTO hoặc object repository qua route; chỉ truyền ID nhỏ khi cần.

Điều kiện qua: fake GUEST/STAFF/ADMIN vào đúng graph trên hai nền tảng; logout quay về login; common test kiểm tra route guard.

### Commit 3 — AppContainer và fake repository

`AppContainer` dùng constructor injection. Mỗi feature nhận interface repository; fake implementation giữ fixture đúng [API contract](06-api-contract.md). Screen nhận `UiState` và callback, Route sở hữu ViewModel. Không gọi API, database hoặc đọc token từ composable.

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

Điều kiện qua: thay fake bằng test fake trong common test mà không sửa Screen/ViewModel; dữ liệu mẫu không nằm trong UI.

### Commit 4 — Ktor Client

Tạo `ApiClientFactory` trong `commonMain` với base URL được inject, JSON strict có chủ ý, timeout, bearer auth và error mapping. Engine là boundary nền tảng hoặc dùng default engine artifact đã được kiểm tra. Không bắt `Throwable` rồi trả lỗi chung cho mọi trường hợp; giữ phân biệt timeout, mất mạng, 400, 401, 403, 404 và 409.

Điều kiện qua: gọi health/login trên Android và iOS; log không chứa token; `401` đi qua `SessionManager`; DTO fixture deserialize trong common test.

### Commit 5 — SecureSessionStore

Common code chỉ biết `read`, `save`, `clear`. Android actual dùng kho mã hóa dựa trên Keystore; iOS actual dùng Keychain. `SessionManager` chịu trách nhiệm thứ tự xóa token/cache và phát trạng thái unauthenticated.

Điều kiện qua: token còn sau restart, mất sau logout, đổi user không thấy cache user trước; không có token trong Room hoặc preference không mã hóa.

### Commit 6 — Room KMP

Đặt entity/DAO/database/migration trong `commonMain`; tạo builder Android/iOS theo [tài liệu Room KMP](https://developer.android.com/kotlin/multiplatform/room); dùng bundled SQLite driver. Commit schema export. Repository phát cache trước, refresh API sau, rồi upsert response server trong transaction.

Điều kiện qua: cùng test mapper/repository; Android migration test; iOS mở database, CRUD, đóng/mở app và đọc lại; logout xóa toàn bộ cache.

## 3. Lát cắt chức năng đầu tiên

Booking là lát cắt đầu tiên vì kiểm tra gần đủ kiến trúc:

```text
Login thật
  → tải catalog từ API
  → upsert Room KMP
  → tìm phòng luôn qua API
  → POST booking với Idempotency-Key
  → xử lý 409 không sửa cache
  → success upsert response
  → GET /bookings/mine sau restart
```

Thứ tự file nên triển khai: DTO/API interface → fixture deserialize test → entity/DAO/mapper → repository test → ViewModel state test → Screen/Route → wiring → Android smoke test → iOS smoke test. Chỉ sau khi lát cắt này xanh mới nhân mẫu sang services/requests.

## 4. Quy tắc code dùng chung

- Dùng `kotlinx.datetime` hoặc kiểu thời gian KMP; không dùng `java.time` trong `commonMain`.
- Tiền là `Long` VND; không dùng `Double` cho giá/tổng.
- DTO, entity và UI model là ba loại riêng; mapper là điểm chuyển đổi có test.
- ViewModel không giữ `Context`, `UIViewController`, HTTP response hoặc DAO.
- Coroutine scope thuộc ViewModel/repository lifecycle; không tạo scope toàn cục cho mutation.
- Stable idempotency key được tạo cho một ý định người dùng và tái sử dụng khi retry cùng payload.
- UI có semantics/content description, vùng bấm đủ lớn, hỗ trợ font scale và safe area hai nền tảng.

## 5. Cổng kiểm tra PR

| Loại thay đổi | Kiểm tra bắt buộc |
|---|---|
| Model/mapper/ViewModel/repository common | Common test + Android compile |
| Compose screen/navigation | Common test + Android UI check + iOS simulator check |
| Dependency/Gradle/KSP/Room/Ktor | Android build + iOS framework/app build |
| `androidMain` | Android test liên quan; bảo đảm không sao chép logic common |
| `iosMain`/Xcode | iOS build và smoke test; bảo đảm framework vẫn link |
| API contract/DTO | Fixture deserialize test + cập nhật [06](06-api-contract.md) |

Build task chính xác phụ thuộc tên module/scheme đã chốt trong PB-00. README sản phẩm phải ghi lệnh thật đã chạy, không để placeholder. Nếu CI chưa có macOS runner, kết quả iOS smoke test thủ công phải được ghi trong PR và chạy ít nhất mỗi tuần.

## 6. Checklist sẵn sàng nối API

- [ ] `App()` chạy trên Android và iOS.
- [ ] Navigation ba vai trò dùng chung và có guard test.
- [ ] Base URL inject theo platform/build configuration.
- [ ] Ktor serialize fixture và map lỗi chuẩn.
- [ ] Token lưu bằng Keystore/Keychain, không log.
- [ ] Room KMP schema/builder chạy trên cả hai nền tảng.
- [ ] Fake repository và real repository cùng interface.
- [ ] Booking ViewModel có loading/content/empty/error/submit-in-progress.
- [ ] Timeout mutation không tạo success giả.
- [ ] README ghi cách build Android và iOS từ máy mới.

Khi checklist này xanh, nhóm bắt đầu Sprint 2 theo [Sprint Backlog](17-sprint-backlog.md); nếu chưa xanh, không mở rộng thêm màn hình chỉ để tăng số lượng UI.
