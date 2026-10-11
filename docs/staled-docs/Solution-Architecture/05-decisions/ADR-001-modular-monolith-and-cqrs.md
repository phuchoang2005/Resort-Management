# ADR-001 — Modular Monolith và CQRS nhẹ

- Date: 2026-10-10
- Status: Accepted
- Owners: Architecture / Backend

## Context

42 yêu cầu trải nhiều miền nhưng booking, stay, billing, loyalty và inventory có transaction/invariant chặt. Tách microservice sớm làm tăng distributed transaction và vận hành khi chưa có bằng chứng scale/ownership.

## Decision

Triển khai backend dạng modular monolith theo bounded context. Mọi write đi `Inbound adapter → Application command → Domain Model → repository port → Infrastructure`; mọi read đi `Application query port → Infrastructure read adapter`, không cần hydrate aggregate. Dùng transaction outbox cho side effect hậu commit.

## Consequences

- Dễ giữ nhất quán và triển khai ban đầu; module boundary vẫn test được.
- Read model tối ưu mà không làm loãng domain write.
- Database/process là shared failure boundary; cần architecture test và ownership tránh coupling.
- Chỉ tách service khi có yêu cầu scale, security, release cadence hoặc ownership đo được.

## Verification

Dependency tests, cấm DAO trong API/domain, scenario race/idempotency, và review mọi cross-module table access.
