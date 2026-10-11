# 09 – Nhân sự & ca làm

[← Danh sách Product Owner Requirements](README.md)

| ID | Yêu cầu | Ưu tiên | Use case |
|---|---|---|---|
| R34 | Quản lý hồ sơ và đầu mối bộ phận | Cao | [UC36](../use-cases/09-staff-shifts.md#uc36) |
| R35 | Lập và công bố lịch ca | Cao | [UC37, UC38](../use-cases/09-staff-shifts.md#uc37) |
| R36 | Đổi ca và xin nghỉ | Thấp | [UC39](../use-cases/09-staff-shifts.md#uc39) |

<a id="r34"></a>
## R34 – Quản lý hồ sơ và đầu mối bộ phận

Product Owner mong muốn quản lý bộ phận nắm được nhân sự, trạng thái làm việc và khối lượng công việc của đội mình; Quản lý tổng xem được toàn resort. Khi một nhân viên tạm nghỉ hoặc nghỉ việc, hệ thống không được tiếp tục xếp ca hay giao việc mới và phải chỉ ra các việc đang dở để bàn giao. Mỗi bộ phận cần một đầu mối chịu trách nhiệm tiếp nhận yêu cầu; khi đổi đầu mối, yêu cầu và hội thoại đang mở phải chuyển sang người mới.

<a id="r35"></a>
## R35 – Lập và công bố lịch ca

Product Owner mong muốn quản lý bộ phận định nghĩa khung ca, xếp lịch theo tuần và thông báo cho nhân viên. Hệ thống phải ngăn xếp trùng giờ, không cho xếp người không ở trạng thái làm việc và không cho sửa/xóa ca đã diễn ra. Nhân viên cần xem rõ lịch hiện tại và sắp tới; đầu mối phân công công việc dựa trên danh sách người đang trong ca.

<a id="r36"></a>
## R36 – Đổi ca và xin nghỉ

Ở giai đoạn mở rộng, Product Owner mong muốn nhân viên gửi đề nghị đổi ca hoặc xin nghỉ ngay trên hệ thống. Đổi ca chỉ đi tiếp khi đồng nghiệp đồng ý và quản lý phê duyệt; xin nghỉ cần quyết định của quản lý. Lịch chỉ thay đổi sau khi duyệt và tất cả người liên quan phải được thông báo về kết quả.

## Liên quan

- [User Stories US60–US66](../user-stories/09-staff-shifts.md)
- [Use Cases UC36–UC39](../use-cases/09-staff-shifts.md)

