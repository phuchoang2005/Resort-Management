# Local Data Architecture

## Thành phần

```mermaid
flowchart TB
  subgraph Booking[Booking bounded context]
    BRepo[Booking repository]
    BRepo --> BDao[Booking DAO]
    BDao --> BDB[(booking.db)]
  end
  subgraph Operations[Operations bounded context]
    ORepo[Operations repository]
    ORepo --> ODao[Operations DAO]
    ODao --> ODB[(operations.db)]
  end
  subgraph Identity[Identity bounded context]
    IRepo[Session repository]
    IRepo --> Secure[Keystore-backed secure storage]
    IRepo --> IDB[(identity.db)]
  end
  BRepo --> Remote[Ktor remote adapter]
  ORepo --> Remote
  Settings[DataStore: non-secret app settings]
```

Room database của **context owner** là nguồn đọc duy nhất cho màn hình có cache; network cập nhật database owner trong transaction rồi Flow phát state mới. Không có `AppDatabase` hoặc business table chung. Màn hình tổng hợp combine public query port của nhiều context ở Application/UI layer, không SQL join.

## Schema rules

- Tách `RemoteDto`, `Entity`, `DomainModel`, `UiModel`; mapper explicit và test được.
- Mỗi context sở hữu database file/table/DAO/migration; module khác không import hoặc mở file đó.
- Mọi row nhạy cảm có `accountId/tenantId`; mặc định file database cũng tách theo account.
- Lưu `serverVersion`, `serverUpdatedAt`, `cachedAt`, `syncStatus`; không dùng `cachedAt` để giải quyết conflict.
- Quan hệ/query phức tạp chỉ dùng view/projection trong cùng context. Cross-context dùng ID/snapshot/event.
- Search local FTS chỉ cho field được phép lưu; PII tối thiểu.

Schema/table chi tiết xem [SQLite Relational Database](sqlite-relational-database.md).

## Cache policy

| Dữ liệu | Chính sách gợi ý |
|---|---|
| Resort/catalog public | Stale-while-revalidate, TTL dài |
| Booking/stay/invoice | Render cache + refresh khi vào/foreground/push |
| Task queue | Render cache + periodic/on-demand sync; freshness rõ |
| Payment QR/status | TTL rất ngắn; luôn xác nhận server |
| Report/dashboard | Cache theo filter + show `lastUpdatedAt`; không offline export |

## Migration và xóa dữ liệu

- Mỗi module sở hữu Room migration và test từ các version đang hỗ trợ; không destructive migration ở production.
- Schema version nâng cùng compatibility mapper; pending outbox không bị mất qua migration.
- Logout/account switch dừng sync/event dispatcher, đóng và purge toàn bộ database theo account. Token secret không nằm trong Room/DataStore thường.
- Android backup loại trừ token, Room nhạy cảm và device-bound identifiers; kiểm tra manifest backup rules.

## Paging

Paging 3 + RemoteMediator của từng context lưu items và remote keys vào database owner cùng transaction. Refresh theo query key; filter/sort là value object ổn định. Không dùng remote key table chung hoặc page number nếu server dùng cursor.
