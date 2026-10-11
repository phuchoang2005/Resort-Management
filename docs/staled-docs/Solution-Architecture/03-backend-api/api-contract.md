# API Contract

Nguồn duy nhất là [`openapi.yaml`](openapi.yaml). Không sao chép schema vào Markdown hoặc code thủ công; server và Android generate/validate model tại biên, rồi map sang model nội bộ.

- ReDoc SPA: chạy `make docs`, mở URL và chọn **API Reference**, hoặc truy cập `/api-reference/`.
- OpenAPI thô: `/docs/Solution-Architecture/03-backend-api/openapi.yaml` trong site đã build.
- CI chạy validate OpenAPI, contract test và backward-compatibility check trước merge.

> Click the link below to check API Contract in WebUI

[Open API Contract Site](http://localhost:4321/api-reference)

## Quy ước URL và version

```text
https://api.example.com/v1/{resource}
```

- Danh từ số nhiều; command có ý nghĩa nghiệp vụ dùng subresource/action rõ (`/bookings/{id}/cancel`).
- Major version ở path chỉ đổi khi breaking; thay đổi cộng thêm giữ trong `v1`.
- Server hỗ trợ app cũ theo cửa sổ công bố; response có thể thêm field nên client phải bỏ qua field lạ.
- Thời gian RFC 3339 UTC; business date `YYYY-MM-DD`; tiền `{amountMinor, currency}`.

## Headers chuẩn

| Header                  | Quy định                                                        |
| ----------------------- | --------------------------------------------------------------- |
| `Authorization: Bearer` | Bắt buộc trừ public catalog/auth                                |
| `X-Correlation-Id`      | Client có thể gửi UUID; server trả lại/tạo mới                  |
| `Idempotency-Key`       | Bắt buộc với POST command có thể retry/thanh toán/đổi điểm/sync |
| `If-Match`              | Version/ETag cho update cạnh tranh                              |
| `Accept-Language`       | Chọn nội dung localized; error code vẫn ổn định                 |

## Response, pagination và lỗi

Read trả DTO trực tiếp hoặc page:

```json
{
  "items": [],
  "nextCursor": "opaque-or-null",
  "serverTime": "2026-10-10T08:30:00Z"
}
```

Lỗi dùng `application/problem+json`:

```json
{
  "type": "https://docs.example.com/problems/room-no-longer-available",
  "title": "Phòng không còn khả dụng",
  "status": 409,
  "code": "ROOM_NO_LONGER_AVAILABLE",
  "detail": "Vui lòng chọn loại phòng khác.",
  "correlationId": "uuid",
  "fieldErrors": []
}
```

|      HTTP | Khi dùng                                                         |
| --------: | ---------------------------------------------------------------- |
|       400 | JSON/query sai cấu trúc                                          |
| 401 / 403 | Chưa xác thực / không đủ scope-resource                          |
|       404 | Không tồn tại hoặc che giấu tài nguyên không được phép biết      |
|       409 | Invariant/concurrency/idempotency payload conflict               |
|       412 | `If-Match` cũ                                                    |
|       422 | Command đúng schema nhưng vi phạm điều kiện nghiệp vụ có thể sửa |
|       429 | Rate limit; có `Retry-After`                                     |

## Idempotency

Server lưu `(principal, operation, key, requestHash, response)` trong thời hạn phù hợp. Cùng key + cùng payload trả cùng kết quả; cùng key + payload khác trả `409 IDEMPOTENCY_KEY_REUSED`. Provider webhook dùng provider event ID tương tự.

## Sync contract

Mỗi command sync có `commandId`, `type`, `aggregateId`, `expectedVersion`, `occurredAt`, `payload`. Kết quả độc lập theo command: `ACCEPTED`, `REJECTED`, `CONFLICT`, `RETRYABLE`. Batch không hàm ý transaction xuyên nhiều aggregate.

## Contract governance

- OpenAPI operation phải có `operationId`, auth, error responses, example và tag owner.
- Breaking gồm: xóa/đổi tên field, siết enum/required, đổi semantic, đổi status code quan trọng.
- Consumer-driven contract test cho Android bản đang hỗ trợ; server provider test cho payment webhook.
- PII field được đánh dấu và không xuất hiện trong example/log snapshot.
