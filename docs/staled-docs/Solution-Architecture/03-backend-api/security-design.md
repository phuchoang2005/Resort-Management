# Security Design

Tài liệu này mô tả security end-to-end và backend. Thiết kế chi tiết riêng cho thiết bị, Room/SQLite, Android component, Keystore, backup, screenshot và build release nằm tại [Android Security Architecture](../04-android/android-security.md).

## Trust boundaries

```mermaid
flowchart LR
  U[User] --> D[Untrusted Android device]
  D -->|TLS, OAuth/OIDC| E[Edge/WAF]
  E --> A[Backend API]
  A -->|private network| DB[(Database)]
  A -->|mTLS/signature where supported| P[Payment/Push/Object providers]
  P -->|signed webhook + replay check| E
```

Thiết bị, client input, deep link, notification payload và webhook đều không đáng tin cậy. Backend luôn tái kiểm tra identity, scope, invariant và giá trị tiền.

## Identity & session

- OIDC/OAuth 2.1 Authorization Code + PKCE cho mobile; access token ngắn hạn, refresh token rotation và reuse detection.
- Token lưu bằng Android Keystore-backed encrypted storage; logout/account switch xóa token, Room data theo user và pending command không còn quyền.
- MFA bắt buộc cho vai trò quản lý/tài chính; step-up auth cho đổi quyền, điều chỉnh giao dịch, xuất báo cáo nhạy cảm.
- Device integrity/app attestation là tín hiệu tăng cường, không thay thế authorization.

## Authorization model

```mermaid
flowchart LR
  Identity[Identity claims] --> Policy[RBAC + attributes]
  Resource[Resource tenant/department/owner] --> Policy
  Action[Command/query] --> Policy
  Policy -->|allow| Domain[Domain operation]
  Policy -->|deny default| Reject[403 + audit]
```

| Thành phần | Ví dụ |
|---|---|
| Role | Guest, Receptionist, Staff, Department Manager, General Manager, Finance |
| Attribute | `tenantId`, `departmentId`, `userId`, `assignedTaskIds`, `stayId` |
| Policy | Guest chỉ xem booking của mình; quản lý bộ phận chỉ xem KPI/báo cáo của bộ phận; finance adjustment cần reason |

Object-level authorization áp dụng ở Application và filter ngay trong query adapter để tránh rò rỉ qua list/count/export. Không tin `role`, `price`, `departmentId`, `customerId` do client gửi nếu có thể suy ra từ identity/resource.

## Control matrix

| Rủi ro | Kiểm soát phòng ngừa | Phát hiện/phục hồi |
|---|---|---|
| Credential/token theft | PKCE, rotation, secure storage, TLS, no token log | Reuse detection, revoke session/device |
| Broken object authorization | Policy theo resource/scope, opaque UUID | 403 metrics, audit denied sensitive action |
| Booking race | Domain check + DB exclusion/optimistic lock | Conflict telemetry, reconciliation |
| Duplicate payment/reward | Idempotency key + provider reference unique | Ledger reconciliation |
| Webhook spoof/replay | Signature, timestamp tolerance, event ID unique | Quarantine + alert |
| Offline command replay | Per-command UUID, actor binding, server idempotency | Sync conflict state; manual resolution |
| PII leakage | Field minimization, encryption, masking, private URL | DLP/log scan, access audit, key rotation |
| Tampered app/deep link | Verified App Links, strict route parsing, backend checks | Invalid-link telemetry |
| Dependency/supply chain | Lockfile, SCA, SBOM, signed artifacts | Patch SLA and rollback |

## API protection

- Request schema validation, content type allowlist, body/file limit, malware scan cho upload.
- Rate limit riêng cho login/OTP, search, payment, sync và export; trả `429` với `Retry-After`.
- `Idempotency-Key` bắt buộc cho POST command nhạy cảm; key gắn user + operation + canonical payload hash.
- CORS chỉ áp dụng Admin Web allowlist; mobile native không dùng CORS như security control.
- Lỗi không lộ stack/SQL; `problem+json` có code ổn định, correlation ID và field errors an toàn.

## Secrets, encryption, audit

- Secret ở managed secret store; không commit, không đóng trong APK; rotate theo runbook.
- TLS 1.2+ khi truyền; encryption at rest cho DB/backup/object; field encryption cho định danh nhạy cảm nếu yêu cầu pháp lý.
- Audit append-only cho quyền, tài chính, giá/chính sách, room state, stock, loyalty, review moderation và export.
- Audit không chứa secret; before/after được redact. Truy cập audit cũng cần quyền và được audit.

## Security verification

Threat modeling cho booking/payment/offline sync trước release; SAST/SCA/secret scan mỗi CI; API authorization test theo ma trận role-resource; mobile backup/screenshot/log review; pentest trước production và sau thay đổi ranh giới tin cậy lớn.
