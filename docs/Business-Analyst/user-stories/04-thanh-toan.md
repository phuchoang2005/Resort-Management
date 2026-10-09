# 04 – Thanh toán, hủy & hoàn tiền

[← Danh sách user stories](README.md)

> Đặt cọc khi đặt phòng được mô tả ở [US12](02-phong-dat-phong.md#us12) và [US14](02-phong-dat-phong.md#us14).

<a id="us27"></a>
### US27 – Xem hóa đơn phòng

- **Ưu tiên:** Cao

**Là** khách hàng đang lưu trú, **tôi muốn** xem chi tiết hóa đơn phòng bất kỳ lúc nào, **để** kiểm soát chi tiêu và không bất ngờ khi trả phòng.

**Tiêu chí chấp nhận:**

- Hiển thị tiền phòng, từng dịch vụ đã dùng, tiền cọc đã trả, số tiền còn lại.
- Dịch vụ vừa đặt hoặc vừa hủy được cập nhật ngay.

**Liên quan:**

- Requirements: [R17](../requirements/04-thanh-toan.md#r17)
- Use Cases: [UC17](../use-cases/04-thanh-toan.md#uc17)

<a id="us28"></a>
### US28 – Điều chỉnh hóa đơn phòng

- **Ưu tiên:** Cao

**Là** lễ tân, **tôi muốn** điều chỉnh khoản ghi sai trong hóa đơn phòng kèm lý do, **để** khách trả đúng số tiền.

**Tiêu chí chấp nhận:**

- Mọi điều chỉnh lưu lại người thực hiện và lý do.

**Liên quan:**

- Requirements: [R17](../requirements/04-thanh-toan.md#r17)
- Use Cases: [UC17](../use-cases/04-thanh-toan.md#uc17)

<a id="us29"></a>
### US29 – Thanh toán khi trả phòng

- **Ưu tiên:** Cao

**Là** khách hàng, **tôi muốn** thanh toán phần còn lại bằng QR hoặc tiền mặt và dùng voucher của mình, **để** trả phòng nhanh gọn.

**Tiêu chí chấp nhận:**

- Hệ thống tự trừ cọc, áp khuyến mãi và voucher hợp lệ.
- Thanh toán xong, khách nhận hóa đơn điện tử và được cộng điểm.

**Liên quan:**

- Requirements: [R18](../requirements/04-thanh-toan.md#r18), [R29](../requirements/08-tich-diem-uu-dai.md#r29), [R30](../requirements/08-tich-diem-uu-dai.md#r30)
- Use Cases: [UC18](../use-cases/04-thanh-toan.md#uc18)

<a id="us30"></a>
### US30 – Cấu hình tỷ lệ cọc và chính sách hủy

- **Ưu tiên:** Cao

**Là** quản lý tổng, **tôi muốn** cấu hình tỷ lệ cọc và các mốc hoàn cọc khi hủy, **để** chủ động chính sách kinh doanh theo mùa.

**Tiêu chí chấp nhận:**

- Cấu hình được nhiều mốc (số ngày trước ngày nhận phòng → % hoàn).
- Chính sách mới chỉ áp dụng cho đặt phòng tạo sau thời điểm thay đổi.

**Liên quan:**

- Requirements: [R16](../requirements/04-thanh-toan.md#r16), [R19](../requirements/04-thanh-toan.md#r19)
- Use Cases: [UC19](../use-cases/04-thanh-toan.md#uc19)

<a id="us31"></a>
### US31 – Hủy đặt phòng

- **Ưu tiên:** Cao

**Là** khách hàng, **tôi muốn** hủy đặt phòng và biết trước số tiền được hoàn, **để** quyết định có hủy hay không.

**Tiêu chí chấp nhận:**

- Chỉ hủy được đặt phòng chưa check-in.
- Hiển thị số tiền hoàn theo chính sách trước khi xác nhận.
- Hủy xong, phòng được giải phóng và khách nhận thông báo.

**Liên quan:**

- Requirements: [R19](../requirements/04-thanh-toan.md#r19)
- Use Cases: [UC20](../use-cases/04-thanh-toan.md#uc20)

<a id="us32"></a>
### US32 – Hủy đặt phòng hộ khách

- **Ưu tiên:** Cao

**Là** lễ tân, **tôi muốn** hủy đặt phòng thay khách và ghi nhận hoàn tiền, **để** hỗ trợ khách liên hệ qua quầy hoặc tin nhắn.

**Tiêu chí chấp nhận:**

- Áp dụng cùng chính sách hoàn cọc như khi khách tự hủy.

**Liên quan:**

- Requirements: [R19](../requirements/04-thanh-toan.md#r19)
- Use Cases: [UC20](../use-cases/04-thanh-toan.md#uc20)
