# 01 – Tài khoản & phân quyền

[← Danh sách Product Owner Requirements](README.md)

| ID | Yêu cầu | Ưu tiên | Use case |
|---|---|---|---|
| R01 | Cung cấp thông tin resort trước khi đăng nhập | Cao | [UC01](../use-cases/01-accounts-permissions.md#uc01) |
| R02 | Quản lý tài khoản và hồ sơ khách hàng | Cao | [UC02–UC04](../use-cases/01-accounts-permissions.md#uc02) |
| R03 | Quản lý tài khoản nội bộ và quyền truy cập | Cao | [UC03, UC05](../use-cases/01-accounts-permissions.md#uc03) |
| R04 | Tra cứu nhật ký hoạt động | Thấp | [UC06](../use-cases/01-accounts-permissions.md#uc06) |

<a id="r01"></a>
## R01 – Cung cấp thông tin resort trước khi đăng nhập

Product Owner mong muốn bất kỳ khách nào cũng có thể tìm hiểu resort mà chưa cần tạo tài khoản. Khách cần xem được loại phòng, dịch vụ, tiện ích, khuyến mãi, bản đồ, hình ảnh, mức giá tham khảo và đánh giá công khai. Khi khách quyết định đặt phòng hoặc dịch vụ, hệ thống mới hướng dẫn đăng ký hoặc đăng nhập. Cách tiếp cận này giúp giảm rào cản khám phá và tăng khả năng chuyển đổi từ người xem thành người đặt.

<a id="r02"></a>
## R02 – Quản lý tài khoản và hồ sơ khách hàng

Product Owner mong muốn khách có thể tự tạo tài khoản bằng email hoặc số điện thoại, đăng nhập an toàn và quản lý thông tin cá nhân của mình. Sau khi đăng nhập, khách cần thấy một hồ sơ thống nhất gồm thông tin liên hệ, lịch sử lưu trú và dữ liệu quyền lợi như điểm thưởng. Hệ thống phải ngăn việc tạo trùng danh tính đăng nhập, hỗ trợ đổi mật khẩu có xác thực và không để một khách xem hồ sơ của người khác.

<a id="r03"></a>
## R03 – Quản lý tài khoản nội bộ và quyền truy cập

Product Owner mong muốn Admin quản lý tập trung tài khoản nhân sự, vai trò và bộ phận. Mỗi nhân viên chỉ được truy cập chức năng và dữ liệu thuộc phạm vi công việc; quyền mới hoặc việc khóa tài khoản phải có hiệu lực ngay ở lần thao tác kế tiếp. Tài khoản đã phát sinh dữ liệu nghiệp vụ không được xóa làm mất lịch sử mà phải được khóa. Khi thay đổi vai trò, bộ phận hoặc đầu mối, hệ thống cần bảo đảm công việc đang mở vẫn có người chịu trách nhiệm.

**Phạm vi quyền chính**

| Vai trò | Phạm vi điển hình |
|---|---|
| Admin | Tài khoản nội bộ, vai trò và danh sách bộ phận |
| Quản lý tổng | Dữ liệu và cấu hình toàn resort |
| Quản lý bộ phận | Nhân sự, dịch vụ và số liệu của bộ phận mình |
| Đầu mối bộ phận | Tiếp nhận, phân công yêu cầu và hội thoại đang trực |
| Nhân viên | Ca làm và công việc được giao |
| Lễ tân | Đặt phòng tại quầy, lưu trú, hóa đơn và hỗ trợ khách |
| Khách hàng | Hồ sơ và các giao dịch thuộc chính mình |

<a id="r04"></a>
## R04 – Tra cứu nhật ký hoạt động

Product Owner mong muốn Admin và Quản lý tổng có thể tra cứu ai đã thực hiện một thay đổi, thay đổi gì và vào thời điểm nào. Nhật ký cần hỗ trợ lọc theo người thực hiện, loại thao tác và khoảng thời gian. Đây là công cụ kiểm soát và điều tra sai lệch; người dùng chỉ được xem, không được sửa hoặc xóa nhật ký.

## Liên quan

- [User Stories US01–US08](../user-stories/01-accounts-permissions.md)
- [Use Cases UC01–UC06](../use-cases/01-accounts-permissions.md)

