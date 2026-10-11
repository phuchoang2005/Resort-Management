# 16 — Product Backlog cho MVP 9 tuần

**Mốc 1: cuối tuần 2 demo UI tương tác với giảng viên.** Demo chính là APK Android: bấm được hành trình Khách, Nhân viên và Admin bằng fixture cục bộ; Waku Admin WebUI cũng có danh sách/form cơ bản. Đây là **prototype tương tác**, chưa phải chức năng nghiệp vụ hoàn tất. **Mốc 2: cuối tuần 9** là MVP dùng NestJS/PostgreSQL làm nguồn dữ liệu chính, Room chỉ làm cache đọc. [Sprint Backlog](17-sprint-backlog.md) phân rã các PBI cho **5 người Android và 1 người NestJS/WebUI**.

## Cách đọc và quy tắc ưu tiên

`D2` = bắt buộc trước demo cuối tuần 2; `F9` = bắt buộc trước bàn giao cuối tuần 9. `S/M/L` là kích thước tương đối để nhóm ước lượng lại khi planning, không phải số giờ cố định. Trong cùng một mốc, làm việc theo phụ thuộc trước; các hạng mục độc lập có thể triển khai song song. Nếu thiếu thời gian, giảm trang trí/bộ lọc phụ trước; không bỏ kiểm tra quyền, chống đặt trùng, hóa đơn hay luồng check-out.

## Trách nhiệm sản phẩm của từng thành viên

Mỗi người có **một vùng code chính**. Một PBI có thể cần nhiều nền tảng; khi đó Sprint Backlog tách thành Issue riêng, mỗi Issue chỉ có **một owner** và một đầu ra kiểm tra được. TV6 là người duy nhất viết NestJS và Waku; TV1–TV5 chỉ viết Android.

| Thành viên | Phạm vi sản phẩm phụ trách | Đầu ra cho demo UI cuối tuần 2 | Đầu ra cho MVP cuối tuần 9 |
|---|---|---|---|
| **TV1 — Android nền/Auth** | `app`, `feature/auth`, `core/network/session/database` dùng chung | APK, điều hướng 3 vai trò, login mẫu, fake repository dùng chung state, lắp route từ TV2–TV5 | Auth/401/logout, Room cache và retry chung, tích hợp APK release; không viết API nghiệp vụ |
| **TV2 — Android Booking/Hóa đơn khách** | Màn tìm/đặt/xem/hủy phòng, màn hóa đơn khách, cache booking/catalog | Hành trình đặt phòng và hóa đơn mẫu của Khách | Booking/giá chốt đọc từ API, lỗi 409, hóa đơn khách và cache booking; test ViewModel booking |
| **TV3 — Android Dịch vụ Khách** | Màn xem slot, đặt/hủy dịch vụ của Khách trong `feature/services` | Xem slot và đặt/hủy dịch vụ mẫu | Service API adapter phía Khách, capacity/giá/trạng thái từ server; test màn dịch vụ |
| **TV4 — Android Nhân viên** | Check-in/out, thanh toán, bảo trì, dịch vụ và yêu cầu phía Nhân viên trong `feature/staff` | Nhận/trả phòng, thu tiền, hoàn thành dịch vụ/việc trên fixture | Staff API adapter, check-in, payment, check-out, hoàn thành dịch vụ/yêu cầu, dọn phòng; test màn vận hành |
| **TV5 — Android Yêu cầu/Admin** | Yêu cầu của Khách và `feature/admin` trên mobile | Gửi/theo dõi yêu cầu; Admin Android list/form loại phòng, phòng, dịch vụ, slot, nhân viên | Request API adapter và Admin CRUD mobile dùng `/admin/*`; kiểm tra sửa ở mobile rồi WebUI tải lại thấy thay đổi |
| **TV6 — NestJS + Waku WebUI** | Toàn bộ `server/` và `admin-web/`, contract API, Prisma/seed | Contract/fixture thống nhất, Waku/Ant Design list/form mẫu | Auth, catalog/Admin, booking, service, request, billing API; migration/seed/test server; Waku CRUD gọi API thật |

Đầu ra giao nhau được chia rõ: **TV6 cung cấp endpoint/DTO và quy tắc trên server; owner Android của feature gọi endpoint, hiển thị state/lỗi và kiểm tra trên APK**. TV1 chỉ sửa các file tích hợp chung khi nhận route/DTO từ TV2–TV5. Ví dụ `PB-13` gồm Issue booking API của TV6 và Issue Android booking của TV2; `PB-19` gồm Issue Waku của TV6 và Issue Admin Android của TV5. PBI chỉ hoàn tất khi cả hai đầu ra kết nối và đọc lại được dữ liệu.

| ID | Mốc / cỡ | Product Backlog Item | Tiêu chí chấp nhận ngắn | Người phụ trách theo đầu ra | Phụ thuộc |
|---|---|---|---|---|---|
| PB-00 | D2 / S | Repo và luồng cộng tác | Có Issue/PR mẫu, owner cho từng module, contract và fixture thống nhất; tài liệu build được | **TV1:** repo/module Android; **TV6:** API contract/fixture | — |
| PB-01 | D2 / M | App shell Android | APK cài được; theme, điều hướng Khách/Nhân viên/Admin, màn đăng nhập demo và thành phần loading/rỗng/lỗi dùng chung | **TV1:** app shell và navigation | — |
| PB-02 | D2 / S | UI đăng ký/đăng nhập | Form kiểm tra dữ liệu cơ bản; tài khoản GUEST/STAFF/ADMIN mẫu chuyển đúng graph; có nút logout | **TV1:** auth UI và phiên mẫu | PB-01 |
| PB-03 | D2 / L | UI tìm/đặt/xem/hủy phòng | Chọn ngày và số khách → thấy phòng mẫu/giá → xác nhận → thấy booking → hủy; UI state đổi nhất quán | **TV2:** booking UI | PB-01 |
| PB-04 | D2 / M | UI dịch vụ khách | Với booking mẫu đã CHECKED_IN: xem dịch vụ/slot, đặt và hủy trước giờ bắt đầu; số chỗ và trạng thái đổi trên màn | **TV3:** dịch vụ phía Khách | PB-01 |
| PB-05 | D2 / M | UI yêu cầu và hóa đơn khách | Với booking mẫu đã CHECKED_IN: gửi yêu cầu văn bản, xem tiến độ; xem hóa đơn phòng/dịch vụ và tổng tiền mẫu | **TV5:** yêu cầu Khách; **TV2:** hóa đơn Khách | PB-01 |
| PB-06 | D2 / L | UI lễ tân nhân viên | Tìm booking mẫu, check-in, xem hóa đơn, ghi nhận thanh toán, check-out; mỗi nút đổi state trình diễn | **TV4:** lễ tân và thanh toán UI | PB-01 |
| PB-07 | D2 / M | UI dịch vụ/yêu cầu/bảo trì nhân viên | Xem lượt dịch vụ, đánh dấu xong; nhận/hoàn thành yêu cầu; chuyển phòng AVAILABLE ↔ MAINTENANCE trên dữ liệu mẫu | **TV4:** toàn bộ màn Nhân viên | PB-01 |
| PB-08 | D2 / L | Admin Android và WebUI tương tác tối thiểu | Cả hai giao diện có điều hướng loại phòng/phòng/dịch vụ/slot/nhân viên; mở list/form và thêm/sửa/bật-tắt một bản ghi mẫu; Waku + Ant Design build được | **TV5:** Admin mobile; **TV6:** Waku WebUI | PB-01 |
| PB-09 | D2 / M | Gói demo UI | Fixture trong fake repository dùng chung state giữa ba role trên APK, không hardcode trong `Screen`; script 5–8 phút có Admin mobile; APK/WebUI chạy không cần server, không có nút chết | **TV1:** APK/script; **TV2:** booking/hóa đơn; **TV3:** dịch vụ Khách; **TV4:** staff; **TV5:** yêu cầu/Admin mobile; **TV6:** WebUI demo | PB-02…08 |
| PB-10 | F9 / L | Nền NestJS/PostgreSQL | Server chạy, Prisma migration/seed lặp lại được, OpenAPI và health endpoint; cấu trúc module theo nghiệp vụ | **TV6:** toàn bộ server nền | PB-00 |
| PB-11 | F9 / M | Xác thực/phân quyền thật | Đăng ký GUEST, login GUEST/STAFF/ADMIN; API chặn sai quyền/chủ sở hữu; Android giữ/xóa phiên đúng | **TV6:** Auth API/RBAC; **TV1:** auth/session Android | PB-10, PB-02 |
| PB-12 | F9 / M | Catalog và Admin API | Admin tạo/sửa/vô hiệu hóa loại phòng, phòng, dịch vụ, slot, nhân viên từ Android **hoặc** WebUI; giao diện còn lại GET thấy thay đổi sau refresh | **TV6:** Admin API và WebUI; **TV5:** Admin Android | PB-10, PB-08 |
| PB-13 | F9 / L | Đặt phòng thật | Tìm theo ngày/sức chứa; POST kiểm tra lại trong transaction, giá chốt, xem/hủy của mình; hai request trùng chỉ một thành công | **TV6:** Booking API/transaction; **TV2:** Booking Android | PB-11, PB-12, PB-03 |
| PB-14 | F9 / M | Room cache và đồng bộ đọc | Catalog/booking/invoice/request đã tải có thể xem lại; mutation chỉ ghi cache sau response thành công; đổi tài khoản xóa cache | **TV1:** Room/session chung; **TV2:** booking mapper | PB-11, PB-13 |
| PB-15 | F9 / M | Check-in và mở hóa đơn | STAFF check-in booking hợp lệ; đổi room OCCUPIED; tạo đúng một invoice/item ROOM cùng transaction | **TV6:** API/transaction; **TV4:** check-in Android; **TV2:** hóa đơn Khách | PB-13, PB-06 |
| PB-16 | F9 / L | Dịch vụ thật | Khách CHECKED_IN đặt/hủy slot, giữ capacity và giá chốt; nhân viên đánh dấu DONE; invoice item cập nhật đúng | **TV6:** Service API; **TV3:** dịch vụ Khách; **TV4:** hoàn thành phía Nhân viên | PB-15, PB-12, PB-04 |
| PB-17 | F9 / L | Yêu cầu hỗ trợ thật | Khách gửi/xem/hủy NEW của mình; một nhân viên nhận/hoàn thành, ghi lịch sử; hai nhân viên tranh việc chỉ một thắng | **TV6:** Request API; **TV5:** yêu cầu Khách; **TV4:** việc Nhân viên | PB-15, PB-05, PB-07 |
| PB-18 | F9 / L | Thanh toán, check-out và dọn phòng | Ghi đủ tiền tại quầy; chặn checkout còn nợ/dịch vụ BOOKED; tạo một việc dọn; hoàn tất dọn đưa room AVAILABLE | **TV6:** Billing/checkout API; **TV4:** vận hành Android | PB-15…17, PB-06 |
| PB-19 | F9 / M | Admin Android và WebUI dùng API thật | Form ở cả hai giao diện gọi cùng NestJS API, hiển thị lỗi validation/conflict; sửa ở một nơi, tải lại nơi kia thấy thay đổi | **TV6:** Waku WebUI; **TV5:** Admin Android | PB-12, PB-08 |
| PB-20 | F9 / M | Mạng yếu, retry và lỗi UI | Timeout không báo thành công; cùng Idempotency-Key cho một ý định; 401 xóa phiên/cache; màn có loading/rỗng/lỗi/Retry | **TV1:** HTTP/session chung; **TV2:** booking; **TV3:** dịch vụ Khách; **TV4:** staff; **TV5:** yêu cầu/Admin | PB-11…18 |
| PB-21 | F9 / L | Kiểm thử nghiệp vụ và quyền | Test chống đặt trùng, capacity, owner, claim race, idempotency, checkout; Android test ViewModel chính và kiểm tra thủ công APK | **TV6:** test API; **TV1:** tích hợp; **TV2:** booking; **TV3:** dịch vụ; **TV4:** staff; **TV5:** yêu cầu/Admin | PB-13…20 |
| PB-22 | F9 / M | Bàn giao | Seed demo, README chạy từ máy mới, APK release thử cài, rehearsal trọn luồng, video/ảnh nếu môn yêu cầu | **TV1:** APK/README Android; **TV2:** booking checklist; **TV3:** service checklist; **TV4:** staff checklist; **TV5:** yêu cầu/Admin checklist; **TV6:** server/WebUI/seed | PB-18…21 |

## Hai Definition of Done khác nhau

**Qua cổng demo UI (PB-01…09):** Android có đủ ba vai trò và chạy không cần NestJS; mọi CTA trong kịch bản dẫn đến phản hồi/điều hướng hợp lý; dữ liệu mẫu nằm sau interface repository để thay bằng API sau demo; form không cho dữ liệu hiển nhiên sai; trạng thái local nhất quán. Nhóm nói rõ với giảng viên đây là dữ liệu mô phỏng, chưa lưu server. Admin WebUI cũng cần tương tác danh sách/form mẫu.

**Hoàn tất chức năng MVP (PB-10…22):** Android → NestJS → PostgreSQL → GET lại kết quả; server kiểm tra quyền/trạng thái và transaction; Room nhận dữ liệu đã xác nhận; có trạng thái loading/rỗng/lỗi, test quy tắc quan trọng, CI/review xanh. Không dùng fake repository trong bản bàn giao. Quy tắc chi tiết ở [nghiệp vụ](02-nghiep-vu.md) và [API contract](06-api-contract.md).

## Đường găng và cắt phạm vi

`PB-01 → PB-03/04/05/06/07/08 → PB-09` quyết định demo cuối tuần 2. `PB-10 → PB-11/12 → PB-13 → PB-15 → PB-16/17 → PB-18 → PB-22` quyết định MVP cuối kỳ. Vì TV6 làm một mình ở server/WebUI, ưu tiên endpoint theo đường găng rồi mới hoàn thiện form quản trị còn lại. Khi một PBI trễ, owner báo trong daily, tách Issue hoặc chuyển người trong phạm vi Android theo [quy trình GitHub](15-github-workflow.md); không thay bằng dữ liệu giả trong bản cuối. Các tính năng ngoài [phạm vi](01-pham-vi.md) không được thêm vào sprint khi đường găng chưa xanh.
