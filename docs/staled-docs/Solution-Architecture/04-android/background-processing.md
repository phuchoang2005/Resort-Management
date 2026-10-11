# Background Processing

## Chọn cơ chế

| Nhu cầu | Cơ chế | Không dùng |
|---|---|---|
| Đẩy sync outbox của từng context, pull incremental sync | WorkManager unique work + network constraint | Service sống mãi / outbox table chung |
| Thông báo sự kiện | FCM data message → enqueue refresh | Push payload làm nguồn sự thật |
| Upload attachment | WorkManager; foreground service chỉ khi dài và user-visible | Coroutine gắn screen |
| Exact business deadline | Backend scheduler là chuẩn | AlarmManager trên mọi thiết bị |
| Reminder cục bộ không chính xác tuyệt đối | WorkManager/notification | Exact alarm nếu không thật sự cần |

## Pipeline

```mermaid
flowchart LR
  Trigger[App action / connectivity / push / periodic] --> Unique[Unique Work]
  Unique --> Constraints{Network + session + battery}
  Constraints -->|met| Auth[Obtain valid token]
  Auth --> Select[Chọn context theo queue age/priority]
  Select --> Push[Push context outbox oldest-first]
  Push --> Pull[Pull changed data của context]
  Pull --> Apply[Room transaction trong context DB]
  Apply --> Done[Record watermark/metrics]
  Constraints -->|not met| Wait[OS reschedules]
```

## Rules

- Work input chỉ chứa ID nhỏ, không chứa token/PII/large payload; worker đọc dữ liệu durable.
- Unique work theo account + context + sync kind; coordinator chỉ lập lịch, không đọc/ghi table nghiệp vụ. Mutex database không thay thế server idempotency.
- Retry chỉ cho network/429/5xx với backoff+jitter và tôn trọng `Retry-After`; 401 thử refresh một lần; 4xx nghiệp vụ không retry.
- Mỗi lần xử lý có limit thời gian/số command; checkpoint để tiếp tục sau OS stop.
- Worker được module cung cấp và dùng cùng repository/application command path như UI; `core:sync` không import DAO/entity context.

## Push handling

Push chỉ mang `eventType`, opaque `resourceId`, `version` và route hint. Khi nhận: kiểm tra session → enqueue targeted refresh → notification theo permission → mở typed deep link. Không đánh dấu payment/task hoàn tất chỉ từ push.

## Observability

Đo queue age, success/retry/reject/conflict, duration, bytes và battery/network condition; không log command payload nhạy cảm. Alert khi oldest pending vượt SLA theo nghiệp vụ.
