# 02 — Nghiệp vụ và tiêu chí chấp nhận

Các kịch bản ở đây là đặc tả nghiệp vụ hiện hành cho nhóm phòng, dịch vụ và yêu cầu. Tên trạng thái và quy tắc trong tài liệu này là chuẩn cho bản đồ án.

## B1. Tìm và đặt phòng

1. Khách nhập ngày đến, ngày đi, số người; `ngày đi > ngày đến`, số người dương.
2. Server trả những **phòng cụ thể** còn kinh doanh, đủ sức chứa, không bảo trì và không có đặt phòng hiệu lực giao nhau trong khoảng `[ngày đến, ngày đi)`. Trạng thái `OCCUPIED/DIRTY` của hôm nay không tự cấm một kỳ ở tương lai; trạng thái đó được kiểm tra lại lúc nhận phòng. Giá hiển thị = giá một đêm của loại phòng × số đêm. Tiền tệ VND, lưu số nguyên đồng.
3. Khách chọn phòng; server kiểm tra lại tình trạng trong giao dịch, lưu đặt phòng `CONFIRMED` cùng `nightlyPriceSnapshot`, `totalAmount` và mã đặt phòng. Hai yêu cầu đồng thời không thể xác nhận cùng một phòng ở hai khoảng giao nhau.
4. Khách chỉ thấy đặt phòng của mình; được hủy `CONFIRMED` khi chưa đến ngày check-in và chưa check-in. Phòng trở lại danh sách tìm kiếm sau hủy.

**Chấp nhận:** Hai tài khoản cùng đặt trùng phòng/ngày thì một thành công, một nhận `409 ROOM_UNAVAILABLE`; đổi giá phòng sau đó không làm đổi tổng tiền đặt phòng cũ. Ngày kề nhau được phép dùng chung một phòng (`checkOut` của lượt trước bằng `checkIn` của lượt sau).

## B2. Check-in, hóa đơn và check-out

`CONFIRMED → CHECKED_IN → CHECKED_OUT`; `CONFIRMED → CANCELLED` là nhánh hủy. Nhân viên chỉ check-in đặt phòng đã xác nhận và phòng đang `AVAILABLE`; lúc đó phòng thành `OCCUPIED`. Server tạo hóa đơn gồm `ROOM` một lần. Hóa đơn có thể thêm mục `SERVICE`; tổng phải trả = tổng mục chưa hủy. Nhân viên bấm **Ghi nhận đã thanh toán tại quầy** kèm phương thức `CASH` hoặc `TRANSFER`; server lưu người, thời điểm và số tiền. Chỉ check-out khi số tiền đã ghi nhận bằng tổng hóa đơn và không còn dịch vụ chưa hoàn thành. Check-out đổi đặt phòng thành `CHECKED_OUT`, phòng thành `DIRTY` và tạo đúng một yêu cầu dọn phòng.

**Chấp nhận:** Không check-in trước ngày đến hoặc vào phòng bảo trì/bẩn/đang có khách; không check-out khi chưa trả đủ hoặc dịch vụ còn chờ. Gửi lặp thao tác check-out không tạo thêm việc dọn. Nhân viên hoàn tất việc dọn thì phòng thành `AVAILABLE`. Trạng thái phòng gồm `AVAILABLE`, `OCCUPIED`, `DIRTY`, `MAINTENANCE`; Admin/nhân viên chỉ chuyển `AVAILABLE → MAINTENANCE → AVAILABLE`. Phòng `DIRTY` phải đi qua việc dọn.

## B3. Đặt dịch vụ

Khách chỉ đặt khi có đặt phòng `CHECKED_IN` của chính mình. Mỗi dịch vụ có tên, mô tả ngắn, giá, các khung giờ và sức chứa cho mỗi khung. Server kiểm tra khung giờ chưa qua, còn chỗ, lưu `priceSnapshot`, tạo `serviceBooking` `BOOKED` và một mục hóa đơn. Trạng thái: `BOOKED → DONE` do nhân viên, hoặc `BOOKED → CANCELLED` do khách trước giờ bắt đầu. Hủy làm mất hiệu lực mục hóa đơn; không xóa lịch sử. Nhân viên không đánh dấu hoàn thành lượt đã hủy.

Khách có thể nhập `specialInstructions` tối đa 500 ký tự và `participants` dương, không vượt giới hạn service/booking. Nhân viên thấy ghi chú trước khi làm; ghi chú không tự đổi giá/khung giờ. Lượt dịch vụ trừ sức chứa theo `participants`. Nếu không đáp ứng được lưu ý hoặc hoạt động bị hủy, nhân viên hủy lượt `BOOKED` trước khi bắt đầu với lý do; server vô hiệu mục hóa đơn trong cùng transaction. Dịch vụ ngoài danh mục hoặc cần đổi giá/giờ đi qua **yêu cầu dịch vụ tùy chỉnh**: khách mô tả tự do, nhân viên gửi một phương án giá/giờ, khách chấp nhận rồi server mới tạo lượt `BOOKED` và mục hóa đơn. Trước khi chấp nhận không có chỗ giữ hoặc tiền phải trả.

**Chấp nhận:** Hai khách tranh chỗ cuối cùng thì chỉ một lượt được xác nhận, kể cả khi `participants > 1`. Giá danh mục thay đổi không đổi phí lượt cũ. Hủy sau giờ bắt đầu trả `409 SERVICE_ALREADY_STARTED`. Sau khi hóa đơn đã được thanh toán đủ, không tạo/hủy thêm dịch vụ. Dịch vụ tạm ngưng không nhận lượt mới. Ghi chú và lý do hủy được đọc lại sau restart.

## B4. Yêu cầu hỗ trợ

Khách đang lưu trú gửi một trong `HOUSEKEEPING`, `AMENITY`, `MAINTENANCE`, `TRANSFER`, `OTHER` cùng mô tả tự do tối đa 500 ký tự. UI luôn có ô **Chi tiết theo ý bạn** ngoài các lựa chọn gợi ý. `TRANSFER` thêm điểm đón/đến, giờ mong muốn và số người; đây là yêu cầu điều phối, không phải xe được xác nhận tức thì. Form yêu cầu hỗ trợ nhận mô tả văn bản. Khách gửi ảnh, video hoặc âm thanh trong hội thoại US-R01. Trạng thái: `NEW → IN_PROGRESS → DONE`, `NEW → CANCELLED` bởi khách, hoặc `NEW/IN_PROGRESS → DECLINED` bởi nhân viên với lý do. Nhân viên thấy danh sách; một nhân viên nhận việc và đổi sang `IN_PROGRESS`; chỉ người nhận hoàn tất hoặc từ chối sau khi nhận. Mỗi đổi trạng thái lưu người và thời điểm; `DONE` có thể kèm `resolutionNote`. Yêu cầu `HOUSEKEEPING` sinh bởi check-out có `source=CHECKOUT`, gắn đúng phòng; hoàn tất yêu cầu này chuyển phòng `DIRTY → AVAILABLE`. Việc dọn do hệ thống tạo không thể bị từ chối qua luồng hỗ trợ thông thường.

**Chấp nhận:** Khách A không đọc/đổi yêu cầu của khách B. Hai nhân viên nhận cùng một yêu cầu: chỉ một người thành công. Yêu cầu đã xử lý không thể hủy. Từ chối phải có lý do để khách thấy; không ghi `DONE` cho việc không thực hiện. App dùng tải lại thủ công hoặc tải lại khi mở màn hình để thấy tiến độ; không cần push/realtime.

## B5. Ba use case resort

Nhắn tin tức thì giữa khách và nhân viên theo booking hoặc giữa nhân viên với đồng nghiệp, Admin, yêu cầu xe đưa đón và khám phá địa điểm/chỉ đường được mô tả đầy đủ tại [20 — Use case resort](20-resort-usecases.md). Địa điểm công khai lấy từ server/seed; khi mở ứng dụng bản đồ ngoài, không truyền dữ liệu riêng tư. Dịch vụ tùy chỉnh có báo giá/giờ phải được khách chấp nhận trước khi server tạo lượt và tiền phải trả.

## Kịch bản demo cuối kỳ

Admin trên ứng dụng Android tạo loại phòng, hai phòng, một dịch vụ và tài khoản nhân viên; Waku WebUI tải lại và thấy cùng dữ liệu. Khách A đăng ký, tìm và đặt phòng. Khách B thử cùng phòng/ngày và thấy thông báo hết phòng. Nhân viên check-in A. A nhắn xin bố trí ghế tắm sau 17 giờ. Nhân viên trả lời từ thiết bị thứ hai, A thấy tin tự xuất hiện. Khi A đưa ứng dụng về nền, tin kế tiếp tạo thông báo mở lại đúng hội thoại. A đặt dịch vụ và gửi yêu cầu. Nhân viên hoàn thành dịch vụ và yêu cầu, ghi nhận thanh toán, check-out. Việc dọn phòng tự xuất hiện; nhân viên hoàn thành và phòng lại có thể được đặt. Khách A xem lịch sử đặt phòng. Trong toàn bộ demo cuối kỳ, dữ liệu còn nguyên sau khi tắt/mở lại ứng dụng và server; kịch bản cốt lõi được smoke test trên emulator và thiết bị Android thật.
