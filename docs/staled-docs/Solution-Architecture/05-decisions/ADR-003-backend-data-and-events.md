# ADR-003 — Backend, persistence và integration events

- Date: 2026-10-10
- Status: Accepted
- Owners: Backend / Platform

## Context

Đội dùng Kotlin trên Android; backend cần REST, coroutine, transaction quan hệ, audit và provider integration. Nghiệp vụ cần constraint mạnh hơn document store.

## Decision

- Ktor Server + Coroutines + kotlinx.serialization cho API/backend worker.
- PostgreSQL là system of record với schema/table riêng cho từng bounded context; Redis chỉ cache/rate-limit/lock phụ trợ, không là nguồn đúng.
- Object storage riêng tư cho binary; signed URL ngắn hạn.
- Transactional outbox + broker cho notification/projection; at-least-once với consumer idempotent.
- Payment/provider qua outbound port; webhook signed và idempotent.

## Consequences

Chia sẻ ngôn ngữ/tooling Kotlin và tận dụng relational constraint. Nhóm phải tự duy trì convention observability/error/transaction nhiều hơn full-stack framework. Broker/Redis có thể trì hoãn tới khi nhu cầu production; outbox table vẫn giữ contract.

## Guardrails

Không dùng distributed cache để quyết định tiền/phòng; không publish event trước commit; không network call trong transaction; migration expand-contract; không cross-schema FK/join/write hoặc business table dùng chung.
