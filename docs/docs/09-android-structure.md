# 09 — Cấu trúc dự án Kotlin Multiplatform

Cây dưới đây là **đích triển khai cho MVP Android và iOS**. Dự án có tám Gradle module KMP và một Xcode wrapper. Package gốc minh họa là `vn.edu.resortmanagement`; nhóm chọn application ID/bundle ID thật một lần trong tuần 1. Tất cả feature dùng `commonMain`; source set nền tảng chỉ chứa adapter bắt buộc.

```text
mobile/
├── README.md
├── settings.gradle.kts
├── build.gradle.kts
├── gradle.properties
├── gradle/libs.versions.toml
├── gradlew / gradlew.bat
├── composeApp/                         # app shell và framework iOS
│   ├── build.gradle.kts
│   └── src/
│       ├── commonMain/kotlin/vn/edu/resortmanagement/
│       │   ├── App.kt                  # theme + AppNavHost
│       │   ├── AppContainer.kt         # constructor injection
│       │   └── navigation/Routes.kt
│       ├── androidMain/
│       │   ├── AndroidManifest.xml
│       │   └── kotlin/.../MainActivity.kt
│       ├── iosMain/kotlin/.../MainViewController.kt
│       └── commonTest/kotlin/.../AppNavigationTest.kt
├── iosApp/                             # Xcode project rất mỏng
│   ├── iosApp.xcodeproj/
│   └── iosApp/
│       ├── iOSApp.swift
│       ├── ContentView.swift           # nhúng MainViewController
│       └── Info.plist
├── core/
│   ├── build.gradle.kts
│   ├── schemas/                        # Room schema export, commit vào Git
│   └── src/
│       ├── commonMain/kotlin/vn/edu/resortmanagement/core/
│       │   ├── model/Enums.kt
│       │   ├── network/
│       │   │   ├── ApiClientFactory.kt
│       │   │   ├── AuthPlugin.kt
│       │   │   ├── ApiErrorMapper.kt
│       │   │   └── dto/                # Auth, Booking, Service, Request, Invoice, Admin
│       │   ├── session/
│       │   │   ├── SecureSessionStore.kt
│       │   │   └── SessionManager.kt
│       │   ├── database/
│       │   │   ├── AppDatabase.kt
│       │   │   ├── DatabaseFactory.kt
│       │   │   ├── CacheSyncDao.kt
│       │   │   ├── catalog/
│       │   │   ├── booking/
│       │   │   ├── services/
│       │   │   └── requests/
│       │   ├── ui/                     # theme token, Loading, Empty, Error
│       │   └── util/DateMoneyFormatter.kt
│       ├── androidMain/kotlin/.../core/
│       │   ├── network/HttpEngine.android.kt
│       │   ├── database/DatabaseFactory.android.kt
│       │   └── session/SecureSessionStore.android.kt
│       ├── iosMain/kotlin/.../core/
│       │   ├── network/HttpEngine.ios.kt
│       │   ├── database/DatabaseFactory.ios.kt
│       │   └── session/SecureSessionStore.ios.kt
│       └── commonTest/kotlin/.../core/
├── feature/auth/
│   └── src/commonMain/kotlin/.../auth/
│       ├── data/AuthApi.kt / AuthRepository.kt
│       └── ui/Login* / Register*
├── feature/booking/
│   └── src/commonMain/kotlin/.../booking/
│       ├── data/BookingApi.kt / BookingRepository.kt / BookingCacheMapper.kt
│       ├── model/BookingSummary.kt
│       └── ui/SearchRooms* / BookingDetail* / MyBookings* / Invoice*
├── feature/services/
│   └── src/commonMain/kotlin/.../services/
│       ├── data/ServiceApi.kt / ServiceRepository.kt / ServiceCacheMapper.kt
│       └── ui/ServiceCatalog* / ServiceBookingDetail*
├── feature/requests/
│   └── src/commonMain/kotlin/.../requests/
│       ├── data/RequestApi.kt / RequestRepository.kt / RequestCacheMapper.kt
│       └── ui/CreateRequest* / MyRequests* / RequestDetail*
├── feature/staff/
│   └── src/commonMain/kotlin/.../staff/
│       ├── data/StaffApi.kt / StaffRepository.kt
│       └── ui/StaffBookings* / CheckIn* / Invoice* / CheckOut*
│                 / StaffServices* / StaffRequests* / RoomStatus*
└── feature/admin/
    └── src/commonMain/kotlin/.../admin/
        ├── data/AdminApi.kt / AdminRepository.kt
        └── ui/AdminHome* / RoomTypes* / Rooms* / Services*
                  / ServiceSlots* / StaffAccounts*
```

Dấu `*` là nhóm file cùng tiền tố: `Route.kt`, `Screen.kt`, `ViewModel.kt`, `UiState.kt` khi màn hình có state riêng. `Screen` và ViewModel nằm trong `commonMain`; không tạo `LoginScreen.android.kt` và `LoginScreen.ios.kt`. Test unit của logic chung nằm trong `commonTest`; test tích hợp nền tảng chỉ đặt ở source set tương ứng.

## Chiều phụ thuộc

```mermaid
flowchart TB
  IOS[iosApp: Swift/Xcode wrapper] --> APP[composeApp: App, navigation, wiring]
  AND[Android Activity] --> APP
  APP --> AUTH[feature:auth]
  APP --> BOOK[feature:booking]
  APP --> SERV[feature:services]
  APP --> REQ[feature:requests]
  APP --> STAFF[feature:staff]
  APP --> ADMIN[feature:admin]
  APP --> CORE[core: Ktor, Room KMP, session, UI chung]
  AUTH --> CORE
  BOOK --> CORE
  SERV --> CORE
  REQ --> CORE
  STAFF --> CORE
  ADMIN --> CORE
```

Feature không phụ thuộc feature khác. `AppContainer` tạo Ktor client, Room database, session store và repository bằng constructor injection. `Screen` chỉ nhận `UiState` và callback. `iosApp` chỉ nhúng framework do `composeApp` tạo; mọi yêu cầu thêm logic Swift phải có lý do nền tảng cụ thể.

## Quy tắc `expect/actual`

Chỉ dùng `expect/actual` cho ba boundary trong MVP:

1. `createHttpClientEngine()` hoặc cấu hình engine riêng theo nền tảng.
2. `createDatabaseBuilder()` để lấy đường dẫn SQLite đúng trên Android/iOS.
3. `SecureSessionStore` dùng Keystore/Keychain.

Không dùng `expect/actual` để tách DTO, repository, ViewModel, formatter nghiệp vụ hoặc screen. Nếu cần trình chọn ngày native, bọc qua interface UI nhỏ và vẫn trả về kiểu ngày chung.

## Ownership

| Vùng code | Owner chính | Hợp đồng xuất ra |
|---|---|---|
| `composeApp`, `iosApp`, `feature/auth`, `core/network`, `core/session`, Gradle | TV1 — KMP integrator/auth | build hai nền tảng, factory, route và phiên |
| `feature/booking`, `core/database/booking`, `core/database/catalog` | TV2 — Booking | repository, entity/DAO, screen dùng chung |
| `feature/services`, `core/database/services` | TV3 — Services | repository, entity/DAO, screen dùng chung |
| `feature/requests`, `core/database/requests` | TV5 — Requests | repository, entity/DAO, screen dùng chung |
| `feature/staff` | TV4 — Staff | thao tác vận hành và màn nhân viên |
| `feature/admin` | TV5 — Admin mobile | loại phòng, phòng, dịch vụ, slot và nhân viên |
| `core/network/dto` | TV1, đối chiếu contract TV6 | DTO đã chốt theo [API contract](06-api-contract.md) |

`App.kt`, route registry, version catalog và `AppDatabase.kt` là file tích hợp tập trung; TV1 ghép thay đổi bằng PR nhỏ. Owner feature cung cấp route factory, repository factory và danh sách entity/DAO cần đăng ký, không tự sửa mọi file chung trong PR lớn.

## Cổng build tối thiểu

- Mọi PR common code phải chạy compile/test common và build Android debug.
- PR chạm `iosMain`, Room schema, Ktor hoặc dependency phải build framework iOS và chạy app trên simulator.
- Cuối mỗi tuần phải có APK cài được và một bản iOS chạy từ Xcode trên simulator; không chờ tuần cuối mới kiểm tra iOS.
- CI không có macOS runner vẫn phải chạy common/Android; một thành viên dùng máy macOS chịu trách nhiệm ghi kết quả iOS smoke test vào PR.

Xem [Room KMP](10-android-sqlite.md) cho entity/DAO, [Class Diagram](12-android-class.md) cho interface và [Sequence Diagram](11-android-sequence.md) cho các luồng thực thi.
