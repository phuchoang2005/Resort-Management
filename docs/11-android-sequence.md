# 11 — Sequence Diagram ứng dụng Android

Các sơ đồ mô tả đường đi từ Jetpack Compose đến NestJS/PostgreSQL và Room. HTTP client, database và kho token là hạ tầng Android nằm sau repository/session boundary. `POST/PATCH` chỉ được coi là thành công khi server xác nhận; Room nhận **response server** hoặc kết quả GET sau đó. Các nhánh `409` giữ nguyên trạng thái local và hiển thị thông báo có thể hiểu. Endpoint chi tiết nằm tại [API contract](06-api-contract.md).

## S1. Đăng nhập, khởi tạo phiên và điều hướng theo vai trò

```mermaid
sequenceDiagram
  actor U as Người dùng
  participant UI as LoginScreen
  participant VM as LoginViewModel
  participant R as AuthRepository
  participant API as NestJS Auth API
  participant SM as SessionManager
  participant S as SecureSessionStore
  participant DB as Room cache
  participant NAV as AppNavHost dùng chung
  U->>UI: Nhập email và mật khẩu
  UI->>VM: login(credentials)
  VM->>R: login(credentials)
  R->>API: POST /auth/login
  alt Sai thông tin hoặc tài khoản khóa
    API-->>R: 401/403
    R-->>VM: AuthError
    VM-->>UI: Error + cho thử lại
  else Thành công
    API-->>R: token + user(id, role)
    R->>SM: onLogin(token, user)
    SM->>DB: clearAll nếu đổi tài khoản
    SM->>S: save(token, userId, role)
    R-->>VM: Authenticated(role)
    VM-->>NAV: mở graph GUEST, STAFF hoặc ADMIN
    NAV-->>UI: màn hình chính theo vai trò
  end
```

Admin đăng nhập trên Android bằng tài khoản do seed/quản trị tạo và vào graph ADMIN; cùng tài khoản có thể đăng nhập Waku WebUI. Đăng ký khách cũng qua `AuthRepository` với `POST /auth/register`, sau đó đăng nhập; không cho client tự chọn vai trò `STAFF/ADMIN`.

## S2. Xem cache, tìm phòng và đặt phòng

```mermaid
sequenceDiagram
  actor G as Khách
  participant UI as SearchRoomsScreen
  participant VM as SearchRoomsViewModel
  participant R as BookingRepository
  participant L as Room/Booking DAO
  participant API as NestJS Booking API
  participant PG as PostgreSQL
  G->>UI: Mở màn hình
  UI->>VM: loadCatalog()
  VM->>R: observeCatalogAndRefresh()
  R->>L: đọc catalog đã tải
  L-->>R: cache hoặc rỗng
  R-->>VM: dữ liệu cache + lastSync
  R->>API: GET /room-types
  API-->>R: danh mục mới
  R->>L: upsert catalog trong transaction
  L-->>VM: Flow cập nhật UI
  G->>UI: Chọn ngày và số khách
  UI->>VM: search(criteria)
  VM->>R: searchAvailable(criteria)
  R->>API: GET /rooms/available
  API->>PG: loại phòng hết chỗ / trùng ngày
  PG-->>API: phòng hợp lệ
  API-->>R: AvailableRoom[] + giá tạm tính
  R-->>VM: kết quả từ server
  G->>UI: Chọn phòng, xác nhận
  UI->>VM: createBooking(roomId, dates, guests)
  VM->>R: createBooking + Idempotency-Key
  R->>API: POST /bookings
  API->>PG: transaction khóa room, kiểm tra giao nhau, insert
  alt Phòng vừa bị người khác đặt
    PG-->>API: conflict
    API-->>R: 409 ROOM_UNAVAILABLE
    R-->>VM: RoomUnavailable
    VM-->>UI: báo hết phòng và tải lại
  else Đặt thành công
    PG-->>API: booking CONFIRMED + giá chốt
    API-->>R: 201 Booking
    R->>L: upsert booking từ response
    R-->>VM: Booking mới
    VM-->>UI: chuyển sang chi tiết
  end
```

Màn tìm phòng không tự tính khả dụng từ SQLite. Giá tạm tính chỉ để hiển thị; giá chốt là response `POST /bookings`.

## S3. Xem và hủy booking trước check-in

```mermaid
sequenceDiagram
  actor G as Khách
  participant VM as MyBookingsViewModel
  participant R as BookingRepository
  participant L as Booking DAO
  participant API as NestJS Booking API
  participant PG as PostgreSQL
  G->>VM: Mở danh sách của tôi
  VM->>R: observeMineAndRefresh()
  R->>L: observe bookings cache
  L-->>VM: danh sách cache
  R->>API: GET /bookings/mine
  API-->>R: danh sách mới
  R->>L: replace/upsert theo phiên
  L-->>VM: danh sách mới
  G->>VM: Hủy booking đã chọn
  VM->>R: cancel(id)
  R->>API: POST /bookings/{id}/cancel
  API->>PG: kiểm tra guestId, CONFIRMED và ngày bắt đầu
  alt Không có quyền hoặc sai trạng thái
    API-->>R: 403/409 INVALID_STATE
    R-->>VM: lỗi, giữ cache cũ
  else Hủy hợp lệ
    PG-->>API: status CANCELLED
    API-->>R: Booking mới
    R->>L: upsert response
    L-->>VM: cập nhật màn hình
  end
```

## S4. Nhân viên check-in và mở hóa đơn

```mermaid
sequenceDiagram
  actor E as Nhân viên
  participant UI as StaffBookingsScreen
  participant VM as StaffBookingsViewModel
  participant R as StaffRepository
  participant API as NestJS Staff API
  participant PG as PostgreSQL
  participant L as Booking/Invoice DAO
  E->>UI: Tìm booking và xem chi tiết
  UI->>VM: loadBooking(id)
  VM->>R: getBooking(id)
  R->>API: GET /bookings/{id}
  API-->>R: booking + trạng thái phòng
  R->>L: upsert dữ liệu đọc
  R-->>VM: chi tiết mới
  E->>UI: Xác nhận check-in
  UI->>VM: checkIn(id)
  VM->>R: checkIn(id)
  R->>API: POST /staff/bookings/{id}/check-in
  API->>PG: transaction kiểm tra ngày + room AVAILABLE
  alt Phòng bẩn/bảo trì/đã có khách
    API-->>R: 409 INVALID_STATE
    R-->>VM: lỗi và tải lại booking/room
  else Hợp lệ
    PG-->>API: booking CHECKED_IN + room OCCUPIED + invoice ROOM
    API-->>R: Booking mới
    R->>API: GET /bookings/{id}/invoice
    API-->>R: Invoice
    R->>L: upsert booking + invoice transaction
    R-->>VM: hiển thị trạng thái mới
  end
```

## S5. Đặt, hủy và hoàn thành dịch vụ

```mermaid
sequenceDiagram
  actor G as Khách
  actor E as Nhân viên
  participant VM as ServiceCatalogViewModel
  participant SVM as StaffServicesViewModel
  participant R as ServiceRepository
  participant SR as StaffRepository
  participant API as NestJS Service API
  participant PG as PostgreSQL
  participant L as Service/Invoice DAO
  G->>VM: Mở dịch vụ và chọn ngày
  VM->>R: loadServicesAndSlots(date)
  R->>API: GET /services và /services/{id}/slots
  API-->>R: catalog + slot remaining
  R->>L: upsert catalog/slot
  R-->>VM: hiển thị danh sách
  G->>VM: Đặt slot cho booking đang lưu trú
  VM->>R: book(bookingId, slotId, key)
  R->>API: POST /bookings/{id}/services
  API->>PG: transaction khóa slot, kiểm tra capacity, thêm item hóa đơn
  alt Hết chỗ hoặc hóa đơn đã thanh toán
    API-->>R: 409 SERVICE_FULL/INVALID_STATE
    R-->>VM: lỗi và tải lại slot
  else Thành công
    API-->>R: ServiceBooking BOOKED
    R->>API: GET booking services + invoice
    API-->>R: dữ liệu server mới
    R->>L: upsert aggregate
    R-->>VM: xác nhận đặt
  end
  opt Khách hủy trước giờ bắt đầu
    G->>VM: Hủy lượt dịch vụ
    VM->>R: cancel(serviceBookingId)
    R->>API: POST /service-bookings/{id}/cancel
    API->>PG: transaction hủy lượt + vô hiệu item hóa đơn
    API-->>R: CANCELLED hoặc 409 SERVICE_ALREADY_STARTED
    R->>API: GET booking services + invoice nếu thành công
    API-->>R: dữ liệu mới
    R->>L: upsert aggregate nếu thành công
  end
  opt Nhân viên hoàn thành lượt còn BOOKED
    E->>SVM: Hoàn thành lượt dịch vụ
    SVM->>SR: completeService(serviceBookingId)
    SR->>API: POST /staff/service-bookings/{id}/complete
    API->>PG: BOOKED sang DONE có điều kiện
    API-->>SR: DONE hoặc 409 INVALID_STATE
    SR-->>SVM: kết quả, tải lại danh sách
    SVM-->>E: hiển thị kết quả
  end
```

## S6. Khách gửi yêu cầu, nhân viên nhận và xử lý

```mermaid
sequenceDiagram
  actor G as Khách
  actor E as Nhân viên
  participant CVM as CreateRequestViewModel
  participant GVM as MyRequestsViewModel
  participant DVM as RequestDetailViewModel
  participant EVM as StaffRequestsViewModel
  participant GR as RequestRepository
  participant SR as StaffRepository
  participant API as NestJS Request API
  participant PG as PostgreSQL
  participant L as Request DAO
  G->>CVM: gửi yêu cầu từ màn CreateRequest
  CVM->>GR: create(bookingId, type, description, key)
  GR->>API: POST /bookings/{id}/requests
  API->>PG: kiểm tra guest đang lưu trú, insert NEW + history
  API-->>GR: SupportRequest NEW
  GR->>L: upsert response
  GR-->>CVM: request NEW
  CVM-->>G: hiển thị NEW
  E->>EVM: mở danh sách yêu cầu
  EVM->>SR: loadRequests()
  SR->>API: GET /staff/requests?status=NEW
  API-->>SR: danh sách mới
  E->>EVM: nhận yêu cầu
  EVM->>SR: claim(requestId)
  SR->>API: POST /staff/requests/{id}/claim
  API->>PG: update khi status=NEW + history
  alt Nhân viên khác đã nhận
    API-->>SR: 409 REQUEST_ALREADY_CLAIMED
    SR-->>EVM: tải lại danh sách
  else Nhận thành công
    API-->>SR: IN_PROGRESS + assignedTo
    SR-->>EVM: mở chi tiết
    E->>EVM: hoàn thành yêu cầu
    EVM->>SR: complete(requestId)
    SR->>API: POST /staff/requests/{id}/complete
    API->>PG: kiểm tra assignedTo, đổi DONE + history
    API-->>SR: DONE
    G->>GVM: mở lại hoặc bấm tải lại
    GVM->>GR: refresh(bookingId)
    GR->>API: GET /bookings/{id}/requests
    API-->>GR: trạng thái + history mới
    GR->>L: upsert request + history
    L-->>GVM: tiến độ mới
    GVM-->>G: hiển thị tiến độ mới
  end
  opt Khách hủy khi còn NEW
    G->>DVM: hủy yêu cầu còn NEW
    DVM->>GR: cancel(requestId)
    GR->>API: POST /requests/{id}/cancel
    API-->>GR: CANCELLED hoặc 409 INVALID_STATE
    GR->>L: upsert response nếu thành công
  end
```

## S7. Thanh toán tại quầy, check-out và dọn phòng

```mermaid
sequenceDiagram
  actor E as Nhân viên
  participant UI as Invoice/CheckOutScreen
  participant VM as InvoiceViewModel
  participant SVM as StaffRequestsViewModel
  participant R as StaffRepository
  participant API as NestJS Billing/Staff API
  participant PG as PostgreSQL
  participant L as Booking/Invoice/Request DAO
  E->>UI: Xem hóa đơn booking
  UI->>VM: loadInvoice(id)
  VM->>R: loadInvoice(id)
  R->>API: GET /bookings/{id}/invoice
  API-->>R: items, totalVnd, paidVnd, balanceVnd
  R->>L: upsert invoice và items
  R-->>VM: tổng và số dư
  VM-->>UI: hiển thị hóa đơn
  E->>UI: Chọn CASH hoặc TRANSFER
  UI->>VM: recordPayment(id, method, key)
  VM->>R: recordPayment(id, method, key)
  R->>API: POST /staff/bookings/{id}/record-payment
  API->>PG: transaction kiểm tra dịch vụ DONE, số dư và key
  alt Chưa thể thanh toán
    API-->>R: 409 INVALID_STATE/PAYMENT_REQUIRED
    R-->>VM: lỗi cần tải lại
    VM-->>UI: thông báo và tải lại
  else Đã ghi đủ số dư
    API-->>R: PaymentRecord + Invoice mới
    R->>L: upsert invoice response
    E->>UI: Xác nhận check-out
    UI->>VM: checkOut(id)
    VM->>R: checkOut(id)
    R->>API: POST /staff/bookings/{id}/check-out
    API->>PG: transaction booking CHECKED_OUT, room DIRTY, request CHECKOUT NEW
    API-->>R: booking + request mới
    R->>L: upsert booking + request
    R-->>VM: check-out thành công
    VM-->>UI: hiển thị kết quả
  end
  E->>SVM: mở danh sách yêu cầu dọn phòng
  SVM->>R: loadRequests()
  R->>API: GET /staff/requests?status=NEW
  API-->>R: request CHECKOUT
  E->>SVM: claim rồi complete request dọn
  SVM->>R: claim rồi complete
  R->>API: POST claim rồi POST complete
  API->>PG: transaction request DONE + room AVAILABLE
  API-->>R: request DONE
  R->>API: GET /bookings/{id}
  API-->>R: booking kèm trạng thái room mới
  R->>L: upsert dữ liệu mới
```

## S8. Mất mạng, retry an toàn và logout

```mermaid
sequenceDiagram
  actor U as Người dùng
  participant VM as FeatureViewModel
  participant R as Repository
  participant API as NestJS API
  participant L as Room cache
  participant S as SessionManager
  U->>VM: Gửi POST với một ý định ghi
  VM->>R: submit(payload, stableKey)
  R->>API: POST + Idempotency-Key
  alt Timeout hoặc mất kết nối sau khi gửi
    R-->>VM: Chưa xác nhận, không báo thành công
    VM-->>U: hiển thị Retry/tải lại
    U->>VM: Thử lại cùng ý định
    VM->>R: submit(payload, cùng stableKey)
    R->>API: POST cùng key/body
    API-->>R: response cũ nếu lần đầu đã commit
  else Server xác nhận
    API-->>R: response mới
  end
  R->>L: upsert chỉ từ response đã xác nhận
  L-->>VM: state mới
  opt API trả 401 hoặc người dùng logout
    R->>S: onUnauthorized() hoặc logout()
    S->>L: clearAll cache
    S->>S: xóa token Keystore
    S-->>U: quay về đăng nhập
  end
```

Nếu request chưa bao giờ tới server, retry cùng key tạo một bản ghi mới; nếu server đã commit nhưng response mất, retry trả cùng kết quả. Với mutation không tạo bản ghi (check-in/out, claim/complete, cancel), server kiểm tra trạng thái hiện tại và client GET lại để xác minh trước khi cho người dùng gửi tiếp. Khi offline, app chỉ xem cache đã có và dán nhãn thời điểm tải; không cho gửi mutation.

## S9. Admin mobile/WebUI cập nhật dữ liệu và nhân viên đổi trạng thái phòng

```mermaid
sequenceDiagram
  actor A as Admin mobile
  participant AM as AdminViewModel
  participant AR as AdminRepository
  actor W as Admin WebUI
  actor E as Nhân viên mobile
  participant VM as RoomStatusViewModel
  participant SR as StaffRepository
  participant API as NestJS Catalog API
  participant PG as PostgreSQL
  participant L as Catalog DAO
  A->>AM: Sửa giá/trạng thái bản ghi
  AM->>AR: save(payload)
  AR->>API: PATCH /admin/room-types/{id} hoặc /admin/rooms/{id}
  API->>PG: xác thực ADMIN, validate và ghi dữ liệu nền
  alt Sai quyền hoặc dữ liệu không hợp lệ
    API-->>AR: 403/400/409
    AR-->>AM: lỗi, giữ form
    AM-->>A: hiển thị lỗi và cho sửa
  else Thành công
    API-->>AR: bản ghi đã lưu
    AR-->>AM: cập nhật từ response server
    AM-->>A: danh sách mới
    W->>API: GET /admin/room-types hoặc /admin/rooms
    API-->>W: cùng bản ghi mới
  end
  E->>VM: Mở màn phòng, tải lại
  VM->>SR: loadRooms()
  SR->>API: GET /staff/rooms
  API-->>SR: dữ liệu mới từ server
  SR->>L: upsert cache
  L-->>E: hiển thị dữ liệu mới
  E->>VM: Chuyển AVAILABLE sang MAINTENANCE
  VM->>SR: changeRoomStatus(id, MAINTENANCE)
  SR->>API: PATCH /rooms/{id}/status
  API->>PG: kiểm tra trạng thái hiện tại
  alt Room OCCUPIED hoặc DIRTY
    API-->>SR: 409 INVALID_STATE
    SR-->>VM: giữ trạng thái cũ, tải lại
    VM-->>E: hiển thị lỗi
  else Room AVAILABLE
    API-->>SR: Room MAINTENANCE
    SR->>L: upsert response
    SR-->>VM: room MAINTENANCE
    VM-->>E: hiển thị MAINTENANCE
  end
```

Admin có thể tạo/sửa/vô hiệu hóa loại phòng, phòng, dịch vụ, slot và tài khoản nhân viên trên **Android hoặc WebUI** qua cùng `/admin/*` API. Ví dụ trên dùng phòng/loại phòng; các form còn lại theo cùng mẫu request/response/lỗi. Thay đổi không tự đẩy realtime đến client còn lại; tải lại khi mở hoặc bấm Refresh. Nhân viên chỉ được chuyển `AVAILABLE ↔ MAINTENANCE`, không dùng nút này để bỏ qua dọn phòng.

## S10. Gửi tin tức thì và nhận thông báo Android

```mermaid
sequenceDiagram
  participant A as Android người gửi
  participant N as NestJS
  participant D as PostgreSQL
  participant F as ntfy nội bộ
  participant B as Android người nhận
  opt Có ảnh, video hoặc âm thanh
    A->>N: Upload media với khóa riêng
    N-->>A: Attachment đã lưu trên volume
  end
  A->>N: POST tin với khóa gửi và attachmentId nếu có
  N->>D: Kiểm quyền và commit tin cùng việc push
  N-->>A: Message đã lưu
  opt Socket người nhận đang kết nối
    N-->>B: message.created qua WSS
    B->>B: Cập nhật hội thoại theo seq
  end
  N->>F: Worker gửi ID tới bản cài của người nhận
  F-->>B: Distributor chuyển tín hiệu UnifiedPush
  opt App ở nền và được phép thông báo
    B->>B: Hiện thông báo và xử lý thao tác chạm
    B->>N: GET lịch sử sau khi kiểm phiên
  end
```

Ba cặp quyền dùng cùng trình tự. Khi socket gián đoạn, người nhận kết nối lại và lấy các tin sau seq đã đọc từ server.
