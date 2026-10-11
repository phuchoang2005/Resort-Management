# Mobile Performance

## Budget ban đầu

Budget là ngưỡng CI/production để phát hiện hồi quy; hiệu chỉnh sau baseline trên thiết bị tầm trung.

| Chỉ số | Mục tiêu |
|---|---:|
| Cold start tới first meaningful cached content P95 | ≤ 2.5 s |
| Warm start P95 | ≤ 1.0 s |
| Frame chậm (>16.7 ms) trên critical flow | < 5% |
| ANR rate | < 0.2% session |
| Crash-free users | ≥ 99.7% |
| Cached list render sau navigation P95 | ≤ 500 ms |
| APK/app download và memory | Theo baseline, merge chặn khi tăng > ngưỡng team phê duyệt |

## Critical journeys

Booking search/confirm, staff task queue/complete, invoice/check-out và app start được đo bằng Macrobenchmark + Baseline Profile. Mỗi release so với baseline cùng device/OS; không dùng máy developer làm số duy nhất.

```mermaid
flowchart LR
  Measure[Macrobenchmark / production telemetry] --> Budget{Within budget?}
  Budget -->|Yes| Release
  Budget -->|No| Profile[Trace CPU, IO, recomposition, network]
  Profile --> Fix[Fix measured bottleneck]
  Fix --> Measure
```

## Guardrails

- Không IO/network/JSON lớn trên main thread; Room query và mapper có kích thước giới hạn.
- Compose: state ổn định, key đúng cho list, derived state có chủ đích, tránh collect toàn màn hình cho thay đổi nhỏ.
- Ảnh resize theo container, cache có quota, placeholder; không tải ảnh gốc khổng lồ.
- API gzip/brotli tại edge, cursor pagination, field vừa đủ; debounce search và hủy request cũ.
- Startup dùng lazy initialization; SDK không critical khởi tạo sau first frame.
- Sync batch có giới hạn; ưu tiên Wi‑Fi/charging cho upload lớn, nhưng command vận hành nhỏ không trì hoãn vô lý.

## Telemetry privacy

Trace dùng route template/operation ID, không dùng URL chứa ID hoặc nội dung người dùng. Sampling theo môi trường; correlation ID hỗ trợ tìm bottleneck backend mà không ghi PII.

## Release gate

CI chạy unit/lint + benchmark định kỳ; release theo dõi crash/ANR/startup/network error và business latency. Regression vượt budget phải có fix hoặc ADR chấp nhận có thời hạn, owner và kế hoạch trả nợ.
