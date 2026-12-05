# 19 — Rà soát Android và đề xuất Routing & Navigation

Rà soát mã tại `../android` ngày 14/11/2026. Đây là đánh giá tĩnh và đề xuất triển khai cho Sprint 2–4; chưa coi các lớp hoặc màn hình có tên tương ứng là chức năng đã nối vào ứng dụng. [Nghiệp vụ](02-nghiep-vu.md), [API](06-api-contract.md) và [ba use case resort](20-resort-usecases.md) là nguồn quy tắc.

## Tình trạng thực tế và thứ tự refactor

| Ưu tiên | Quan sát trong mã | Hệ quả | Thay đổi và tiêu chí xong |
|---|---|---|---|
| P0 | `app/.../navigation/AppNavHost.kt` chỉ đăng ký login, yêu cầu của khách và Admin; `guest_home`/`staff_home` dùng `RoleHome` placeholder. Các `SearchRoomsRoute`, `MyBookingsRoute`, `ServiceCatalogRoute` và màn staff đã tồn tại nhưng không có đường đi trong app. | Khách không thể hoàn thành luồng phòng/dịch vụ; nhân viên không thể vận hành từ APK. | Lắp graph theo mục dưới, kiểm tra từng CTA bằng navigation test và thao tác Back. |
| P0 | `SessionManager` chỉ có `MutableStateFlow` trong bộ nhớ; `SecureSessionStore` là interface rỗng; `AuthRepository` dùng tài khoản mẫu và không kiểm tra mật khẩu. | Mở lại app mất phiên; logout/401 không xóa token/cache; demo chưa chứng minh auth thật. | Bổ sung trạng thái `Restoring/Unauthenticated/Authenticated(role)`; triển khai kho token bảo mật, `/auth/me`, logout/401 xóa dữ liệu theo tài khoản. |
| P0 | `ApiClientFactory`, `AppDatabase`, `BookingApi`, `ServiceApi`, `RequestApi`, các `Default*Repository` booking/service/staff vẫn là stub. `RequestFeatureFactory` và `AdminFeatureFactory` cấp repository trong bộ nhớ. | Tên lớp gợi cảm giác đã nối API nhưng mọi dữ liệu quan trọng vẫn là fixture hoặc chưa hoạt động. | Đi theo lát cắt API → DTO/mapper → Room (chỉ dữ liệu server xác nhận) → repository → ViewModel → route; thay wiring ở `AppContainer`, giữ fake cho preview/test. |
| P1 | `ServiceCatalogRoute` tự tạo fake và singleton `ServiceWorkflowDemoRepositoryProvider`; lịch sử hiện bằng `showHistory` trong `remember`. | Dữ liệu có thể lẫn phiên; Back và khôi phục tiến trình không có route thật. | Inject repository từ app; tạo destination lịch sử/chi tiết bằng ID; bỏ singleton runtime. |
| P1 | `RegisterRoute`, các `Staff*Route/ViewModel` và `DefaultStaffRepository` còn stub; test `RouteGuardTest` chỉ kiểm `graphFor`. | Có màn thiết kế nhưng chưa có luồng đăng ký và điều hướng/guard thực tế. | Hoàn thiện theo lát cắt ưu tiên; kiểm route trực tiếp, logout, đổi vai trò, back và process recreation. |
| P2 | Nhiều module có DTO/entity/screen nhưng thiếu hợp đồng trạng thái đồng nhất; UI demo và API model đang trộn trong service. | Dễ nhân đôi logic khi thêm ba use case resort. | Giữ `Route → ViewModel → Repository → API/Room`; tách model nghiệp vụ khỏi DTO/cache, tạo mapper có test cho nhánh lỗi. |

Không cần đổi toàn bộ kiến trúc hoặc thêm DI framework. `AppContainer` hiện có phù hợp để lắp dependency một chỗ; feature nhận repository interface và callback điều hướng. Refactor theo luồng đang làm, không di chuyển hàng loạt file trong một PR.

## Cây route đích

```text
bootstrap                         khôi phục phiên; không có CTA nghiệp vụ
auth/login → auth/register         đăng ký chỉ dành cho khách
guest                             bốn điểm đến cấp cao: Khám phá | Lưu trú | Dịch vụ | Hỗ trợ
  explore                          trang đầu theo trạng thái kỳ ở, địa điểm resort
    places/{placeId}               chi tiết, nút Mở bản đồ ngoài app
  stays                            lịch sử/đặt phòng đang hiệu lực
    search → room/{roomId} → confirm
    bookings/{bookingId} → invoice/{bookingId}
                         → messages/{conversationId}    lịch sử sau check-out
  services                         danh mục dịch vụ
    services/{serviceId} → service-request/{serviceId?}
    service-bookings/{serviceBookingId}
    custom-offers/{offerId}         chấp nhận/từ chối báo giá tùy chỉnh
  support                          yêu cầu của booking đang lưu trú
    requests/new?bookingId={id}    hỗ trợ thường/xe đưa đón/dịch vụ riêng
    requests/{requestId}
    contacts/{bookingId}           chọn nhân viên của kỳ ở
staff                             Hôm nay | Công việc | Phòng
  today → bookings/{id} → check-in / invoice / check-out
  work → service-bookings/{id} / requests/{id} / custom-offers/{id}
  bookings/{id}/contact           mở hội thoại với chủ booking
  rooms → rooms/{id}
admin                             dashboard → room-types / rooms / services / slots / staff
shared private destinations (guest/staff/admin)
  messages → messages/{conversationId}   hộp thư, thông báo và deep link
  messages/contacts                      chọn đồng nghiệp theo cặp quyền
```

Trong URL mẫu, `{id}` là ID nhỏ; dữ liệu chi tiết luôn tải lại từ repository. `service-request/{serviceId?}` chỉ biểu thị một màn cho dịch vụ có sẵn hoặc tùy chỉnh hoàn toàn; khi hiện thực chọn hai route tường minh nếu thư viện navigation không hỗ trợ tham số tùy chọn thuận tiện.

## Điều hướng theo nhu cầu khách

| Trạng thái | Nội dung đầu tiên | CTA chính | Điều kiện |
|---|---|---|---|
| Chưa có booking | Khám phá resort, phòng và địa điểm | Tìm phòng | Địa điểm đọc được không cần kỳ lưu trú; ghi yêu cầu cần đăng nhập và booking hợp lệ. |
| `CONFIRMED` | Thẻ kỳ nghỉ sắp tới, ngày và phòng | Xem đặt phòng / chỉ đường đến resort | Dịch vụ, xe đưa đón và hỗ trợ theo kỳ lưu trú chỉ mở khi `CHECKED_IN`, trừ khi nghiệp vụ sau này quyết định mở trước. |
| `CHECKED_IN` | Thẻ kỳ nghỉ hiện tại, hóa đơn, các việc đang chờ | Đặt dịch vụ / Gửi yêu cầu / Nhắn nhân viên | Luôn mang `bookingId` của kỳ đang chọn; nếu có nhiều kỳ hợp lệ, yêu cầu khách chọn kỳ trước khi ghi. |
| `CHECKED_OUT` | Lịch sử và hóa đơn | Đặt kỳ nghỉ mới | Chi tiết cũ đọc được; nút ghi mới ẩn và server vẫn kiểm trạng thái. |

Thanh điều hướng dưới chỉ hiện tại bốn điểm đến cấp cao của Khách; màn form/chi tiết dùng top app bar và Back. Khi chuyển tab: `launchSingleTop`, lưu/khôi phục state của tab và trở về start destination của tab đã chọn. Back từ form về chi tiết/list; Back từ tab phụ về Khám phá; Back tại Khám phá thoát ứng dụng theo hành vi Android. Form chưa gửi cần cảnh báo bỏ dữ liệu khi Back.

Nhân viên nhìn việc theo ngày và trạng thái trước, không phải catalog khách. Trong **Công việc**, hàng đợi dịch vụ, hỗ trợ, xe đưa đón và báo giá tùy chỉnh dùng bộ lọc; mỗi thẻ hiển thị trạng thái, giờ, phòng và hành động hợp lệ. Admin có dashboard và màn danh sách/form riêng; không ép năm nhóm CRUD vào thanh dưới.

## Guard, deep link và ứng dụng ngoài

1. `bootstrap` chờ khôi phục phiên và xác nhận `/auth/me`, sau đó chọn đúng graph một lần. Khi logout, 401 hoặc đổi vai trò: xóa back stack graph cũ, token và cache theo phiên trước khi mở graph mới. Không hiện thoáng dữ liệu của user cũ.
2. Mỗi destination riêng tư kiểm tra trạng thái phiên và vai trò ở cửa vào. ID trong route không cấp quyền; repository/API phải xác thực quyền sở hữu và trả 403/404 phù hợp. Nếu deep link đến bản ghi riêng tư khi chưa đăng nhập, lưu đích định đến trong bộ nhớ phiên, login xong mới mở sau khi kiểm quyền; nếu sai vai trò hoặc không có quyền thì về home và báo ngắn gọn.
3. `NavController` chỉ thuộc `:app`; feature route nhận callback như `onOpenBooking(id)`/`onBack`, không tự ghép đường dẫn hoặc giữ `Activity`. Dùng route có kiểu nếu bộ Navigation đã khóa hỗ trợ; nếu giữ string route thì gom định nghĩa và hàm tạo route, encode ID, có test cho argument.
4. Chỉ mở bản đồ khi khách bấm **Chỉ đường** tại địa điểm/điểm hẹn. Từ tọa độ do resort quản lý, tạo `Intent(ACTION_VIEW, geo:...)`, encode nhãn; bắt `ActivityNotFoundException` và hiển thị địa chỉ cùng nút sao chép nếu máy không có app phù hợp. Không truyền token, tên khách, số phòng hoặc nội dung yêu cầu vào Intent; quay lại từ bản đồ phải trở về đúng chi tiết trong app. Không dùng Intent như bước xác nhận đặt dịch vụ.

Thiết kế nested graph và route ID dựa trên [Navigation Compose](https://developer.android.com/guide/navigation/design/nested-graphs) và [type-safe routes](https://developer.android.com/guide/navigation/design/type-safety); cách mở bản đồ theo [Android common intents](https://developer.android.com/guide/components/intents-common).

## Các PR refactor nên tách

1. **Sprint 2, PR navigation:** bootstrap/auth graph, ba role graph, các route đã có, callback, back/guard test. Đây là cổng trước khi nối feature mới.
2. **Sprint 2, PR dữ liệu:** session + API client + lỗi chuẩn; booking thật và cache. Không đưa fake/singleton vào runtime.
3. **Sprint 3, PR dịch vụ/yêu cầu:** thay model demo bằng repository interface/DTO/mapper thật; dùng `bookingId` từ route; thêm ghi chú tùy chỉnh, hội thoại tức thì và deep link từ push và hướng dẫn địa điểm.
4. **Sprint 4, PR vận hành:** staff queue, báo giá tùy chỉnh, xe đưa đón, external Intent và test hành trình nhiều vai trò.

Mỗi PR có kiểm tra tương ứng; tiêu chí cuối là đi từ login → booking → check-in → dịch vụ/yêu cầu → thanh toán/check-out bằng APK, dữ liệu đọc lại sau restart và người khác không mở được bản ghi của khách.
