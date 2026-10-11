# 02 – Phòng, đặt phòng, check-in/out

[← Danh sách use cases](README.md)

<a id="uc07"></a>
### UC07 – Quản lý phòng và loại phòng

![Use Case Diagram – UC07 – Quản lý phòng và loại phòng](../diagrams/use-case/UC07-manage-rooms.svg)

- **Actor chính:** Quản lý tổng
- **Actor phụ:** Lễ tân, Nhân viên bộ phận (buồng phòng, kỹ thuật)
- **Entity:** Loại phòng, Phòng
- **Ưu tiên:** Cao
- **Tiền điều kiện:** Đã đăng nhập với quyền phù hợp.
- **Kết quả:** Thông tin và trạng thái phòng phản ánh đúng thực tế.

**Thao tác theo entity:**

| Entity | Thêm | Xem | Sửa | Ngưng | Xóa |
|---|---|---|---|---|---|
| Loại phòng | Quản lý tổng | Mọi người dùng | Quản lý tổng | Quản lý tổng | Quản lý tổng |
| Phòng | Quản lý tổng | Quản lý tổng, Lễ tân, Nhân viên bộ phận | Quản lý tổng (thông tin); Lễ tân, buồng phòng, kỹ thuật (chỉ trạng thái) | Quản lý tổng | Quản lý tổng |

#### S1 – Thêm loại phòng

1. Quản lý tổng nhập tên, mô tả, ảnh, sức chứa, giá.
2. Hệ thống kiểm tra tên không trùng và lưu; loại phòng hiển thị cho khách.

#### S2 – Sửa loại phòng

1. Quản lý tổng chọn loại phòng, sửa thông tin hoặc giá.
2. Hệ thống lưu; giá mới chỉ áp dụng cho đặt phòng tạo sau thời điểm sửa.

#### S3 – Ngưng / xóa loại phòng

1. Quản lý tổng chọn loại phòng và ngưng (hoặc xóa).
2. Ngưng: loại phòng không còn cho đặt mới; các đặt phòng hiện có giữ nguyên.
3. Xóa: hệ thống chỉ cho phép khi chưa có phòng nào thuộc loại này.

#### S4 – Thêm phòng

1. Quản lý tổng nhập số phòng, khu vực, chọn loại phòng.
2. Hệ thống kiểm tra số phòng không trùng và lưu với trạng thái "trống".

#### S5 – Xem / tìm phòng

1. Người dùng lọc phòng theo loại, khu vực, trạng thái.
2. Hệ thống hiển thị danh sách và lịch đặt của từng phòng.

#### S6 – Sửa thông tin phòng

1. Quản lý tổng sửa khu vực hoặc loại phòng.
2. Hệ thống lưu thay đổi.

- 1a. Phòng còn đặt phòng chưa hoàn tất: không được đổi loại phòng.

#### S7 – Cập nhật trạng thái phòng

1. Lễ tân hoặc nhân viên buồng phòng, kỹ thuật chọn phòng và đổi trạng thái giữa: trống, chờ dọn, bảo trì.
2. Hệ thống cập nhật trên mọi thiết bị.

- 1a. Trạng thái "có khách" chỉ do check-in / check-out đặt, không sửa tay.
- 1b. Chuyển sang "bảo trì" khi phòng có đặt phòng sắp tới: hệ thống cảnh báo lễ tân đổi phòng cho khách.

#### S8 – Ngưng / xóa phòng

1. Quản lý tổng chọn phòng và ngưng (hoặc xóa).
2. Ngưng: phòng không còn được xếp cho đặt phòng mới.
3. Xóa: hệ thống chỉ cho phép khi phòng chưa từng có đặt phòng.

- 1a. Phòng còn đặt phòng chưa hoàn tất: hệ thống từ chối cả ngưng và xóa.

**Liên quan:**

- Requirements: [R05](../requirements/02-rooms-booking.md#r05)
- User Stories: [US09](../user-stories/02-rooms-booking.md#us09), [US10](../user-stories/02-rooms-booking.md#us10)

<a id="uc08"></a>
### UC08 – Đặt phòng

![Use Case Diagram – UC08 – Đặt phòng](../diagrams/use-case/UC08-book-room.svg)

- **Actor chính:** Khách hàng
- **Actor phụ:** Bộ hẹn giờ (hết thời gian giữ chỗ)
- **Ưu tiên:** Cao
- **Tiền điều kiện:** Khách đã đăng nhập.
- **Kết quả:** Đặt phòng được xác nhận, phòng được giữ, giao dịch cọc được ghi nhận.

**Luồng chính:**

1. Khách nhập ngày nhận, ngày trả, số người.
2. Hệ thống hiển thị các loại phòng còn trống kèm giá (đã áp khuyến mãi).
3. Khách chọn loại phòng.
4. Hệ thống hiển thị tổng tiền, tiền cọc và chính sách hủy.
5. Khách xác nhận và thanh toán cọc bằng QR.
6. Hệ thống ghi nhận giao dịch cọc, giữ phòng và xác nhận đặt phòng.
7. Hệ thống gửi thông báo xác nhận cho khách.
8. Khách theo dõi đặt phòng trong mục "Đặt phòng của tôi".

**Luồng thay thế:**

- 2a. Không còn phòng phù hợp: hệ thống gợi ý đổi ngày.
- 5a. Khách không hoàn tất cọc trong thời gian giữ chỗ: hệ thống hủy giữ chỗ.
- 6a. Phòng vừa bị người khác đặt: hệ thống báo và quay lại bước 2.

**Liên quan:**

- Requirements: [R06](../requirements/02-rooms-booking.md#r06), [R16](../requirements/04-payments.md#r16), [R31](../requirements/08-loyalty-promotions.md#r31)
- User Stories: [US11](../user-stories/02-rooms-booking.md#us11), [US12](../user-stories/02-rooms-booking.md#us12), [US13](../user-stories/02-rooms-booking.md#us13)
- Sơ đồ: [AD01](../diagrams/activity/AD01-booking.puml)

![Activity Diagram – AD01](../diagrams/activity/AD01-booking.svg)

<a id="uc09"></a>
### UC09 – Quản lý đặt phòng tại quầy

![Use Case Diagram – UC09 – Quản lý đặt phòng tại quầy](../diagrams/use-case/UC09-manage-front-desk-bookings.svg)

- **Actor chính:** Lễ tân
- **Ưu tiên:** Cao
- **Tiền điều kiện:** Lễ tân đã đăng nhập.
- **Kết quả:** Đặt phòng được tạo hoặc thay đổi theo yêu cầu của khách.

**Luồng chính:**

1. Lễ tân xem danh sách đặt phòng, lọc theo ngày và trạng thái.
2. Lễ tân tạo đặt phòng mới cho khách đến trực tiếp (tìm hoặc tạo hồ sơ khách, chọn phòng, ngày).
3. Lễ tân ghi nhận tiền cọc bằng tiền mặt hoặc QR.
4. Hệ thống xác nhận đặt phòng.

**Luồng thay thế:**

- 2a. Đổi phòng hoặc đổi ngày cho đặt phòng có sẵn: lễ tân chọn đặt phòng, chọn phòng / ngày mới còn trống; hệ thống cập nhật và báo cho khách.

**Liên quan:**

- Requirements: [R07](../requirements/02-rooms-booking.md#r07), [R16](../requirements/04-payments.md#r16)
- User Stories: [US14](../user-stories/02-rooms-booking.md#us14), [US15](../user-stories/02-rooms-booking.md#us15)

<a id="uc10"></a>
### UC10 – Check-in

![Use Case Diagram – UC10 – Check-in](../diagrams/use-case/UC10-check-in.svg)

- **Actor chính:** Lễ tân
- **Actor phụ:** Khách hàng
- **Ưu tiên:** Cao
- **Tiền điều kiện:** Có đặt phòng đã xác nhận cho ngày hôm nay.
- **Kết quả:** Khách nhận phòng; hóa đơn phòng được mở.

**Luồng chính:**

1. Khách đến quầy.
2. Lễ tân tìm đặt phòng theo tên, số điện thoại hoặc mã đặt phòng.
3. Lễ tân xác nhận thông tin khách.
4. Hệ thống kiểm tra phòng đã dọn và trống.
5. Lễ tân xác nhận check-in và giao phòng.
6. Hệ thống chuyển phòng sang "có khách", mở hóa đơn phòng (ghi tiền phòng, tiền cọc đã trả).
7. Hệ thống thông báo chào mừng cho khách; khách bắt đầu đặt được dịch vụ.

**Luồng thay thế:**

- 4a. Phòng chưa dọn xong: lễ tân đổi sang phòng khác cùng loại hoặc báo khách chờ, đồng thời báo buồng phòng ưu tiên dọn.

**Liên quan:**

- Requirements: [R08](../requirements/02-rooms-booking.md#r08), [R17](../requirements/04-payments.md#r17)
- User Stories: [US16](../user-stories/02-rooms-booking.md#us16)
- Sơ đồ: [AD02](../diagrams/activity/AD02-check-in.puml)

![Activity Diagram – AD02](../diagrams/activity/AD02-check-in.svg)

<a id="uc11"></a>
### UC11 – Check-out

![Use Case Diagram – UC11 – Check-out](../diagrams/use-case/UC11-check-out.svg)

- **Actor chính:** Lễ tân
- **Actor phụ:** Khách hàng
- **Ưu tiên:** Cao
- **Tiền điều kiện:** Khách đang lưu trú.
- **Kết quả:** Lượt lưu trú kết thúc, phòng chờ dọn, khách được mời đánh giá.

**Luồng chính:**

1. Khách yêu cầu trả phòng.
2. Lễ tân mở hóa đơn phòng, cùng khách kiểm tra các khoản.
3. Khách thanh toán phần còn lại ([UC18](04-payments.md#uc18)).
4. Lễ tân xác nhận check-out.
5. Hệ thống đóng lượt lưu trú, chuyển phòng sang "chờ dọn".
6. Hệ thống tự tạo việc dọn phòng cho bộ phận buồng phòng ([UC24](05-requests-tasks.md#uc24)).
7. Hệ thống mời khách đánh giá phòng và kỳ lưu trú.

**Luồng thay thế:**

- 2a. Có khoản ghi sai: lễ tân điều chỉnh hóa đơn ([UC17](04-payments.md#uc17)) rồi tiếp tục.
- 2b. Còn dịch vụ đang đặt nhưng chưa thực hiện: hệ thống hủy và gỡ khỏi hóa đơn.

**Liên quan:**

- Requirements: [R09](../requirements/02-rooms-booking.md#r09), [R18](../requirements/04-payments.md#r18), [R23](../requirements/05-requests-tasks.md#r23)
- User Stories: [US17](../user-stories/02-rooms-booking.md#us17)
- Sơ đồ: [AD03](../diagrams/activity/AD03-check-out-payment.puml)

![Activity Diagram – AD03](../diagrams/activity/AD03-check-out-payment.svg)
