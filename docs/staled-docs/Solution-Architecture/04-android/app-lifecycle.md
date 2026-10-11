# App Lifecycle Architecture

```mermaid
stateDiagram-v2
  [*] --> ProcessStart
  ProcessStart --> Bootstrap
  Bootstrap --> Ready: session + local db ready
  Ready --> Foreground
  Foreground --> Background: onStop
  Background --> Foreground: resume
  Background --> ProcessDead: OS reclaim
  Foreground --> ProcessDead: crash/kill
  ProcessDead --> ProcessStart: relaunch
  Ready --> LoggedOut: logout/revoked
  LoggedOut --> Bootstrap: login
```

## Bootstrap order

1. Khởi tạo crash/privacy/clock/config không phụ thuộc session.
2. Đọc session an toàn; mở lazy các database bounded context đúng account/tenant khi feature cần.
3. Xác định root navigation; render cached state.
4. Lập lịch sync hợp lệ; refresh token single-flight khi cần.

Không chặn cold start bằng remote config, full sync hoặc analytics. Nếu session chưa xác định, dùng splash/bootstrap state thay vì nháy màn hình đăng nhập.

## Lifecycle rules

| Tình huống | Hành vi |
|---|---|
| Rotation/config change | State ở ViewModel; không gọi lại command |
| Process death | Khôi phục route/input nhỏ; load business state từ Room/server |
| Background | Persist draft/outbox trước; không giữ socket/lock vô hạn |
| Foreground | Kiểm tra session, refresh dữ liệu stale/nhạy cảm có chọn lọc |
| Token expired | Một refresh đồng thời; request khác chờ; thất bại terminal → logout |
| Account revoked | Xóa graph, cancel work, đóng/purge mọi context database scoped, về public/login |
| Low memory | Image/cache có thể bỏ; durable state không chỉ nằm trong memory |

## Session state machine

```mermaid
stateDiagram-v2
  Unknown --> Anonymous
  Unknown --> Authenticated
  Authenticated --> Refreshing
  Refreshing --> Authenticated: success
  Refreshing --> ReauthenticationRequired: invalid/reused
  Authenticated --> Revoked: push/API signal
  ReauthenticationRequired --> Anonymous
  Revoked --> Anonymous
```

Mọi network call lấy token từ session coordinator, không tự refresh. Logout/revoke phải idempotent và có thể hoàn tất khi offline.
