# 08 – Tích điểm & ưu đãi

[← Danh sách Product Owner Requirements](README.md)

| ID | Yêu cầu | Ưu tiên | Use case |
|---|---|---|---|
| R29 | Tích điểm theo chi tiêu | Cao | [UC30, UC31](../use-cases/08-loyalty-promotions.md#uc30) |
| R30 | Kho phần thưởng và đổi điểm | Cao | [UC31–UC33](../use-cases/08-loyalty-promotions.md#uc31) |
| R31 | Quản lý và áp dụng khuyến mãi | Cao | [UC34](../use-cases/08-loyalty-promotions.md#uc34) |
| R32 | Mini-game nhận điểm | Thấp | [UC35](../use-cases/08-loyalty-promotions.md#uc35) |
| R33 | Hạng thành viên | Thấp | [UC30](../use-cases/08-loyalty-promotions.md#uc30) |

<a id="r29"></a>
## R29 – Tích điểm theo chi tiêu

Product Owner mong muốn khách nhận điểm sau khi thanh toán thành công và có thể xem số dư cùng toàn bộ lịch sử cộng/trừ. Quản lý tổng được cấu hình tỷ lệ tích điểm; tỷ lệ mới chỉ áp dụng cho giao dịch về sau. Mỗi biến động điểm phải chỉ ra nguồn phát sinh và không được ghi nhận trùng nếu một giao dịch được gửi lại.

<a id="r30"></a>
## R30 – Kho phần thưởng và đổi điểm

Product Owner mong muốn Quản lý tổng tạo và vận hành kho phần thưởng gồm voucher dịch vụ, lượt chơi hoặc quyền lợi đối tác. Khách chỉ đổi được phần thưởng còn mở, còn số lượng và khi có đủ điểm. Việc trừ điểm, giảm số lượng và phát hành mã phải diễn ra như một giao dịch thống nhất; nếu một điều kiện không còn đúng thì không được trừ điểm. Mã phải có hạn dùng, trạng thái rõ ràng và chỉ được xác nhận sử dụng một lần.

<a id="r31"></a>
## R31 – Quản lý và áp dụng khuyến mãi

Product Owner mong muốn chủ động lên lịch khuyến mãi cho phòng hoặc dịch vụ, với điều kiện và mức giảm rõ ràng. Hệ thống tự chuyển trạng thái khi đến thời gian bắt đầu/kết thúc và tự áp dụng cho lượt đặt đủ điều kiện. Khuyến mãi đã bắt đầu chỉ được thay đổi trong phạm vi không làm bất lợi cho giao dịch đã xác nhận; đặt phòng hoặc dịch vụ đã hưởng giá ưu đãi phải giữ nguyên giá khi chương trình kết thúc sớm.

| Trạng thái | Có thể sửa | Có thể xóa |
|---|---|---|
| Sắp diễn ra | Toàn bộ thông tin | Có |
| Đang chạy | Mô tả và thời gian kết thúc | Không; chỉ kết thúc sớm |
| Đã kết thúc/đã ngưng | Không | Không |

<a id="r32"></a>
## R32 – Mini-game nhận điểm

Ở giai đoạn mở rộng, Product Owner mong muốn có mini-game để tăng tương tác và trao điểm thưởng theo số lượt giới hạn. Hệ thống phải kiểm soát lượt chơi theo khách và theo ngày, công bố kết quả rõ ràng và ghi lịch sử điểm nếu trúng. Cơ chế xác suất và ngân sách thưởng là cấu hình kinh doanh nhạy cảm, chỉ người được ủy quyền mới được truy cập.

<a id="r33"></a>
## R33 – Hạng thành viên

Ở giai đoạn mở rộng, Product Owner mong muốn phân hạng khách theo mức chi tiêu để tạo quyền lợi và động lực quay lại. Khách cần biết hạng hiện tại và khoảng cách đến hạng tiếp theo. Quy tắc phân hạng phải nhất quán, có hiệu lực theo thời điểm và không để thay đổi cấu hình làm mất quyền lợi đã cam kết trong kỳ.

## Liên quan

- [User Stories US51–US59](../user-stories/08-loyalty-promotions.md)
- [Use Cases UC30–UC35](../use-cases/08-loyalty-promotions.md)

