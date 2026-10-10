# 05 – Yêu cầu & công việc

[← Danh sách Product Owner Requirements](README.md)

| ID | Yêu cầu | Ưu tiên | Use case |
|---|---|---|---|
| R20 | Tiếp nhận và theo dõi yêu cầu của khách | Cao | [UC21](../use-cases/05-requests-tasks.md#uc21) |
| R21 | Phân loại và phân công yêu cầu | Cao | [UC22](../use-cases/05-requests-tasks.md#uc22) |
| R22 | Xử lý công việc được giao | Cao | [UC23](../use-cases/05-requests-tasks.md#uc23) |
| R23 | Phối hợp liên bộ phận và công việc tự động | Cao | [UC24](../use-cases/05-requests-tasks.md#uc24) |

<a id="r20"></a>
## R20 – Tiếp nhận và theo dõi yêu cầu của khách

Product Owner mong muốn khách đang lưu trú gửi được các yêu cầu như dọn phòng, bổ sung đồ dùng, sửa chữa hoặc báo sự cố mà không cần gọi nhiều nơi. Khách có thể mô tả, đính kèm ảnh và theo dõi trạng thái từ lúc gửi đến khi hoàn thành. Hệ thống phải chuyển yêu cầu đến đúng bộ phận; nếu chưa xác định được, lễ tân sẽ là nơi phân loại. Khách được phép hủy khi yêu cầu chưa được tiếp nhận.

<a id="r21"></a>
## R21 – Phân loại và phân công yêu cầu

Product Owner mong muốn đầu mối bộ phận nhìn thấy yêu cầu mới, đánh giá mức độ gấp và giao cho nhân viên phù hợp đang trong ca. Nếu yêu cầu đến nhầm nơi, đầu mối hoặc lễ tân cần chuyển tiếp mà không buộc khách tạo lại. Khi không có nhân viên khả dụng, đầu mối phải có phương án tự xử lý hoặc báo quản lý. Khách cần nhìn thấy rằng yêu cầu đã được tiếp nhận, nhưng không cần thấy thông tin nội bộ không liên quan.

<a id="r22"></a>
## R22 – Xử lý công việc được giao

Product Owner mong muốn nhân viên nhận công việc kèm đầy đủ ngữ cảnh, cập nhật khi bắt đầu và xác nhận khi hoàn thành. Nếu không thể làm, nhân viên phải nêu lý do để đầu mối phân công lại thay vì âm thầm bỏ việc. Mỗi lần đổi trạng thái cần có thời gian và người thực hiện để quản lý đo thời gian đáp ứng và khách luôn biết tiến độ thực tế.

<a id="r23"></a>
## R23 – Phối hợp liên bộ phận và công việc tự động

Product Owner mong muốn nhân viên có thể tạo một yêu cầu liên bộ phận từ công việc đang xử lý, giữ liên kết với phòng hoặc yêu cầu gốc để không mất ngữ cảnh. Hệ thống cũng cần tự tạo những việc có tính quy trình, điển hình là việc dọn phòng sau check-out. Yêu cầu phát sinh tự động phải đi qua cùng cơ chế tiếp nhận, phân công và theo dõi như yêu cầu thông thường.

## Vòng đời chuẩn

| Trạng thái | Trách nhiệm chính | Điều kiện chuyển tiếp |
|---|---|---|
| Mới | Đầu mối bộ phận | Yêu cầu vừa được gửi đến |
| Đã tiếp nhận | Đầu mối bộ phận | Đã xác nhận đúng bộ phận và bắt đầu điều phối |
| Đã phân công | Nhân viên | Đã chọn người thực hiện |
| Đang xử lý | Nhân viên | Nhân viên bắt đầu công việc |
| Hoàn thành | Nhân viên/đầu mối | Kết quả đã được ghi nhận |
| Đã hủy | Khách hoặc người có quyền | Chưa xử lý hoặc có lý do nghiệp vụ hợp lệ |

## Liên quan

- [User Stories US33–US41](../user-stories/05-requests-tasks.md)
- [Use Cases UC21–UC24](../use-cases/05-requests-tasks.md)

