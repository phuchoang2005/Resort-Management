# Use Cases Specification

Mô tả kịch bản tương tác giữa actor và hệ thống ở mức tổng quan: tiền điều kiện, luồng chính, luồng thay thế, kết quả. Tên file trùng với [requirements/](../requirements/README.md) và [user-stories/](../user-stories/README.md).

## Quy ước

- **Actor chính:** người khởi động use case. **Actor phụ:** người hoặc hệ thống tham gia.
- **Luồng thay thế** đánh số theo bước của luồng chính, ví dụ `3a` là nhánh rẽ tại bước 3.
- Phần ghi **(Thấp)** trong một use case ưu tiên Cao là phần mở rộng có thể làm sau.
- **Sơ đồ:** use case quan trọng có link tới activity diagram; xem toàn bộ tại [diagrams/](../diagrams/README.md).

## Danh sách

### 01 – Tài khoản & phân quyền · [file](01-tai-khoan-phan-quyen.md)

| ID                                      | Use case                            | Actor chính                 | Ưu tiên |
| --------------------------------------- | ----------------------------------- | --------------------------- | ------- |
| [UC01](01-tai-khoan-phan-quyen.md#uc01) | Xem thông tin resort                | Khách vãng lai              | Cao     |
| [UC02](01-tai-khoan-phan-quyen.md#uc02) | Đăng ký tài khoản                   | Khách vãng lai              | Cao     |
| [UC03](01-tai-khoan-phan-quyen.md#uc03) | Đăng nhập                           | Mọi người dùng có tài khoản | Cao     |
| [UC04](01-tai-khoan-phan-quyen.md#uc04) | Quản lý hồ sơ cá nhân               | Khách hàng                  | Cao     |
| [UC05](01-tai-khoan-phan-quyen.md#uc05) | Quản lý tài khoản nội bộ và bộ phận | Admin                       | Cao     |
| [UC06](01-tai-khoan-phan-quyen.md#uc06) | Tra cứu nhật ký hoạt động           | Admin, Quản lý tổng         | Thấp    |

### 02 – Phòng, đặt phòng, check-in/out · [file](02-phong-dat-phong.md)

| ID                                 | Use case                    | Actor chính  | Ưu tiên |
| ---------------------------------- | --------------------------- | ------------ | ------- |
| [UC07](02-phong-dat-phong.md#uc07) | Quản lý phòng và loại phòng | Quản lý tổng | Cao     |
| [UC08](02-phong-dat-phong.md#uc08) | Đặt phòng                   | Khách hàng   | Cao     |
| [UC09](02-phong-dat-phong.md#uc09) | Quản lý đặt phòng tại quầy  | Lễ tân       | Cao     |
| [UC10](02-phong-dat-phong.md#uc10) | Check-in                    | Lễ tân       | Cao     |
| [UC11](02-phong-dat-phong.md#uc11) | Check-out                   | Lễ tân       | Cao     |

### 03 – Dịch vụ & đặt dịch vụ · [file](03-dich-vu.md)

| ID                         | Use case                 | Actor chính                 | Ưu tiên |
| -------------------------- | ------------------------ | --------------------------- | ------- |
| [UC12](03-dich-vu.md#uc12) | Quản lý danh mục dịch vụ | Quản lý bộ phận             | Cao     |
| [UC13](03-dich-vu.md#uc13) | Đặt dịch vụ              | Khách hàng                  | Cao     |
| [UC14](03-dich-vu.md#uc14) | Hủy dịch vụ              | Khách hàng, Đầu mối bộ phận | Cao     |
| [UC15](03-dich-vu.md#uc15) | Xem bản đồ resort        | Khách vãng lai, Khách hàng  | Cao     |
| [UC16](03-dich-vu.md#uc16) | Gọi xe nội khu           | Khách hàng                  | Cao     |

### 04 – Thanh toán, hủy & hoàn tiền · [file](04-thanh-toan.md)

| ID                            | Use case                        | Actor chính        | Ưu tiên |
| ----------------------------- | ------------------------------- | ------------------ | ------- |
| [UC17](04-thanh-toan.md#uc17) | Xem và điều chỉnh hóa đơn phòng | Khách hàng, Lễ tân | Cao     |
| [UC18](04-thanh-toan.md#uc18) | Thanh toán hóa đơn phòng        | Khách hàng         | Cao     |
| [UC19](04-thanh-toan.md#uc19) | Cấu hình chính sách cọc và hủy  | Quản lý tổng       | Cao     |
| [UC20](04-thanh-toan.md#uc20) | Hủy đặt phòng và hoàn cọc       | Khách hàng         | Cao     |

### 05 – Yêu cầu & công việc · [file](05-yeu-cau-cong-viec.md)

| ID                                   | Use case                       | Actor chính       | Ưu tiên |
| ------------------------------------ | ------------------------------ | ----------------- | ------- |
| [UC21](05-yeu-cau-cong-viec.md#uc21) | Gửi và theo dõi yêu cầu        | Khách hàng        | Cao     |
| [UC22](05-yeu-cau-cong-viec.md#uc22) | Tiếp nhận và phân công yêu cầu | Đầu mối bộ phận   | Cao     |
| [UC23](05-yeu-cau-cong-viec.md#uc23) | Xử lý công việc                | Nhân viên bộ phận | Cao     |
| [UC24](05-yeu-cau-cong-viec.md#uc24) | Gửi yêu cầu liên bộ phận       | Nhân viên bộ phận | Cao     |

### 06 – Nhắn tin & thông báo · [file](06-nhan-tin-thong-bao.md)

| ID                                    | Use case                      | Actor chính                 | Ưu tiên |
| ------------------------------------- | ----------------------------- | --------------------------- | ------- |
| [UC25](06-nhan-tin-thong-bao.md#uc25) | Nhắn tin giữa khách và resort | Khách hàng                  | Cao     |
| [UC26](06-nhan-tin-thong-bao.md#uc26) | Nhắn tin nội bộ               | Nhân viên, Quản lý          | Thấp    |
| [UC27](06-nhan-tin-thong-bao.md#uc27) | Nhận và xem thông báo         | Mọi người dùng đã đăng nhập | Cao     |

### 07 – Đánh giá & phản hồi · [file](07-danh-gia-phan-hoi.md)

| ID                                   | Use case                 | Actor chính                   | Ưu tiên |
| ------------------------------------ | ------------------------ | ----------------------------- | ------- |
| [UC28](07-danh-gia-phan-hoi.md#uc28) | Đánh giá và xem đánh giá | Khách hàng                    | Cao     |
| [UC29](07-danh-gia-phan-hoi.md#uc29) | Quản lý phản hồi         | Quản lý bộ phận, Quản lý tổng | Cao     |

### 08 – Tích điểm & ưu đãi · [file](08-tich-diem-uu-dai.md)

| ID                                  | Use case                              | Actor chính               | Ưu tiên |
| ----------------------------------- | ------------------------------------- | ------------------------- | ------- |
| [UC30](08-tich-diem-uu-dai.md#uc30) | Xem điểm và hạng thành viên           | Khách hàng                | Cao     |
| [UC31](08-tich-diem-uu-dai.md#uc31) | Cấu hình tích điểm và kho phần thưởng | Quản lý tổng              | Cao     |
| [UC32](08-tich-diem-uu-dai.md#uc32) | Đổi điểm lấy phần thưởng              | Khách hàng                | Cao     |
| [UC33](08-tich-diem-uu-dai.md#uc33) | Xác nhận sử dụng mã phần thưởng       | Lễ tân, Nhân viên bộ phận | Cao     |
| [UC34](08-tich-diem-uu-dai.md#uc34) | Quản lý và xem khuyến mãi             | Quản lý tổng              | Cao     |
| [UC35](08-tich-diem-uu-dai.md#uc35) | Chơi mini-game nhận điểm              | Khách hàng                | Thấp    |

### 09 – Nhân sự & ca làm · [file](09-nhan-su-ca-lam.md)

| ID                                | Use case           | Actor chính     | Ưu tiên |
| --------------------------------- | ------------------ | --------------- | ------- |
| [UC36](09-nhan-su-ca-lam.md#uc36) | Quản lý nhân viên  | Quản lý bộ phận | Cao     |
| [UC37](09-nhan-su-ca-lam.md#uc37) | Xếp ca             | Quản lý bộ phận | Cao     |
| [UC38](09-nhan-su-ca-lam.md#uc38) | Xem lịch ca        | Nhân viên       | Cao     |
| [UC39](09-nhan-su-ca-lam.md#uc39) | Đổi ca và xin nghỉ | Nhân viên       | Thấp    |

### 10 – Kho · [file](10-kho.md)

| ID                     | Use case                      | Actor chính       | Ưu tiên |
| ---------------------- | ----------------------------- | ----------------- | ------- |
| [UC40](10-kho.md#uc40) | Quản lý danh mục vật phẩm     | Nhân viên kho     | Cao     |
| [UC41](10-kho.md#uc41) | Nhập, xuất và kiểm kê kho     | Nhân viên kho     | Cao     |
| [UC42](10-kho.md#uc42) | Cấp phát vật phẩm cho bộ phận | Nhân viên bộ phận | Cao     |

### 11 – Tài chính, báo cáo & thống kê · [file](11-tai-chinh-bao-cao.md)

| ID                                   | Use case                    | Actor chính                   | Ưu tiên |
| ------------------------------------ | --------------------------- | ----------------------------- | ------- |
| [UC43](11-tai-chinh-bao-cao.md#uc43) | Quản lý giao dịch           | Quản lý tổng                  | Cao     |
| [UC44](11-tai-chinh-bao-cao.md#uc44) | Xem báo cáo doanh thu       | Quản lý tổng, Quản lý bộ phận | Cao     |
| [UC45](11-tai-chinh-bao-cao.md#uc45) | Xem bảng tổng quan vận hành | Quản lý tổng, Quản lý bộ phận | Cao     |
