# 01 — Phạm vi đồ án và tiêu chí hoàn thành

## Mục tiêu sản phẩm

Trong khoảng **9 tuần**, nhóm giao một ứng dụng Android để quản lý hành trình lưu trú cơ bản của resort. Giao diện dùng Kotlin và Jetpack Compose. Bản demo cuối kỳ phải dùng API và dữ liệu lưu trên server, không dùng dữ liệu hardcode làm kết quả nghiệp vụ. **Khách, Nhân viên và Admin** cùng dùng ứng dụng theo quyền; Admin cũng có Waku WebUI cho cùng tác vụ quản trị. Sprint 1 đã hoàn thành; phần mở rộng được lên kế hoạch từ Sprint 2.

## Ba luồng MVP

| Luồng | Ứng dụng Khách | Ứng dụng Nhân viên | Server / Admin trên app và WebUI |
|---|---|---|---|
| 1. Đặt và lưu trú | Đăng nhập, xem loại phòng, tìm phòng theo ngày/số khách, đặt phòng, xem/hủy đặt phòng trước check-in | Xem đặt phòng, check-in, xem hóa đơn đơn giản, ghi nhận thanh toán tại quầy và check-out | Kiểm tra còn phòng khi ghi, lưu trạng thái và giá chốt; Admin cấu hình phòng/giá |
| 2. Dịch vụ | Xem/đặt dịch vụ; thêm ghi chú tùy chỉnh hoặc gửi yêu cầu dịch vụ riêng | Xem ghi chú, xử lý lượt và báo một phương án cho dịch vụ riêng | Giữ sức chứa theo số người, lưu giá chốt; chỉ tạo mục hóa đơn cho dịch vụ riêng sau khi khách chấp nhận |
| 3. Yêu cầu hỗ trợ | Nhắn tức thì cho nhân viên theo kỳ ở, chọn loại có sẵn hoặc `OTHER`, tự mô tả chi tiết; yêu cầu xe đưa đón và xem tiến độ | Nhắn khách, đồng nghiệp hoặc Admin, nhận việc, hoàn thành hoặc từ chối có lý do | Lưu lịch sử, kiểm soát quyền và trạng thái; Admin cấu hình tài khoản nhân viên |

Để có hành trình khép kín, hóa đơn gồm tiền phòng theo số đêm và dịch vụ đã đặt; nhân viên ghi nhận **đã thanh toán tại quầy**. Đây là thao tác demo có phân quyền và ghi thời điểm, không phải tích hợp cổng thanh toán. Một yêu cầu dọn phòng được tạo sau check-out; nhân viên hoàn tất yêu cầu để chuyển phòng về trạng thái trống.

Ba use case resort bổ sung là **nhắn tin tức thì và nhận push trên Android**, **yêu cầu xe đưa đón** và **khám phá địa điểm/chỉ đường**. Cả ba có quy tắc và tiêu chí chấp nhận tại [20](20-resort-usecases.md); chỉ đường dùng Intent bản đồ khi khách bấm và có phương án xem địa chỉ trong app.

## Vai trò và quyền

| Vai trò | Quyền trong bản đầu |
|---|---|
| Khách | Tự đăng ký/đăng nhập; đọc dữ liệu công khai; chỉ thao tác trên đặt phòng, lưu trú, dịch vụ và yêu cầu của mình |
| Nhân viên | Đăng nhập bằng tài khoản Admin tạo; xem đặt phòng và yêu cầu phục vụ; check-in/out, ghi nhận thanh toán tại quầy, xử lý dịch vụ/yêu cầu và trạng thái phòng |
| Admin | Trên ứng dụng Android hoặc WebUI: quản lý loại phòng, phòng, dịch vụ, khung giờ và tài khoản nhân viên; không xử lý các ca vận hành hằng ngày. Admin Android có thể nhắn trực tiếp cho nhân viên. Seed demo chạy bằng script server |

Ứng dụng Android có ba graph theo vai trò sau đăng nhập: Khách, Nhân viên và Admin. Admin Android và Waku WebUI gọi cùng `/admin/*` API; server luôn kiểm tra vai trò và chủ sở hữu bản ghi, kể cả khi UI đã ẩn nút.

## Ngoài phạm vi bản đầu

- Thanh toán QR/cổng thanh toán thật, hoàn tiền, đặt cọc và chính sách hủy phức tạp.
- Theo dõi GPS/xe theo thời gian thực, đánh giá, tích điểm, khuyến mãi, ca làm, kho, báo cáo tài chính.
- Offline-first, đồng bộ hai chiều, outbox trên thiết bị, đa resort, microservice, message broker, Redis và object storage.
- Đổi ngày/đổi phòng sau khi đặt, đặt hộ khách tại quầy, phân công theo bộ phận, thương lượng nhiều vòng và biểu giá mùa vụ.

Chỉ đưa các ý tưởng này trở lại nếu ba luồng MVP đã hoàn tất, còn thời gian kiểm thử Android, và nhóm cập nhật phạm vi bằng một PR.

## Định nghĩa hoàn thành

Một chức năng chỉ được tính xong khi: màn hình có loading/rỗng/lỗi; API dùng dữ liệu PostgreSQL; quyền và quy tắc trạng thái được kiểm tra ở server; thao tác thành công đọc lại được từ thiết bị Android khác hoặc WebUI phù hợp; unit test và smoke test Android chạy được; và PR đã được review. Bản cuối cài được từ APK/AAB thử nghiệm, server khởi động theo hướng dẫn và dữ liệu demo được khôi phục bằng seed.

## Ưu tiên khi thiếu thời gian

Giữ nguyên tính đúng của đặt phòng và check-in/out. Sau đó giữ dịch vụ và yêu cầu ở mức tối thiểu như bảng trên. Cắt trang trí UI, bộ lọc phụ hoặc dashboard trước khi cắt quy tắc nghiệp vụ hay thay thế API bằng dữ liệu giả.
