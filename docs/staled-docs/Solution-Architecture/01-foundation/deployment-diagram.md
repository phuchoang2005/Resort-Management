# Deployment Diagram

```mermaid
flowchart TB
  subgraph Device[Android device]
    App[Android App]
    Room[(Room / SQLite databases per bounded context)]
    DS[(Encrypted preferences / DataStore)]
    WM[WorkManager]
    App --- Room
    App --- DS
    WM --> App
  end

  subgraph Edge[Public edge]
    DNS[DNS]
    WAF[WAF + rate limit]
    LB[HTTPS Load Balancer]
    DNS --> WAF --> LB
  end

  subgraph Private[Private application network]
    API1[Ktor API instance]
    API2[Ktor API instance]
    Worker[Async worker]
    Redis[(Redis: cache/locks)]
    Broker[(Broker)]
    DBP[(PostgreSQL primary)]
    DBR[(Read replica optional)]
    API1 --> DBP
    API2 --> DBP
    API1 --> Redis
    API2 --> Redis
    API1 --> Broker
    API2 --> Broker
    Broker --> Worker
    Worker --> DBP
    DBP -. replication .-> DBR
  end

  subgraph External[Managed external services]
    Pay[Payment provider]
    Push[FCM]
    Obj[(Private object storage)]
    Obs[Logs / metrics / traces]
  end

  App -->|TLS 1.2+| DNS
  LB --> API1
  LB --> API2
  API1 --> Pay
  API2 --> Pay
  Pay -->|signed webhook| WAF
  Worker --> Push
  API1 --> Obj
  API2 --> Obj
  API1 --> Obs
  API2 --> Obs
  Worker --> Obs
```

## Ranh giới và quy tắc triển khai

| Ranh giới | Quy định |
|---|---|
| Thiết bị | Không lưu access token dạng rõ; mỗi bounded context sở hữu Room database riêng; database local không chứa dữ liệu ngoài phạm vi tài khoản đang đăng nhập |
| Edge | Chỉ 443 công khai; giới hạn request/body; rate limit theo IP, account và endpoint nhạy cảm |
| API | Stateless; tối thiểu 2 instance ở production; health/readiness tách biệt |
| Database | Không public; backup point-in-time; migration chạy một lần trước rolling deploy |
| Worker | Consumer idempotent; dead-letter queue; không tự sửa aggregate bằng SQL |
| Observability | Không ghi token, mật khẩu, QR payload hoặc PII đầy đủ vào log |

## Môi trường và phát hành

```mermaid
flowchart LR
  Commit --> CI[Lint + unit + contract + security scan]
  CI --> Image[Signed immutable image]
  Image --> Staging
  Staging -->|smoke + migration rehearsal| Approval[Production approval]
  Approval --> Canary[Canary]
  Canary --> Rolling[Rolling deployment]
  Rolling --> Verify[SLI + business smoke]
  Verify -->|vi phạm threshold| Rollback[Rollback app; forward-fix schema]
```

- `dev`, `staging`, `production` dùng tài khoản, secret và dữ liệu tách biệt.
- Migration database phải backward-compatible trong ít nhất một phiên bản app/backend; không rollback schema phá hủy.
- RPO mục tiêu 15 phút, RTO mục tiêu 60 phút cho core booking/payment; diễn tập restore tối thiểu hàng quý.
- Object storage dùng private bucket và signed URL ngắn hạn.

## Scale path

Chỉ thêm read replica cho báo cáo khi đo được áp lực đọc; chỉ tách module thành service khi cần mở rộng/triển khai độc lập và đã có ownership rõ. Booking, invoice, payment và loyalty không được tách transaction chỉ vì cấu trúc tổ chức.
