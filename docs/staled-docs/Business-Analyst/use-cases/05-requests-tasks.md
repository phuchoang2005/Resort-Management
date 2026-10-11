# 05 – Yêu cầu & công việc

[← Danh sách use cases](README.md)

> Bốn use case dưới đây nối tiếp nhau thành trục chính của hệ thống: khách gửi → đầu mối phân công → nhân viên xử lý → phối hợp liên bộ phận khi cần.

<a id="uc21"></a>
### UC21 – Gửi và theo dõi yêu cầu

![Use Case Diagram – UC21 – Gửi và theo dõi yêu cầu](../diagrams/use-case/UC21-submit-track-request.svg)

- **Actor chính:** Khách hàng
- **Ưu tiên:** Cao
- **Tiền điều kiện:** Khách đang lưu trú.
- **Kết quả:** Yêu cầu được ghi nhận và chuyển đến đúng bộ phận; khách theo dõi được tiến độ.

**Luồng chính:**

1. Khách chọn loại yêu cầu (dọn phòng, thêm đồ dùng, sửa chữa, báo sự cố…).
2. Khách nhập ghi chú, đính kèm ảnh (nếu cần) và gửi.
3. Hệ thống xác định bộ phận phụ trách và gửi đến đầu mối bộ phận.
4. Khách xem trạng thái yêu cầu và nhận thông báo mỗi khi trạng thái thay đổi.

**Luồng thay thế:**

- 1a. Khách chọn "Khác": yêu cầu được gửi đến lễ tân để chuyển đúng bộ phận.
- 4a. Khách hủy yêu cầu chưa được tiếp nhận.

**Liên quan:**

- Requirements: [R20](../requirements/05-requests-tasks.md#r20), [R26](../requirements/06-messaging-notifications.md#r26)
- User Stories: [US33](../user-stories/05-requests-tasks.md#us33), [US34](../user-stories/05-requests-tasks.md#us34)
- Sơ đồ: [AD06](../diagrams/activity/AD06-request-lifecycle.puml)

![Activity Diagram – AD06](../diagrams/activity/AD06-request-lifecycle.svg)

<a id="uc22"></a>
### UC22 – Tiếp nhận và phân công yêu cầu

![Use Case Diagram – UC22 – Tiếp nhận và phân công yêu cầu](../diagrams/use-case/UC22-receive-assign-request.svg)

- **Actor chính:** Đầu mối bộ phận
- **Actor phụ:** Lễ tân, Quản lý bộ phận
- **Ưu tiên:** Cao
- **Tiền điều kiện:** Có yêu cầu mới gửi đến bộ phận.
- **Kết quả:** Yêu cầu được giao thành công việc cho nhân viên.

**Luồng chính:**

1. Đầu mối nhận thông báo có yêu cầu mới.
2. Đầu mối xem chi tiết và tiếp nhận yêu cầu.
3. Đầu mối đặt mức gấp.
4. Hệ thống hiển thị nhân viên đang trong ca của bộ phận.
5. Đầu mối chọn nhân viên và giao việc.
6. Hệ thống tạo công việc, báo cho nhân viên và cập nhật trạng thái "đã tiếp nhận" cho khách.

**Luồng thay thế:**

- 2a. Yêu cầu không thuộc bộ phận: đầu mối (hoặc lễ tân) chuyển sang bộ phận đúng; hệ thống báo đầu mối mới.
- 4a. Không có nhân viên trong ca: đầu mối tự xử lý hoặc báo quản lý bộ phận.

**Liên quan:**

- Requirements: [R21](../requirements/05-requests-tasks.md#r21), [R35](../requirements/09-staff-shifts.md#r35)
- User Stories: [US35](../user-stories/05-requests-tasks.md#us35), [US36](../user-stories/05-requests-tasks.md#us36), [US37](../user-stories/05-requests-tasks.md#us37)
- Sơ đồ: [AD06](../diagrams/activity/AD06-request-lifecycle.puml)

![Activity Diagram – AD06](../diagrams/activity/AD06-request-lifecycle.svg)

<a id="uc23"></a>
### UC23 – Xử lý công việc

![Use Case Diagram – UC23 – Xử lý công việc](../diagrams/use-case/UC23-process-tasks.svg)

- **Actor chính:** Nhân viên bộ phận
- **Ưu tiên:** Cao
- **Tiền điều kiện:** Nhân viên được giao công việc.
- **Kết quả:** Công việc hoàn thành, khách và đầu mối được báo.

**Luồng chính:**

1. Nhân viên nhận thông báo, mở công việc.
2. Nhân viên bắt đầu làm và cập nhật "đang xử lý".
3. Nhân viên hoàn tất và cập nhật "hoàn thành".
4. Hệ thống báo cho khách và đầu mối.
5. Nếu công việc thuộc một lượt dịch vụ, hệ thống mở quyền đánh giá dịch vụ cho khách.

**Luồng thay thế:**

- 2a. Phát hiện vấn đề ngoài chuyên môn: nhân viên gửi yêu cầu sang bộ phận khác ([UC24](#uc24)).
- 3a. Không thực hiện được: nhân viên nhập lý do; công việc quay về đầu mối để phân công lại.

**Liên quan:**

- Requirements: [R22](../requirements/05-requests-tasks.md#r22), [R27](../requirements/07-reviews-feedback.md#r27)
- User Stories: [US38](../user-stories/05-requests-tasks.md#us38), [US39](../user-stories/05-requests-tasks.md#us39)
- Sơ đồ: [AD06](../diagrams/activity/AD06-request-lifecycle.puml)

![Activity Diagram – AD06](../diagrams/activity/AD06-request-lifecycle.svg)

<a id="uc24"></a>
### UC24 – Gửi yêu cầu liên bộ phận

![Use Case Diagram – UC24 – Gửi yêu cầu liên bộ phận](../diagrams/use-case/UC24-interdepartmental-request.svg)

- **Actor chính:** Nhân viên bộ phận
- **Actor phụ:** Đầu mối bộ phận nhận
- **Ưu tiên:** Cao
- **Tiền điều kiện:** Phát sinh việc cần bộ phận khác xử lý.
- **Kết quả:** Bộ phận kia nhận yêu cầu qua luồng tiếp nhận thông thường.

**Luồng chính:**

1. Nhân viên chọn bộ phận nhận, mô tả vấn đề, gắn phòng hoặc yêu cầu gốc.
2. Hệ thống tạo yêu cầu và gửi đến đầu mối bộ phận nhận.
3. Bộ phận nhận xử lý theo [UC22](#uc22) và [UC23](#uc23).
4. Người gửi theo dõi được trạng thái yêu cầu.

**Luồng thay thế:**

- 1a. Yêu cầu do hệ thống tự tạo: khi khách check-out, hệ thống tạo việc dọn phòng gửi bộ phận buồng phòng; dọn xong phòng chuyển sang "trống".

**Liên quan:**

- Requirements: [R23](../requirements/05-requests-tasks.md#r23), [R05](../requirements/02-rooms-booking.md#r05)
- User Stories: [US40](../user-stories/05-requests-tasks.md#us40), [US41](../user-stories/05-requests-tasks.md#us41)
- Sơ đồ: [AD06](../diagrams/activity/AD06-request-lifecycle.puml)

![Activity Diagram – AD06](../diagrams/activity/AD06-request-lifecycle.svg)
