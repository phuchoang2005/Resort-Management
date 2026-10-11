# Use Cases Specification

Mô tả kịch bản tương tác giữa actor và hệ thống ở mức tổng quan: tiền điều kiện, luồng chính, luồng thay thế, kết quả. Tên file trùng với [requirements/](../requirements/README.md) và [user-stories/](../user-stories/README.md).

## Quy ước

- **Actor chính:** người khởi động use case. **Actor phụ:** người hoặc hệ thống tham gia.
- **Luồng thay thế** đánh số theo bước của luồng chính, ví dụ `3a` là nhánh rẽ tại bước 3.
- Phần ghi **(Thấp)** trong một use case ưu tiên Cao là phần mở rộng có thể làm sau.
- **Sơ đồ:** mỗi use case có một Use Case Diagram riêng; các luồng quan trọng, nhạy cảm hoặc tạo lợi thế cạnh tranh có thêm Activity Diagram. Xem [danh mục sơ đồ](../diagrams/README.md).

## Danh sách

### 01 – Tài khoản & phân quyền · [file](01-accounts-permissions.md)

Sơ đồ: [UC01](../diagrams/use-case/UC01-view-resort-information.puml) · [UC02](../diagrams/use-case/UC02-register-account.puml) · [UC03](../diagrams/use-case/UC03-login.puml) · [UC04](../diagrams/use-case/UC04-manage-personal-profile.puml) · [UC05](../diagrams/use-case/UC05-manage-internal-accounts.puml) · [UC06](../diagrams/use-case/UC06-view-audit-log.puml)

| ID                                      | Use case                            | Actor chính                 | Ưu tiên |
| --------------------------------------- | ----------------------------------- | --------------------------- | ------- |
| [UC01](01-accounts-permissions.md#uc01) | Xem thông tin resort                | Khách vãng lai              | Cao     |
| [UC02](01-accounts-permissions.md#uc02) | Đăng ký tài khoản                   | Khách vãng lai              | Cao     |
| [UC03](01-accounts-permissions.md#uc03) | Đăng nhập                           | Mọi người dùng có tài khoản | Cao     |
| [UC04](01-accounts-permissions.md#uc04) | Quản lý hồ sơ cá nhân               | Khách hàng                  | Cao     |
| [UC05](01-accounts-permissions.md#uc05) | Quản lý tài khoản nội bộ và bộ phận | Admin                       | Cao     |
| [UC06](01-accounts-permissions.md#uc06) | Tra cứu nhật ký hoạt động           | Admin, Quản lý tổng         | Thấp    |

### 02 – Phòng, đặt phòng, check-in/out · [file](02-rooms-booking.md)

Sơ đồ: [UC07](../diagrams/use-case/UC07-manage-rooms.puml) · [UC08](../diagrams/use-case/UC08-book-room.puml) · [UC09](../diagrams/use-case/UC09-manage-front-desk-bookings.puml) · [UC10](../diagrams/use-case/UC10-check-in.puml) · [UC11](../diagrams/use-case/UC11-check-out.puml)

| ID                                 | Use case                    | Actor chính  | Ưu tiên |
| ---------------------------------- | --------------------------- | ------------ | ------- |
| [UC07](02-rooms-booking.md#uc07) | Quản lý phòng và loại phòng | Quản lý tổng | Cao     |
| [UC08](02-rooms-booking.md#uc08) | Đặt phòng                   | Khách hàng   | Cao     |
| [UC09](02-rooms-booking.md#uc09) | Quản lý đặt phòng tại quầy  | Lễ tân       | Cao     |
| [UC10](02-rooms-booking.md#uc10) | Check-in                    | Lễ tân       | Cao     |
| [UC11](02-rooms-booking.md#uc11) | Check-out                   | Lễ tân       | Cao     |

### 03 – Dịch vụ & đặt dịch vụ · [file](03-services.md)

Sơ đồ: [UC12](../diagrams/use-case/UC12-manage-services.puml) · [UC13](../diagrams/use-case/UC13-book-service.puml) · [UC14](../diagrams/use-case/UC14-cancel-service.puml) · [UC15](../diagrams/use-case/UC15-view-map.puml) · [UC16](../diagrams/use-case/UC16-request-internal-shuttle.puml)

| ID                         | Use case                 | Actor chính                 | Ưu tiên |
| -------------------------- | ------------------------ | --------------------------- | ------- |
| [UC12](03-services.md#uc12) | Quản lý danh mục dịch vụ | Quản lý bộ phận             | Cao     |
| [UC13](03-services.md#uc13) | Đặt dịch vụ              | Khách hàng                  | Cao     |
| [UC14](03-services.md#uc14) | Hủy dịch vụ              | Khách hàng, Đầu mối bộ phận | Cao     |
| [UC15](03-services.md#uc15) | Xem bản đồ resort        | Khách vãng lai, Khách hàng  | Cao     |
| [UC16](03-services.md#uc16) | Gọi xe nội khu           | Khách hàng                  | Cao     |

### 04 – Thanh toán, hủy & hoàn tiền · [file](04-payments.md)

Sơ đồ: [UC17](../diagrams/use-case/UC17-room-invoice.puml) · [UC18](../diagrams/use-case/UC18-payment.puml) · [UC19](../diagrams/use-case/UC19-deposit-cancellation-policy.puml) · [UC20](../diagrams/use-case/UC20-cancel-booking.puml)

| ID                            | Use case                        | Actor chính        | Ưu tiên |
| ----------------------------- | ------------------------------- | ------------------ | ------- |
| [UC17](04-payments.md#uc17) | Xem và điều chỉnh hóa đơn phòng | Khách hàng, Lễ tân | Cao     |
| [UC18](04-payments.md#uc18) | Thanh toán hóa đơn phòng        | Khách hàng         | Cao     |
| [UC19](04-payments.md#uc19) | Cấu hình chính sách cọc và hủy  | Quản lý tổng       | Cao     |
| [UC20](04-payments.md#uc20) | Hủy đặt phòng và hoàn cọc       | Khách hàng         | Cao     |

### 05 – Yêu cầu & công việc · [file](05-requests-tasks.md)

Sơ đồ: [UC21](../diagrams/use-case/UC21-submit-track-request.puml) · [UC22](../diagrams/use-case/UC22-receive-assign-request.puml) · [UC23](../diagrams/use-case/UC23-process-tasks.puml) · [UC24](../diagrams/use-case/UC24-interdepartmental-request.puml)

| ID                                   | Use case                       | Actor chính       | Ưu tiên |
| ------------------------------------ | ------------------------------ | ----------------- | ------- |
| [UC21](05-requests-tasks.md#uc21) | Gửi và theo dõi yêu cầu        | Khách hàng        | Cao     |
| [UC22](05-requests-tasks.md#uc22) | Tiếp nhận và phân công yêu cầu | Đầu mối bộ phận   | Cao     |
| [UC23](05-requests-tasks.md#uc23) | Xử lý công việc                | Nhân viên bộ phận | Cao     |
| [UC24](05-requests-tasks.md#uc24) | Gửi yêu cầu liên bộ phận       | Nhân viên bộ phận | Cao     |

### 06 – Nhắn tin & thông báo · [file](06-messaging-notifications.md)

Sơ đồ: [UC25](../diagrams/use-case/UC25-message-resort-guest.puml) · [UC26](../diagrams/use-case/UC26-internal-messaging.puml) · [UC27](../diagrams/use-case/UC27-notifications.puml)

| ID                                    | Use case                      | Actor chính                 | Ưu tiên |
| ------------------------------------- | ----------------------------- | --------------------------- | ------- |
| [UC25](06-messaging-notifications.md#uc25) | Nhắn tin giữa khách và resort | Khách hàng                  | Cao     |
| [UC26](06-messaging-notifications.md#uc26) | Nhắn tin nội bộ               | Nhân viên, Quản lý          | Thấp    |
| [UC27](06-messaging-notifications.md#uc27) | Nhận và xem thông báo         | Mọi người dùng đã đăng nhập | Cao     |

### 07 – Đánh giá & phản hồi · [file](07-reviews-feedback.md)

Sơ đồ: [UC28](../diagrams/use-case/UC28-review.puml) · [UC29](../diagrams/use-case/UC29-manage-feedback.puml)

| ID                                   | Use case                 | Actor chính                   | Ưu tiên |
| ------------------------------------ | ------------------------ | ----------------------------- | ------- |
| [UC28](07-reviews-feedback.md#uc28) | Đánh giá và xem đánh giá | Khách hàng                    | Cao     |
| [UC29](07-reviews-feedback.md#uc29) | Quản lý phản hồi         | Quản lý bộ phận, Quản lý tổng | Cao     |

### 08 – Tích điểm & ưu đãi · [file](08-loyalty-promotions.md)

Sơ đồ: [UC30](../diagrams/use-case/UC30-view-loyalty-tier.puml) · [UC31](../diagrams/use-case/UC31-configure-reward-points.puml) · [UC32](../diagrams/use-case/UC32-redeem-points.puml) · [UC33](../diagrams/use-case/UC33-use-code.puml) · [UC34](../diagrams/use-case/UC34-promotion.puml) · [UC35](../diagrams/use-case/UC35-mini-game.puml)

| ID                                  | Use case                              | Actor chính               | Ưu tiên |
| ----------------------------------- | ------------------------------------- | ------------------------- | ------- |
| [UC30](08-loyalty-promotions.md#uc30) | Xem điểm và hạng thành viên           | Khách hàng                | Cao     |
| [UC31](08-loyalty-promotions.md#uc31) | Cấu hình tích điểm và kho phần thưởng | Quản lý tổng              | Cao     |
| [UC32](08-loyalty-promotions.md#uc32) | Đổi điểm lấy phần thưởng              | Khách hàng                | Cao     |
| [UC33](08-loyalty-promotions.md#uc33) | Xác nhận sử dụng mã phần thưởng       | Lễ tân, Nhân viên bộ phận | Cao     |
| [UC34](08-loyalty-promotions.md#uc34) | Quản lý và xem khuyến mãi             | Quản lý tổng              | Cao     |
| [UC35](08-loyalty-promotions.md#uc35) | Chơi mini-game nhận điểm              | Khách hàng                | Thấp    |

### 09 – Nhân sự & ca làm · [file](09-staff-shifts.md)

Sơ đồ: [UC36](../diagrams/use-case/UC36-manage-employees.puml) · [UC37](../diagrams/use-case/UC37-schedule-shifts.puml) · [UC38](../diagrams/use-case/UC38-view-shift-schedule.puml) · [UC39](../diagrams/use-case/UC39-shift-swap-leave-request.puml)

| ID                                | Use case           | Actor chính     | Ưu tiên |
| --------------------------------- | ------------------ | --------------- | ------- |
| [UC36](09-staff-shifts.md#uc36) | Quản lý nhân viên  | Quản lý bộ phận | Cao     |
| [UC37](09-staff-shifts.md#uc37) | Xếp ca             | Quản lý bộ phận | Cao     |
| [UC38](09-staff-shifts.md#uc38) | Xem lịch ca        | Nhân viên       | Cao     |
| [UC39](09-staff-shifts.md#uc39) | Đổi ca và xin nghỉ | Nhân viên       | Thấp    |

### 10 – Kho · [file](10-inventory.md)

Sơ đồ: [UC40](../diagrams/use-case/UC40-item-catalog.puml) · [UC41](../diagrams/use-case/UC41-stock-in-out-audit.puml) · [UC42](../diagrams/use-case/UC42-issue-items.puml)

| ID                     | Use case                      | Actor chính       | Ưu tiên |
| ---------------------- | ----------------------------- | ----------------- | ------- |
| [UC40](10-inventory.md#uc40) | Quản lý danh mục vật phẩm     | Nhân viên kho     | Cao     |
| [UC41](10-inventory.md#uc41) | Nhập, xuất và kiểm kê kho     | Nhân viên kho     | Cao     |
| [UC42](10-inventory.md#uc42) | Cấp phát vật phẩm cho bộ phận | Nhân viên bộ phận | Cao     |

### 11 – Tài chính, báo cáo & thống kê · [file](11-finance-reports.md)

Sơ đồ: [UC43](../diagrams/use-case/UC43-manage-transactions.puml) · [UC44](../diagrams/use-case/UC44-revenue-report.puml) · [UC45](../diagrams/use-case/UC45-operations-overview.puml)

| ID                                   | Use case                    | Actor chính                   | Ưu tiên |
| ------------------------------------ | --------------------------- | ----------------------------- | ------- |
| [UC43](11-finance-reports.md#uc43) | Quản lý giao dịch           | Quản lý tổng                  | Cao     |
| [UC44](11-finance-reports.md#uc44) | Xem báo cáo doanh thu       | Quản lý tổng, Quản lý bộ phận | Cao     |
| [UC45](11-finance-reports.md#uc45) | Xem bảng tổng quan vận hành | Quản lý tổng, Quản lý bộ phận | Cao     |
