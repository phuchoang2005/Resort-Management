# PB-27 · Hợp đồng dịch vụ riêng cho Sprint 4

Dùng [OpenAPI riêng](pb-27-custom-service.openapi.json) cho DTO request/response, quyền, mã lỗi và ví dụ trong [fixture](../fixtures/api/v1/custom-service-requests/contract.json). Hai tài liệu dành cho TV3 và TV4 review trước S4-03. Code nằm ở `apps/server/src/custom-services`.

## Quan hệ dữ liệu

```mermaid
erDiagram
  BOOKING ||--o{ CUSTOM_SERVICE_REQUEST : "yêu cầu"
  SERVICE o|--o{ CUSTOM_SERVICE_REQUEST : "tham chiếu tùy chọn"
  CUSTOM_SERVICE_REQUEST ||--o| CUSTOM_SERVICE_OFFER : "một phương án"
  CUSTOM_SERVICE_REQUEST o|--o| SERVICE_BOOKING : "phát sinh khi chấp nhận"
  BOOKING ||--o| INVOICE : "hóa đơn"
  INVOICE ||--o{ INVOICE_ITEM : "dòng phí"
  SERVICE_BOOKING ||--o| INVOICE_ITEM : "phí dịch vụ"
```

- `CustomServiceRequest` lưu kỳ ở, dịch vụ tham chiếu nếu có, nội dung, thời điểm mong muốn, số khách, trạng thái và lý do từ chối nếu có. `serviceBookingId` có ràng buộc duy nhất khi khác `null`.
- `CustomServiceOffer` có khóa duy nhất theo yêu cầu. Phương án lưu mô tả, giờ thực hiện, giá trọn gói VND, hạn phản hồi và nhân viên đã xác nhận khả năng phục vụ.
- `ServiceBooking` loại `CUSTOM` lưu giờ, số khách và giá đã chốt từ phương án. `slotId` là `null`. Dòng phí `SERVICE` tham chiếu lượt đó. Giá đã chốt áp dụng cho cả nhóm.
- Bản ghi idempotency dùng khóa duy nhất theo tác nhân, thao tác và UUID từ header. Lưu dữ liệu chuẩn hóa của đích thao tác và payload, hoặc dấu vân tay của dữ liệu đó, cùng mã và nội dung phản hồi đã ghi.

## Trạng thái và giao dịch

- Khách đang lưu trú tạo `PENDING_REVIEW` theo kỳ ở của mình. Nhân viên đưa tối đa một phương án để chuyển sang `OFFERED`. Chủ kỳ ở đọc được yêu cầu sau khi trả phòng.
- Nhân viên từ chối từ `PENDING_REVIEW` hoặc `OFFERED` với lý do. Khách từ chối phương án còn hiệu lực với lý do tùy chọn. Từ `OFFERED`, hệ thống chuyển `EXPIRED` khi đồng hồ server đạt hạn.
- Khi nhận lệnh accept, kiểm quyền trước khi trả lại phản hồi đã lưu. Replay cùng tác nhân, thao tác, khóa và payload trả kết quả cũ. Dùng lại khóa với payload hoặc đích khác trả `409 IDEMPOTENCY_KEY_REUSED`. Accept lại bằng khóa khác sau khi đã chấp nhận trả `409 INVALID_STATE`.
- Accept lần đầu kiểm tra kỳ ở `CHECKED_IN`, hóa đơn đã có và chưa thanh toán, phương án `OFFERED` còn hạn và yêu cầu chưa có lượt. Khóa hoặc cập nhật có điều kiện các dòng liên quan để xử lý accept đồng thời, tranh với thanh toán, trả phòng hoặc hết hạn. Cập nhật `ACCEPTED`, tạo lượt `CUSTOM`, một dòng phí và lưu phản hồi idempotency trong cùng giao dịch.
- Khi phương án hết hạn, lưu `EXPIRED` bằng chuyển trạng thái có điều kiện và trả 409 cho accept. Khách có thể đọc trạng thái này ngay khi tải lại. Mọi trạng thái trước khi accept giữ nguyên hóa đơn.

Các trường hợp quyền, idempotency và điều kiện accept trong fixture là mẫu hợp đồng cho Sprint 4. Test giao dịch PostgreSQL nằm ở `apps/server/test/custom-services.db-spec.ts`.
