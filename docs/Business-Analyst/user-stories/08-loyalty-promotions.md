# 08 – Tích điểm & ưu đãi

[← Danh sách user stories](README.md)

<a id="us51"></a>
### US51 – Xem điểm tích lũy

- **Ưu tiên:** Cao

**Là** khách hàng, **tôi muốn** xem số điểm hiện có và lịch sử cộng, trừ điểm, **để** biết mình có thể đổi phần thưởng gì.

**Tiêu chí chấp nhận:**

- Mỗi dòng lịch sử ghi rõ nguồn (thanh toán, đánh giá, đổi thưởng…) và số điểm.

**Liên quan:**

- Requirements: [R29](../requirements/08-loyalty-promotions.md#r29)
- Use Cases: [UC30](../use-cases/08-loyalty-promotions.md#uc30)

<a id="us52"></a>
### US52 – Cấu hình tỷ lệ tích điểm

- **Ưu tiên:** Cao

**Là** quản lý tổng, **tôi muốn** cấu hình tỷ lệ % điểm trên chi tiêu, **để** điều chỉnh chương trình khách hàng thân thiết.

**Tiêu chí chấp nhận:**

- Tỷ lệ mới áp dụng cho các hóa đơn thanh toán sau thời điểm thay đổi.

**Liên quan:**

- Requirements: [R29](../requirements/08-loyalty-promotions.md#r29)
- Use Cases: [UC31](../use-cases/08-loyalty-promotions.md#uc31)

<a id="us53"></a>
### US53 – Quản lý kho phần thưởng

- **Ưu tiên:** Cao

**Là** quản lý tổng, **tôi muốn** thêm, sửa, ngưng phần thưởng (voucher dịch vụ, lượt chơi, voucher đối tác) với giá điểm, số lượng, hạn dùng, **để** đa dạng ưu đãi cho khách.

**Tiêu chí chấp nhận:**

- Mỗi phần thưởng thuộc một trong ba loại.
- Phần thưởng hết số lượng tự ẩn khỏi danh sách đổi.

**Liên quan:**

- Requirements: [R30](../requirements/08-loyalty-promotions.md#r30)
- Use Cases: [UC31](../use-cases/08-loyalty-promotions.md#uc31)

<a id="us54"></a>
### US54 – Đổi điểm lấy phần thưởng

- **Ưu tiên:** Cao

**Là** khách hàng, **tôi muốn** dùng điểm đổi phần thưởng và nhận mã, **để** được giảm giá dịch vụ, chơi trò giải trí hoặc dùng ưu đãi của đối tác.

**Tiêu chí chấp nhận:**

- Không đổi được khi không đủ điểm.
- Đổi xong, điểm bị trừ ngay và mã hiển thị trong mục "Phần thưởng của tôi" kèm hạn dùng.

**Liên quan:**

- Requirements: [R30](../requirements/08-loyalty-promotions.md#r30)
- Use Cases: [UC32](../use-cases/08-loyalty-promotions.md#uc32)

<a id="us55"></a>
### US55 – Xác nhận sử dụng mã

- **Ưu tiên:** Cao

**Là** nhân viên (lễ tân, nhân viên giải trí), **tôi muốn** kiểm tra và đánh dấu mã phần thưởng đã sử dụng, **để** mỗi mã chỉ dùng được một lần.

**Tiêu chí chấp nhận:**

- Mã hết hạn hoặc đã dùng bị từ chối kèm lý do.

**Liên quan:**

- Requirements: [R30](../requirements/08-loyalty-promotions.md#r30)
- Use Cases: [UC33](../use-cases/08-loyalty-promotions.md#uc33)

<a id="us56"></a>
### US56 – Tạo chương trình khuyến mãi

- **Ưu tiên:** Cao

**Là** quản lý tổng, **tôi muốn** tạo khuyến mãi cho phòng hoặc dịch vụ với mức giảm, thời gian và điều kiện, **để** kích cầu mùa thấp điểm.

**Tiêu chí chấp nhận:**

- Khuyến mãi tự bật, tắt theo thời gian đã đặt.
- Khách nhận thông báo khi có khuyến mãi mới.

**Liên quan:**

- Requirements: [R31](../requirements/08-loyalty-promotions.md#r31), [R26](../requirements/06-messaging-notifications.md#r26)
- Use Cases: [UC34](../use-cases/08-loyalty-promotions.md#uc34)

<a id="us57"></a>
### US57 – Xem khuyến mãi

- **Ưu tiên:** Cao

**Là** khách, **tôi muốn** xem các khuyến mãi đang có, **để** tận dụng ưu đãi.

**Tiêu chí chấp nhận:**

- Chỉ hiển thị khuyến mãi còn hiệu lực, kèm điều kiện áp dụng.

**Liên quan:**

- Requirements: [R31](../requirements/08-loyalty-promotions.md#r31)
- Use Cases: [UC34](../use-cases/08-loyalty-promotions.md#uc34)

<a id="us58"></a>
### US58 – Chơi mini-game nhận điểm

- **Ưu tiên:** Thấp

**Là** khách hàng, **tôi muốn** chơi mini-game trong ứng dụng để nhận thêm điểm, **để** có thêm niềm vui và ưu đãi.

**Tiêu chí chấp nhận:**

- Giới hạn số lượt chơi mỗi ngày; điểm thắng được cộng ngay.

**Liên quan:**

- Requirements: [R32](../requirements/08-loyalty-promotions.md#r32)
- Use Cases: [UC35](../use-cases/08-loyalty-promotions.md#uc35)

<a id="us59"></a>
### US59 – Xem hạng thành viên

- **Ưu tiên:** Thấp

**Là** khách hàng, **tôi muốn** biết hạng thành viên hiện tại và mức chi tiêu cần để lên hạng, **để** có động lực sử dụng thêm dịch vụ.

**Tiêu chí chấp nhận:**

- Hạng được cập nhật tự động theo tổng chi tiêu.

**Liên quan:**

- Requirements: [R33](../requirements/08-loyalty-promotions.md#r33)
- Use Cases: [UC30](../use-cases/08-loyalty-promotions.md#uc30)
