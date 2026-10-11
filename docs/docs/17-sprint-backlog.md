# 17 — Sprint Backlog 9 tuần, demo UI cuối tuần 2

Kế hoạch gồm **4 sprint × 2 tuần**, rồi **tuần 9 ổn định và bàn giao**. Mốc demo UI tương tác với giảng viên là **cuối tuần 2**. ID `PB-xx` trỏ tới [Product Backlog](16-product-backlog.md). Mỗi hàng bên dưới là một Issue gợi ý với **đúng một owner**; người khác có thể review nhưng không cùng chịu trách nhiệm cho đầu ra của Issue. Việc quá 2 ngày nên tách tiếp. [Quy trình GitHub](15-github-workflow.md) quy định vùng code từng người.

| Thành viên | Trách nhiệm xuyên suốt 9 tuần | Bàn giao cho ai |
|---|---|---|
| **TV1 — Android nền/Auth** | App shell, ba role graph, phiên đăng nhập, cache/HTTP dùng chung, lắp route và APK | Cung cấp navigation, DTO/factory và build Android cho TV2–TV5 |
| **TV2 — Android Booking/Hóa đơn khách** | Màn tìm/đặt/xem/hủy phòng, hóa đơn khách, cache booking/catalog | Nhận Booking/Invoice API từ TV6; giao screen/route cho TV1 |
| **TV3 — Android Dịch vụ Khách** | Màn xem slot, đặt/hủy dịch vụ của Khách | Nhận Service API từ TV6; giao screen/route cho TV1 |
| **TV4 — Android Nhân viên** | Check-in/out, thu tiền, bảo trì, hàng đợi dịch vụ/yêu cầu và dọn phòng | Nhận Staff/Billing/Request API từ TV6; giao screen/route cho TV1 |
| **TV5 — Android Yêu cầu/Admin** | Yêu cầu của khách; Admin mobile quản lý loại phòng/phòng/dịch vụ/slot/nhân viên | Nhận Request/Admin API từ TV6; giao screen/route cho TV1 |
| **TV6 — NestJS + Waku WebUI** | Toàn bộ API, Prisma/migration/seed, test backend, Waku Admin WebUI | Giao endpoint/DTO/fixture ổn định cho TV1–TV5; không viết Android |

## Sprint 1 — Tuần 1–2: demo UI ba vai trò trên Android

**Sprint Goal:** Giảng viên thao tác được Khách, Nhân viên và Admin trên APK không cần server; Waku Admin WebUI có list/form mẫu. TV6 chốt contract/fixture và dựng WebUI mẫu; **chưa triển khai nghiệp vụ NestJS/PostgreSQL**.

| Issue | Tuần | Owner | PB | Đầu ra và điều kiện hoàn thành |
|---|---|---|---|---|
| S1-01 Khởi tạo repo Android và quy ước route | W1 | **TV1** | PB-00, 01 | Module Android, branch/Issue mẫu và route contract để TV2–TV5 tạo màn độc lập |
| S1-02 App shell, theme, login mẫu, ba role graph | W1 | **TV1** | PB-01, 02 | APK cài được; GUEST/STAFF/ADMIN vào đúng graph, logout quay về login |
| S1-03 UI tìm/đặt/xem/hủy booking | W1–2 | **TV2** | PB-03 | Chọn ngày/phòng, xác nhận, xem/hủy; state mẫu đổi nhất quán |
| S1-04 UI hóa đơn khách | W2 | **TV2** | PB-05 | Xem tiền phòng/dịch vụ và tổng tiền mẫu theo booking đã chọn |
| S1-05 UI dịch vụ của khách | W1–2 | **TV3** | PB-04 | Xem slot, đặt/hủy dịch vụ trên fixture |
| S1-06 UI lễ tân, dịch vụ và việc nhân viên | W1–2 | **TV4** | PB-06, 07 | Check-in, thu tiền, check-out, bảo trì, hoàn thành dịch vụ và nhận/hoàn thành yêu cầu có phản hồi mẫu |
| S1-07 UI yêu cầu của khách | W1–2 | **TV5** | PB-05 | Gửi yêu cầu, xem tiến độ và trạng thái rỗng/lỗi mẫu |
| S1-08 UI Admin trên Android | W1–2 | **TV5** | PB-08 | Có điều hướng/list/form loại phòng, phòng, dịch vụ, slot, nhân viên; sửa một bản ghi mẫu thấy đổi trên APK |
| S1-09 API contract, enum và fixture chung | W1 | **TV6** | PB-00 | JSON mẫu cho ba vai trò, ID/enum thống nhất với Android và Waku; các owner xác nhận contract |
| S1-10 Waku Admin WebUI mẫu | W1–2 | **TV6** | PB-08 | Ant Design list/form mẫu, thêm/sửa/bật-tắt một bản ghi; build production được |
| S1-11 Tích hợp fake repository và xuất APK demo | W2 | **TV1** | PB-09 | Fake state dùng chung giữa ba vai trò trên APK; các route của TV2–TV5 được lắp, không có nút chết |

**Rehearsal của cả nhóm** là buổi kiểm tra sản phẩm, không phải một Issue có nhiều owner. TV2 thử booking/hóa đơn, TV3 thử dịch vụ Khách, TV4 thử toàn bộ màn Nhân viên, TV5 thử yêu cầu Khách/Admin mobile, TV6 thử Waku/fixture, TV1 chạy script 5–8 phút và phát APK. Mỗi người mở bug Issue cho phần mình nếu phát hiện lỗi.

**Kịch bản demo:** Admin Android sửa giá phòng mẫu → Khách xem giá/đặt phòng trên cùng APK → Nhân viên check-in → Khách đặt dịch vụ/gửi yêu cầu → Nhân viên hoàn thành, thu tiền, check-out → Admin mở Waku WebUI và thao tác form mẫu. Android và Waku dùng fixture cục bộ độc lập ở Sprint 1; nhóm nói rõ chưa có đồng bộ qua server.

**Cổng Sprint 1:** APK thử được trên thiết bị khác máy phát triển; ba graph có phản hồi thao tác, ít nhất một ví dụ trạng thái rỗng/lỗi; fixture nằm sau interface repository, không hardcode trong `Screen`.

## Sprint 2 — Tuần 3–4: nền dữ liệu thật, auth, catalog và booking

**Sprint Goal:** TV6 triển khai server theo thứ tự nền → auth → catalog → booking. Mỗi Android owner chỉ nối feature của mình sau khi endpoint tương ứng ổn định.

| Issue | Tuần | Owner | PB | Đầu ra và điều kiện hoàn thành |
|---|---|---|---|---|
| S2-01 NestJS/Prisma, migration, seed, OpenAPI | W3 | **TV6** | PB-10 | DB tạo từ đầu; health/OpenAPI/seed chạy lặp lại |
| S2-02 Auth API và RBAC | W3 | **TV6** | PB-11 | GUEST đăng ký, ba role login; sai quyền/chủ sở hữu bị 403 |
| S2-03 Android auth/session/role guard | W3–4 | **TV1** | PB-11, 14 | Login thật, DataStore phiên, logout/401 xóa token/cache; chỉ mở graph đúng role |
| S2-04 Catalog/Admin API lõi | W3–4 | **TV6** | PB-12 | Room type/room/service GET/POST/PATCH và validation/409; slot/staff CRUD tiếp ở Sprint 4 |
| S2-05 Waku đọc/sửa catalog lõi | W4 | **TV6** | PB-19 | Form Waku gọi API thật; sửa giá rồi GET trả giá mới |
| S2-06 Admin Android đọc/sửa catalog lõi | W4 | **TV5** | PB-19 | Form mobile gọi đúng `/admin/*`, hiển thị 400/409; refresh thấy thay đổi từ Waku |
| S2-07 Booking API và test tranh phòng | W4 | **TV6** | PB-13 | Tìm/đặt/xem/hủy; hai POST tranh phòng chỉ một thành công, giữ giá chốt |
| S2-08 Android booking nối API | W4 | **TV2** | PB-13, 14 | Màn cũ dùng API thật, 409 báo phòng hết, success đọc lại booking server và ánh xạ vào cache |
| S2-09 Room cache catalog/booking | W4 | **TV1** | PB-14 | Upsert chỉ từ response server; đổi tài khoản xóa cache |
| S2-10 Chuẩn bị repository dịch vụ | W4 | **TV3** | PB-16 | `ServiceRepository`/DTO và UI state dùng contract đã chốt; vẫn dùng fake adapter đến Sprint 3 |
| S2-11 Chuẩn bị repository staff | W4 | **TV4** | PB-15, 18 | Interface check-in/invoice/payment/check-out và state lỗi được chốt; chưa tự viết endpoint |
| S2-12 Chuẩn bị repository yêu cầu | W4 | **TV5** | PB-17 | Interface gửi/hủy/nhận/hoàn thành và history theo contract; chưa tự viết endpoint |

**Cổng Sprint 2:** TV6 chứng minh hai tài khoản tranh phòng cho một `409 ROOM_UNAVAILABLE`; TV2 chứng minh Android đọc lại booking sau restart; TV5 sửa catalog trên mobile rồi TV6 tải lại trên Waku thấy dữ liệu mới. TV1 kiểm tra không có cache ghi dự đoán.

## Sprint 3 — Tuần 5–6: check-in, dịch vụ và yêu cầu thật

**Sprint Goal:** TV6 lần lượt mở API check-in/invoice → dịch vụ → yêu cầu. TV2–TV5 nối đúng các màn mình sở hữu; TV1 mở rộng cache dùng chung.

| Issue | Tuần | Owner | PB | Đầu ra và điều kiện hoàn thành |
|---|---|---|---|---|
| S3-01 Server check-in và invoice ROOM | W5 | **TV6** | PB-15 | Booking CHECKED_IN, room OCCUPIED, invoice/item ROOM cùng transaction |
| S3-02 Android staff check-in | W5 | **TV4** | PB-15 | Check-in thật; UI báo lỗi phòng bẩn/bảo trì và tải lại trạng thái |
| S3-03 Android hóa đơn khách | W5 | **TV2** | PB-15 | Invoice đọc từ API; khách thấy item ROOM sau check-in trên máy khác |
| S3-04 Server dịch vụ và test capacity | W5–6 | **TV6** | PB-16 | Đặt/hủy/hoàn thành, giữ capacity/giá; invoice item cập nhật đúng |
| S3-05 Android dịch vụ Khách dùng API thật | W5–6 | **TV3** | PB-16 | Khách đặt/hủy; remaining/status từ response server |
| S3-06 Server yêu cầu, claim race và history | W6 | **TV6** | PB-17 | Khách chỉ xem của mình; hai staff tranh nhận chỉ một thắng |
| S3-07 Android yêu cầu của khách | W6 | **TV5** | PB-17 | Gửi/xem/hủy NEW, tải lại thấy lịch sử và lỗi đúng |
| S3-08 Android hàng đợi dịch vụ nhân viên | W5–6 | **TV4** | PB-16 | Xem lượt đặt và đánh dấu hoàn thành qua Staff API; trạng thái cập nhật sau refresh |
| S3-09 Android hàng đợi yêu cầu nhân viên | W6 | **TV4** | PB-17 | Nhận/hoàn thành qua API, xử lý 409 khi người khác đã nhận |
| S3-10 Cache aggregate đã nối API | W5–6 | **TV1** | PB-14 | Booking/invoice/service/request đã tải có thể xem lại; logout xóa cache |

**Cổng Sprint 3:** TV4 check-in, TV3 đặt dịch vụ phía Khách, TV5 gửi yêu cầu, TV4 hoàn thành dịch vụ/yêu cầu phía Nhân viên; TV2 tải lại invoice khách. TV6 chạy test capacity/claim race; TV1 xác nhận cache chỉ phản ánh response đã được server xác nhận.

## Sprint 4 — Tuần 7–8: check-out, Admin đầy đủ và ổn định

**Sprint Goal:** đóng chu trình lưu trú bằng dữ liệu thật; Admin Android/Waku dùng cùng API cho đủ năm nhóm dữ liệu; xử lý retry/quyền và chuẩn bị bản nộp.

| Issue | Tuần | Owner | PB | Đầu ra và điều kiện hoàn thành |
|---|---|---|---|---|
| S4-01 Server thanh toán/check-out/việc dọn | W7 | **TV6** | PB-18 | Chặn còn nợ/BOOKED, tạo đúng một request dọn, room DIRTY → AVAILABLE khi hoàn thành |
| S4-02 Android thu tiền, check-out, dọn phòng | W7 | **TV4** | PB-18 | Staff xử lý trọn luồng; không báo thành công trước response server |
| S4-03 Server Admin slot/staff CRUD | W7 | **TV6** | PB-12 | GET/POST/PATCH, validation/409 cho slot và tài khoản nhân viên |
| S4-04 Waku hoàn thiện Admin API | W7–8 | **TV6** | PB-19 | Form đủ loại phòng/phòng/dịch vụ/slot/nhân viên, build production được |
| S4-05 Admin Android hoàn thiện slot/staff | W7–8 | **TV5** | PB-19 | Mobile tạo/sửa/vô hiệu hóa, Waku refresh thấy thay đổi và ngược lại |
| S4-06 HTTP retry, 401 và cache chung | W7 | **TV1** | PB-20 | Cùng Idempotency-Key cho một ý định; timeout không báo thành công; 401 xóa phiên/cache |
| S4-07 Lỗi mạng/loading/retry booking, hóa đơn | W7–8 | **TV2** | PB-20, 21 | Màn booking/invoice xử lý timeout/409; ViewModel test chính xanh |
| S4-08 Lỗi mạng/loading/retry dịch vụ Khách | W7–8 | **TV3** | PB-20, 21 | Màn đặt/hủy không trừ slot dự đoán; test trạng thái chính xanh |
| S4-09 Lỗi mạng/loading/retry staff | W7–8 | **TV4** | PB-20, 21 | Check-in/out/payment/dịch vụ/yêu cầu không báo thành công khi timeout; thử APK trọn luồng staff |
| S4-10 Lỗi mạng/loading/retry yêu cầu/Admin | W7–8 | **TV5** | PB-20, 21 | Form giữ dữ liệu khi 400/409; request/Android Admin test và thử thao tác chéo Waku |
| S4-11 Test API nghiệp vụ và quyền | W8 | **TV6** | PB-21 | Test tranh phòng, capacity, owner, claim race, idempotency, checkout xanh |
| S4-12 Android release candidate | W8 | **TV1** | PB-22 | APK cài được từ bản build release candidate; hướng dẫn API URL rõ ràng |

**Cổng Sprint 4:** TV6 khởi tạo seed; TV5 cấu hình Admin mobile và đối chiếu Waku; TV2 đặt phòng; TV4 check-in; TV3 dùng dịch vụ; TV5 gửi yêu cầu; TV4 thu tiền/check-out/dọn phòng. TV1 chạy lại APK trên thiết bị khác. Không sửa DB bằng tay hoặc dùng fake response.

## Tuần 9 — Ổn định và bàn giao

Không nhận feature mới. Mỗi người có đầu ra cuối riêng:

| Owner | Bàn giao tuần 9 |
|---|---|
| **TV1** | APK, cấu hình API URL, README Android, bản ghi lỗi tích hợp đã đóng |
| **TV2** | Checklist booking/hóa đơn khách, test 409 và dữ liệu còn sau restart |
| **TV3** | Checklist Khách xem slot, đặt/hủy dịch vụ và invoice item sau refresh |
| **TV4** | Checklist Nhân viên check-in, hoàn thành dịch vụ/yêu cầu, tiền, check-out, việc dọn và trạng thái phòng |
| **TV5** | Checklist yêu cầu và Admin mobile ↔ Waku; quyền ADMIN trên Android |
| **TV6** | Seed/README NestJS + Waku, test API, bản build WebUI và tài khoản demo |

Một người ngoài nhóm làm theo README trên máy sạch; cả nhóm rehearsal và chuẩn bị video dự phòng. Hoàn thành khi PB-22 đạt tiêu chí và có tag bản nộp (`v1.0-course-demo` nếu nhóm thống nhất).

## Nhịp làm việc

- **Planning đầu sprint:** tạo Issue theo bảng, ghi đúng một assignee; TV6 ưu tiên API trên đường găng rồi mới đến WebUI. Một người tối đa một Issue đang làm.
- **Daily 10 phút:** owner báo đầu ra, phụ thuộc endpoint/DTO và lỗi đang chặn. Khi TV6 chưa có API, Android dùng fake adapter cùng interface, nhưng bản cuối phải thay bằng API thật.
- **Review mỗi tuần:** mỗi owner trình diễn đầu ra của mình; TV1 ghép APK, TV6 trình diễn API/WebUI. Retrospective 15 phút để chỉnh cách phối hợp.
- **Đổi phạm vi:** cập nhật [Product Backlog](16-product-backlog.md) và [API contract](06-api-contract.md) khi cần; không thêm màn/backend ngoài phạm vi làm trễ mốc.
