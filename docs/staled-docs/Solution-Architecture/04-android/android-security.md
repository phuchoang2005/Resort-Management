# Android Security Architecture

Backend vẫn là trust authority, nhưng Android phải giảm thiệt hại khi thiết bị mất, app bị reverse-engineer, process bị hook, deep link/push giả mạo hoặc dữ liệu local bị trích xuất.

## Threat boundaries

```mermaid
flowchart LR
  User[User + device credential] --> App[App process]
  Other[Other apps / intents / clipboard] --> Components[Exported components]
  App --> KeyStore[Android Keystore]
  App --> DBs[(Module-owned Room DBs)]
  App --> Files[App-private files]
  App -->|TLS only| API[Backend]
  Push[FCM / untrusted payload] --> Components
  Root[Root/hook/debug/repackaging] -. attacks .-> App
```

Không xem root detection, obfuscation hoặc Play Integrity là authorization. Chúng là risk signal; backend vẫn xác thực actor, resource, version và invariant.

## Security ownership theo module

| Module | Trách nhiệm |
|---|---|
| `core:security` | Keystore facade, crypto primitives approved, redaction, device-risk interface; không chứa token/business data |
| `identity` | OIDC/PKCE session, token lifecycle, re-auth, account key, revoke/logout |
| `core:network` | TLS config, auth interceptor, correlation/idempotency headers, safe error mapping |
| Mỗi feature data | Phân loại field, Room/file/backup policy, purge, secure logging của context |
| `app` | Manifest/component policy, root navigation/session gate, screenshot policy |

Không có “security module” toàn quyền đọc database của mọi context. Security cung cấp capability; owner module áp dụng và kiểm thử policy trên dữ liệu của mình.

## Data classification trên thiết bị

| Lớp | Ví dụ | Có lưu local? | Bảo vệ |
|---|---|---|---|
| Secret | refresh token, key | Chỉ khi cần | Token được mã hóa bằng key Keystore; key không export; không backup/log |
| Restricted | payment QR còn hiệu lực, giấy tờ định danh | Mặc định không; TTL ngắn nếu bắt buộc | app-private, encrypted field/file, screenshot/clipboard hạn chế |
| Confidential | booking, invoice, message, lịch ca | Có theo offline need | database theo account, backup excluded, purge logout, redacted logs |
| Internal | task, tồn kho, report | Chỉ scope cần thiết | department/account scope, freshness, no external export |
| Public | catalog resort | Có | integrity/version; có thể giữ qua logout |

Data minimization ưu tiên hơn mã hóa: field không cần offline thì không lưu.

## Session và key lifecycle

```mermaid
stateDiagram-v2
  [*] --> Anonymous
  Anonymous --> Authenticating: Authorization Code + PKCE
  Authenticating --> Authenticated: token exchange
  Authenticated --> Locked: background timeout / sensitive action
  Locked --> Authenticated: biometric/device credential
  Authenticated --> Refreshing: access token expires
  Refreshing --> Authenticated: rotation success
  Refreshing --> Revoked: invalid/reuse detected
  Authenticated --> Revoked: backend/push signal
  Revoked --> Purging
  Purging --> Anonymous
```

- Authorization Code + PKCE; không dùng embedded WebView cho login.
- Access token chỉ memory khi có thể; refresh token mã hóa bằng key Android Keystore, rotation atomic.
- Key alias gắn account + environment + purpose; không dùng một key cho token, database và file.
- Với action tài chính/quản trị, yêu cầu backend step-up; local biometric chỉ mở quyền dùng key/UI, không tự cấp quyền server.
- Refresh single-flight; request chờ cùng kết quả. Refresh terminal failure phát `SessionRevoked.v1` và purge toàn bộ context database.

Android Keystore giữ key material khó trích xuất và cho phép giới hạn mục đích/xác thực khi dùng key; xem [Android Keystore](https://developer.android.com/privacy-and-security/keystore).

## SQLite và file protection

- Dùng app-private internal storage; không đặt database/attachment ở external/shared storage.
- File-based encryption của Android là baseline. Nếu threat model/pháp lý yêu cầu bảo vệ database khi attacker lấy được file ngoài OS sandbox, dùng thư viện SQLite encryption đã security-review; master key phải được wrap bởi Keystore. Không tự viết crypto.
- Mỗi bounded context có key/policy và database riêng; compromise repository của module không cấp API đọc database khác.
- Không lưu raw token trong Room/DataStore. DataStore chỉ lưu non-secret preference hoặc ciphertext envelope do identity sở hữu.
- Tắt backup cho secret/account database bằng `dataExtractionRules`/backup rules; bao gồm `-wal`, `-shm`, cache và attachment.
- Không ghi payload outbox nhạy cảm vượt nhu cầu; payment QR/xác thực tạm có TTL và secure delete logic best-effort.

## Network

```xml
<network-security-config>
  <base-config cleartextTrafficPermitted="false">
    <trust-anchors>
      <certificates src="system" />
    </trust-anchors>
  </base-config>
  <debug-overrides>
    <trust-anchors>
      <certificates src="user" />
    </trust-anchors>
  </debug-overrides>
</network-security-config>
```

- HTTPS/TLS cho mọi endpoint; release không trust user CA hoặc hostname verifier tùy biến “accept all”.
- Network Security Configuration tách debug/release; Android cung cấp cấu hình declarative cho cleartext/trust anchor ([Android Developers](https://developer.android.com/privacy-and-security/security-config)).
- Certificate pinning chỉ dùng khi có ownership endpoint, ít nhất một backup pin, quy trình rotation/emergency và telemetry; pin sai có thể khóa toàn bộ app.
- Ktor logging release dùng allowlist metadata; redact `Authorization`, cookie, token, QR, message, phone/email, request/response body mặc định.
- Idempotency key/correlation ID không chứa PII; error UI không hiện stack/raw body.

## Android components, deep links và IPC

| Surface | Quy định |
|---|---|
| Activity/service/receiver/provider | `exported=false` mặc định; exported component phải có use case, input validation và permission phù hợp |
| App Links | HTTPS verified link; parser allowlist route/parameter; load ID rồi backend authorize |
| Push | Payload là hint, không là state; không chứa PII; refresh backend trước khi action |
| File sharing | `FileProvider`, URI grant ngắn hạn, path allowlist; không `file://` |
| PendingIntent | Explicit + immutable khi có thể; unique request code/data; không implicit mutable intent |
| WebView | Tránh cho core flow; nếu bắt buộc: allowlist origin, tắt file/content access không cần, không JS bridge với content không tin |
| Clipboard | Không tự copy token/PII; cảnh báo và auto-clear best-effort cho dữ liệu nhạy cảm |

Android khuyến nghị component/provider không cần chia sẻ phải không export; xem [Android security best practices](https://developer.android.com/privacy-and-security/security-best-practices). OWASP cũng yêu cầu xác thực/phân quyền cho component được expose ([MASWE-0018](https://mas.owasp.org/MASWE/MASVS-AUTH/MASWE-0018/)).

## UI privacy và permissions

- Screen chứa giấy tờ/payment secret có `FLAG_SECURE` theo policy; không bật toàn app nếu làm hỏng accessibility/support không cần thiết.
- Recent-task snapshot của màn hình nhạy cảm được che; notification lock-screen dùng nội dung tổng quát.
- Runtime permission request đúng thời điểm và tối thiểu; location/camera/photo dùng system picker/API scoped khi có thể.
- Denial không làm crash hoặc ép người dùng; module chỉ thấy permission result qua port, không tự giữ Activity.
- Accessibility text không vô tình đọc token/QR; analytics event không mang user content.

## Build, release và tamper resistance

- Release signing key được bảo vệ ngoài repo/CI secret thường; Play App Signing hoặc tương đương, rotation plan.
- R8/obfuscation giảm reverse engineering nhưng secret không bao giờ đóng trong APK.
- Dependency lock/version catalog, SBOM, SCA và secret scan; SDK bên thứ ba phải có data-flow/permission review.
- Debuggable false, test endpoint/diagnostic menu bị loại khỏi release; production không cho chọn arbitrary base URL.
- Play Integrity/app attestation có thể gửi risk signal tới backend cho fraud-sensitive command; fail-open/closed theo threat/risk và có fallback thiết bị hợp lệ.

## Logging và crash reporting

```mermaid
flowchart LR
  Event[Log / crash / metric] --> Redact[Structured allowlist + redaction]
  Redact --> Sample[Sampling + consent/policy]
  Sample --> Export[Telemetry backend]
```

Chỉ gửi operation ID, error code, app/device class và correlation ID. Không gửi database row, message, invoice line, token, full URL/query hoặc attachment. Stack trace phải loại local path/user input có thể chứa PII.

## Verification matrix

| Gate | Kiểm tra |
|---|---|
| Unit | token rotation, redaction, deep-link parser, domain authorization hints |
| Instrumentation | backup exclusion, logout purge toàn bộ module DB, screenshot policy, exported component |
| Network | cleartext fail, release không trust debug CA, TLS/hostname failure fail-closed |
| Storage | APK/device backup không có token/key/PII ngoài policy; database account isolation |
| Static/supply chain | lint, SAST, dependency/secret scan, manifest diff, SBOM |
| Dynamic | MASVS-aligned test, tampered intent/push, rooted/hooked device behavior, process death |

Security acceptance dùng [OWASP MASVS](https://mas.owasp.org/MASVS/) làm checklist kiểm chứng; threat model booking/payment/offline sync được cập nhật khi thêm data flow hoặc exported surface.
