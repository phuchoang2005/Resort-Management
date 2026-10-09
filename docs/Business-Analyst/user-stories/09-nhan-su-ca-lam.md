# 09 – Nhân sự & ca làm

[← Danh sách user stories](README.md)

<a id="us60"></a>
### US60 – Quản lý nhân viên bộ phận

- **Ưu tiên:** Cao

**Là** quản lý bộ phận, **tôi muốn** xem và cập nhật thông tin, khối lượng công việc của nhân viên bộ phận mình, **để** phân bổ nguồn lực hợp lý.

**Tiêu chí chấp nhận:**

- Thấy được số việc đang làm và đã hoàn thành của từng nhân viên.

**Liên quan:**

- Requirements: [R34](../requirements/09-nhan-su-ca-lam.md#r34)
- Use Cases: [UC36](../use-cases/09-nhan-su-ca-lam.md#uc36)

<a id="us61"></a>
### US61 – Chỉ định đầu mối bộ phận

- **Ưu tiên:** Cao

**Là** quản lý bộ phận, **tôi muốn** chỉ định nhân viên làm đầu mối bộ phận, **để** luôn có người trực nhận yêu cầu và tin nhắn.

**Tiêu chí chấp nhận:**

- Mỗi bộ phận chỉ có một đầu mối tại một thời điểm; đổi đầu mối thì người cũ mất quyền đầu mối.

**Liên quan:**

- Requirements: [R34](../requirements/09-nhan-su-ca-lam.md#r34), [R03](../requirements/01-tai-khoan-phan-quyen.md#r03)
- Use Cases: [UC36](../use-cases/09-nhan-su-ca-lam.md#uc36)

<a id="us62"></a>
### US62 – Xem nhân sự toàn resort

- **Ưu tiên:** Cao

**Là** quản lý tổng, **tôi muốn** xem nhân sự của tất cả bộ phận, **để** nắm nguồn lực toàn resort.

**Tiêu chí chấp nhận:**

- Lọc được theo bộ phận và trạng thái làm việc.

**Liên quan:**

- Requirements: [R34](../requirements/09-nhan-su-ca-lam.md#r34)
- Use Cases: [UC36](../use-cases/09-nhan-su-ca-lam.md#uc36)

<a id="us63"></a>
### US63 – Xếp ca tuần

- **Ưu tiên:** Cao

**Là** quản lý bộ phận, **tôi muốn** xếp lịch ca theo tuần cho nhân viên bộ phận, **để** luôn đủ người phục vụ.

**Tiêu chí chấp nhận:**

- Không xếp được hai ca trùng giờ cho một người.
- Nhân viên nhận thông báo khi lịch ca của mình thay đổi.

**Liên quan:**

- Requirements: [R35](../requirements/09-nhan-su-ca-lam.md#r35)
- Use Cases: [UC37](../use-cases/09-nhan-su-ca-lam.md#uc37)

<a id="us64"></a>
### US64 – Xem lịch ca của tôi

- **Ưu tiên:** Cao

**Là** nhân viên, **tôi muốn** xem lịch ca của mình, **để** chủ động thời gian.

**Tiêu chí chấp nhận:**

- Hiển thị lịch tuần hiện tại và tuần kế tiếp.

**Liên quan:**

- Requirements: [R35](../requirements/09-nhan-su-ca-lam.md#r35)
- Use Cases: [UC38](../use-cases/09-nhan-su-ca-lam.md#uc38)

<a id="us65"></a>
### US65 – Xin đổi ca hoặc nghỉ

- **Ưu tiên:** Thấp

**Là** nhân viên, **tôi muốn** gửi đề nghị đổi ca với đồng nghiệp hoặc xin nghỉ, **để** sắp xếp việc cá nhân.

**Tiêu chí chấp nhận:**

- Đổi ca cần đồng nghiệp đồng ý trước khi gửi quản lý duyệt.

**Liên quan:**

- Requirements: [R36](../requirements/09-nhan-su-ca-lam.md#r36)
- Use Cases: [UC39](../use-cases/09-nhan-su-ca-lam.md#uc39)

<a id="us66"></a>
### US66 – Duyệt đổi ca và nghỉ

- **Ưu tiên:** Thấp

**Là** quản lý bộ phận, **tôi muốn** duyệt hoặc từ chối đề nghị đổi ca, xin nghỉ, **để** kiểm soát nhân lực.

**Tiêu chí chấp nhận:**

- Duyệt xong, lịch ca tự cập nhật và người liên quan nhận thông báo.

**Liên quan:**

- Requirements: [R36](../requirements/09-nhan-su-ca-lam.md#r36)
- Use Cases: [UC39](../use-cases/09-nhan-su-ca-lam.md#uc39)
