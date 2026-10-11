# 04 – Thanh toán, hủy & hoàn tiền

[← Danh sách use cases](README.md)

> Đặt cọc được mô tả trong [UC08](02-rooms-booking.md#uc08) và [UC09](02-rooms-booking.md#uc09).

<a id="uc17"></a>
### UC17 – Xem và điều chỉnh hóa đơn phòng

![Use Case Diagram – UC17 – Xem và điều chỉnh hóa đơn phòng](../diagrams/use-case/UC17-room-invoice.svg)

- **Actor chính:** Khách hàng, Lễ tân
- **Ưu tiên:** Cao
- **Tiền điều kiện:** Khách đang lưu trú.
- **Kết quả:** Hóa đơn phòng được hiển thị đúng và đủ.

**Luồng chính:**

1. Khách mở hóa đơn phòng.
2. Hệ thống hiển thị tiền phòng, từng dịch vụ, tiền cọc đã trả, số tiền còn lại.

**Luồng thay thế:**

- 1a. Lễ tân điều chỉnh khoản ghi sai: lễ tân chọn khoản, nhập số tiền mới và lý do; hệ thống cập nhật và lưu lại người điều chỉnh.

**Liên quan:**

- Requirements: [R17](../requirements/04-payments.md#r17)
- User Stories: [US27](../user-stories/04-payments.md#us27), [US28](../user-stories/04-payments.md#us28)

<a id="uc18"></a>
### UC18 – Thanh toán hóa đơn phòng

![Use Case Diagram – UC18 – Thanh toán hóa đơn phòng](../diagrams/use-case/UC18-payment.svg)

- **Actor chính:** Khách hàng
- **Actor phụ:** Lễ tân
- **Ưu tiên:** Cao
- **Tiền điều kiện:** Đang trong quá trình check-out ([UC11](02-rooms-booking.md#uc11)).
- **Kết quả:** Hóa đơn được thanh toán đủ, giao dịch được ghi nhận, khách được cộng điểm.

**Luồng chính:**

1. Hệ thống tính tổng hóa đơn, áp khuyến mãi, trừ tiền cọc.
2. Khách chọn áp voucher giảm giá (nếu có).
3. Hệ thống kiểm tra voucher hợp lệ và tính số tiền còn lại.
4. Khách chọn hình thức: QR hoặc tiền mặt.
5. Khách thanh toán; lễ tân xác nhận đã thu.
6. Hệ thống ghi nhận giao dịch, đánh dấu voucher đã dùng.
7. Hệ thống cộng điểm cho khách theo tỷ lệ chi tiêu và gửi hóa đơn điện tử.

**Luồng thay thế:**

- 3a. Voucher hết hạn hoặc đã dùng: hệ thống từ chối và giữ nguyên số tiền.
- 5a. Thanh toán QR không thành công: khách thử lại hoặc chuyển sang tiền mặt.

**Liên quan:**

- Requirements: [R18](../requirements/04-payments.md#r18), [R29](../requirements/08-loyalty-promotions.md#r29), [R30](../requirements/08-loyalty-promotions.md#r30), [R40](../requirements/11-finance-reports.md#r40)
- User Stories: [US29](../user-stories/04-payments.md#us29)
- Sơ đồ: [AD03](../diagrams/activity/AD03-check-out-payment.puml)

![Activity Diagram – AD03](../diagrams/activity/AD03-check-out-payment.svg)

<a id="uc19"></a>
### UC19 – Cấu hình chính sách cọc và hủy

![Use Case Diagram – UC19 – Cấu hình chính sách cọc và hủy](../diagrams/use-case/UC19-deposit-cancellation-policy.svg)

- **Actor chính:** Quản lý tổng
- **Ưu tiên:** Cao
- **Tiền điều kiện:** Quản lý tổng đã đăng nhập.
- **Kết quả:** Chính sách mới được áp dụng cho các đặt phòng tạo sau đó.

**Luồng chính:**

1. Quản lý tổng mở cấu hình chính sách.
2. Quản lý tổng nhập tỷ lệ cọc và các mốc hoàn cọc (số ngày trước ngày nhận phòng → % hoàn).
3. Hệ thống kiểm tra các mốc hợp lệ (không trùng, % trong khoảng 0–100).
4. Hệ thống lưu chính sách mới.

**Liên quan:**

- Requirements: [R16](../requirements/04-payments.md#r16), [R19](../requirements/04-payments.md#r19)
- User Stories: [US30](../user-stories/04-payments.md#us30)
- Sơ đồ: [AD10 – Chính sách cọc và hủy](../diagrams/activity/AD10-deposit-cancellation-policy.puml)

![Activity Diagram – AD10](../diagrams/activity/AD10-deposit-cancellation-policy.svg)

<a id="uc20"></a>
### UC20 – Hủy đặt phòng và hoàn cọc

![Use Case Diagram – UC20 – Hủy đặt phòng và hoàn cọc](../diagrams/use-case/UC20-cancel-booking.svg)

- **Actor chính:** Khách hàng
- **Actor phụ:** Lễ tân
- **Ưu tiên:** Cao
- **Tiền điều kiện:** Đặt phòng đã xác nhận, chưa check-in.
- **Kết quả:** Đặt phòng bị hủy, phòng được giải phóng, giao dịch hoàn tiền (nếu có) được ghi nhận.

**Luồng chính:**

1. Khách chọn đặt phòng và bấm hủy.
2. Hệ thống tính số tiền được hoàn theo chính sách áp dụng lúc đặt.
3. Hệ thống hiển thị số tiền hoàn và yêu cầu xác nhận.
4. Khách xác nhận hủy.
5. Hệ thống hủy đặt phòng, giải phóng phòng, ghi nhận giao dịch hoàn tiền.
6. Hệ thống thông báo cho khách và lễ tân.

**Luồng thay thế:**

- 1a. Lễ tân hủy hộ khách: lễ tân chọn đặt phòng và thực hiện từ bước 2.
- 3a. Khách không đồng ý mức hoàn: khách hủy thao tác, đặt phòng giữ nguyên.
- 5a. Mức hoàn là 0%: không phát sinh giao dịch hoàn tiền.

**Liên quan:**

- Requirements: [R19](../requirements/04-payments.md#r19), [R40](../requirements/11-finance-reports.md#r40)
- User Stories: [US31](../user-stories/04-payments.md#us31), [US32](../user-stories/04-payments.md#us32)
- Sơ đồ: [AD04](../diagrams/activity/AD04-booking-cancellation.puml)

![Activity Diagram – AD04](../diagrams/activity/AD04-booking-cancellation.svg)
