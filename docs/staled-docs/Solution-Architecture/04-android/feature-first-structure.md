# Feature-First Clean Architecture

## Cây thư mục chuẩn

```text
android/
├── app/                                # Application, root DI, root navigation
├── build-logic/                        # Convention plugins
├── core/
│   ├── common/                         # Result, dispatcher, clock; không business
│   ├── designsystem/                   # Theme, token, reusable UI primitives
│   ├── navigation/                     # Typed route contract
│   ├── network/                        # Ktor engine, auth, problem mapping
│   ├── database/                       # Factory/tooling; KHÔNG chứa business table/DAO
│   ├── security/                       # Keystore facade, redaction, risk signal
│   ├── datastore/                      # Preference/session settings
│   ├── sync/                           # Sync coordinator, WorkManager plumbing
│   └── testing/                        # Test fixture/fake kỹ thuật
├── feature/                            # 1 folder = 1 bounded context
│   ├── booking/
│   │   ├── contract/                   # Route, public port, integration event
│   │   └── impl/                       # Một implementation Gradle module
│   │       └── src/main/.../booking/
│   │           ├── domain/             # Aggregate, VO, domain service, repo port
│   │           ├── application/        # Command/query use case
│   │           ├── data/               # booking.db, Room/Ktor adapter, mapper
│   │           ├── presentation/       # Screen, ViewModel, UiState
│   │           └── di/
│   ├── identity/                       # IAM/session context
│   ├── catalog/                        # Room/service/location catalog context
│   ├── stay/                           # Check-in/out, active stay context
│   ├── services/                       # Service order + shuttle context
│   ├── billing/                        # Invoice/payment projection context
│   ├── operations/                     # Request/task context
│   ├── messaging/                      # Conversation/notification context
│   ├── reviews/
│   ├── loyalty/                        # Loyalty/reward/promotion context
│   ├── workforce/                      # Staff/shift context
│   ├── inventory/
│   └── reporting/                      # Read-only downstream context
└── quality/
    ├── benchmarks/
    └── screenshot-tests/
```

Mỗi bounded context là một module group cấp cao với `contract` và `impl`. `domain/application/data/presentation` ban đầu là package nội bộ trong `impl`; chỉ tách tiếp thành Gradle submodule khi cần enforcement/build isolation. Khi tách, không thay đổi ownership hay dependency rule. Mapping đầy đủ giữa context, module và database nằm tại [SQLite Relational Database](sqlite-relational-database.md#mapping-bounded-context--feature-first-module).

## Dependency rule

```mermaid
flowchart LR
  P[Presentation] --> D[Feature Domain]
  Data[Feature Data] --> D
  P --> DS[core:designsystem]
  Data --> Net[core:network]
  Data --> DB[core:database factory]
  App[app] --> API[feature:contract]
  App --> P
  API -. no implementation dependency .- D
```

- `domain` là Kotlin thuần, không biết Compose/Ktor/Room/module contract khác.
- `presentation` gọi use case/repository interface, không gọi DAO/client.
- `data` map API entity ↔ local entity ↔ domain model; không đưa DTO/Entity lên UI.
- Feature không phụ thuộc implementation của feature khác; giao tiếp qua typed route, public port hoặc versioned integration event.
- `core` không chứa `Booking`, `Invoice`, `Task` chỉ để tái sử dụng giả tạo.
- `data` của mỗi feature sở hữu Room database/table/DAO/migration riêng; không có business `AppDatabase` dùng chung.

## Write/read trên mobile

Mobile Domain Model bảo vệ quy tắc mà thiết bị có đủ dữ liệu, tạo command và pending transition hợp lệ; **server Domain Model vẫn là thẩm quyền toàn hệ thống**. Command ghi online/offline đều đi `Presentation → Application → Android Domain → repository port → data adapter`, rồi gửi backend. Read dùng Application query port và database của context owner.

Xem [Android Domain Model](android-domain-model.md), [SQLite Relational Database](sqlite-relational-database.md) và [Inter-module Communication](inter-module-communication.md).

## Test placement

| Layer | Kiểm thử |
|---|---|
| Domain | Aggregate/value object/domain service, không Android runtime |
| Data | Mapper, repository, Room migration, MockEngine contract |
| Presentation | ViewModel state transition, Compose semantics/screenshot |
| App | Navigation, login/logout, critical end-to-end |

Architecture test cấm dependency sai chiều và DTO/Room entity xuất hiện trong public presentation/domain API.
