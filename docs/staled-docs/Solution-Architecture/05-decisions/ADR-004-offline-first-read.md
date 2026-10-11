# ADR-004 — Local-first read, server-authoritative write

- Date: 2026-10-10
- Status: Accepted
- Owners: Android / Backend

## Context

Mạng tại resort có thể gián đoạn, nhưng booking, payment, point và stock cần trạng thái toàn hệ thống. “Offline-first cho mọi thứ” có thể tạo xác nhận sai.

## Decision

UI quan sát Room database của context owner và refresh từ server. Một tập command vận hành ít rủi ro được queue trong sync outbox riêng của context rồi gửi bằng WorkManager. Server Domain Model quyết định chấp nhận; các command tài chính/availability quan trọng không báo thành công offline. Conflict không dùng last-write-wins cho state machine.

## Consequences

Đọc nhanh và nhân viên tiếp tục thao tác giới hạn khi mất mạng. UI/data model phải thể hiện pending/rejected/conflict; backend cần sync endpoint và idempotency store.

## Guardrails

Whitelist offline command type, expected version, command UUID ổn định, account isolation, queue age metrics và UX giải quyết conflict.
