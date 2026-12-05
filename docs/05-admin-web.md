# 05 — Admin WebUI bằng Waku và Ant Design

WebUI là **kênh quản trị bổ sung**; Admin cũng thực hiện các tác vụ dưới đây trên ứng dụng Android. Waku cung cấp routing theo file và ranh giới server/client component; màn hình nhập liệu Ant Design là client component (`'use client'`) gọi NestJS API. Cách này bám theo [Waku](https://waku.gg/) và [Ant Design](https://ant.design/docs/react/getting-started/). Cả WebUI và ứng dụng gọi cùng `/admin/*` API, không dùng Waku server action hay Room để ghi trực tiếp DB: NestJS là nguồn ghi duy nhất.

## Màn hình cần có

| Màn hình | Tác vụ tối thiểu |
|---|---|
| Đăng nhập Admin | Nhập email/mật khẩu, lấy token; logout |
| Loại phòng | Danh sách, tạo/sửa tên, mô tả, sức chứa, giá đêm; bật/tắt kinh doanh |
| Phòng | Danh sách số phòng, loại phòng, trạng thái; thêm/sửa, bật/tắt; đặt/bỏ bảo trì khi hợp lệ |
| Dịch vụ | Danh sách, tạo/sửa tên, mô tả, giá; bật/tắt |
| Khung dịch vụ | Tạo/sửa khung giờ và sức chứa; không giảm dưới số lượt đã xác nhận |
| Nhân viên | Tạo tài khoản, đổi trạng thái hoạt động; mật khẩu khởi tạo đổi qua quy trình đơn giản hoặc seed demo |

Không có dashboard doanh thu, báo cáo, quản lý booking hay xử lý yêu cầu trên WebUI hoặc màn Admin mobile. Admin cần nhìn thấy lỗi nghiệp vụ server trả về khi sửa cấu hình, ví dụ không thể chuyển phòng đang có khách sang bảo trì. Admin Android có thêm hộp thư nhắn nhân viên qua API messaging. Waku chỉ cung cấp giao diện quản trị. Hai giao diện quản trị có cùng quyền và cùng tập CRUD tối thiểu; có thể khác bố cục để phù hợp màn hình.

## Cách tổ chức nhanh

```text
admin-web/src/
  pages/             # login, room-types, rooms, services, staff
  components/        # bảng, form, xác nhận thao tác
  lib/api.ts          # một client HTTP và mapping lỗi
  lib/session.ts      # phiên Admin trong bộ nhớ
```

Dùng `Table`, `Form`, `Input`, `Select`, `InputNumber`, `DatePicker`, `Modal`, `message` của Ant Design. Các bảng nhỏ tải toàn bộ và lọc đơn giản ở client; không dựng state manager. Để tránh vướng cấu hình SSR style cho đồ án, đặt Ant Design trong client component, kiểm tra một bản build production ở tuần 1; nếu gặp lỗi style khi SSR, làm theo [hướng dẫn SSR của Ant Design](https://ant.design/docs/react/server-side-rendering/) ngay trong spike, không đổi framework giữa kỳ.

Token Admin giữ trong bộ nhớ của tab; tải lại trang yêu cầu đăng nhập lại. Đây là đánh đổi chấp nhận được với công cụ demo ít người dùng, tránh lưu token lâu trong trình duyệt. API chỉ chấp nhận `ADMIN` cho route `/admin/*`, dù người dùng sửa URL hoặc gọi HTTP trực tiếp. Khi triển khai, đặt Waku và Nest dưới HTTPS, cấu hình CORS đúng origin WebUI. Seed demo do script server chạy, không tạo nút reset database công khai.
