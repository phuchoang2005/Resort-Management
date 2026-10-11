# 09 — Cấu trúc thư mục Android hoàn chỉnh

Cây dưới đây là **đích triển khai cho MVP**, không phải bộ khung đã được tạo trong repo. Một app Android, tám Gradle module: `:app`, `:core`, `:feature:auth`, `:feature:booking`, `:feature:services`, `:feature:requests`, `:feature:staff`, `:feature:admin`. Dùng package gốc ví dụ `vn.edu.resortmanagement`; nhóm thay bằng application ID thật một lần ở tuần 1. Không tạo module domain/use-case/DI riêng chỉ để đủ tầng.

```text
android/
├── README.md                         # chạy emulator, API URL, build APK
├── settings.gradle.kts                # include 8 module
├── build.gradle.kts                   # plugin chung
├── gradle.properties
├── gradle/libs.versions.toml          # khóa version tập trung
├── gradlew / gradlew.bat
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   └── java/vn/edu/resortmanagement/
│       │       ├── ResortApplication.kt
│       │       ├── MainActivity.kt
│       │       ├── AppContainer.kt      # lắp API, Room, repository, factory
│       │       ├── AppNavHost.kt        # graph GUEST/STAFF/ADMIN, guard theo role
│       │       └── navigation/Routes.kt # tên route/argument ổn định
│       └── androidTest/.../AppNavigationTest.kt
├── core/
│   ├── build.gradle.kts
│   └── src/main/java/vn/edu/resortmanagement/core/
│       ├── model/                     # UserRole, BookingStatus, RoomStatus,
│       │   └── Enums.kt               # ServiceStatus, RequestStatus, ApiError
│       ├── network/
│       │   ├── ApiClientFactory.kt     # Retrofit/OkHttp/base URL
│       │   ├── AuthInterceptor.kt      # bearer token
│       │   ├── ApiErrorMapper.kt       # HTTP code -> lỗi UI
│       │   └── dto/                   # DTO chung, tách file theo nghiệp vụ
│       │       ├── AuthDtos.kt
│       │       ├── BookingDtos.kt
│       │       ├── ServiceDtos.kt
│       │       ├── RequestDtos.kt
│       │       ├── InvoiceDtos.kt
│       │       └── AdminDtos.kt
│       ├── session/
│       │   ├── SessionStore.kt         # DataStore token/role/userId
│       │   └── SessionManager.kt       # login/logout/401, xóa cache khi đổi user
│       ├── database/
│       │   ├── AppDatabase.kt          # danh sách Entity và DAO; owner nền sửa
│       │   ├── CacheSyncDao.kt         # thời điểm tải theo resource
│       │   ├── catalog/                # RoomTypeEntity, RoomEntity, CatalogDao
│       │   ├── booking/                # BookingEntity, BookingDao, InvoiceEntity,
│       │   │                           # InvoiceItemEntity, InvoiceDao
│       │   ├── services/               # ServiceEntity, SlotEntity,
│       │   │                           # ServiceBookingEntity, ServiceDao
│       │   └── requests/               # SupportRequestEntity, RequestDao
│       ├── ui/
│       │   ├── ResortTheme.kt
│       │   ├── LoadingView.kt
│       │   ├── EmptyView.kt
│       │   └── ErrorView.kt
│       └── util/DateMoneyFormatter.kt
├── feature/auth/
│   ├── build.gradle.kts
│   └── src/main/java/vn/edu/resortmanagement/auth/
│       ├── data/AuthApi.kt
│       ├── data/AuthRepository.kt
│       ├── ui/LoginRoute.kt / LoginScreen.kt / LoginViewModel.kt
│       └── ui/RegisterRoute.kt / RegisterScreen.kt / RegisterViewModel.kt
├── feature/booking/
│   ├── build.gradle.kts
│   └── src/main/java/vn/edu/resortmanagement/booking/
│       ├── data/BookingApi.kt
│       ├── data/BookingRepository.kt
│       ├── data/BookingCacheMapper.kt
│       ├── model/BookingSummary.kt
│       └── ui/SearchRooms*, BookingDetail*, MyBookings*
├── feature/services/
│   ├── build.gradle.kts
│   └── src/main/java/vn/edu/resortmanagement/services/
│       ├── data/ServiceApi.kt / ServiceRepository.kt / ServiceCacheMapper.kt
│       ├── model/ServiceSummary.kt
│       └── ui/ServiceCatalog*, ServiceBookingDetail*
├── feature/requests/
│   ├── build.gradle.kts
│   └── src/main/java/vn/edu/resortmanagement/requests/
│       ├── data/RequestApi.kt / RequestRepository.kt / RequestCacheMapper.kt
│       ├── model/RequestSummary.kt
│       └── ui/CreateRequest*, MyRequests*, RequestDetail*
├── feature/staff/
│   ├── build.gradle.kts
│   └── src/main/java/vn/edu/resortmanagement/staff/
│       ├── data/StaffApi.kt / StaffRepository.kt
│       ├── ui/StaffBookings* / CheckIn*
│       ├── ui/Invoice* / CheckOut*
│       ├── ui/StaffServices*
│       └── ui/StaffRequests* / RoomStatus*
└── feature/admin/
    ├── build.gradle.kts
    └── src/main/java/vn/edu/resortmanagement/admin/
        ├── data/AdminApi.kt / AdminRepository.kt
        ├── ui/AdminHome* / RoomTypes* / Rooms*
        ├── ui/Services* / ServiceSlots*
        └── ui/StaffAccounts*
```

Dấu `*` nghĩa là nhóm file cùng tiền tố: `Route.kt`, `Screen.kt`, `ViewModel.kt`, `UiState.kt` khi màn hình có state riêng. Không đặt nhiều class không liên quan vào một file chỉ để khớp cây. Test unit nằm trong `src/test/` của module sở hữu ViewModel/repository; Android UI test nằm trong `app/src/androidTest/`.

## Chiều phụ thuộc

```mermaid
flowchart TB
  APP[app: điều hướng và lắp ghép] --> AUTH[feature:auth]
  APP --> BOOK[feature:booking]
  APP --> SERV[feature:services]
  APP --> REQ[feature:requests]
  APP --> STAFF[feature:staff]
  APP --> ADMIN[feature:admin]
  APP --> CORE[core: network, SQLite, session, UI chung]
  AUTH --> CORE
  BOOK --> CORE
  SERV --> CORE
  REQ --> CORE
  STAFF --> CORE
  ADMIN --> CORE
```

Feature **không** phụ thuộc feature khác. `AppContainer` tạo Retrofit API, Room DAO và repository rồi truyền repository/factory vào `Route` của feature. `Screen` chỉ nhận `UiState` và callback, không biết Retrofit/Room. Admin mobile gọi cùng `/admin/*` API với Waku; các form ghi dữ liệu chỉ cập nhật sau response server. `NavHost`/`AppDatabase` là hai file tích hợp tập trung; owner nền nhận PR nhỏ để thêm route/entity, tránh nhiều người sửa cùng lúc.

## Luồng dữ liệu và ownership

| Thư mục | Owner chính | Hợp đồng xuất ra |
|---|---|---|
| `app/`, `feature/auth`, `core/network`, `core/session`, `AppDatabase.kt`, Gradle | TV1 — Android integrator/auth | factory, route, phiên |
| `feature/booking`, `core/database/booking`, `core/database/catalog` | TV2 — Booking | repository, entity/DAO, screen |
| `feature/services`, `core/database/services` | TV3 — Services | repository, entity/DAO, screen |
| `feature/requests`, `core/database/requests` | TV5 — Requests | repository, entity/DAO, screen |
| `feature/staff` | TV4 — Staff | thao tác vận hành, màn nhân viên |
| `feature/admin` | TV5 — Admin Android | loại phòng, phòng, dịch vụ, slot và tài khoản nhân viên |
| `core/network/dto` | TV1, đối chiếu contract TV6 | DTO đã chốt tại [contract](06-api-contract.md) |

Một PR feature chỉ sửa thư mục của mình và các file database theo ownership. Khi cần DTO/route mới, mở PR contract nhỏ trước; integrator cập nhật `core`/`app`, sau đó feature branch rebase. Đây là quy tắc giảm conflict, không phải rào cản để một người không được hỗ trợ người khác.

Xem [SQLite](10-android-sqlite.md) cho entity/DAO, [Class Diagram](12-android-class.md) cho interface và [Sequence Diagram](11-android-sequence.md) cho các luồng thực thi.
