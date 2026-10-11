# Module Dependency Diagram

## Bounded-context modules

```mermaid
flowchart TB
  app[:app composition root]
  identity[:feature:identity]
  catalog[:feature:catalog]
  booking[:feature:booking]
  stay[:feature:stay]
  services[:feature:services]
  billing[:feature:billing]
  operations[:feature:operations]
  messaging[:feature:messaging]
  reviews[:feature:reviews]
  loyalty[:feature:loyalty]
  workforce[:feature:workforce]
  inventory[:feature:inventory]
  reporting[:feature:reporting]
  core[:core:* technical only]

  app --> identity
  app --> catalog
  app --> booking
  app --> stay
  app --> services
  app --> billing
  app --> operations
  app --> messaging
  app --> reviews
  app --> loyalty
  app --> workforce
  app --> inventory
  app --> reporting
  identity --> core
  catalog --> core
  booking --> core
  stay --> core
  services --> core
  billing --> core
  operations --> core
  messaging --> core
  reviews --> core
  loyalty --> core
  workforce --> core
  inventory --> core
  reporting --> core
```

Không vẽ dependency trực tiếp giữa implementation feature vì **không được phép**. Khi booking cần catalog, implementation booking phụ thuộc `:feature:catalog:contract`; `app` bind provider. Khi module chỉ cần biết state đã đổi, dùng integration event.

## Bên trong một bounded context

```mermaid
flowchart LR
  app[:app] --> contract[:feature:booking:contract]
  app --> impl[:feature:booking:impl]
  impl --> contract
  presentation[presentation] --> application[application]
  application --> domain[domain]
  data[data] --> domain
  data --> application
  impl --- presentation
  impl --- data
  data --> network[:core:network]
  data --> db[:core:database]
  presentation --> design[:core:designsystem]
```

## Ma trận ràng buộc

| Từ | Được phụ thuộc | Không được phụ thuộc |
|---|---|---|
| `app` | Feature contract/impl, core navigation/design | DAO/HTTP/business rule |
| `feature:*:contract` | ID/value/event schema nhỏ ổn định | impl/data/Room/Ktor/Aggregate |
| `feature:*:impl` | Contract chính nó, core, contract feature khác đã phê duyệt | impl/data của feature khác |
| `core:*` | core thấp hơn được chỉ rõ | bất kỳ feature nào |
| `domain` package | Kotlin/common abstraction cùng context | Android, Compose, Ktor, Room, domain context khác |
| `data` package | domain/application cùng context, core adapter | database/DAO context khác |

## Mapping module ↔ database

| Module | Persistence owner | Cross-context data |
|---|---|---|
| `booking` | `booking_{account}.db` | `roomTypeId` + quote/name snapshot, không FK catalog |
| `stay` | `stay_{account}.db` | `bookingId` snapshot, không đọc booking DAO |
| `billing` | `billing_{account}.db` | `stayId` snapshot, payment authoritative ở server |
| `operations` | `operations_{account}.db` | department/room reference bằng ID/snapshot |
| `loyalty` | `loyalty_{account}.db` | payment source ID để projection/dedupe |
| Mọi module khác | `{context}_{account}.db` | Không cross-database join |

Danh mục đầy đủ: [SQLite Relational Database](sqlite-relational-database.md).

## Tiêu chí tạo module

Bounded context luôn là module cấp cao vì đó là boundary nghiệp vụ và persistence. Submodule layer chỉ tách khi cần enforcement/build/ownership; không tách module cho từng màn hình.

CI chạy dependency graph/architecture check. Mọi edge mới giữa feature cần public contract và review; dependency implementation-to-implementation hoặc database-to-database làm build thất bại.
