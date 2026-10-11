# 10 – Kho

[← Danh sách use cases](README.md)

<a id="uc40"></a>
### UC40 – Quản lý danh mục vật phẩm

![Use Case Diagram – UC40 – Quản lý danh mục vật phẩm](../diagrams/use-case/UC40-item-catalog.svg)

- **Actor chính:** Nhân viên kho
- **Actor phụ:** Quản lý tổng
- **Entity:** Vật phẩm
- **Ưu tiên:** Cao
- **Tiền điều kiện:** Đã đăng nhập.
- **Kết quả:** Danh mục vật phẩm được cập nhật.

**Thao tác theo entity:**

| Entity | Thêm | Xem | Sửa | Ngưng | Xóa |
|---|---|---|---|---|---|
| Vật phẩm | Nhân viên kho | Nhân viên kho, Quản lý tổng; nhân viên, quản lý bộ phận (khi lập phiếu cấp phát) | Nhân viên kho | Nhân viên kho | Nhân viên kho |

#### S1 – Thêm vật phẩm

1. Nhân viên kho nhập tên, nhóm (đồ dùng phòng, vệ sinh, minibar…), đơn vị, mức tồn tối thiểu.
2. Hệ thống kiểm tra tên không trùng và lưu với số tồn bằng 0; số tồn tăng qua nhập kho ([UC41](#uc41)).

#### S2 – Xem / tìm vật phẩm

1. Người dùng lọc theo nhóm, trạng thái, vật phẩm sắp hết.
2. Hệ thống hiển thị số tồn hiện tại và lịch sử nhập, xuất.

#### S3 – Sửa vật phẩm

1. Nhân viên kho sửa tên, nhóm, đơn vị hoặc mức tồn tối thiểu.
2. Hệ thống lưu thay đổi.

- 1a. Số tồn không sửa trực tiếp; chỉ thay đổi qua nhập, xuất, kiểm kê ([UC41](#uc41)).

#### S4 – Ngưng / mở lại vật phẩm

1. Nhân viên kho ngưng vật phẩm không còn dùng.
2. Vật phẩm bị ngưng không xuất hiện khi lập phiếu mới; lịch sử vẫn giữ nguyên.

#### S5 – Xóa vật phẩm

1. Nhân viên kho chọn vật phẩm và xóa.
2. Hệ thống chỉ cho phép khi vật phẩm chưa từng có nhập, xuất.

- 2a. Đã có lịch sử: hệ thống từ chối và gợi ý ngưng (S4).

**Liên quan:**

- Requirements: [R37](../requirements/10-inventory.md#r37)
- User Stories: [US67](../user-stories/10-inventory.md#us67)

<a id="uc41"></a>
### UC41 – Nhập, xuất và kiểm kê kho

![Use Case Diagram – UC41 – Nhập, xuất và kiểm kê kho](../diagrams/use-case/UC41-stock-in-out-audit.svg)

- **Actor chính:** Nhân viên kho
- **Actor phụ:** Quản lý tổng
- **Ưu tiên:** Cao
- **Tiền điều kiện:** Vật phẩm đã có trong danh mục.
- **Kết quả:** Số tồn kho được cập nhật, lịch sử được lưu.

**Luồng chính:**

1. Nhân viên kho chọn thao tác: nhập kho, xuất kho hoặc kiểm kê.
2. Nhân viên kho nhập vật phẩm và số lượng (kiểm kê: số đếm thực tế).
3. Hệ thống cập nhật tồn kho và lưu lịch sử.

**Luồng thay thế:**

- 2a. Xuất quá số tồn: hệ thống từ chối.
- 3a. Kiểm kê lệch: hệ thống ghi chênh lệch, yêu cầu nhập lý do.
- 3b. (Thấp) Tồn kho xuống dưới mức tối thiểu: hệ thống cảnh báo nhân viên kho và quản lý tổng.

**Liên quan:**

- Requirements: [R37](../requirements/10-inventory.md#r37), [R39](../requirements/10-inventory.md#r39)
- User Stories: [US68](../user-stories/10-inventory.md#us68), [US71](../user-stories/10-inventory.md#us71)
- Sơ đồ: [AD14 – Kho và cấp phát](../diagrams/activity/AD14-inventory-issuance.puml)

![Activity Diagram – AD14](../diagrams/activity/AD14-inventory-issuance.svg)

<a id="uc42"></a>
### UC42 – Cấp phát vật phẩm cho bộ phận

![Use Case Diagram – UC42 – Cấp phát vật phẩm cho bộ phận](../diagrams/use-case/UC42-issue-items.svg)

- **Actor chính:** Nhân viên bộ phận
- **Actor phụ:** Nhân viên kho
- **Ưu tiên:** Cao
- **Tiền điều kiện:** Đã đăng nhập.
- **Kết quả:** Vật phẩm được cấp, tồn kho giảm tương ứng.

**Luồng chính:**

1. Nhân viên bộ phận tạo phiếu đề nghị: vật phẩm, số lượng, lý do.
2. Hệ thống gửi phiếu đến nhân viên kho.
3. Nhân viên kho kiểm tra tồn kho và xác nhận cấp.
4. Hệ thống ghi xuất kho, giảm tồn và cập nhật trạng thái phiếu "đã cấp".
5. Bộ phận nhận thông báo và nhận hàng.

**Luồng thay thế:**

- 3a. Không đủ tồn: nhân viên kho cấp một phần kèm ghi chú.
- 3b. Từ chối: nhân viên kho nhập lý do; bộ phận được báo.
- 4a. (Thấp) Tồn kho xuống dưới mức tối thiểu: hệ thống cảnh báo.

**Liên quan:**

- Requirements: [R38](../requirements/10-inventory.md#r38), [R39](../requirements/10-inventory.md#r39)
- User Stories: [US69](../user-stories/10-inventory.md#us69), [US70](../user-stories/10-inventory.md#us70), [US71](../user-stories/10-inventory.md#us71)
- Sơ đồ: [AD14 – Kho và cấp phát](../diagrams/activity/AD14-inventory-issuance.puml)

![Activity Diagram – AD14](../diagrams/activity/AD14-inventory-issuance.svg)
