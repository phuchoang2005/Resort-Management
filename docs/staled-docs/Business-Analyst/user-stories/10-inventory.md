# 10 – Kho

[← Danh sách user stories](README.md)

<a id="us67"></a>
### US67 – Quản lý danh mục vật phẩm

- **Ưu tiên:** Cao

**Là** nhân viên kho, **tôi muốn** thêm, sửa vật phẩm (tên, đơn vị, mức tồn tối thiểu), **để** quản lý đầy đủ đồ dùng của resort.

**Tiêu chí chấp nhận:**

- Tên vật phẩm không trùng.

**Liên quan:**

- Requirements: [R37](../requirements/10-inventory.md#r37)
- Use Cases: [UC40](../use-cases/10-inventory.md#uc40)

<a id="us68"></a>
### US68 – Nhập, xuất, kiểm kê kho

- **Ưu tiên:** Cao

**Là** nhân viên kho, **tôi muốn** ghi nhận nhập kho, xuất kho và kiểm kê, **để** số tồn luôn khớp thực tế.

**Tiêu chí chấp nhận:**

- Không xuất quá số lượng tồn.
- Kiểm kê lệch thì ghi nhận chênh lệch kèm lý do.
- Xem được lịch sử nhập, xuất của từng vật phẩm.

**Liên quan:**

- Requirements: [R37](../requirements/10-inventory.md#r37)
- Use Cases: [UC41](../use-cases/10-inventory.md#uc41)

<a id="us69"></a>
### US69 – Đề nghị cấp vật phẩm

- **Ưu tiên:** Cao

**Là** nhân viên hoặc quản lý bộ phận, **tôi muốn** gửi phiếu đề nghị cấp vật phẩm, **để** có đủ đồ phục vụ khách.

**Tiêu chí chấp nhận:**

- Theo dõi được trạng thái phiếu: chờ xử lý, đã cấp, cấp một phần, từ chối.

**Liên quan:**

- Requirements: [R38](../requirements/10-inventory.md#r38)
- Use Cases: [UC42](../use-cases/10-inventory.md#uc42)

<a id="us70"></a>
### US70 – Xử lý phiếu cấp phát

- **Ưu tiên:** Cao

**Là** nhân viên kho, **tôi muốn** xác nhận và xuất kho theo phiếu đề nghị, **để** cấp phát đúng và tồn kho tự cập nhật.

**Tiêu chí chấp nhận:**

- Cấp được một phần nếu không đủ tồn, kèm ghi chú.
- Từ chối phải ghi lý do.

**Liên quan:**

- Requirements: [R38](../requirements/10-inventory.md#r38)
- Use Cases: [UC42](../use-cases/10-inventory.md#uc42)

<a id="us71"></a>
### US71 – Cảnh báo tồn kho thấp

- **Ưu tiên:** Thấp

**Là** nhân viên kho hoặc quản lý tổng, **tôi muốn** được báo khi vật phẩm xuống dưới mức tối thiểu, **để** nhập thêm kịp thời.

**Tiêu chí chấp nhận:**

- Cảnh báo gửi một lần mỗi khi vật phẩm vừa xuống dưới mức tối thiểu.

**Liên quan:**

- Requirements: [R39](../requirements/10-inventory.md#r39)
- Use Cases: [UC41](../use-cases/10-inventory.md#uc41), [UC42](../use-cases/10-inventory.md#uc42)
