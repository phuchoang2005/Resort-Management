# 06 – Nhắn tin & thông báo

[← Danh sách use cases](README.md)

<a id="uc25"></a>
### UC25 – Nhắn tin giữa khách và resort

![Use Case Diagram – UC25 – Nhắn tin giữa khách và resort](../diagrams/use-case/UC25-message-resort-guest.svg)

- **Actor chính:** Khách hàng
- **Actor phụ:** Lễ tân, Đầu mối bộ phận
- **Ưu tiên:** Cao
- **Tiền điều kiện:** Khách đã đăng nhập.
- **Kết quả:** Khách và resort trao đổi được; hội thoại được lưu lại.

**Luồng chính:**

1. Khách mở mục nhắn tin, chọn người nhận: lễ tân hoặc một bộ phận.
2. Khách gửi tin nhắn.
3. Hệ thống chuyển tin đến người đang trực (lễ tân hoặc đầu mối bộ phận) và gửi thông báo.
4. Người trực xem lịch sử hội thoại và trả lời.
5. Khách nhận thông báo có tin trả lời.

**Luồng thay thế:**

- 4a. Đổi người trực: người trực mới tiếp tục hội thoại với đầy đủ lịch sử.

**Liên quan:**

- Requirements: [R24](../requirements/06-messaging-notifications.md#r24)
- User Stories: [US42](../user-stories/06-messaging-notifications.md#us42), [US43](../user-stories/06-messaging-notifications.md#us43)

<a id="uc26"></a>
### UC26 – Nhắn tin nội bộ

![Use Case Diagram – UC26 – Nhắn tin nội bộ](../diagrams/use-case/UC26-internal-messaging.svg)

- **Actor chính:** Nhân viên, Quản lý
- **Ưu tiên:** Thấp
- **Tiền điều kiện:** Đã đăng nhập tài khoản nội bộ.
- **Kết quả:** Tin nhắn nội bộ được gửi và lưu lại.

**Luồng chính:**

1. Người dùng chọn đồng nghiệp hoặc nhóm bộ phận.
2. Người dùng gửi tin nhắn.
3. Hệ thống chuyển tin và gửi thông báo cho người nhận.

**Liên quan:**

- Requirements: [R25](../requirements/06-messaging-notifications.md#r25)
- User Stories: [US44](../user-stories/06-messaging-notifications.md#us44)

<a id="uc27"></a>
### UC27 – Nhận và xem thông báo

![Use Case Diagram – UC27 – Nhận và xem thông báo](../diagrams/use-case/UC27-notifications.svg)

- **Actor chính:** Mọi người dùng đã đăng nhập
- **Ưu tiên:** Cao
- **Tiền điều kiện:** Phát sinh sự kiện liên quan đến người dùng.
- **Kết quả:** Người dùng nhận được thông báo và mở đúng nội dung liên quan.

**Luồng chính:**

1. Một sự kiện xảy ra (đặt phòng xác nhận, công việc mới, yêu cầu đổi trạng thái, tin nhắn mới, khuyến mãi mới…).
2. Hệ thống xác định người cần nhận và gửi thông báo ngay.
3. Người dùng chạm vào thông báo.
4. Ứng dụng mở màn hình liên quan và đánh dấu đã đọc.

**Luồng thay thế:**

- 3a. Người dùng xem lại toàn bộ thông báo trong danh sách thông báo.

**Liên quan:**

- Requirements: [R26](../requirements/06-messaging-notifications.md#r26)
- User Stories: [US45](../user-stories/06-messaging-notifications.md#us45)
