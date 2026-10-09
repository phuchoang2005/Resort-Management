# 11 – Tài chính, báo cáo & thống kê

[← Danh sách use cases](README.md)

<a id="uc43"></a>
### UC43 – Quản lý giao dịch

- **Actor chính:** Quản lý tổng
- **Ưu tiên:** Cao
- **Tiền điều kiện:** Quản lý tổng đã đăng nhập.
- **Kết quả:** Quản lý tổng đối soát được giao dịch; sai sót được điều chỉnh mà không mất lịch sử.

**Luồng chính:**

1. Quản lý tổng mở danh sách giao dịch.
2. Quản lý tổng lọc theo thời gian, loại (cọc, thanh toán, hoàn tiền, điều chỉnh), hình thức.
3. Hệ thống hiển thị danh sách và tổng tiền theo bộ lọc.

**Luồng thay thế:**

- 3a. Phát hiện sai sót: quản lý tổng tạo giao dịch điều chỉnh, tham chiếu giao dịch gốc, nhập lý do; giao dịch gốc giữ nguyên.

**Liên quan:**

- Requirements: [R40](../requirements/11-tai-chinh-bao-cao.md#r40)
- User Stories: [US72](../user-stories/11-tai-chinh-bao-cao.md#us72), [US73](../user-stories/11-tai-chinh-bao-cao.md#us73)

<a id="uc44"></a>
### UC44 – Xem báo cáo doanh thu

- **Actor chính:** Quản lý tổng, Quản lý bộ phận
- **Ưu tiên:** Cao
- **Tiền điều kiện:** Đã đăng nhập.
- **Kết quả:** Người dùng xem được doanh thu theo phạm vi quyền.

**Luồng chính:**

1. Quản lý mở báo cáo doanh thu.
2. Quản lý chọn khoảng thời gian và cách nhóm (theo ngày / tháng, theo nguồn, theo dịch vụ).
3. Hệ thống hiển thị bảng số liệu và biểu đồ.

**Luồng thay thế:**

- 3a. Quản lý bộ phận: hệ thống chỉ hiển thị doanh thu của bộ phận mình.

**Liên quan:**

- Requirements: [R41](../requirements/11-tai-chinh-bao-cao.md#r41)
- User Stories: [US74](../user-stories/11-tai-chinh-bao-cao.md#us74), [US75](../user-stories/11-tai-chinh-bao-cao.md#us75)

<a id="uc45"></a>
### UC45 – Xem bảng tổng quan vận hành

- **Actor chính:** Quản lý tổng, Quản lý bộ phận
- **Ưu tiên:** Cao
- **Tiền điều kiện:** Đã đăng nhập.
- **Kết quả:** Quản lý nắm được tình hình vận hành hiện tại.

**Luồng chính:**

1. Quản lý mở màn hình tổng quan.
2. Hệ thống hiển thị các chỉ số: công suất phòng, khách đang lưu trú, yêu cầu chờ / quá hạn, thời gian xử lý trung bình, điểm đánh giá trung bình, vật phẩm sắp hết.
3. Quản lý chạm vào một chỉ số để xem danh sách chi tiết.

**Luồng thay thế:**

- 2a. Quản lý bộ phận: chỉ hiển thị chỉ số của bộ phận mình.

**Liên quan:**

- Requirements: [R42](../requirements/11-tai-chinh-bao-cao.md#r42)
- User Stories: [US76](../user-stories/11-tai-chinh-bao-cao.md#us76), [US77](../user-stories/11-tai-chinh-bao-cao.md#us77)
