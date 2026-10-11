# System Context & Quality Drivers

## Bối cảnh

```mermaid
C4Context
  title Resort Management — System Context
  Person(guest, "Khách", "Tìm/đặt phòng, lưu trú, thanh toán, yêu cầu, điểm")
  Person(staff, "Nhân viên", "Lễ tân, buồng phòng, kỹ thuật, tài chính")
  Person(manager, "Quản lý", "Cấu hình, giám sát, báo cáo")
  System(android, "Android App", "Giao diện khách và nhân viên; offline có kiểm soát")
  System(admin, "Admin Web", "Nghiệp vụ quản trị chuyên sâu")
  System(backend, "Resort Backend", "Nguồn sự thật nghiệp vụ, quyền, đồng bộ, audit")
  System_Ext(payment, "Payment Provider", "QR, trạng thái thanh toán/hoàn")
  System_Ext(push, "Push Provider", "Thông báo thiết bị")
  System_Ext(storage, "Object Storage", "Ảnh, hóa đơn điện tử")

  Rel(guest, android, "Sử dụng")
  Rel(staff, android, "Sử dụng")
  Rel(manager, admin, "Sử dụng")
  Rel(android, backend, "HTTPS/JSON, WebSocket tùy chọn")
  Rel(admin, backend, "HTTPS/JSON")
  Rel(backend, payment, "API + signed webhook")
  Rel(backend, push, "Push API")
  Rel(backend, storage, "Private object API")
```

Android không kết nối trực tiếp database, payment provider hoặc object storage riêng tư. Mọi quyền truy cập và quyết định nghiệp vụ đều do backend xác nhận.

## Quality drivers

| Ưu tiên | Driver | Quy tắc được bảo vệ | Cách đo |
|---:|---|---|---|
| 1 | Nhất quán giao dịch | Không bán trùng phòng; không thu/trừ điểm/xuất kho trùng | Unique/exclusion constraint, idempotency, kiểm thử cạnh tranh |
| 2 | Bảo mật theo phạm vi | Quản lý bộ phận chỉ thấy dữ liệu bộ phận | Deny-by-default, authorization tại Application, audit |
| 3 | Hoạt động khi mạng yếu | Nhân viên vẫn xem công việc và tạo thao tác cho phép | Local read, outbox, trạng thái sync rõ ràng |
| 4 | Truy vết | Giao dịch nhạy cảm không bị sửa mất lịch sử | Append-only ledger/audit, actor/reason/correlation ID |
| 5 | Phản hồi mobile | Màn hình thường hiển thị nhanh từ cache | P95 cold start và screen-load budget trong tài liệu performance |
| 6 | Khả năng thay đổi | Feature nghiệp vụ phát triển độc lập | Feature-first, modular monolith, contract test |

## Phạm vi triển khai đầu tiên

- Một backend modular monolith, một PostgreSQL cluster và worker cùng codebase.
- Android hỗ trợ hai shell theo quyền (khách và nhân viên) nhưng dùng chung nền tảng.
- Event-driven chỉ dùng cho tác vụ hậu giao dịch: notification, projection, analytics; không dùng để né transaction của invariant cốt lõi.
- Mini-game và hạng thành viên là module mở rộng, không chặn luồng MVP.
