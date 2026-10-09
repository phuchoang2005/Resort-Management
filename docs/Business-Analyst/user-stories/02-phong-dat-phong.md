# 02 – Phòng, đặt phòng, check-in/out

[← Danh sách user stories](README.md)

<a id="us09"></a>
### US09 – Quản lý loại phòng và phòng

- **Ưu tiên:** Cao

**Là** quản lý tổng, **tôi muốn** thêm, sửa loại phòng (mô tả, ảnh, sức chứa, giá) và danh sách phòng, **để** khách luôn thấy thông tin phòng chính xác.

**Tiêu chí chấp nhận:**

- Mỗi phòng thuộc một loại phòng và có số phòng không trùng.
- Không xóa được phòng đang có đặt phòng chưa hoàn tất.

**Liên quan:**

- Requirements: [R05](../requirements/02-phong-dat-phong.md#r05)
- Use Cases: [UC07](../use-cases/02-phong-dat-phong.md#uc07)

<a id="us10"></a>
### US10 – Cập nhật trạng thái phòng

- **Ưu tiên:** Cao

**Là** lễ tân hoặc nhân viên buồng phòng, kỹ thuật, **tôi muốn** cập nhật trạng thái phòng (chờ dọn, trống, bảo trì), **để** mọi người biết phòng nào sẵn sàng.

**Tiêu chí chấp nhận:**

- Phòng đang bảo trì không xuất hiện khi khách tìm phòng.
- Thay đổi trạng thái hiển thị ngay trên các thiết bị khác.

**Liên quan:**

- Requirements: [R05](../requirements/02-phong-dat-phong.md#r05)
- Use Cases: [UC07](../use-cases/02-phong-dat-phong.md#uc07)

<a id="us11"></a>
### US11 – Tìm phòng trống

- **Ưu tiên:** Cao

**Là** khách hàng, **tôi muốn** tìm phòng theo ngày nhận, ngày trả và số người, **để** biết loại phòng nào còn trống và giá bao nhiêu.

**Tiêu chí chấp nhận:**

- Chỉ hiện loại phòng còn ít nhất một phòng trống trong suốt khoảng ngày đã chọn.
- Giá hiển thị đã áp dụng khuyến mãi (nếu có).

**Liên quan:**

- Requirements: [R06](../requirements/02-phong-dat-phong.md#r06), [R31](../requirements/08-tich-diem-uu-dai.md#r31)
- Use Cases: [UC08](../use-cases/02-phong-dat-phong.md#uc08)

<a id="us12"></a>
### US12 – Đặt phòng và đặt cọc

- **Ưu tiên:** Cao

**Là** khách hàng, **tôi muốn** đặt phòng và đặt cọc bằng QR, **để** giữ chỗ chắc chắn cho kỳ nghỉ.

**Tiêu chí chấp nhận:**

- Trước khi xác nhận, khách thấy tổng tiền, tiền cọc và chính sách hủy.
- Đặt phòng chỉ được xác nhận khi cọc thành công; khách nhận thông báo xác nhận.
- Hai khách không đặt được cùng một phòng trong cùng khoảng thời gian.

**Liên quan:**

- Requirements: [R06](../requirements/02-phong-dat-phong.md#r06), [R16](../requirements/04-thanh-toan.md#r16)
- Use Cases: [UC08](../use-cases/02-phong-dat-phong.md#uc08)

<a id="us13"></a>
### US13 – Theo dõi đặt phòng của tôi

- **Ưu tiên:** Cao

**Là** khách hàng, **tôi muốn** xem danh sách và trạng thái các đặt phòng của mình, **để** chủ động kế hoạch chuyến đi.

**Tiêu chí chấp nhận:**

- Hiển thị trạng thái: chờ cọc, đã xác nhận, đang lưu trú, đã trả phòng, đã hủy.

**Liên quan:**

- Requirements: [R06](../requirements/02-phong-dat-phong.md#r06)
- Use Cases: [UC08](../use-cases/02-phong-dat-phong.md#uc08)

<a id="us14"></a>
### US14 – Đặt phòng hộ khách tại quầy

- **Ưu tiên:** Cao

**Là** lễ tân, **tôi muốn** xem toàn bộ đặt phòng và tạo đặt phòng cho khách đến trực tiếp, **để** phục vụ cả khách không dùng ứng dụng.

**Tiêu chí chấp nhận:**

- Lọc được đặt phòng theo ngày và trạng thái.
- Ghi nhận được tiền cọc bằng tiền mặt hoặc QR.

**Liên quan:**

- Requirements: [R07](../requirements/02-phong-dat-phong.md#r07), [R16](../requirements/04-thanh-toan.md#r16)
- Use Cases: [UC09](../use-cases/02-phong-dat-phong.md#uc09)

<a id="us15"></a>
### US15 – Đổi phòng hoặc đổi ngày

- **Ưu tiên:** Cao

**Là** lễ tân, **tôi muốn** đổi phòng hoặc đổi ngày cho một đặt phòng, **để** đáp ứng yêu cầu thay đổi của khách.

**Tiêu chí chấp nhận:**

- Chỉ đổi được sang phòng hoặc ngày còn trống.
- Khách nhận thông báo về thay đổi.

**Liên quan:**

- Requirements: [R07](../requirements/02-phong-dat-phong.md#r07)
- Use Cases: [UC09](../use-cases/02-phong-dat-phong.md#uc09)

<a id="us16"></a>
### US16 – Check-in cho khách

- **Ưu tiên:** Cao

**Là** lễ tân, **tôi muốn** tìm đặt phòng của khách và xác nhận nhận phòng, **để** giao phòng nhanh và mở hóa đơn phòng.

**Tiêu chí chấp nhận:**

- Chỉ check-in được khi phòng đã dọn và trống.
- Sau check-in, phòng chuyển sang "có khách", hóa đơn phòng được mở, khách đặt được dịch vụ.

**Liên quan:**

- Requirements: [R08](../requirements/02-phong-dat-phong.md#r08), [R17](../requirements/04-thanh-toan.md#r17)
- Use Cases: [UC10](../use-cases/02-phong-dat-phong.md#uc10)

<a id="us17"></a>
### US17 – Check-out cho khách

- **Ưu tiên:** Cao

**Là** lễ tân, **tôi muốn** chốt hóa đơn và hoàn tất trả phòng, **để** khách rời đi nhanh và phòng sớm được dọn.

**Tiêu chí chấp nhận:**

- Không check-out được khi hóa đơn chưa thanh toán đủ.
- Sau check-out, phòng chuyển "chờ dọn", buồng phòng nhận việc dọn phòng, khách được mời đánh giá.

**Liên quan:**

- Requirements: [R09](../requirements/02-phong-dat-phong.md#r09), [R18](../requirements/04-thanh-toan.md#r18), [R23](../requirements/05-yeu-cau-cong-viec.md#r23)
- Use Cases: [UC11](../use-cases/02-phong-dat-phong.md#uc11)
