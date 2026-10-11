# Tài liệu Business Analyst – Resort Management

Bộ tài liệu mô tả sản phẩm từ mục tiêu kinh doanh đến hành vi hệ thống. Nội dung được tổ chức thành ba lớp có thể truy vết qua ID ổn định.

| Lớp tài liệu | Câu hỏi được trả lời | Nội dung |
|---|---|---|
| Product Owner Requirement | Sản phẩm cần mang lại giá trị gì và vì sao? | [42 yêu cầu nghiệp vụ](requirements/README.md) |
| Use Case | Actor tương tác với hệ thống như thế nào? | [45 đặc tả use case](use-cases/README.md) |
| User Story | Người dùng cần gì và điều kiện chấp nhận là gì? | [77 user story](user-stories/README.md) |
| Sơ đồ UML | Phạm vi chức năng và các luồng quan trọng vận hành ra sao? | [Use Case Diagram và Activity Diagram](diagrams/README.md) |

## Phạm vi nghiệp vụ

| Nhóm | Module |
|---:|---|
| 01 | Tài khoản và phân quyền |
| 02 | Phòng, đặt phòng, check-in/check-out |
| 03 | Dịch vụ và đặt dịch vụ |
| 04 | Thanh toán, hủy và hoàn tiền |
| 05 | Yêu cầu và công việc |
| 06 | Nhắn tin và thông báo |
| 07 | Đánh giá và phản hồi |
| 08 | Tích điểm và ưu đãi |
| 09 | Nhân sự và ca làm |
| 10 | Kho |
| 11 | Tài chính, báo cáo và thống kê |

## Cách đọc và truy vết

Mỗi yêu cầu dùng mã `Rxx`, mỗi use case dùng mã `UCxx`, và mỗi user story dùng mã `USxx`. Các liên kết ở cuối từng đặc tả cho phép đi từ nhu cầu của Product Owner đến luồng nghiệp vụ và tiêu chí chấp nhận tương ứng. Source sơ đồ được lưu dưới dạng PlantUML (`.puml`); file SVG là sản phẩm build và không được lưu vào Git.
