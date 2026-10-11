# ADR-006 — Persistence riêng theo bounded context

- Date: 2026-10-11
- Status: Accepted
- Owners: Android / Backend / Architecture

## Context

Một database/table model dùng chung khiến module phụ thuộc schema nội bộ của nhau, luật nghiệp vụ bị bypass qua DAO/SQL và khó tách ownership. Android còn có rủi ro một `AppDatabase` trở thành shared mutable state giữa mọi feature.

## Decision

- Backend: một PostgreSQL schema riêng cho mỗi bounded context; module sở hữu table, migration, audit và outbox trong schema đó.
- Android: một Room database file riêng cho mỗi bounded context; module sở hữu table, DAO, migration, sync outbox/integration inbox-outbox.
- Không cross-context FK, join, trigger, DAO hoặc direct write/read.
- Cross-context reference bằng opaque ID + snapshot tối thiểu. Đồng bộ bằng Application port hoặc versioned integration event.
- Reporting sở hữu projection riêng và không đọc trực tiếp table nguồn trong request path.

## Consequences

- Boundary/ownership rõ, giảm coupling và dễ tách service/module.
- Dữ liệu có thể lặp snapshot; consistency cross-context là eventual hoặc do process manager điều phối.
- Không có transaction SQLite xuyên context; durable local event cần outbox/inbox và idempotency.
- Nhiều Room database/migration hơn; app phải mở lazy và quản lý purge/account lifecycle có hệ thống.

## Guardrails / Verification

- Architecture test cấm import `data`/DAO/entity của context khác.
- Database permission backend giới hạn runtime role theo schema khi khả thi.
- CI scan migration/SQL cho cross-schema reference và shared business table.
- Logout test xác nhận mọi database account-scoped được đóng và purge.
- Contract/event compatibility test và inbox duplicate test cho interaction giữa module.
