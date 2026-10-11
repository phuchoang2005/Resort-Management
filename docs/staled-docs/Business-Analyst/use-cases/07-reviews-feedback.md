# 07 – Đánh giá & phản hồi

[← Danh sách use cases](README.md)

<a id="uc28"></a>
### UC28 – Đánh giá và xem đánh giá

![Use Case Diagram – UC28 – Đánh giá và xem đánh giá](../diagrams/use-case/UC28-review.svg)

- **Actor chính:** Khách hàng
- **Actor phụ:** Khách vãng lai (chỉ xem)
- **Ưu tiên:** Cao
- **Tiền điều kiện:** Để đánh giá: dịch vụ đã hoàn thành, hoặc kỳ lưu trú đã check-out.
- **Kết quả:** Đánh giá được lưu và hiển thị công khai.

**Luồng chính:**

1. Khách mở mục "Chờ đánh giá" (hoặc từ thông báo mời đánh giá).
2. Hệ thống liệt kê các dịch vụ đã hoàn thành, phòng và kỳ lưu trú đã kết thúc mà khách chưa đánh giá.
3. Khách chọn một mục, chấm sao, viết bình luận, đính kèm ảnh (tùy chọn) và gửi.
4. Hệ thống lưu đánh giá, cập nhật điểm trung bình.
5. Nếu đánh giá thấp, hệ thống báo cho quản lý liên quan.

**Luồng thay thế:**

- 1a. Khách hoặc khách vãng lai chỉ xem đánh giá: mở trang phòng / dịch vụ, xem điểm trung bình, các đánh giá công khai và phản hồi của resort.

**Liên quan:**

- Requirements: [R27](../requirements/07-reviews-feedback.md#r27), [R26](../requirements/06-messaging-notifications.md#r26)
- User Stories: [US46](../user-stories/07-reviews-feedback.md#us46), [US47](../user-stories/07-reviews-feedback.md#us47), [US48](../user-stories/07-reviews-feedback.md#us48)
- Sơ đồ: [AD11 – Đánh giá và phản hồi](../diagrams/activity/AD11-reviews-feedback.puml)

![Activity Diagram – AD11](../diagrams/activity/AD11-reviews-feedback.svg)

<a id="uc29"></a>
### UC29 – Quản lý phản hồi

![Use Case Diagram – UC29 – Quản lý phản hồi](../diagrams/use-case/UC29-manage-feedback.svg)

- **Actor chính:** Quản lý bộ phận, Quản lý tổng
- **Entity:** Đánh giá, Phản hồi đánh giá
- **Ưu tiên:** Cao
- **Tiền điều kiện:** Có đánh giá thuộc phạm vi quản lý.
- **Kết quả:** Đánh giá được phản hồi, hoặc bị ẩn nếu vi phạm.

**Thao tác theo entity:**

| Entity | Thêm | Xem | Sửa | Ẩn / hiện | Xóa |
|---|---|---|---|---|---|
| Đánh giá | Khách hàng ([UC28](#uc28)) | Mọi người dùng (đánh giá công khai); quản lý (tất cả trong phạm vi) | — | Quản lý tổng | Không ai |
| Phản hồi đánh giá | Quản lý bộ phận (dịch vụ bộ phận mình), Quản lý tổng (tất cả) | Mọi người dùng | Người đã viết | — | Người đã viết, Quản lý tổng |

#### S1 – Xem / lọc đánh giá

1. Quản lý mở danh sách đánh giá (quản lý bộ phận: dịch vụ của bộ phận mình; quản lý tổng: tất cả).
2. Quản lý lọc theo số sao, đối tượng (dịch vụ / phòng / tổng thể), thời gian, chưa phản hồi.

#### S2 – Thêm phản hồi

1. Quản lý chọn đánh giá và viết phản hồi.
2. Hệ thống hiển thị phản hồi dưới đánh giá và báo cho khách.

- 1a. Đánh giá đã có phản hồi: chuyển sang sửa phản hồi (S3).

#### S3 – Sửa phản hồi

1. Người đã viết phản hồi sửa nội dung.
2. Hệ thống lưu và ghi chú "đã chỉnh sửa".

#### S4 – Xóa phản hồi

1. Người đã viết hoặc Quản lý tổng xóa phản hồi.
2. Hệ thống gỡ phản hồi khỏi đánh giá.

#### S5 – Ẩn / hiện đánh giá

1. Quản lý tổng chọn đánh giá vi phạm (spam, ngôn từ xấu) và ẩn, kèm lý do.
2. Hệ thống không hiển thị công khai đánh giá đó, nhưng vẫn lưu và không tính vào điểm trung bình.
3. Quản lý tổng có thể hiện lại đánh giá đã ẩn.

**Liên quan:**

- Requirements: [R28](../requirements/07-reviews-feedback.md#r28)
- User Stories: [US49](../user-stories/07-reviews-feedback.md#us49), [US50](../user-stories/07-reviews-feedback.md#us50)
- Sơ đồ: [AD11 – Đánh giá và phản hồi](../diagrams/activity/AD11-reviews-feedback.puml)

![Activity Diagram – AD11](../diagrams/activity/AD11-reviews-feedback.svg)
