# 05 – Yêu cầu & công việc

[← Danh sách user stories](README.md)

<a id="us33"></a>
### US33 – Gửi yêu cầu

- **Ưu tiên:** Cao

**Là** khách hàng đang lưu trú, **tôi muốn** gửi yêu cầu như dọn phòng, thêm khăn, báo sự cố kèm ghi chú hoặc ảnh, **để** được hỗ trợ mà không phải gọi điện.

**Tiêu chí chấp nhận:**

- Khách chọn loại yêu cầu; hệ thống chuyển đến đúng bộ phận (hoặc lễ tân nếu không rõ).
- Đầu mối bộ phận nhận thông báo ngay.

**Liên quan:**

- Requirements: [R20](../requirements/05-yeu-cau-cong-viec.md#r20)
- Use Cases: [UC21](../use-cases/05-yeu-cau-cong-viec.md#uc21)

<a id="us34"></a>
### US34 – Theo dõi yêu cầu

- **Ưu tiên:** Cao

**Là** khách hàng, **tôi muốn** xem trạng thái các yêu cầu đã gửi, **để** biết khi nào được xử lý.

**Tiêu chí chấp nhận:**

- Trạng thái: đã gửi, đã tiếp nhận, đang xử lý, hoàn thành, đã hủy.
- Mỗi lần đổi trạng thái, khách nhận thông báo.
- Khách hủy được yêu cầu chưa được tiếp nhận.

**Liên quan:**

- Requirements: [R20](../requirements/05-yeu-cau-cong-viec.md#r20), [R26](../requirements/06-nhan-tin-thong-bao.md#r26)
- Use Cases: [UC21](../use-cases/05-yeu-cau-cong-viec.md#uc21)

<a id="us35"></a>
### US35 – Tiếp nhận và phân công

- **Ưu tiên:** Cao

**Là** đầu mối bộ phận, **tôi muốn** tiếp nhận yêu cầu mới, đặt mức gấp và giao cho nhân viên đang trong ca, **để** yêu cầu được xử lý đúng người, đúng lúc.

**Tiêu chí chấp nhận:**

- Danh sách yêu cầu mới sắp xếp theo mức gấp và thời gian gửi.
- Chỉ giao được cho nhân viên đang trong ca của bộ phận.

**Liên quan:**

- Requirements: [R21](../requirements/05-yeu-cau-cong-viec.md#r21), [R35](../requirements/09-nhan-su-ca-lam.md#r35)
- Use Cases: [UC22](../use-cases/05-yeu-cau-cong-viec.md#uc22)

<a id="us36"></a>
### US36 – Chuyển yêu cầu sang bộ phận khác

- **Ưu tiên:** Cao

**Là** đầu mối bộ phận hoặc lễ tân, **tôi muốn** chuyển yêu cầu gửi nhầm sang đúng bộ phận, **để** khách không phải gửi lại.

**Tiêu chí chấp nhận:**

- Yêu cầu giữ nguyên lịch sử khi chuyển; đầu mối bộ phận mới nhận thông báo.

**Liên quan:**

- Requirements: [R21](../requirements/05-yeu-cau-cong-viec.md#r21)
- Use Cases: [UC22](../use-cases/05-yeu-cau-cong-viec.md#uc22)

<a id="us37"></a>
### US37 – Theo dõi yêu cầu của bộ phận

- **Ưu tiên:** Cao

**Là** quản lý bộ phận, **tôi muốn** xem toàn bộ yêu cầu của bộ phận và các yêu cầu quá hạn, **để** can thiệp kịp thời.

**Tiêu chí chấp nhận:**

- Lọc được theo trạng thái, nhân viên, thời gian; yêu cầu quá hạn được làm nổi bật.

**Liên quan:**

- Requirements: [R21](../requirements/05-yeu-cau-cong-viec.md#r21)
- Use Cases: [UC22](../use-cases/05-yeu-cau-cong-viec.md#uc22)

<a id="us38"></a>
### US38 – Xử lý công việc được giao

- **Ưu tiên:** Cao

**Là** nhân viên bộ phận, **tôi muốn** xem công việc được giao và cập nhật trạng thái (đang xử lý, hoàn thành), **để** khách và đầu mối biết tiến độ.

**Tiêu chí chấp nhận:**

- Nhân viên nhận thông báo khi có việc mới.
- Đổi trạng thái được phản ánh ngay cho khách và đầu mối.
- Công việc của một dịch vụ hoàn thành thì khách được phép đánh giá dịch vụ đó.

**Liên quan:**

- Requirements: [R22](../requirements/05-yeu-cau-cong-viec.md#r22), [R27](../requirements/07-danh-gia-phan-hoi.md#r27)
- Use Cases: [UC23](../use-cases/05-yeu-cau-cong-viec.md#uc23)

<a id="us39"></a>
### US39 – Báo không thực hiện được

- **Ưu tiên:** Cao

**Là** nhân viên bộ phận, **tôi muốn** báo không thực hiện được công việc kèm lý do, **để** đầu mối giao lại hoặc xử lý cách khác.

**Tiêu chí chấp nhận:**

- Bắt buộc nhập lý do; công việc quay về đầu mối để phân công lại.

**Liên quan:**

- Requirements: [R22](../requirements/05-yeu-cau-cong-viec.md#r22)
- Use Cases: [UC23](../use-cases/05-yeu-cau-cong-viec.md#uc23)

<a id="us40"></a>
### US40 – Gửi yêu cầu sang bộ phận khác

- **Ưu tiên:** Cao

**Là** nhân viên bộ phận, **tôi muốn** tạo yêu cầu gửi bộ phận khác khi phát hiện vấn đề ngoài chuyên môn, **để** vấn đề được xử lý mà không thất lạc thông tin.

**Tiêu chí chấp nhận:**

- Yêu cầu mới gắn với phòng hoặc yêu cầu gốc (nếu có) và đi vào luồng tiếp nhận của bộ phận kia.

**Liên quan:**

- Requirements: [R23](../requirements/05-yeu-cau-cong-viec.md#r23)
- Use Cases: [UC24](../use-cases/05-yeu-cau-cong-viec.md#uc24)

<a id="us41"></a>
### US41 – Nhận việc dọn phòng tự động

- **Ưu tiên:** Cao

**Là** đầu mối buồng phòng, **tôi muốn** tự động nhận việc dọn phòng ngay khi khách check-out, **để** phòng sớm sẵn sàng cho khách mới.

**Tiêu chí chấp nhận:**

- Mỗi lần check-out tạo đúng một việc dọn phòng.
- Dọn xong, phòng chuyển sang "trống".

**Liên quan:**

- Requirements: [R23](../requirements/05-yeu-cau-cong-viec.md#r23), [R05](../requirements/02-phong-dat-phong.md#r05)
- Use Cases: [UC24](../use-cases/05-yeu-cau-cong-viec.md#uc24)
