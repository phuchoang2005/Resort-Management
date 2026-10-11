# Navigation Architecture

## Graph

```mermaid
stateDiagram-v2
  [*] --> Bootstrap
  Bootstrap --> Public: no session
  Bootstrap --> GuestShell: guest session
  Bootstrap --> StaffShell: staff session
  Public --> Auth
  Auth --> GuestShell: guest
  Auth --> StaffShell: staff/manager
  GuestShell --> Explore
  GuestShell --> MyBooking
  GuestShell --> ActiveStay
  GuestShell --> Loyalty
  GuestShell --> Inbox
  StaffShell --> TaskQueue
  StaffShell --> FrontDesk
  StaffShell --> Operations
  StaffShell --> Reports: authorized
  GuestShell --> Public: logout/revoked
  StaffShell --> Public: logout/revoked
```

## Quy tắc

- Route typed và chỉ chứa ID/primitive; không truyền object domain/PII qua route hoặc `SavedStateHandle`.
- Mỗi feature sở hữu destination và deep-link parser; `app` chỉ compose root graph/shell.
- Destination tự load theo ID, kiểm tra session/scope và xử lý deleted/stale state.
- Back stack tách theo bottom navigation; reselect về root; process recreation khôi phục route, không giả định cache còn đủ.
- Logout/revoke xóa toàn bộ authenticated graph và local data của account; không cho Back quay lại.

## Deep link / notification

```mermaid
flowchart LR
  Link[App Link / Push target] --> Parse[Strict typed parser]
  Parse --> Auth{Session valid?}
  Auth -->|No| Login[Login + retain safe destination]
  Auth -->|Yes| Permit{Backend/local scope hint}
  Permit -->|No| Home[Safe home + message]
  Permit -->|Yes| Screen[Load resource by ID]
  Screen --> Server{Server authorizes?}
  Server -->|No| Home
  Server -->|Yes| Detail[Render detail]
```

Chỉ dùng verified HTTPS App Links cho hành động nhạy cảm. Push chứa route type + opaque resource ID, không chứa PII/nội dung bí mật. Navigation không được coi việc nhận link là bằng chứng quyền.

## Adaptive layout

Route contract không phụ thuộc compact/expanded. Compact dùng screen-to-screen; expanded có thể list-detail trong cùng destination và back ưu tiên đóng detail trước khi rời feature.
