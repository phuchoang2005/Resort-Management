# 01 – Tài khoản & phân quyền

[← Danh sách use cases](README.md)

<a id="uc01"></a>
### UC01 – Xem thông tin resort

![Use Case Diagram – UC01 – Xem thông tin resort](../diagrams/use-case/UC01-view-resort-information.svg)

- **Actor chính:** Khách vãng lai
- **Ưu tiên:** Cao
- **Tiền điều kiện:** Không có.
- **Kết quả:** Khách xem được thông tin resort; nếu muốn đặt thì được chuyển sang đăng ký / đăng nhập.

**Luồng chính:**

1. Khách mở ứng dụng khi chưa đăng nhập.
2. Hệ thống hiển thị trang giới thiệu resort, loại phòng, dịch vụ, khuyến mãi và bản đồ.
3. Khách chọn một mục để xem chi tiết (mô tả, ảnh, giá, đánh giá).
4. Khách bấm đặt phòng hoặc đặt dịch vụ.
5. Hệ thống yêu cầu đăng nhập hoặc đăng ký ([UC02](#uc02), [UC03](#uc03)).

**Liên quan:**

- Requirements: [R01](../requirements/01-accounts-permissions.md#r01)
- User Stories: [US01](../user-stories/01-accounts-permissions.md#us01)

<a id="uc02"></a>
### UC02 – Đăng ký tài khoản

![Use Case Diagram – UC02 – Đăng ký tài khoản](../diagrams/use-case/UC02-register-account.svg)

- **Actor chính:** Khách vãng lai
- **Ưu tiên:** Cao
- **Tiền điều kiện:** Chưa có tài khoản.
- **Kết quả:** Tài khoản khách hàng được tạo và đăng nhập.

**Luồng chính:**

1. Khách chọn "Đăng ký".
2. Khách nhập họ tên, email hoặc số điện thoại, mật khẩu.
3. Hệ thống kiểm tra thông tin hợp lệ và chưa tồn tại.
4. Hệ thống tạo tài khoản và đăng nhập cho khách.

**Luồng thay thế:**

- 3a. Email hoặc số điện thoại đã tồn tại: hệ thống báo lỗi, gợi ý đăng nhập.

**Liên quan:**

- Requirements: [R02](../requirements/01-accounts-permissions.md#r02)
- User Stories: [US02](../user-stories/01-accounts-permissions.md#us02)

<a id="uc03"></a>
### UC03 – Đăng nhập

![Use Case Diagram – UC03 – Đăng nhập](../diagrams/use-case/UC03-login.svg)

- **Actor chính:** Mọi người dùng có tài khoản
- **Ưu tiên:** Cao
- **Tiền điều kiện:** Đã có tài khoản.
- **Kết quả:** Người dùng vào màn hình chính đúng vai trò.

**Luồng chính:**

1. Người dùng nhập thông tin đăng nhập.
2. Hệ thống xác thực và xác định vai trò, bộ phận.
3. Hệ thống hiển thị màn hình chính theo vai trò (khách, lễ tân, nhân viên, quản lý, admin).

**Luồng thay thế:**

- 2a. Sai thông tin: hệ thống báo lỗi, cho nhập lại.
- 2b. Tài khoản bị khóa: hệ thống từ chối và thông báo liên hệ quản trị.

**Liên quan:**

- Requirements: [R02](../requirements/01-accounts-permissions.md#r02), [R03](../requirements/01-accounts-permissions.md#r03)
- User Stories: [US03](../user-stories/01-accounts-permissions.md#us03)
- Sơ đồ: [AD09 – Đăng nhập và phân quyền](../diagrams/activity/AD09-login-authorization.puml)

![Activity Diagram – AD09](../diagrams/activity/AD09-login-authorization.svg)

<a id="uc04"></a>
### UC04 – Quản lý hồ sơ cá nhân

![Use Case Diagram – UC04 – Quản lý hồ sơ cá nhân](../diagrams/use-case/UC04-manage-personal-profile.svg)

- **Actor chính:** Khách hàng
- **Ưu tiên:** Cao
- **Tiền điều kiện:** Đã đăng nhập.
- **Kết quả:** Thông tin cá nhân được cập nhật; khách xem được lịch sử lưu trú.

**Luồng chính:**

1. Khách mở mục "Tài khoản".
2. Hệ thống hiển thị hồ sơ, điểm tích lũy và lịch sử lưu trú.
3. Khách sửa thông tin hoặc đổi mật khẩu và lưu.
4. Hệ thống cập nhật và xác nhận.

**Luồng thay thế:**

- 3a. Đổi mật khẩu nhưng nhập sai mật khẩu cũ: hệ thống từ chối.

**Liên quan:**

- Requirements: [R02](../requirements/01-accounts-permissions.md#r02)
- User Stories: [US04](../user-stories/01-accounts-permissions.md#us04), [US05](../user-stories/01-accounts-permissions.md#us05)

<a id="uc05"></a>
### UC05 – Quản lý tài khoản nội bộ và bộ phận

![Use Case Diagram – UC05 – Quản lý tài khoản nội bộ và bộ phận](../diagrams/use-case/UC05-manage-internal-accounts.svg)

- **Actor chính:** Admin
- **Entity:** Tài khoản nội bộ, Bộ phận
- **Ưu tiên:** Cao
- **Tiền điều kiện:** Admin đã đăng nhập.
- **Kết quả:** Tài khoản nội bộ và danh sách bộ phận được cập nhật.

**Thao tác theo entity:**

| Entity | Thêm | Xem | Sửa | Ngưng / Khóa | Xóa |
|---|---|---|---|---|---|
| Tài khoản nội bộ | Admin | Admin | Admin | Admin (khóa, mở khóa) | Admin |
| Bộ phận | Admin | Admin, mọi tài khoản nội bộ | Admin | Admin | Admin |

#### S1 – Thêm tài khoản nội bộ

1. Admin chọn "Thêm tài khoản".
2. Admin nhập họ tên, email hoặc số điện thoại, chọn vai trò và bộ phận.
3. Hệ thống kiểm tra email / số điện thoại chưa tồn tại.
4. Hệ thống tạo tài khoản và cấp mật khẩu ban đầu.

- 3a. Đã tồn tại: hệ thống báo lỗi, không tạo.

#### S2 – Xem / tìm tài khoản

1. Admin mở danh sách tài khoản, lọc theo vai trò, bộ phận, trạng thái (hoạt động / bị khóa).
2. Admin chọn một tài khoản để xem chi tiết.

#### S3 – Sửa tài khoản

1. Admin chọn tài khoản, sửa thông tin, vai trò hoặc bộ phận; có thể đặt lại mật khẩu.
2. Hệ thống lưu thay đổi; quyền mới có hiệu lực ở lần thao tác tiếp theo của người dùng.

- 1a. Tài khoản đang là đầu mối bộ phận mà bị đổi bộ phận / vai trò: hệ thống gỡ quyền đầu mối và báo quản lý bộ phận chỉ định người mới ([UC36](09-staff-shifts.md#uc36)).

#### S4 – Khóa / mở khóa tài khoản

1. Admin chọn tài khoản và khóa (hoặc mở khóa).
2. Hệ thống cập nhật trạng thái; tài khoản bị khóa bị đăng xuất ngay và không đăng nhập được.

#### S5 – Xóa tài khoản

1. Admin chọn tài khoản và xóa.
2. Hệ thống kiểm tra tài khoản chưa phát sinh dữ liệu (chưa được giao việc, chưa xếp ca, chưa ghi giao dịch…).
3. Hệ thống xóa tài khoản.

- 2a. Đã phát sinh dữ liệu: hệ thống từ chối và gợi ý khóa tài khoản (S4).

#### S6 – Thêm / sửa bộ phận

1. Admin thêm bộ phận mới (tên, mô tả) hoặc sửa bộ phận có sẵn.
2. Hệ thống kiểm tra tên không trùng và lưu.

#### S7 – Ngưng / xóa bộ phận

1. Admin chọn bộ phận và ngưng hoạt động (hoặc xóa).
2. Hệ thống kiểm tra bộ phận không còn nhân viên đang hoạt động và dịch vụ đang mở.
3. Ngưng: bộ phận không còn nhận yêu cầu mới. Xóa: chỉ khi bộ phận chưa từng phát sinh dữ liệu.

- 2a. Còn nhân viên hoặc dịch vụ: hệ thống từ chối và liệt kê những gì cần xử lý trước.

**Liên quan:**

- Requirements: [R03](../requirements/01-accounts-permissions.md#r03)
- User Stories: [US06](../user-stories/01-accounts-permissions.md#us06), [US07](../user-stories/01-accounts-permissions.md#us07)
- Sơ đồ: [AD09 – Đăng nhập và phân quyền](../diagrams/activity/AD09-login-authorization.puml)

![Activity Diagram – AD09](../diagrams/activity/AD09-login-authorization.svg)

<a id="uc06"></a>
### UC06 – Tra cứu nhật ký hoạt động

![Use Case Diagram – UC06 – Tra cứu nhật ký hoạt động](../diagrams/use-case/UC06-view-audit-log.svg)

- **Actor chính:** Admin, Quản lý tổng
- **Ưu tiên:** Thấp
- **Tiền điều kiện:** Đã đăng nhập với quyền phù hợp.
- **Kết quả:** Xem được các thao tác đã thực hiện.

**Luồng chính:**

1. Người dùng mở nhật ký hoạt động.
2. Người dùng lọc theo người thực hiện, loại thao tác, thời gian.
3. Hệ thống hiển thị danh sách kết quả.

**Liên quan:**

- Requirements: [R04](../requirements/01-accounts-permissions.md#r04)
- User Stories: [US08](../user-stories/01-accounts-permissions.md#us08)
