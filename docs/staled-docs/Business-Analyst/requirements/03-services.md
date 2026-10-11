# 03 – Dịch vụ & đặt dịch vụ

[← Danh sách Product Owner Requirements](README.md)

| ID | Yêu cầu | Ưu tiên | Use case |
|---|---|---|---|
| R10 | Quản lý danh mục dịch vụ | Cao | [UC12](../use-cases/03-services.md#uc12) |
| R11 | Đặt dịch vụ trong kỳ lưu trú | Cao | [UC13](../use-cases/03-services.md#uc13) |
| R12 | Hủy dịch vụ | Cao | [UC14](../use-cases/03-services.md#uc14) |
| R13 | Xem bản đồ resort | Cao | [UC15](../use-cases/03-services.md#uc15) |
| R14 | Gọi xe nội khu | Cao | [UC16](../use-cases/03-services.md#uc16) |
| R15 | Theo dõi xe và tự nhận cuốc | Thấp | [UC16](../use-cases/03-services.md#uc16) |

<a id="r10"></a>
## R10 – Quản lý danh mục dịch vụ

Product Owner mong muốn từng quản lý bộ phận chủ động vận hành danh mục dịch vụ của mình: nội dung, hình ảnh, giá, khung giờ và sức chứa. Khách chỉ nhìn thấy dịch vụ đang mở. Việc đổi giá không được làm thay đổi các lượt đã đặt; giảm sức chứa không được làm mất chỗ của khách đã xác nhận. Dịch vụ có lịch sử đặt chỉ được tạm ngưng, không được xóa làm mất dấu vết.

<a id="r11"></a>
## R11 – Đặt dịch vụ trong kỳ lưu trú

Product Owner mong muốn khách đang lưu trú có thể đặt dịch vụ ngay trong ứng dụng, còn lễ tân có thể đặt hộ khi khách yêu cầu. Trước khi xác nhận, hệ thống cần kiểm tra sức chứa của khung giờ và cho khách thấy giá, thời gian, số lượng. Sau khi đặt, chi phí phải xuất hiện trên hóa đơn phòng và yêu cầu phục vụ phải được chuyển đến đúng bộ phận để theo dõi tới khi hoàn thành.

<a id="r12"></a>
## R12 – Hủy dịch vụ

Product Owner mong muốn khách hoặc đầu mối bộ phận có thể hủy một lượt dịch vụ trước khi bắt đầu. Khi hủy, hệ thống phải đồng thời gỡ khoản phí khỏi hóa đơn, dừng công việc liên quan và thông báo cho bên còn lại. Nếu bộ phận chủ động hủy vì thời tiết hoặc sự cố, lý do phải được gửi rõ ràng cho khách. Dịch vụ đã bắt đầu hoặc hoàn thành không được hủy theo luồng này.

<a id="r13"></a>
## R13 – Xem bản đồ resort

Product Owner mong muốn khách dễ dàng khám phá và định hướng trong khuôn viên bằng một bản đồ thể hiện các khu vực, địa điểm và dịch vụ tương ứng. Từ một địa điểm, khách cần có thể chuyển thẳng sang xem/đặt dịch vụ hoặc gọi xe đến đó. Phiên bản đầu có thể dùng bản đồ tĩnh để đảm bảo thông tin rõ ràng và dễ duy trì.

<a id="r14"></a>
## R14 – Gọi xe nội khu

Product Owner mong muốn khách đang lưu trú gọi xe nội khu bằng cách chọn điểm đón, điểm đến và số người. Yêu cầu phải đến đúng đầu mối đưa đón để phân công tài xế đang trong ca; khách cần được thông báo khi xe được nhận, đang đến và đã hoàn tất. Khách có thể hủy trước khi xe đến để tránh lãng phí nguồn lực.

<a id="r15"></a>
## R15 – Theo dõi xe và tự nhận cuốc

Sau khi luồng gọi xe cơ bản ổn định, Product Owner mong muốn bổ sung khả năng tài xế tự nhận cuốc và cho khách theo dõi vị trí xe trên bản đồ. Đây là phần mở rộng ưu tiên thấp, nhưng có thể tạo khác biệt về trải nghiệm và giảm thời gian điều phối thủ công.

## Liên quan

- [User Stories US18–US26](../user-stories/03-services.md)
- [Use Cases UC12–UC16](../use-cases/03-services.md)
