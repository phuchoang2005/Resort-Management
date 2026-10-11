# Sơ đồ nghiệp vụ

[← Tài liệu Business Analyst](../README.md)

Repository chỉ lưu source PlantUML (`.puml`). File SVG được sinh khi build và đã được loại khỏi Git bằng `.gitignore`.

## Cách build

```bash
cd util
npm run diagrams:build
```

Lệnh build quét source PlantUML và tạo SVG cạnh file `.puml`. Các SVG này chỉ dùng để xem trước hoặc đóng gói tài liệu, không được commit. Khi build website bằng `npm run build`, bước sinh SVG được chạy tự động trước khi sao chép tài nguyên, vì vậy các sơ đồ được hiển thị trực tiếp trong trang đặc tả use case.

## Use Case Diagram

Mỗi use case có một sơ đồ độc lập để người đọc tập trung vào actor và quan hệ trực tiếp của chức năng đó.

| Module | Use case diagram |
|---|---|
| 01 – Tài khoản & phân quyền | [UC01](use-case/UC01-view-resort-information.puml), [UC02](use-case/UC02-register-account.puml), [UC03](use-case/UC03-login.puml), [UC04](use-case/UC04-manage-personal-profile.puml), [UC05](use-case/UC05-manage-internal-accounts.puml), [UC06](use-case/UC06-view-audit-log.puml) |
| 02 – Phòng & đặt phòng | [UC07](use-case/UC07-manage-rooms.puml), [UC08](use-case/UC08-book-room.puml), [UC09](use-case/UC09-manage-front-desk-bookings.puml), [UC10](use-case/UC10-check-in.puml), [UC11](use-case/UC11-check-out.puml) |
| 03 – Dịch vụ | [UC12](use-case/UC12-manage-services.puml), [UC13](use-case/UC13-book-service.puml), [UC14](use-case/UC14-cancel-service.puml), [UC15](use-case/UC15-view-map.puml), [UC16](use-case/UC16-request-internal-shuttle.puml) |
| 04 – Thanh toán | [UC17](use-case/UC17-room-invoice.puml), [UC18](use-case/UC18-payment.puml), [UC19](use-case/UC19-deposit-cancellation-policy.puml), [UC20](use-case/UC20-cancel-booking.puml) |
| 05 – Yêu cầu & công việc | [UC21](use-case/UC21-submit-track-request.puml), [UC22](use-case/UC22-receive-assign-request.puml), [UC23](use-case/UC23-process-tasks.puml), [UC24](use-case/UC24-interdepartmental-request.puml) |
| 06 – Nhắn tin & thông báo | [UC25](use-case/UC25-message-resort-guest.puml), [UC26](use-case/UC26-internal-messaging.puml), [UC27](use-case/UC27-notifications.puml) |
| 07 – Đánh giá | [UC28](use-case/UC28-review.puml), [UC29](use-case/UC29-manage-feedback.puml) |
| 08 – Điểm & ưu đãi | [UC30](use-case/UC30-view-loyalty-tier.puml), [UC31](use-case/UC31-configure-reward-points.puml), [UC32](use-case/UC32-redeem-points.puml), [UC33](use-case/UC33-use-code.puml), [UC34](use-case/UC34-promotion.puml), [UC35](use-case/UC35-mini-game.puml) |
| 09 – Nhân sự & ca làm | [UC36](use-case/UC36-manage-employees.puml), [UC37](use-case/UC37-schedule-shifts.puml), [UC38](use-case/UC38-view-shift-schedule.puml), [UC39](use-case/UC39-shift-swap-leave-request.puml) |
| 10 – Kho | [UC40](use-case/UC40-item-catalog.puml), [UC41](use-case/UC41-stock-in-out-audit.puml), [UC42](use-case/UC42-issue-items.puml) |
| 11 – Tài chính & báo cáo | [UC43](use-case/UC43-manage-transactions.puml), [UC44](use-case/UC44-revenue-report.puml), [UC45](use-case/UC45-operations-overview.puml) |

## Use case quan trọng, nhạy cảm hoặc tạo lợi thế cạnh tranh

| Nhóm use case | Phân loại | Lý do cần Activity Diagram | Sơ đồ |
|---|---|---|---|
| UC03, UC05 | Nhạy cảm bảo mật | Xác thực và phân quyền quyết định khả năng truy cập dữ liệu cá nhân, tài chính và vận hành. | [AD09](activity/AD09-login-authorization.puml) |
| UC08 | Cốt lõi, cạnh tranh doanh thu | Khả năng giữ chỗ, chống bán trùng và thanh toán cọc ảnh hưởng trực tiếp tỷ lệ chuyển đổi. | [AD01](activity/AD01-booking.puml) |
| UC10 | Cốt lõi, nhạy cảm dữ liệu khách | Check-in kích hoạt lượt lưu trú, hóa đơn và quyền sử dụng dịch vụ. | [AD02](activity/AD02-check-in.puml) |
| UC11, UC18 | Cốt lõi tài chính | Check-out kết nối hóa đơn, thanh toán, điểm thưởng, trạng thái phòng và dọn phòng. | [AD03](activity/AD03-check-out-payment.puml) |
| UC19, UC20 | Nhạy cảm tài chính và thương mại | Chính sách cọc/hủy tác động doanh thu, trải nghiệm khách và nghĩa vụ hoàn tiền. | [AD10](activity/AD10-deposit-cancellation-policy.puml), [AD04](activity/AD04-booking-cancellation.puml) |
| UC13, UC14 | Cạnh tranh doanh thu dịch vụ | Bán thêm dịch vụ chỉ hiệu quả khi sức chứa, hóa đơn và vận hành đồng bộ. | [AD05](activity/AD05-service-booking.puml) |
| UC16 | Cạnh tranh trải nghiệm | Điều phối xe và thông báo thời gian thực tạo khác biệt trong trải nghiệm tại resort. | [AD07](activity/AD07-internal-shuttle-request.puml) |
| UC21–UC24 | Cốt lõi vận hành | Đây là trục phối hợp từ yêu cầu của khách đến nhân viên và giữa các bộ phận. | [AD06](activity/AD06-request-lifecycle.puml) |
| UC28, UC29 | Nhạy cảm uy tín | Đánh giá ảnh hưởng quyết định mua; kiểm duyệt sai có thể làm mất niềm tin. | [AD11](activity/AD11-reviews-feedback.puml) |
| UC31–UC34 | Cạnh tranh thương mại, nhạy cảm gian lận | Điểm, mã thưởng và khuyến mãi ảnh hưởng doanh thu và khả năng giữ chân khách. | [AD17](activity/AD17-configure-reward-points.puml), [AD08](activity/AD08-point-redemption.puml), [AD12](activity/AD12-promotions.puml) |
| UC36, UC37 | Nhạy cảm nhân sự | Trạng thái nhân viên, đầu mối và ca làm quyết định quyền và khả năng nhận việc. | [AD13](activity/AD13-staff-shifts.puml) |
| UC41, UC42 | Nhạy cảm tài sản | Nhập/xuất/kiểm kê và cấp phát có rủi ro thất thoát, cần truy vết. | [AD14](activity/AD14-inventory-issuance.puml) |
| UC43 | Nhạy cảm tài chính | Điều chỉnh phải bảo toàn giao dịch gốc và kiểm soát quyền. | [AD15](activity/AD15-transaction-adjustment.puml) |
| UC44, UC45 | Nhạy cảm chiến lược | Doanh thu và KPI vận hành là dữ liệu cạnh tranh, phải giới hạn theo phạm vi. | [AD16](activity/AD16-management-reports.puml) |
