# 09 — Cấu trúc dự án Android

Cây dưới đây là đích triển khai cho ứng dụng Android. Dự án dùng một Activity, nhiều Gradle module và package gốc `org.mobile.resort` đã chọn ở Sprint 1. Route mới cho hội thoại tức thì, xe đưa đón và địa điểm theo [19](19-android-review-routing.md) được đặt trong feature tương ứng; không cần thêm module chỉ vì có use case mới.

```text
mobile/
├── README.md
├── settings.gradle.kts
├── build.gradle.kts
├── gradle.properties
├── gradle/libs.versions.toml
├── gradlew / gradlew.bat
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   └── kotlin/org/mobile/resort/
│       │       ├── MainActivity.kt
│       │       ├── ResortApplication.kt
│       │       ├── AppContainer.kt
│       │       ├── messaging/          # Inbox, Conversation, UnifiedPushReceiver, NotificationRouter
│       │       └── navigation/AppNavHost.kt
│       ├── test/
│       └── androidTest/
├── core/
│   ├── schemas/                        # Room schema export, commit vào Git
│   └── src/main/kotlin/.../core/
│       ├── model/Enums.kt
│       ├── network/
│       │   ├── ApiClientFactory.kt
│       │   ├── AuthPlugin.kt
│       │   ├── ApiErrorMapper.kt
│       │   └── dto/
│       ├── messaging/                  # MessagingRepository, MessagingApi, MessageSocket
│       ├── session/
│       │   ├── SecureSessionStore.kt
│       │   └── SessionManager.kt
│       ├── database/
│       │   ├── AppDatabase.kt
│       │   ├── CacheSyncDao.kt
│       │   ├── catalog/
│       │   ├── booking/
│       │   ├── services/
│       │   └── requests/
│       ├── ui/                         # theme, Loading, Empty, Error
│       └── util/DateMoneyFormatter.kt
├── feature/auth/src/main/kotlin/.../auth/
│   ├── data/AuthApi.kt / AuthRepository.kt
│   └── ui/Login* / Register*
├── feature/booking/src/main/kotlin/.../booking/
│   ├── data/BookingApi.kt / BookingRepository.kt / BookingCacheMapper.kt
│   ├── model/BookingSummary.kt
│   └── ui/SearchRooms* / BookingDetail* / MyBookings* / Invoice*
├── feature/services/src/main/kotlin/.../services/
│   ├── data/ServiceApi.kt / ServiceRepository.kt / ServiceCacheMapper.kt
│   └── ui/ServiceCatalog* / ServiceBookingDetail*
├── feature/requests/src/main/kotlin/.../requests/
│   ├── data/RequestApi.kt / RequestRepository.kt / RequestCacheMapper.kt
│   └── ui/CreateRequest* / MyRequests* / RequestDetail*
├── feature/staff/src/main/kotlin/.../staff/
│   ├── data/StaffApi.kt / StaffRepository.kt
│   └── ui/StaffBookings* / CheckIn* / Invoice* / CheckOut*
│             / StaffServices* / StaffRequests* / RoomStatus*
└── feature/admin/src/main/kotlin/.../admin/
    ├── data/AdminApi.kt / AdminRepository.kt
    └── ui/AdminHome* / RoomTypes* / Rooms* / Services*
              / ServiceSlots* / StaffAccounts*
```

Dấu `*` là nhóm file cùng tiền tố `Route.kt`, `Screen.kt`, `ViewModel.kt`, `UiState.kt` khi màn hình có state riêng. Unit test nằm trong `src/test`; Room/Compose test cần thiết bị nằm trong `src/androidTest`.

## Chiều phụ thuộc

```mermaid
flowchart TB
  APP[app: Activity, navigation, wiring] --> AUTH[feature:auth]
  APP --> BOOK[feature:booking]
  APP --> SERV[feature:services]
  APP --> REQ[feature:requests]
  APP --> STAFF[feature:staff]
  APP --> ADMIN[feature:admin]
  APP --> CORE[core: Ktor, Room, session, UI chung]
  AUTH --> CORE
  BOOK --> CORE
  SERV --> CORE
  REQ --> CORE
  STAFF --> CORE
  ADMIN --> CORE
```

Feature không phụ thuộc feature khác. `AppContainer` tạo HTTP client, Room database, session store và repository bằng constructor injection. `Screen` chỉ nhận state/callback; ViewModel không giữ `Activity`, `Context`, HTTP response hoặc DAO. `:app` giữ `NavController`, route feature nhận callback và ID nhỏ; màn mở bản đồ nhận callback để lớp app/UI tạo Intent.

## Ownership

| Vùng code                                                           | Owner chính                   | Hợp đồng xuất ra                              |
| ------------------------------------------------------------------- | ----------------------------- | --------------------------------------------- |
| `app`, `feature/auth`, `core/network`, `core/session`, Gradle       | TV1 — Android integrator/auth | build, navigation, HTTP factory và phiên      |
| `feature/booking`, `core/database/booking`, `core/database/catalog` | TV2 — Booking                 | repository, entity/DAO và màn booking         |
| `feature/services`, `core/database/services`                        | TV3 — Services                | repository, entity/DAO và màn dịch vụ         |
| `feature/requests`, `core/database/requests`                        | TV5 — Requests                | repository, entity/DAO và màn yêu cầu         |
| `feature/staff`                                                     | TV4 — Staff                   | thao tác vận hành và màn nhân viên            |
| `feature/admin`                                                     | TV5 — Admin Android           | loại phòng, phòng, dịch vụ, slot và nhân viên |
| `core/network/dto`                                                  | TV1, đối chiếu contract TV6   | DTO theo [API contract](06-api-contract.md)   |

`AppNavHost.kt`, version catalog và `AppDatabase.kt` là file tích hợp tập trung; TV1 ghép thay đổi bằng PR nhỏ. Owner feature cung cấp route, repository factory và danh sách entity/DAO cần đăng ký.

## Cổng build tối thiểu

- Mọi PR Android phải chạy unit test và build debug.
- PR chạm schema Room phải có schema export và migration test.
- PR chạm Compose/navigation phải có ảnh hoặc video ngắn và Compose UI test liên quan.
- Cuối mỗi tuần phải có APK cài được; trước bàn giao phải thử trên emulator và thiết bị thật.
- Backend và WebUI vẫn build/test độc lập; thay đổi DTO phải đối chiếu [API contract](06-api-contract.md).

Xem [Room/SQLite](10-android-sqlite.md), [Class Diagram](12-android-class.md) và [Sequence Diagram](11-android-sequence.md) cho các chi tiết triển khai.
