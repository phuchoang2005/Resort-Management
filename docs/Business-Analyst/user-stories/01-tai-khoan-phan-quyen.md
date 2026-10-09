# 01 – Tài khoản & phân quyền

[← Danh sách user stories](README.md)

<a id="us01"></a>
### US01 – Xem thông tin resort khi chưa đăng nhập

- **Ưu tiên:** Cao

**Là** khách vãng lai, **tôi muốn** xem phòng, dịch vụ, khuyến mãi và bản đồ resort mà không cần tài khoản, **để** tìm hiểu trước khi quyết định đặt.

**Tiêu chí chấp nhận:**

- Xem được danh sách loại phòng, dịch vụ, khuyến mãi, bản đồ khi chưa đăng nhập.
- Khi bấm đặt phòng hoặc đặt dịch vụ, ứng dụng chuyển sang màn hình đăng ký / đăng nhập.

**Liên quan:**

- Requirements: [R01](../requirements/01-tai-khoan-phan-quyen.md#r01)
- Use Cases: [UC01](../use-cases/01-tai-khoan-phan-quyen.md#uc01)

<a id="us02"></a>
### US02 – Đăng ký tài khoản

- **Ưu tiên:** Cao

**Là** khách vãng lai, **tôi muốn** tự tạo tài khoản bằng email hoặc số điện thoại, **để** đặt phòng và sử dụng dịch vụ của resort.

**Tiêu chí chấp nhận:**

- Không đăng ký được với email hoặc số điện thoại đã tồn tại.
- Đăng ký xong được đăng nhập luôn.

**Liên quan:**

- Requirements: [R02](../requirements/01-tai-khoan-phan-quyen.md#r02)
- Use Cases: [UC02](../use-cases/01-tai-khoan-phan-quyen.md#uc02)

<a id="us03"></a>
### US03 – Đăng nhập theo vai trò

- **Ưu tiên:** Cao

**Là** người dùng (khách, nhân viên, quản lý, admin), **tôi muốn** đăng nhập và thấy đúng màn hình chính theo vai trò của mình, **để** làm ngay công việc của mình.

**Tiêu chí chấp nhận:**

- Sai thông tin đăng nhập thì báo lỗi rõ ràng.
- Tài khoản bị khóa không đăng nhập được.
- Mỗi vai trò chỉ thấy chức năng thuộc quyền của mình.

**Liên quan:**

- Requirements: [R02](../requirements/01-tai-khoan-phan-quyen.md#r02), [R03](../requirements/01-tai-khoan-phan-quyen.md#r03)
- Use Cases: [UC03](../use-cases/01-tai-khoan-phan-quyen.md#uc03)

<a id="us04"></a>
### US04 – Quản lý hồ sơ cá nhân

- **Ưu tiên:** Cao

**Là** khách hàng, **tôi muốn** cập nhật thông tin cá nhân và đổi mật khẩu, **để** thông tin của tôi luôn đúng và an toàn.

**Tiêu chí chấp nhận:**

- Đổi mật khẩu cần nhập mật khẩu cũ.

**Liên quan:**

- Requirements: [R02](../requirements/01-tai-khoan-phan-quyen.md#r02)
- Use Cases: [UC04](../use-cases/01-tai-khoan-phan-quyen.md#uc04)

<a id="us05"></a>
### US05 – Xem lịch sử lưu trú

- **Ưu tiên:** Cao

**Là** khách hàng, **tôi muốn** xem lại các lần lưu trú và dịch vụ đã dùng, **để** theo dõi chi tiêu và đặt lại khi cần.

**Tiêu chí chấp nhận:**

- Mỗi lần lưu trú hiển thị ngày, phòng, tổng tiền và danh sách dịch vụ đã dùng.

**Liên quan:**

- Requirements: [R02](../requirements/01-tai-khoan-phan-quyen.md#r02)
- Use Cases: [UC04](../use-cases/01-tai-khoan-phan-quyen.md#uc04)

<a id="us06"></a>
### US06 – Quản lý tài khoản nội bộ

- **Ưu tiên:** Cao

**Là** admin, **tôi muốn** tạo, khóa, mở khóa tài khoản nhân viên và gán vai trò, bộ phận, **để** mỗi người chỉ làm đúng phần việc của mình.

**Tiêu chí chấp nhận:**

- Tài khoản bị khóa mất quyền truy cập ngay.
- Một tài khoản có một vai trò và thuộc một bộ phận (trừ Quản lý tổng, Admin).

**Liên quan:**

- Requirements: [R03](../requirements/01-tai-khoan-phan-quyen.md#r03)
- Use Cases: [UC05](../use-cases/01-tai-khoan-phan-quyen.md#uc05)

<a id="us07"></a>
### US07 – Quản lý danh sách bộ phận

- **Ưu tiên:** Cao

**Là** admin, **tôi muốn** thêm, sửa các bộ phận của resort, **để** hệ thống phản ánh đúng cơ cấu tổ chức.

**Tiêu chí chấp nhận:**

- Không xóa được bộ phận còn nhân viên hoặc dịch vụ đang hoạt động.

**Liên quan:**

- Requirements: [R03](../requirements/01-tai-khoan-phan-quyen.md#r03)
- Use Cases: [UC05](../use-cases/01-tai-khoan-phan-quyen.md#uc05)

<a id="us08"></a>
### US08 – Tra cứu nhật ký hoạt động

- **Ưu tiên:** Thấp

**Là** admin hoặc quản lý tổng, **tôi muốn** tra cứu ai đã làm gì, lúc nào, **để** truy vết khi có sai sót hoặc khiếu nại.

**Tiêu chí chấp nhận:**

- Lọc được theo người thực hiện, loại thao tác, khoảng thời gian.

**Liên quan:**

- Requirements: [R04](../requirements/01-tai-khoan-phan-quyen.md#r04)
- Use Cases: [UC06](../use-cases/01-tai-khoan-phan-quyen.md#uc06)
