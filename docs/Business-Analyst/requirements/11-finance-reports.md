# 11 – Tài chính, báo cáo & thống kê

[← Danh sách Product Owner Requirements](README.md)

| ID | Yêu cầu | Ưu tiên | Use case |
|---|---|---|---|
| R40 | Đối soát và điều chỉnh giao dịch | Cao | [UC43](../use-cases/11-finance-reports.md#uc43) |
| R41 | Báo cáo doanh thu theo phạm vi quyền | Cao | [UC44](../use-cases/11-finance-reports.md#uc44) |
| R42 | Bảng tổng quan vận hành | Cao | [UC45](../use-cases/11-finance-reports.md#uc45) |

<a id="r40"></a>
## R40 – Đối soát và điều chỉnh giao dịch

Product Owner mong muốn Quản lý tổng xem và đối soát toàn bộ giao dịch cọc, thanh toán, hoàn tiền và điều chỉnh. Danh sách cần lọc theo thời gian, loại và hình thức, đồng thời cho biết tổng tiền theo điều kiện đang xem. Khi phát hiện sai, người có quyền phải tạo giao dịch điều chỉnh tham chiếu bản ghi gốc và nêu lý do; giao dịch gốc không được sửa hoặc xóa.

<a id="r41"></a>
## R41 – Báo cáo doanh thu theo phạm vi quyền

Product Owner mong muốn Quản lý tổng phân tích doanh thu toàn resort theo thời gian, nguồn và dịch vụ; quản lý bộ phận chỉ được xem phần thuộc bộ phận mình. Số liệu bảng và biểu đồ phải cùng dùng một cách tính, có khả năng truy về giao dịch nguồn và phản ánh cả khoản hoàn/điều chỉnh để tránh báo cáo doanh thu cao hơn thực tế.

<a id="r42"></a>
## R42 – Bảng tổng quan vận hành

Product Owner mong muốn quản lý nhìn nhanh tình hình hiện tại qua các chỉ số như công suất phòng, số khách đang lưu trú, yêu cầu chờ hoặc quá hạn, thời gian xử lý trung bình, điểm đánh giá và vật phẩm sắp hết. Mỗi chỉ số phải cho phép mở danh sách chi tiết để hành động, không chỉ hiển thị con số. Quản lý bộ phận chỉ thấy chỉ số thuộc phạm vi mình; định nghĩa và thời điểm cập nhật của từng chỉ số phải được thống nhất.

## Phân quyền dữ liệu quản trị

| Vai trò | Giao dịch | Doanh thu | Vận hành |
|---|---|---|---|
| Quản lý tổng | Toàn resort, được tạo điều chỉnh | Toàn resort | Toàn resort |
| Quản lý bộ phận | Không truy cập danh sách giao dịch toàn resort | Chỉ bộ phận mình | Chỉ bộ phận mình |
| Vai trò khác | Không | Không | Chỉ dữ liệu tác nghiệp được cấp quyền |

## Liên quan

- [User Stories US72–US77](../user-stories/11-finance-reports.md)
- [Use Cases UC43–UC45](../use-cases/11-finance-reports.md)
