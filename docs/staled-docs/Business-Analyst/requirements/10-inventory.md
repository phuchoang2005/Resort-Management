# 10 – Kho

[← Danh sách Product Owner Requirements](README.md)

| ID | Yêu cầu | Ưu tiên | Use case |
|---|---|---|---|
| R37 | Quản lý danh mục và biến động tồn kho | Cao | [UC40, UC41](../use-cases/10-inventory.md#uc40) |
| R38 | Cấp phát vật phẩm cho bộ phận | Cao | [UC42](../use-cases/10-inventory.md#uc42) |
| R39 | Cảnh báo tồn kho thấp | Thấp | [UC41, UC42](../use-cases/10-inventory.md#uc41) |

<a id="r37"></a>
## R37 – Quản lý danh mục và biến động tồn kho

Product Owner mong muốn nhân viên kho quản lý danh mục vật phẩm, đơn vị tính, nhóm hàng và mức tồn tối thiểu. Số tồn không được sửa trực tiếp; mọi thay đổi phải đến từ nhập kho, xuất kho hoặc kiểm kê và để lại lịch sử. Hệ thống không cho xuất quá số tồn. Khi kiểm kê chênh lệch, nhân viên phải nhập lý do để quản lý có thể truy vết thất thoát hoặc sai số.

<a id="r38"></a>
## R38 – Cấp phát vật phẩm cho bộ phận

Product Owner mong muốn các bộ phận gửi phiếu đề nghị cấp vật phẩm thay vì trao đổi miệng. Nhân viên kho cần biết vật phẩm, số lượng và lý do để cấp đủ, cấp một phần hoặc từ chối có giải thích. Khi xác nhận cấp, hệ thống phải tạo xuất kho và giảm tồn đúng một lần; bộ phận yêu cầu được thông báo về kết quả.

<a id="r39"></a>
## R39 – Cảnh báo tồn kho thấp

Ở giai đoạn mở rộng, Product Owner mong muốn hệ thống tự cảnh báo nhân viên kho và Quản lý tổng khi số tồn xuống dưới ngưỡng đã đặt. Cảnh báo cần chỉ ra vật phẩm, tồn hiện tại và ngưỡng để người phụ trách có thể bổ sung trước khi ảnh hưởng vận hành.

## Liên quan

- [User Stories US67–US71](../user-stories/10-inventory.md)
- [Use Cases UC40–UC42](../use-cases/10-inventory.md)

