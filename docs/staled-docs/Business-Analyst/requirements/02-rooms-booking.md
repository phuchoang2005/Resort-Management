# 02 – Phòng, đặt phòng, check-in/check-out

[← Danh sách Product Owner Requirements](README.md)

| ID | Yêu cầu | Ưu tiên | Use case |
|---|---|---|---|
| R05 | Quản lý loại phòng, phòng và trạng thái phòng | Cao | [UC07](../use-cases/02-rooms-booking.md#uc07) |
| R06 | Đặt phòng trực tuyến | Cao | [UC08](../use-cases/02-rooms-booking.md#uc08) |
| R07 | Quản lý đặt phòng tại quầy | Cao | [UC09](../use-cases/02-rooms-booking.md#uc09) |
| R08 | Check-in | Cao | [UC10](../use-cases/02-rooms-booking.md#uc10) |
| R09 | Check-out | Cao | [UC11](../use-cases/02-rooms-booking.md#uc11) |

<a id="r05"></a>
## R05 – Quản lý loại phòng, phòng và trạng thái phòng

Product Owner mong muốn có một nguồn dữ liệu duy nhất về loại phòng, từng phòng cụ thể, giá bán và trạng thái vận hành. Quản lý tổng chịu trách nhiệm cấu hình loại phòng và phòng; lễ tân, buồng phòng và kỹ thuật cập nhật trạng thái trong phạm vi được phép. Giá mới chỉ áp dụng cho đặt phòng phát sinh sau khi thay đổi. Phòng hoặc loại phòng đã có lịch sử không được xóa tùy tiện; khi không còn kinh doanh, hệ thống phải cho phép ngưng sử dụng nhưng vẫn giữ dữ liệu cũ.

| Trạng thái | Ý nghĩa nghiệp vụ | Nguồn cập nhật |
|---|---|---|
| Trống | Có thể bố trí cho khách | Check-out hoàn tất việc dọn hoặc nhân viên xác nhận |
| Có khách | Đang có lượt lưu trú | Hệ thống khi check-in |
| Chờ dọn | Khách đã trả, chưa sẵn sàng bán | Hệ thống khi check-out |
| Bảo trì | Tạm thời không thể bố trí | Lễ tân, buồng phòng hoặc kỹ thuật |

<a id="r06"></a>
## R06 – Đặt phòng trực tuyến

Product Owner mong muốn khách có thể tìm phòng theo ngày và số người, xem giá cuối cùng cùng chính sách cọc/hủy, rồi hoàn tất đặt phòng bằng thanh toán cọc. Hệ thống phải kiểm tra khả dụng tại thời điểm xác nhận, giữ chỗ trong một khoảng thời gian hợp lý và tự giải phóng nếu khách không trả cọc. Một phòng không được bán trùng cho hai đặt phòng; khi xảy ra cạnh tranh ở bước cuối, khách phải nhận thông báo rõ ràng và được gợi ý lựa chọn khác.

<a id="r07"></a>
## R07 – Quản lý đặt phòng tại quầy

Product Owner mong muốn lễ tân có thể tìm, tạo và thay đổi đặt phòng thay cho khách đến trực tiếp hoặc liên hệ qua kênh khác. Lễ tân cần tìm hoặc tạo hồ sơ khách, chọn phòng còn trống, ghi nhận tiền cọc theo hình thức thực tế và đổi phòng/ngày khi cần. Mọi thay đổi phải tôn trọng tình trạng phòng, chính sách giá và lưu lại người thực hiện.

<a id="r08"></a>
## R08 – Check-in

Product Owner mong muốn lễ tân check-in nhanh nhưng vẫn kiểm soát đúng khách, đúng đặt phòng và đúng phòng đã sẵn sàng. Khi xác nhận nhận phòng, hệ thống phải mở lượt lưu trú và hóa đơn, chuyển phòng sang “có khách”, đồng thời kích hoạt các quyền chỉ dành cho khách đang lưu trú. Nếu phòng chưa sẵn sàng, lễ tân cần được hỗ trợ đổi sang phòng phù hợp hoặc yêu cầu buồng phòng ưu tiên xử lý.

<a id="r09"></a>
## R09 – Check-out

Product Owner mong muốn check-out là điểm kết thúc đồng bộ của hành trình lưu trú. Trước khi trả phòng, lễ tân và khách cần kiểm tra hóa đơn và xử lý các khoản sai hoặc dịch vụ còn dang dở. Chỉ sau khi thanh toán đủ, hệ thống mới đóng lượt lưu trú, chuyển phòng sang “chờ dọn”, tạo công việc dọn phòng và mời khách đánh giá.

## Liên quan

- [User Stories US09–US17](../user-stories/02-rooms-booking.md)
- [Use Cases UC07–UC11](../use-cases/02-rooms-booking.md)

