# 20 — Ba use case đặc trưng resort và tùy chỉnh theo ý khách

Ba use case này mở rộng hành trình ở [nghiệp vụ](02-nghiep-vu.md) sau Sprint 1. Chúng dùng lại dịch vụ, yêu cầu và quyền sở hữu hiện có để giữ mục tiêu 9 tuần. `UC-R01` và `UC-R03` có thể mở ứng dụng bản đồ **chỉ theo thao tác của khách**; bản đồ không thay thế xác nhận của server.

## UC-R01 — Đặt trải nghiệm resort

- **Tác nhân:** Khách đang `CHECKED_IN`; nhân viên hoàn thành lượt; Admin cấu hình danh mục/slot.
- **Mục tiêu:** Đặt một hoạt động đặc trưng như lớp nấu ăn, tour vườn hoặc chèo kayak, rồi tìm điểm tập trung.
- **Luồng chính:** Khách mở **Dịch vụ → Trải nghiệm**, xem mô tả, thời lượng, số người tối đa, điểm hẹn và slot còn chỗ; chọn slot/số người, thêm lưu ý cá nhân, xác nhận giá; server giữ sức chứa và tạo service booking + invoice item; khách xem lịch và bấm **Chỉ đường đến điểm hẹn** nếu có tọa độ.
- **Ngoại lệ:** Hết chỗ/qua giờ/ngoài kỳ ở trả 409 và tải lại slot. Thời tiết hoặc resort hủy hoạt động cần nhân viên hủy lượt `BOOKED`, vô hiệu item hóa đơn và ghi lý do; không lặng lẽ đánh dấu `DONE`.
- **Chấp nhận:** Hai khách tranh chỗ cuối chỉ một thành công; `participants` trừ sức chứa thay vì mặc định một; giá chốt không đổi; quay từ bản đồ về đúng lượt đặt. Đây là `Service.category=EXPERIENCE`, dùng engine slot/hóa đơn hiện có.

## UC-R02 — Yêu cầu xe đưa đón trong resort

- **Tác nhân:** Khách đang `CHECKED_IN`, nhân viên vận hành.
- **Mục tiêu:** Nhờ xe đón từ sảnh, bãi biển hoặc điểm hẹn và theo dõi việc xử lý.
- **Luồng chính:** Khách mở **Hỗ trợ → Xe đưa đón**, chọn điểm đón/đến trong danh mục địa điểm, thời gian mong muốn, số người, rồi ghi thêm yêu cầu tự do như hành lý/xe lăn; server tạo yêu cầu `TRANSFER` trạng thái `NEW`; nhân viên nhận việc (`IN_PROGRESS`), thực hiện và hoàn thành (`DONE`) với ghi chú kết quả; khách xem tiến độ.
- **Ngoại lệ:** Địa điểm/giờ không hợp lệ trả 400; nếu không bố trí được, nhân viên từ chối `DECLINED` kèm lý do; khách được hủy khi `NEW`. Hai nhân viên nhận cùng việc chỉ một người thắng.
- **Chấp nhận:** Yêu cầu giữ nguyên chi tiết tùy chỉnh, chỉ booking sở hữu mới xem được; xe đưa đón bản đầu là yêu cầu điều phối, không tự tính phí hay coi `NEW` là xe đã xác nhận. Nếu có phí, nhân viên xử lý ngoài luồng bản đầu; không ghi mục hóa đơn thiếu sự đồng ý của khách.

## UC-R03 — Khám phá tiện ích và chỉ đường

- **Tác nhân:** Khách đã hoặc chưa có kỳ ở; Admin/seed quản lý địa điểm.
- **Mục tiêu:** Tìm nhà hàng, spa, quầy lễ tân, hồ bơi, điểm tập trung và đường đến resort.
- **Luồng chính:** Khách mở **Khám phá → Địa điểm**, lọc theo nhóm, xem giờ mở cửa, mô tả và địa chỉ/điểm hẹn; bấm **Mở bản đồ** để Android chuyển sang ứng dụng hỗ trợ `geo:`. Khi quay lại, màn chi tiết và vị trí cuộn còn nguyên.
- **Ngoại lệ:** Không có ứng dụng bản đồ hoặc thiếu tọa độ: vẫn hiện địa chỉ/hướng dẫn trong app, cho sao chép. Địa điểm tạm đóng vẫn hiển thị rõ trạng thái, không dẫn khách đến một hoạt động không còn mở.
- **Chấp nhận:** Danh mục đến từ `GET /resort/places` và seed server, không hardcode kết quả nghiệp vụ trong Compose; Intent chỉ chứa tọa độ/nhãn địa điểm công khai, không chứa dữ liệu cá nhân. Không cần GPS hay quyền vị trí ở bản đầu.

## Tùy chỉnh yêu cầu hỗ trợ và dịch vụ

| Tình huống | Điều khách nhập | Quy tắc xử lý |
|---|---|---|
| Hỗ trợ có sẵn | Loại `HOUSEKEEPING`/`AMENITY`/`MAINTENANCE`/`TRANSFER` và mô tả **Chi tiết theo ý bạn** tối đa 500 ký tự | Mô tả tự do là phần bắt buộc; UI gợi ý ví dụ nhưng không giới hạn vào preset. Nhân viên thấy nguyên văn, có thể ghi `resolutionNote` khi hoàn thành. |
| Hỗ trợ ngoài danh mục | Chọn `OTHER`, mô tả mục tiêu, thời gian mong muốn và lưu ý tùy ý | Cùng workflow yêu cầu; nhân viên có thể nhận, hoàn thành hoặc từ chối có lý do. |
| Dịch vụ có sẵn | Chọn service/slot/số người; `specialInstructions` tối đa 500 ký tự cho khẩu vị, dị ứng, khả năng tiếp cận, bố trí riêng… | Server lưu vào lượt đặt và nhân viên phải thấy trước khi thực hiện. Ghi chú không tự đổi giá/slot; nếu không thể đáp ứng, nhân viên hủy lượt trước giờ bắt đầu, vô hiệu item hóa đơn và ghi lý do. |
| Dịch vụ tùy chỉnh hoàn toàn hoặc cần đổi giá/giờ | Chọn **Dịch vụ theo yêu cầu** hoặc từ service có sẵn, nhập mô tả, thời gian mong muốn, số người | Tạo `CustomServiceRequest` `PENDING_REVIEW`, **chưa** giữ chỗ/ghi hóa đơn. Nhân viên xác nhận khả năng phục vụ và gửi **một** phương án gồm giờ, giá VND, mô tả và hạn chấp nhận (`OFFERED`); khách chấp nhận (`ACCEPTED`) hoặc từ chối (`DECLINED`). Chỉ khi chấp nhận phương án còn hiệu lực, server kiểm tra trạng thái booking và tạo lượt dịch vụ một lần + invoice item trong transaction. Phương án hết hạn thành `EXPIRED`; khách có thể tạo yêu cầu mới. Không có chat, thương lượng nhiều vòng hoặc thanh toán online trong bản đầu. |

Khách không được tự gửi giá hay trạng thái. Các lệnh tạo yêu cầu, tạo phương án và chấp nhận phương án mang `Idempotency-Key`; timeout chỉ cho phép kiểm tra lại trạng thái hoặc retry cùng payload/key. Quy tắc từ chối/hủy phải giữ lịch sử và cập nhật hóa đơn cùng transaction. [API contract](06-api-contract.md) chốt field và endpoint; [routing](19-android-review-routing.md) chốt đường đi trong app.
