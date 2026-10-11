# 04 – Thanh toán, hủy & hoàn tiền

[← Danh sách Product Owner Requirements](README.md)

| ID | Yêu cầu | Ưu tiên | Use case |
|---|---|---|---|
| R16 | Cấu hình và thu tiền cọc | Cao | [UC08, UC09, UC19](../use-cases/04-payments.md#uc19) |
| R17 | Quản lý hóa đơn phòng | Cao | [UC17](../use-cases/04-payments.md#uc17) |
| R18 | Thanh toán khi trả phòng | Cao | [UC18](../use-cases/04-payments.md#uc18) |
| R19 | Hủy đặt phòng và hoàn cọc | Cao | [UC19, UC20](../use-cases/04-payments.md#uc19) |

<a id="r16"></a>
## R16 – Cấu hình và thu tiền cọc

Product Owner mong muốn Quản lý tổng cấu hình được tỷ lệ cọc và công bố chính sách này trước khi khách xác nhận đặt phòng. Tiền cọc có thể được ghi nhận từ thanh toán QR hoặc tiền mặt tại quầy. Mỗi đặt phòng phải lưu lại chính sách đã áp dụng tại thời điểm đặt để thay đổi cấu hình về sau không làm thay đổi cam kết cũ với khách.

<a id="r17"></a>
## R17 – Quản lý hóa đơn phòng

Product Owner mong muốn mỗi lượt lưu trú có một hóa đơn duy nhất, dễ hiểu, cập nhật theo thời gian thực với tiền phòng, dịch vụ, khuyến mãi, voucher, tiền cọc và số tiền còn lại. Khách được xem nhưng không sửa hóa đơn. Lễ tân có thể điều chỉnh khoản ghi sai, nhưng mọi điều chỉnh phải lưu giá trị trước/sau, lý do, người thực hiện và thời điểm để có thể đối soát.

<a id="r18"></a>
## R18 – Thanh toán khi trả phòng

Product Owner mong muốn khách có thể hoàn tất hóa đơn bằng QR hoặc tiền mặt trong quá trình check-out. Hệ thống phải kiểm tra voucher, tính đúng số tiền sau cọc và ưu đãi, chỉ ghi nhận hoàn tất khi khoản thu được xác nhận. Sau thanh toán, hệ thống cần tạo giao dịch, đánh dấu voucher đã dùng, cộng điểm theo cấu hình và cung cấp hóa đơn điện tử.

<a id="r19"></a>
## R19 – Hủy đặt phòng và hoàn cọc

Product Owner mong muốn khách biết trước số tiền được hoàn và chủ động xác nhận trước khi hủy. Mức hoàn phải được tính từ chính sách đã gắn với đặt phòng, không phải chính sách hiện tại. Khi hủy thành công, phòng phải được giải phóng ngay, giao dịch hoàn tiền (nếu có) phải được ghi nhận và cả khách lẫn lễ tân phải nhận thông báo. Lễ tân có thể thực hiện hộ khách nhưng hành động phải được truy vết.

## Quy tắc tài chính cốt lõi

| Quy tắc | Kỳ vọng |
|---|---|
| Không sửa lịch sử | Sai sót giao dịch được xử lý bằng bản ghi điều chỉnh, không sửa/xóa giao dịch gốc. |
| Tính nhất quán | Hóa đơn, giao dịch, voucher, điểm và trạng thái đặt phòng phải thay đổi trong cùng một kết quả nghiệp vụ. |
| Công khai chính sách | Khách phải thấy giá, cọc và điều kiện hủy trước khi xác nhận. |
| Tránh thu trùng | Một lần xác nhận thanh toán chỉ được tạo một giao dịch thành công. |

## Liên quan

- [User Stories US27–US32](../user-stories/04-payments.md)
- [Use Cases UC17–UC20](../use-cases/04-payments.md)

