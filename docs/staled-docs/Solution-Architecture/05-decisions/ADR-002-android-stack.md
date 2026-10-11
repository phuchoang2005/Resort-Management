# ADR-002 — Android application stack

- Date: 2026-10-10
- Status: Accepted
- Owners: Android

## Context

Ứng dụng cần UI hiện đại, state nhất quán, offline có kiểm soát và module theo feature. Stack phải ưu tiên thư viện Android/Kotlin chính thống, testability và lifecycle safety.

## Decision

- UI: Jetpack Compose + Material 3 + typed Navigation Compose.
- State/concurrency: ViewModel + Coroutines + `StateFlow`; UDF/MVI nhẹ, không framework state machine bổ sung.
- DI: Hilt.
- Network/serialization: Ktor Client + kotlinx.serialization.
- Local/background: Room (SQLite database riêng theo bounded context), DataStore, WorkManager, Paging 3.
- Cấu trúc: feature-first Clean Architecture; layer là ranh giới dependency, không bắt buộc module hóa quá mức.

## Consequences

Compose/state stream hỗ trợ UI reactive; Ktor/kotlinx thống nhất Kotlin; Room/WorkManager xử lý durability/lifecycle. Đổi lại cần convention plugin, mapper rõ, migration test theo từng context và kỷ luật không đưa framework vào domain hay chia sẻ business table.

## Guardrails

Pin version qua version catalog/lockfile, upgrade định kỳ theo test matrix. Không thêm RxJava, Retrofit, alternate DI/database/navigation nếu chưa có ADR chứng minh khoảng trống.
