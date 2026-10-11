# ADR-005 — OpenAPI single source và ReDoc

- Date: 2026-10-10
- Status: Accepted
- Owners: Backend / Android / QA

## Context

Contract viết lặp trong Markdown, server và client dễ lệch. Đội cần API đọc được như SPA và có thể kiểm tra tự động.

## Decision

`03-backend-api/openapi.yaml` là nguồn duy nhất. Website tài liệu render file này bằng ReDoc CE ở `/api-reference/`; build copy cùng source YAML. Markdown chỉ mô tả governance, không sao chép endpoint/schema. Server/client test hoặc generate tại boundary từ contract.

## Consequences

Review thay đổi API tập trung, ReDoc dễ đọc, CI có thể lint/breaking-check. OpenAPI không thay Domain Model và không biểu diễn hết invariant; invariant liên kết sang tài liệu domain/use case.

## Guardrails

Mỗi operation có `operationId`, security, lỗi và example; pin phiên bản ReDoc; build không dựa CDN runtime; contract test cho các mobile version còn hỗ trợ.
