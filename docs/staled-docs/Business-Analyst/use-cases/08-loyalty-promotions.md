# 08 – Tích điểm & ưu đãi

[← Danh sách use cases](README.md)

> Cộng điểm khi thanh toán được mô tả trong [UC18](04-payments.md#uc18).

<a id="uc30"></a>
### UC30 – Xem điểm và hạng thành viên

![Use Case Diagram – UC30 – Xem điểm và hạng thành viên](../diagrams/use-case/UC30-view-loyalty-tier.svg)

- **Actor chính:** Khách hàng
- **Ưu tiên:** Cao (phần hạng thành viên: Thấp)
- **Tiền điều kiện:** Khách đã đăng nhập.
- **Kết quả:** Khách biết điểm hiện có, lịch sử điểm và hạng.

**Luồng chính:**

1. Khách mở mục "Điểm thưởng".
2. Hệ thống hiển thị số điểm hiện có và lịch sử cộng, trừ điểm.
3. (Thấp) Hệ thống hiển thị hạng thành viên và mức chi tiêu cần để lên hạng.

**Liên quan:**

- Requirements: [R29](../requirements/08-loyalty-promotions.md#r29), [R33](../requirements/08-loyalty-promotions.md#r33)
- User Stories: [US51](../user-stories/08-loyalty-promotions.md#us51), [US59](../user-stories/08-loyalty-promotions.md#us59)

<a id="uc31"></a>
### UC31 – Cấu hình tích điểm và kho phần thưởng

![Use Case Diagram – UC31 – Cấu hình tích điểm và kho phần thưởng](../diagrams/use-case/UC31-configure-reward-points.svg)

- **Actor chính:** Quản lý tổng
- **Entity:** Cấu hình tích điểm, Phần thưởng
- **Ưu tiên:** Cao
- **Tiền điều kiện:** Quản lý tổng đã đăng nhập.
- **Kết quả:** Tỷ lệ tích điểm và kho phần thưởng được cập nhật.

**Thao tác theo entity:**

| Entity | Thêm | Xem | Sửa | Ngưng | Xóa |
|---|---|---|---|---|---|
| Cấu hình tích điểm | — | Quản lý tổng | Quản lý tổng | — | — |
| Phần thưởng | Quản lý tổng | Quản lý tổng; Khách hàng (phần thưởng đang mở) | Quản lý tổng | Quản lý tổng | Quản lý tổng |

#### S1 – Xem / sửa tỷ lệ tích điểm

1. Quản lý tổng xem tỷ lệ % điểm trên chi tiêu hiện tại và sửa.
2. Hệ thống lưu; tỷ lệ mới áp dụng cho hóa đơn thanh toán sau thời điểm sửa.

#### S2 – Thêm phần thưởng

1. Quản lý tổng chọn loại (voucher dịch vụ, lượt chơi, voucher đối tác).
2. Quản lý tổng nhập tên, mô tả, giá điểm, số lượng, hạn dùng của mã; với voucher dịch vụ nhập mức giảm và dịch vụ áp dụng; với voucher đối tác nhập tên đối tác.
3. Hệ thống lưu phần thưởng ở trạng thái "đang mở".

#### S3 – Xem / tìm phần thưởng

1. Quản lý tổng lọc theo loại, trạng thái, còn / hết số lượng.
2. Hệ thống hiển thị số lượng đã đổi của từng phần thưởng.

#### S4 – Sửa phần thưởng

1. Quản lý tổng sửa thông tin, giá điểm hoặc bổ sung số lượng.
2. Hệ thống lưu; các mã khách đã đổi trước đó không bị ảnh hưởng.

#### S5 – Ngưng / mở lại phần thưởng

1. Quản lý tổng ngưng (hoặc mở lại) phần thưởng.
2. Ngưng: không đổi mới được; các mã đã đổi vẫn dùng được đến hết hạn.

#### S6 – Xóa phần thưởng

1. Quản lý tổng chọn phần thưởng và xóa.
2. Hệ thống chỉ cho phép khi chưa có khách nào đổi phần thưởng này.

- 2a. Đã có người đổi: hệ thống từ chối và gợi ý ngưng (S5).

**Liên quan:**

- Requirements: [R29](../requirements/08-loyalty-promotions.md#r29), [R30](../requirements/08-loyalty-promotions.md#r30)
- User Stories: [US52](../user-stories/08-loyalty-promotions.md#us52), [US53](../user-stories/08-loyalty-promotions.md#us53)
- Sơ đồ: [AD17 – Cấu hình điểm và phần thưởng](../diagrams/activity/AD17-configure-reward-points.puml)

![Activity Diagram – AD17](../diagrams/activity/AD17-configure-reward-points.svg)

<a id="uc32"></a>
### UC32 – Đổi điểm lấy phần thưởng

![Use Case Diagram – UC32 – Đổi điểm lấy phần thưởng](../diagrams/use-case/UC32-redeem-points.svg)

- **Actor chính:** Khách hàng
- **Ưu tiên:** Cao
- **Tiền điều kiện:** Khách đã đăng nhập.
- **Kết quả:** Điểm bị trừ, khách nhận mã phần thưởng.

**Luồng chính:**

1. Khách mở kho phần thưởng.
2. Hệ thống hiển thị phần thưởng còn số lượng, kèm giá điểm.
3. Khách chọn phần thưởng và xác nhận đổi.
4. Hệ thống kiểm tra đủ điểm, trừ điểm, giảm số lượng phần thưởng.
5. Hệ thống tạo mã và đưa vào "Phần thưởng của tôi" kèm hạn dùng.

**Luồng thay thế:**

- 4a. Không đủ điểm: hệ thống từ chối và hiển thị số điểm còn thiếu.
- 4b. Phần thưởng vừa hết: hệ thống báo và không trừ điểm.

**Liên quan:**

- Requirements: [R30](../requirements/08-loyalty-promotions.md#r30)
- User Stories: [US54](../user-stories/08-loyalty-promotions.md#us54)
- Sơ đồ: [AD08](../diagrams/activity/AD08-point-redemption.puml)

![Activity Diagram – AD08](../diagrams/activity/AD08-point-redemption.svg)

<a id="uc33"></a>
### UC33 – Xác nhận sử dụng mã phần thưởng

![Use Case Diagram – UC33 – Xác nhận sử dụng mã phần thưởng](../diagrams/use-case/UC33-use-code.svg)

- **Actor chính:** Lễ tân, Nhân viên bộ phận
- **Actor phụ:** Khách hàng
- **Ưu tiên:** Cao
- **Tiền điều kiện:** Khách xuất trình mã lượt chơi hoặc voucher.
- **Kết quả:** Mã được đánh dấu đã dùng.

**Luồng chính:**

1. Khách xuất trình mã.
2. Nhân viên nhập hoặc quét mã.
3. Hệ thống kiểm tra mã hợp lệ, còn hạn, chưa dùng.
4. Nhân viên xác nhận; hệ thống đánh dấu mã đã dùng.

**Luồng thay thế:**

- 3a. Mã không hợp lệ, hết hạn hoặc đã dùng: hệ thống từ chối kèm lý do.
- 1a. Voucher đối tác: khách đưa mã trực tiếp cho đối tác; việc xác nhận nằm ngoài hệ thống.

**Liên quan:**

- Requirements: [R30](../requirements/08-loyalty-promotions.md#r30)
- User Stories: [US55](../user-stories/08-loyalty-promotions.md#us55)
- Sơ đồ: [AD08](../diagrams/activity/AD08-point-redemption.puml)

![Activity Diagram – AD08](../diagrams/activity/AD08-point-redemption.svg)

<a id="uc34"></a>
### UC34 – Quản lý và xem khuyến mãi

![Use Case Diagram – UC34 – Quản lý và xem khuyến mãi](../diagrams/use-case/UC34-promotion.svg)

- **Actor chính:** Quản lý tổng
- **Actor phụ:** Khách vãng lai, Khách hàng, Bộ hẹn giờ
- **Entity:** Khuyến mãi
- **Ưu tiên:** Cao
- **Tiền điều kiện:** Quản lý tổng đã đăng nhập (khách xem không cần đăng nhập).
- **Kết quả:** Khuyến mãi được áp dụng và hiển thị đúng thời gian.

**Thao tác theo entity:**

| Entity | Thêm | Xem | Sửa | Kết thúc sớm | Xóa |
|---|---|---|---|---|---|
| Khuyến mãi | Quản lý tổng | Quản lý tổng (tất cả); khách (đang chạy) | Quản lý tổng | Quản lý tổng | Quản lý tổng |

Trạng thái khuyến mãi: **sắp diễn ra → đang chạy → đã kết thúc**; hoặc **đã ngưng** khi kết thúc sớm.

#### S1 – Thêm khuyến mãi

1. Quản lý tổng nhập tên, đối tượng (loại phòng / dịch vụ), mức giảm, thời gian bắt đầu, kết thúc, điều kiện.
2. Hệ thống kiểm tra thời gian hợp lệ (kết thúc sau bắt đầu) và lưu ở trạng thái "sắp diễn ra".

#### S2 – Xem / tìm khuyến mãi

1. Quản lý tổng xem mọi khuyến mãi, lọc theo trạng thái.
2. Khách xem danh sách khuyến mãi đang chạy kèm điều kiện.

#### S3 – Sửa khuyến mãi

1. Quản lý tổng chọn khuyến mãi và sửa.
2. Hệ thống lưu thay đổi.

- 1a. "Sắp diễn ra": sửa được mọi thông tin.
- 1b. "Đang chạy": chỉ sửa được thời gian kết thúc và mô tả.
- 1c. "Đã kết thúc" hoặc "đã ngưng": không sửa được.

#### S4 – Kết thúc sớm

1. Quản lý tổng ngưng khuyến mãi đang chạy.
2. Hệ thống chuyển sang "đã ngưng"; đặt phòng, dịch vụ đã được áp khuyến mãi trước đó giữ nguyên giá.

#### S5 – Xóa khuyến mãi

1. Quản lý tổng chọn khuyến mãi và xóa.
2. Hệ thống chỉ cho phép khi khuyến mãi còn "sắp diễn ra".

- 2a. Đã bắt đầu: hệ thống từ chối và gợi ý kết thúc sớm (S4).

#### S6 – Tự động bật / tắt (Bộ hẹn giờ)

1. Đến thời gian bắt đầu: hệ thống chuyển khuyến mãi sang "đang chạy" và thông báo cho khách.
2. Đến thời gian kết thúc: hệ thống chuyển sang "đã kết thúc".
3. Trong thời gian chạy, khuyến mãi tự áp dụng khi khách đặt phòng ([UC08](02-rooms-booking.md#uc08)) hoặc dịch vụ ([UC13](03-services.md#uc13)) đủ điều kiện.

**Liên quan:**

- Requirements: [R31](../requirements/08-loyalty-promotions.md#r31), [R26](../requirements/06-messaging-notifications.md#r26)
- User Stories: [US56](../user-stories/08-loyalty-promotions.md#us56), [US57](../user-stories/08-loyalty-promotions.md#us57)
- Sơ đồ: [AD12 – Vòng đời khuyến mãi](../diagrams/activity/AD12-promotions.puml)

![Activity Diagram – AD12](../diagrams/activity/AD12-promotions.svg)

<a id="uc35"></a>
### UC35 – Chơi mini-game nhận điểm

![Use Case Diagram – UC35 – Chơi mini-game nhận điểm](../diagrams/use-case/UC35-mini-game.svg)

- **Actor chính:** Khách hàng
- **Ưu tiên:** Thấp
- **Tiền điều kiện:** Khách đã đăng nhập, còn lượt chơi trong ngày.
- **Kết quả:** Khách nhận điểm thưởng (nếu trúng).

**Luồng chính:**

1. Khách mở mini-game.
2. Hệ thống kiểm tra còn lượt chơi.
3. Khách chơi.
4. Hệ thống công bố kết quả và cộng điểm nếu trúng.

**Luồng thay thế:**

- 2a. Hết lượt: hệ thống báo thời gian có lượt mới.

**Liên quan:**

- Requirements: [R32](../requirements/08-loyalty-promotions.md#r32)
- User Stories: [US58](../user-stories/08-loyalty-promotions.md#us58)
