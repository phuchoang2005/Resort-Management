# 03 – Dịch vụ & đặt dịch vụ

[← Danh sách use cases](README.md)

<a id="uc12"></a>
### UC12 – Quản lý danh mục dịch vụ

![Use Case Diagram – UC12 – Quản lý danh mục dịch vụ](../diagrams/use-case/UC12-manage-services.svg)

- **Actor chính:** Quản lý bộ phận
- **Actor phụ:** Quản lý tổng
- **Entity:** Dịch vụ
- **Ưu tiên:** Cao
- **Tiền điều kiện:** Đã đăng nhập.
- **Kết quả:** Danh mục dịch vụ của bộ phận được cập nhật.

**Thao tác theo entity:**

| Entity | Thêm | Xem | Sửa | Ngưng | Xóa |
|---|---|---|---|---|---|
| Dịch vụ | Quản lý bộ phận (bộ phận mình) | Mọi người dùng | Quản lý bộ phận (bộ phận mình) | Quản lý bộ phận (bộ phận mình) | Quản lý bộ phận (bộ phận mình) |

#### S1 – Thêm dịch vụ

1. Quản lý bộ phận nhập tên, mô tả, ảnh, giá, khung giờ phục vụ, số chỗ tối đa mỗi khung giờ.
2. Hệ thống gắn dịch vụ với bộ phận của người tạo và lưu ở trạng thái "đang mở".

#### S2 – Xem / tìm dịch vụ

1. Quản lý bộ phận xem dịch vụ của bộ phận mình; Quản lý tổng xem dịch vụ của mọi bộ phận.
2. Lọc theo trạng thái (đang mở / tạm ngưng), xem số lượt đặt của từng dịch vụ.

#### S3 – Sửa dịch vụ

1. Quản lý bộ phận sửa thông tin, giá, khung giờ hoặc số chỗ.
2. Hệ thống lưu; giá mới chỉ áp dụng cho lượt đặt mới.

- 1a. Giảm số chỗ thấp hơn số lượt đã đặt của một khung giờ: hệ thống từ chối.

#### S4 – Tạm ngưng / mở lại dịch vụ

1. Quản lý bộ phận tạm ngưng (hoặc mở lại) dịch vụ.
2. Tạm ngưng: không nhận đặt mới; các lượt đã đặt vẫn giữ nguyên.

#### S5 – Xóa dịch vụ

1. Quản lý bộ phận chọn dịch vụ và xóa.
2. Hệ thống chỉ cho phép khi dịch vụ chưa từng có lượt đặt.

- 2a. Đã có lượt đặt: hệ thống từ chối và gợi ý tạm ngưng (S4).

**Liên quan:**

- Requirements: [R10](../requirements/03-services.md#r10)
- User Stories: [US18](../user-stories/03-services.md#us18)

<a id="uc13"></a>
### UC13 – Đặt dịch vụ

![Use Case Diagram – UC13 – Đặt dịch vụ](../diagrams/use-case/UC13-book-service.svg)

- **Actor chính:** Khách hàng
- **Actor phụ:** Lễ tân
- **Ưu tiên:** Cao
- **Tiền điều kiện:** Khách đang lưu trú (đã check-in).
- **Kết quả:** Lượt dịch vụ được ghi nhận, chi phí vào hóa đơn phòng, bộ phận nhận yêu cầu.

**Luồng chính:**

1. Khách duyệt dịch vụ theo bộ phận và chọn một dịch vụ.
2. Khách chọn thời gian, số lượng, ghi chú.
3. Hệ thống kiểm tra còn chỗ trong khung giờ.
4. Khách xác nhận đặt.
5. Hệ thống ghi chi phí vào hóa đơn phòng.
6. Hệ thống tạo yêu cầu gửi đến đầu mối bộ phận ([UC22](05-requests-tasks.md#uc22)).
7. Khách theo dõi trạng thái lượt dịch vụ ([UC21](05-requests-tasks.md#uc21)).

**Luồng thay thế:**

- 1a. Lễ tân đặt hộ khách: lễ tân chọn khách đang lưu trú rồi thực hiện từ bước 1.
- 3a. Hết chỗ: hệ thống gợi ý khung giờ khác.
- 3b. Khách chưa check-in: hệ thống không cho đặt và giải thích lý do.

**Liên quan:**

- Requirements: [R11](../requirements/03-services.md#r11), [R17](../requirements/04-payments.md#r17), [R20](../requirements/05-requests-tasks.md#r20)
- User Stories: [US19](../user-stories/03-services.md#us19), [US20](../user-stories/03-services.md#us20)
- Sơ đồ: [AD05](../diagrams/activity/AD05-service-booking.puml)

![Activity Diagram – AD05](../diagrams/activity/AD05-service-booking.svg)

<a id="uc14"></a>
### UC14 – Hủy dịch vụ

![Use Case Diagram – UC14 – Hủy dịch vụ](../diagrams/use-case/UC14-cancel-service.svg)

- **Actor chính:** Khách hàng, Đầu mối bộ phận
- **Ưu tiên:** Cao
- **Tiền điều kiện:** Lượt dịch vụ chưa bắt đầu thực hiện.
- **Kết quả:** Lượt dịch vụ bị hủy, khoản phí được gỡ khỏi hóa đơn phòng.

**Luồng chính:**

1. Khách chọn lượt dịch vụ đã đặt và bấm hủy.
2. Hệ thống kiểm tra dịch vụ chưa bắt đầu.
3. Hệ thống hủy lượt dịch vụ, gỡ khoản phí khỏi hóa đơn phòng, hủy công việc liên quan.
4. Hệ thống báo cho bộ phận.

**Luồng thay thế:**

- 1a. Đầu mối bộ phận hủy (thời tiết, sự cố): đầu mối nhập lý do; hệ thống thực hiện bước 3 và báo cho khách kèm lý do.
- 2a. Dịch vụ đã bắt đầu hoặc hoàn thành: hệ thống từ chối hủy.

**Liên quan:**

- Requirements: [R12](../requirements/03-services.md#r12), [R17](../requirements/04-payments.md#r17)
- User Stories: [US21](../user-stories/03-services.md#us21), [US22](../user-stories/03-services.md#us22)
- Sơ đồ: [AD05](../diagrams/activity/AD05-service-booking.puml)

![Activity Diagram – AD05](../diagrams/activity/AD05-service-booking.svg)

<a id="uc15"></a>
### UC15 – Xem bản đồ resort

![Use Case Diagram – UC15 – Xem bản đồ resort](../diagrams/use-case/UC15-view-map.svg)

- **Actor chính:** Khách vãng lai, Khách hàng
- **Ưu tiên:** Cao
- **Tiền điều kiện:** Không có.
- **Kết quả:** Khách xem được bản đồ và thông tin địa điểm.

**Luồng chính:**

1. Khách mở bản đồ resort.
2. Hệ thống hiển thị bản đồ tĩnh với các khu và địa điểm chính.
3. Khách chọn một địa điểm.
4. Hệ thống hiển thị tên, mô tả, dịch vụ tại địa điểm đó; khách có thể chuyển sang đặt dịch vụ hoặc gọi xe đến đó.

**Liên quan:**

- Requirements: [R13](../requirements/03-services.md#r13)
- User Stories: [US23](../user-stories/03-services.md#us23)

<a id="uc16"></a>
### UC16 – Gọi xe nội khu

![Use Case Diagram – UC16 – Gọi xe nội khu](../diagrams/use-case/UC16-request-internal-shuttle.svg)

- **Actor chính:** Khách hàng
- **Actor phụ:** Đầu mối bộ phận (đưa đón), Nhân viên bộ phận (tài xế)
- **Ưu tiên:** Cao (theo dõi xe trên bản đồ, tài xế tự nhận cuốc: Thấp)
- **Tiền điều kiện:** Khách đang lưu trú.
- **Kết quả:** Khách được đưa đến điểm mong muốn.

**Luồng chính:**

1. Khách chọn điểm đón, điểm đến, số người và gửi yêu cầu gọi xe.
2. Hệ thống gửi yêu cầu đến đầu mối bộ phận đưa đón.
3. Đầu mối phân công tài xế đang trong ca.
4. Tài xế cập nhật "đang xử lý" (xe đang đến), rồi "hoàn thành" khi trả khách.
5. Khách nhận thông báo theo từng trạng thái.

**Luồng thay thế:**

- 1a. Khách hủy khi xe chưa đến: hệ thống hủy yêu cầu và báo tài xế.
- 3a. (Thấp) Tài xế tự nhận cuốc thay vì chờ phân công.
- 4a. (Thấp) Khách theo dõi vị trí xe trên bản đồ động.

**Liên quan:**

- Requirements: [R14](../requirements/03-services.md#r14), [R15](../requirements/03-services.md#r15)
- User Stories: [US24](../user-stories/03-services.md#us24), [US25](../user-stories/03-services.md#us25), [US26](../user-stories/03-services.md#us26)
- Sơ đồ: [AD07](../diagrams/activity/AD07-internal-shuttle-request.puml)

![Activity Diagram – AD07](../diagrams/activity/AD07-internal-shuttle-request.svg)
