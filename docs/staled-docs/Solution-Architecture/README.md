# Solution Architecture – Resort Management

Thiết kế cho ứng dụng Android và backend phục vụ 42 yêu cầu nghiệp vụ, 45 use case trong [Business Analyst](../Business-Analyst/README.md). Bộ tài liệu ưu tiên diagram, quyết định có thể kiểm chứng và đường dẫn truy vết.

## Quy tắc kiến trúc bắt buộc

```mermaid
flowchart LR
  UI[Android / Admin UI]
  CMD[Application command]
  DM[Domain Model]
  WP[Write port]
  WA[Infrastructure adapter]
  DB[(PostgreSQL)]
  Q[Application query port]
  RA[Infrastructure read adapter]

  UI -->|Ghi| CMD --> DM --> WP --> WA --> DB
  UI -->|Đọc| Q --> RA --> DB
```

- Mọi luồng **ghi** bắt buộc đi qua Domain Model để kiểm tra invariant; controller, worker, repository và client không được ghi tắt vào dữ liệu nghiệp vụ.
- Luồng **đọc** dùng port ở Application và adapter ở Infrastructure; không bắt buộc dựng aggregate.
- Backend là nguồn sự thật cho giao dịch, phân quyền và đồng bộ; Room là nguồn đọc cục bộ của Android, không phải nguồn quyết định nghiệp vụ toàn hệ thống.
- API, event và database không được dùng trực tiếp làm model UI hoặc Domain Model.

## Mục lục

| Chủ đề | Tài liệu |
|---|---|
| Nền tảng | [System & Deployment](01-foundation/README.md) |
| Domain và dữ liệu | [DDD Tactical, relational database, data architecture](02-domain-data/README.md) |
| Backend và API | [Backend, Security, Sequence, API Contract](03-backend-api/README.md) |
| Android | [Domain Model, SQLite theo bounded context, security, module, navigation, state và cơ chế mobile](04-android/README.md) |
| Quyết định | [Architectural Decision Records](05-decisions/README.md) |

## Công nghệ chuẩn

| Vùng | Lựa chọn |
|---|---|
| Android UI | Kotlin, Jetpack Compose, Material 3, Navigation Compose |
| Android runtime | ViewModel, Coroutines, StateFlow, Hilt |
| Network & serialization | Ktor Client, kotlinx.serialization |
| Local & background | Room/SQLite, DataStore, WorkManager, Paging 3 |
| Backend | Kotlin, Ktor Server, Coroutines, kotlinx.serialization |
| Persistence & integration | PostgreSQL, Redis, S3-compatible object storage, message broker/outbox |
| Contract & documentation | OpenAPI 3.1, ReDoc CE, Mermaid; PlantUML cho sơ đồ BA hiện có |

Chi tiết lý do, hệ quả và giới hạn được ghi tại [ADR](05-decisions/README.md); danh sách trên không thay thế ADR.

## Thứ tự đọc

1. [System Context](01-foundation/system-context.md) và [Domain Model](02-domain-data/domain-model.md).
2. [Backend Architecture](03-backend-api/backend-architecture.md) và [API Contract](03-backend-api/api-contract.md).
3. [Android Domain Model](04-android/android-domain-model.md), [SQLite Database](04-android/sqlite-relational-database.md), [Feature-first structure](04-android/feature-first-structure.md) và [Security](04-android/android-security.md).
4. [Security](03-backend-api/security-design.md), [Deployment](01-foundation/deployment-diagram.md) và [ADR](05-decisions/README.md).

Khi chạy website tài liệu, mở [ReDoc API Reference](/api-reference/) để đọc contract tương tác; file [OpenAPI YAML](03-backend-api/openapi.yaml) vẫn là nguồn duy nhất.
