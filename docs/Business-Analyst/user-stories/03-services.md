# 03 – Dịch vụ & đặt dịch vụ

[← Danh sách user stories](README.md)

<a id="us18"></a>
### US18 – Quản lý dịch vụ của bộ phận

- **Ưu tiên:** Cao

**Là** quản lý bộ phận, **tôi muốn** thêm, sửa, tạm ngưng dịch vụ của bộ phận mình (giá, khung giờ, số chỗ), **để** khách luôn thấy thông tin đúng.

**Tiêu chí chấp nhận:**

- Quản lý bộ phận chỉ sửa được dịch vụ thuộc bộ phận mình.
- Dịch vụ tạm ngưng không đặt được nhưng các lượt đã đặt vẫn giữ nguyên.

**Liên quan:**

- Requirements: [R10](../requirements/03-services.md#r10)
- Use Cases: [UC12](../use-cases/03-services.md#uc12)

<a id="us19"></a>
### US19 – Đặt dịch vụ

- **Ưu tiên:** Cao

**Là** khách hàng đang lưu trú, **tôi muốn** chọn dịch vụ, thời gian, số lượng và đặt ngay trên điện thoại, **để** không phải gọi điện hay đến quầy.

**Tiêu chí chấp nhận:**

- Chỉ khách đã check-in mới đặt được.
- Không đặt được khung giờ đã hết chỗ.
- Đặt xong, chi phí hiện trong hóa đơn phòng và bộ phận nhận được yêu cầu.

**Liên quan:**

- Requirements: [R11](../requirements/03-services.md#r11), [R17](../requirements/04-payments.md#r17)
- Use Cases: [UC13](../use-cases/03-services.md#uc13)

<a id="us20"></a>
### US20 – Đặt dịch vụ hộ khách

- **Ưu tiên:** Cao

**Là** lễ tân, **tôi muốn** đặt dịch vụ thay cho khách, **để** hỗ trợ khách không dùng ứng dụng.

**Tiêu chí chấp nhận:**

- Dịch vụ được ghi vào hóa đơn phòng của đúng khách.

**Liên quan:**

- Requirements: [R11](../requirements/03-services.md#r11)
- Use Cases: [UC13](../use-cases/03-services.md#uc13)

<a id="us21"></a>
### US21 – Hủy dịch vụ đã đặt

- **Ưu tiên:** Cao

**Là** khách hàng, **tôi muốn** hủy dịch vụ khi kế hoạch thay đổi, **để** không bị tính tiền cho dịch vụ không dùng.

**Tiêu chí chấp nhận:**

- Chỉ hủy được khi dịch vụ chưa bắt đầu.
- Hủy xong, khoản phí biến mất khỏi hóa đơn phòng và bộ phận được báo.

**Liên quan:**

- Requirements: [R12](../requirements/03-services.md#r12), [R17](../requirements/04-payments.md#r17)
- Use Cases: [UC14](../use-cases/03-services.md#uc14)

<a id="us22"></a>
### US22 – Bộ phận hủy dịch vụ

- **Ưu tiên:** Cao

**Là** đầu mối bộ phận, **tôi muốn** hủy lượt dịch vụ không thể phục vụ (thời tiết, sự cố) kèm lý do, **để** khách được báo sớm.

**Tiêu chí chấp nhận:**

- Khách nhận thông báo kèm lý do; khoản phí được gỡ khỏi hóa đơn phòng.

**Liên quan:**

- Requirements: [R12](../requirements/03-services.md#r12)
- Use Cases: [UC14](../use-cases/03-services.md#uc14)

<a id="us23"></a>
### US23 – Xem bản đồ resort

- **Ưu tiên:** Cao

**Là** khách, **tôi muốn** xem bản đồ resort và chọn một địa điểm để xem dịch vụ tại đó, **để** dễ định hướng trong khu rộng.

**Tiêu chí chấp nhận:**

- Bản đồ hiển thị các khu chính và điểm đón xe.
- Chọn một địa điểm hiển thị tên, mô tả và dịch vụ tại đó.

**Liên quan:**

- Requirements: [R13](../requirements/03-services.md#r13)
- Use Cases: [UC15](../use-cases/03-services.md#uc15)

<a id="us24"></a>
### US24 – Gọi xe nội khu

- **Ưu tiên:** Cao

**Là** khách hàng đang lưu trú, **tôi muốn** chọn điểm đón, điểm đến và gọi xe, **để** di chuyển thuận tiện trong resort.

**Tiêu chí chấp nhận:**

- Điểm đón, điểm đến chọn từ danh sách các điểm của resort.
- Khách theo dõi được trạng thái: đã gửi, đã tiếp nhận, đang xử lý (xe đang đến), hoàn thành, đã hủy.
- Khách hủy được khi xe chưa đến.

**Liên quan:**

- Requirements: [R14](../requirements/03-services.md#r14)
- Use Cases: [UC16](../use-cases/03-services.md#uc16)

<a id="us25"></a>
### US25 – Theo dõi xe trên bản đồ

- **Ưu tiên:** Thấp

**Là** khách hàng, **tôi muốn** thấy vị trí xe đang đến trên bản đồ, **để** chủ động thời gian chờ.

**Tiêu chí chấp nhận:**

- Vị trí xe cập nhật liên tục trong lúc xe di chuyển.

**Liên quan:**

- Requirements: [R15](../requirements/03-services.md#r15)
- Use Cases: [UC16](../use-cases/03-services.md#uc16)

<a id="us26"></a>
### US26 – Tài xế tự nhận cuốc

- **Ưu tiên:** Thấp

**Là** tài xế (nhân viên đưa đón), **tôi muốn** tự nhận cuốc xe gần mình, **để** khách được đón nhanh hơn mà không cần chờ phân công.

**Tiêu chí chấp nhận:**

- Mỗi cuốc chỉ một tài xế nhận được.

**Liên quan:**

- Requirements: [R15](../requirements/03-services.md#r15)
- Use Cases: [UC16](../use-cases/03-services.md#uc16)
