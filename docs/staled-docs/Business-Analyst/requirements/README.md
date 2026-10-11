# Product Owner Requirements

[← Tài liệu Business Analyst](../README.md)

Tài liệu này diễn đạt mong muốn của Product Owner bằng ngôn ngữ nghiệp vụ tự nhiên. Mỗi yêu cầu tập trung vào **giá trị cần đạt được**, **đối tượng hưởng lợi** và **quy tắc kinh doanh cốt lõi**; chi tiết tương tác được mô tả tại Use Case và tiêu chí chấp nhận được mô tả tại User Story.

## Mục tiêu sản phẩm

Resort Management là một nền tảng thống nhất cho toàn bộ hành trình của khách, từ tìm hiểu, đặt phòng, lưu trú, sử dụng dịch vụ đến thanh toán và đánh giá. Đồng thời, hệ thống giúp các bộ phận phối hợp theo thời gian thực, kiểm soát nguồn lực và cung cấp số liệu đáng tin cậy cho quản lý. Sản phẩm cần giảm thao tác thủ công, hạn chế sai lệch giữa các bộ phận và tạo ra trải nghiệm đủ khác biệt để tăng tỷ lệ quay lại của khách.

## Quy ước ưu tiên

| Mức | Ý nghĩa |
|---|---|
| Cao | Cần có để vận hành resort hoặc tạo nên hành trình khách hàng hoàn chỉnh. |
| Thấp | Có giá trị nhưng có thể triển khai sau khi luồng cốt lõi đã ổn định. |

## Danh mục yêu cầu

| Module | Yêu cầu | Nội dung chính |
|---|---:|---|
| [01 – Tài khoản & phân quyền](01-accounts-permissions.md) | R01–R04 | Thông tin công khai, tài khoản khách, phân quyền nội bộ, nhật ký hoạt động |
| [02 – Phòng & đặt phòng](02-rooms-booking.md) | R05–R09 | Phòng, đặt phòng online/tại quầy, check-in, check-out |
| [03 – Dịch vụ](03-services.md) | R10–R15 | Danh mục, đặt/hủy dịch vụ, bản đồ, xe nội khu |
| [04 – Thanh toán](04-payments.md) | R16–R19 | Cọc, hóa đơn, thanh toán, hủy và hoàn tiền |
| [05 – Yêu cầu & công việc](05-requests-tasks.md) | R20–R23 | Yêu cầu của khách, phân công, xử lý, phối hợp liên bộ phận |
| [06 – Nhắn tin & thông báo](06-messaging-notifications.md) | R24–R26 | Hội thoại với khách, trao đổi nội bộ, thông báo theo sự kiện |
| [07 – Đánh giá & phản hồi](07-reviews-feedback.md) | R27–R28 | Đánh giá xác thực và phản hồi của resort |
| [08 – Tích điểm & ưu đãi](08-loyalty-promotions.md) | R29–R33 | Điểm thưởng, đổi quà, khuyến mãi, mini-game, hạng thành viên |
| [09 – Nhân sự & ca làm](09-staff-shifts.md) | R34–R36 | Hồ sơ nhân viên, xếp ca, đổi ca và nghỉ |
| [10 – Kho](10-inventory.md) | R37–R39 | Danh mục và tồn kho, cấp phát, cảnh báo tồn thấp |
| [11 – Tài chính & báo cáo](11-finance-reports.md) | R40–R42 | Giao dịch, doanh thu, bảng tổng quan vận hành |

## Yêu cầu xuyên suốt

| Chủ đề | Kỳ vọng của Product Owner |
|---|---|
| Phân quyền | Người dùng chỉ được xem và thao tác trên dữ liệu đúng với vai trò, bộ phận và phạm vi được giao. |
| Truy vết | Các thay đổi nhạy cảm như quyền hạn, hóa đơn, giao dịch, điểm thưởng, tồn kho và trạng thái vận hành phải lưu người thực hiện, thời điểm và lý do. |
| Nhất quán dữ liệu | Những nghiệp vụ liên quan phải cập nhật đồng bộ; ví dụ check-out làm thay đổi hóa đơn, trạng thái phòng, công việc dọn phòng và quyền đánh giá. |
| Thông báo | Người có trách nhiệm phải được báo khi có sự kiện cần hành động; thông báo phải mở đúng ngữ cảnh công việc. |
| Bảo toàn lịch sử | Dữ liệu đã phát sinh giao dịch không được xóa làm mất dấu vết; ưu tiên ngưng hoạt động hoặc tạo bản ghi điều chỉnh. |
