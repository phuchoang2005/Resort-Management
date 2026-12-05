# 20 — Ba use case mở rộng cho resort

## UC-R01 — Nhắn tin tức thì và thông báo đẩy (US-R01)

Trên Android, mỗi cuộc trò chuyện có hai người tham gia. Khách có thể cùng nhân viên làm rõ một yêu cầu đặc thù, chẳng hạn giờ bố trí ghế tắm. Nhân viên có thể hỏi đồng nghiệp về khả năng phục vụ hoặc trao đổi với Admin trong hội thoại nội bộ riêng. Người nhận đang mở hội thoại thấy tin mới tự xuất hiện. Khi ứng dụng ở nền, thông báo đẩy đưa họ trở về đúng cuộc trò chuyện.

| Hai người tham gia | Cách bắt đầu | Vòng đời |
|---|---|---|
| Khách ↔ Nhân viên | Khách chọn nhân viên đang hoạt động từ **Hỗ trợ → Nhắn nhân viên**, hoặc nhân viên mở kỳ ở và nhắn cho chủ booking | Một hội thoại cho mỗi cặp trong từng booking. Gửi khi `CHECKED_IN`, xem lại sau check-out |
| Nhân viên ↔ Nhân viên | Mở **Tin nhắn**, chọn một đồng nghiệp đang hoạt động | Trao đổi nội bộ độc lập với booking |
| Admin ↔ Nhân viên | Một trong hai mở **Tin nhắn** và chọn người còn lại | Trao đổi nội bộ độc lập với booking |

Chỉ hai thành viên được đọc, gửi và nhận thông báo của hội thoại. Admin không có quyền đọc các cuộc trao đổi khác. Nội dung gửi cho khách không tự chuyển sang hội thoại nội bộ. Nếu phát sinh phí, nhân viên hướng dẫn khách duyệt báo giá qua PB-27 trước khi tạo lượt dịch vụ và ghi hóa đơn.

**Lịch sử và media.** Cả ba cặp được gửi văn bản, một ảnh, video hoặc đoạn âm thanh, có thể kèm chú thích. Ví dụ, khách gửi ảnh vị trí cần đặt ghế tắm để nhân viên xác nhận. Hai người xem lại tin và mở tệp trên thiết bị khác sau khi đăng nhập. Khách và nhân viên vẫn được đọc lịch sử của kỳ ở sau check-out.

**Thông báo nội bộ.** Resort vận hành máy chủ thông báo. Điện thoại muốn nhận push nền cần cài và cấu hình ntfy Android làm distributor UnifiedPush. Nếu thiết bị chỉ dùng ứng dụng resort, người dùng vẫn nhắn trực tiếp khi đang mở app và đọc lại tin sau khi kết nối.

**Nghiệm thu cho từng cặp.** Hai tài khoản gửi và trả lời trên hai thiết bị mà không cần tải lại. Cho thiết bị nhận về nền, gửi tin và chạm thông báo để mở đúng hội thoại. Tạm ngắt mạng, gửi thêm tin rồi kết nối lại để kiểm tra lịch sử đủ, đúng thứ tự và mỗi tin chỉ xuất hiện một lần. Khi khách từ chối quyền thông báo, họ vẫn thấy tin mới trong ứng dụng.

Gửi ảnh, video và âm thanh, cuộn qua nhiều trang và mở tệp từ thiết bị thứ hai sau khi server khởi động lại. Thử tải tệp của hội thoại khác và gửi tệp vượt giới hạn.

Thử mở hội thoại bằng tài khoản thứ ba, gửi sau check-out, dùng lại khóa gửi sau timeout và mở thông báo cũ sau khi đổi tài khoản. Tài khoản thứ ba và phiên đăng nhập mới không đọc được tin. Tin mới sau check-out bị từ chối. Retry cùng khóa và nội dung trả về đúng tin đã lưu. [API và sự kiện](06-api-contract.md) · [Thiết kế Android và push](18-android-implementation.md) · [Hoạt động AD11](13-activity-diagrams.md#ad11)

Xem [bộ sơ đồ UML và sequence riêng cho US-R01](22-instant-messaging-uml.md) để đối chiếu các tương tác giữa Android, NestJS, PostgreSQL, volume media và ntfy.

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
| Dịch vụ tùy chỉnh hoàn toàn hoặc cần đổi giá/giờ | Chọn **Dịch vụ theo yêu cầu** hoặc từ service có sẵn, nhập mô tả, thời gian mong muốn, số người | Tạo `CustomServiceRequest` `PENDING_REVIEW`, **chưa** giữ chỗ/ghi hóa đơn. Nhân viên xác nhận khả năng phục vụ và gửi **một** phương án gồm giờ, giá VND, mô tả và hạn chấp nhận (`OFFERED`); khách chấp nhận (`ACCEPTED`) hoặc từ chối (`DECLINED`). Chỉ khi chấp nhận phương án còn hiệu lực, server kiểm tra trạng thái booking và tạo lượt dịch vụ một lần + invoice item trong transaction. Phương án hết hạn thành `EXPIRED`; khách có thể tạo yêu cầu mới. Mỗi yêu cầu chỉ có một phương án chính thức. |

Khách không được tự gửi giá hay trạng thái. Các lệnh tạo yêu cầu, tạo phương án và chấp nhận phương án mang `Idempotency-Key`; timeout chỉ cho phép kiểm tra lại trạng thái hoặc retry cùng payload/key. Quy tắc từ chối/hủy phải giữ lịch sử và cập nhật hóa đơn cùng transaction. [API contract](06-api-contract.md) chốt field và endpoint; [routing](19-android-review-routing.md) chốt đường đi trong app.
