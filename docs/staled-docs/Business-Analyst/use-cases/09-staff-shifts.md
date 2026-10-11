# 09 – Nhân sự & ca làm

[← Danh sách use cases](README.md)

<a id="uc36"></a>
### UC36 – Quản lý nhân viên

![Use Case Diagram – UC36 – Quản lý nhân viên](../diagrams/use-case/UC36-manage-employees.svg)

- **Actor chính:** Quản lý bộ phận
- **Actor phụ:** Quản lý tổng
- **Entity:** Hồ sơ nhân viên, Đầu mối bộ phận
- **Ưu tiên:** Cao
- **Tiền điều kiện:** Đã đăng nhập.
- **Kết quả:** Hồ sơ nhân viên và đầu mối bộ phận được cập nhật.

**Thao tác theo entity:**

| Entity | Thêm | Xem | Sửa | Ngưng | Xóa |
|---|---|---|---|---|---|
| Hồ sơ nhân viên | Admin, kèm tài khoản ([UC05](01-accounts-permissions.md#uc05)) | Quản lý bộ phận (bộ phận mình), Quản lý tổng (tất cả), nhân viên (của mình) | Quản lý bộ phận (bộ phận mình) | Quản lý bộ phận (trạng thái "đã nghỉ việc") | Admin ([UC05](01-accounts-permissions.md#uc05)) |
| Đầu mối bộ phận | Quản lý bộ phận (chỉ định) | Mọi tài khoản nội bộ | Quản lý bộ phận (đổi người) | — | — |

#### S1 – Xem / tìm nhân viên

1. Quản lý bộ phận mở danh sách nhân viên bộ phận; Quản lý tổng xem toàn resort, lọc theo bộ phận.
2. Hệ thống hiển thị thông tin, trạng thái làm việc và khối lượng công việc (đang xử lý, đã hoàn thành) của từng người.

#### S2 – Sửa hồ sơ nhân viên

1. Quản lý bộ phận sửa chức danh, thông tin liên hệ, trạng thái làm việc (đang làm / tạm nghỉ / đã nghỉ việc).
2. Hệ thống lưu thay đổi.

- 1a. Chuyển sang "tạm nghỉ" hoặc "đã nghỉ việc": nhân viên không được xếp ca, giao việc mới; hệ thống liệt kê công việc đang dở để giao lại.
- 1b. Chuyển sang "đã nghỉ việc": hệ thống báo Admin khóa tài khoản.

#### S3 – Chỉ định / đổi đầu mối bộ phận

1. Quản lý bộ phận chọn một nhân viên đang làm và chỉ định làm đầu mối.
2. Hệ thống chuyển quyền đầu mối từ người cũ sang người mới; yêu cầu và hội thoại đang mở chuyển cho người mới.

**Liên quan:**

- Requirements: [R34](../requirements/09-staff-shifts.md#r34), [R03](../requirements/01-accounts-permissions.md#r03)
- User Stories: [US60](../user-stories/09-staff-shifts.md#us60), [US61](../user-stories/09-staff-shifts.md#us61), [US62](../user-stories/09-staff-shifts.md#us62)
- Sơ đồ: [AD13 – Nhân sự và ca làm](../diagrams/activity/AD13-staff-shifts.puml)

![Activity Diagram – AD13](../diagrams/activity/AD13-staff-shifts.svg)

<a id="uc37"></a>
### UC37 – Xếp ca

![Use Case Diagram – UC37 – Xếp ca](../diagrams/use-case/UC37-schedule-shifts.svg)

- **Actor chính:** Quản lý bộ phận
- **Entity:** Khung ca, Phân công ca
- **Ưu tiên:** Cao
- **Tiền điều kiện:** Bộ phận có nhân viên đang làm.
- **Kết quả:** Lịch ca của bộ phận được cập nhật, nhân viên liên quan được thông báo.

**Thao tác theo entity:**

| Entity | Thêm | Xem | Sửa | Xóa |
|---|---|---|---|---|
| Khung ca (ví dụ: Sáng 6h–14h) | Quản lý bộ phận | Quản lý bộ phận, nhân viên bộ phận | Quản lý bộ phận | Quản lý bộ phận |
| Phân công ca (nhân viên + ngày + khung ca) | Quản lý bộ phận | Quản lý bộ phận; nhân viên (của mình, [UC38](#uc38)) | Quản lý bộ phận | Quản lý bộ phận |

#### S1 – Thêm / sửa / xóa khung ca

1. Quản lý bộ phận thêm khung ca (tên, giờ bắt đầu, giờ kết thúc) hoặc sửa khung ca có sẵn.
2. Hệ thống lưu; sửa giờ không ảnh hưởng các ca đã diễn ra.

- 1a. Xóa khung ca: chỉ khi chưa có phân công nào dùng khung ca đó.

#### S2 – Xếp lịch tuần

1. Quản lý bộ phận chọn tuần, gán nhân viên vào từng khung ca theo ngày.
2. Hệ thống kiểm tra không trùng giờ cho cùng một người và nhân viên đang ở trạng thái "đang làm".
3. Quản lý lưu lịch; hệ thống thông báo cho nhân viên có ca mới.

- 2a. Trùng giờ hoặc nhân viên không khả dụng: hệ thống báo lỗi, chỉ ra chỗ sai.

#### S3 – Xem lịch ca bộ phận

1. Quản lý bộ phận xem lịch theo tuần, lọc theo nhân viên hoặc khung ca.

#### S4 – Sửa phân công

1. Quản lý bộ phận đổi người hoặc đổi khung ca của một phân công.
2. Hệ thống kiểm tra như S2 và thông báo cho những người liên quan.

- 1a. Ca đã diễn ra: không sửa được.

#### S5 – Xóa phân công

1. Quản lý bộ phận xóa một phân công.
2. Hệ thống thông báo cho nhân viên bị bỏ ca.

- 1a. Ca đã diễn ra: không xóa được.

**Liên quan:**

- Requirements: [R35](../requirements/09-staff-shifts.md#r35)
- User Stories: [US63](../user-stories/09-staff-shifts.md#us63)
- Sơ đồ: [AD13 – Nhân sự và ca làm](../diagrams/activity/AD13-staff-shifts.puml)

![Activity Diagram – AD13](../diagrams/activity/AD13-staff-shifts.svg)

<a id="uc38"></a>
### UC38 – Xem lịch ca

![Use Case Diagram – UC38 – Xem lịch ca](../diagrams/use-case/UC38-view-shift-schedule.svg)

- **Actor chính:** Nhân viên
- **Ưu tiên:** Cao
- **Tiền điều kiện:** Đã đăng nhập tài khoản nội bộ.
- **Kết quả:** Nhân viên biết lịch ca của mình.

**Luồng chính:**

1. Nhân viên mở mục "Lịch ca".
2. Hệ thống hiển thị ca của tuần hiện tại và tuần kế tiếp.

**Liên quan:**

- Requirements: [R35](../requirements/09-staff-shifts.md#r35)
- User Stories: [US64](../user-stories/09-staff-shifts.md#us64)

<a id="uc39"></a>
### UC39 – Đổi ca và xin nghỉ

![Use Case Diagram – UC39 – Đổi ca và xin nghỉ](../diagrams/use-case/UC39-shift-swap-leave-request.svg)

- **Actor chính:** Nhân viên
- **Actor phụ:** Quản lý bộ phận
- **Ưu tiên:** Thấp
- **Tiền điều kiện:** Nhân viên có ca trong lịch.
- **Kết quả:** Lịch ca được cập nhật nếu được duyệt.

**Luồng chính:**

1. Nhân viên gửi đề nghị đổi ca (chọn đồng nghiệp) hoặc xin nghỉ.
2. Nếu đổi ca: đồng nghiệp đồng ý.
3. Quản lý bộ phận duyệt.
4. Hệ thống cập nhật lịch ca và thông báo cho người liên quan.

**Luồng thay thế:**

- 2a. Đồng nghiệp từ chối: đề nghị kết thúc.
- 3a. Quản lý từ chối: lịch ca giữ nguyên, nhân viên được báo.

**Liên quan:**

- Requirements: [R36](../requirements/09-staff-shifts.md#r36)
- User Stories: [US65](../user-stories/09-staff-shifts.md#us65), [US66](../user-stories/09-staff-shifts.md#us66)
