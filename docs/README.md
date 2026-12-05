# Resort Management — tài liệu triển khai Android

Đây là nguồn tài liệu chính cho đồ án 9 tuần. Sản phẩm mobile là **một ứng dụng Android** viết bằng Kotlin và Jetpack Compose, có ba vai trò Khách, Nhân viên và Admin. Hệ thống vẫn gồm backend NestJS/PostgreSQL và Admin WebUI Waku.

## Bắt đầu từ đâu

| Tài liệu | Nội dung chính |
|---|---|
| [Phạm vi và tiêu chí hoàn thành](01-pham-vi.md) | Vai trò, ba luồng MVP và phần ngoài phạm vi |
| [Nghiệp vụ](02-nghiep-vu.md) | Trạng thái, quy tắc, lỗi và kịch bản demo |
| [Kiến trúc Android](03-android.md) | Kotlin, Jetpack Compose, module, state và kiểm thử |
| [NestJS và dữ liệu](04-server.md) | Server là nguồn sự thật, transaction và phân quyền |
| [Admin WebUI](05-admin-web.md) | Waku + Ant Design cho dữ liệu nền |
| [Hợp đồng API](06-api-contract.md) | Endpoint, DTO, lỗi và idempotency |
| [Kế hoạch 9 tuần](07-ke-hoach.md) | Mốc giao hàng và cách phối hợp |
| [ERD PostgreSQL](08-server-erd.md) | Bảng, khóa, chỉ mục và transaction backend |
| [Cấu trúc dự án Android](09-android-structure.md) | Module, package, ownership và chiều phụ thuộc |
| [Room/SQLite](10-android-sqlite.md) | Cache cục bộ, migration và xóa phiên |
| [Sequence Diagram](11-android-sequence.md) | Luồng Compose → repository → API/Room |
| [Class Diagram](12-android-class.md) | ViewModel, repository, API, DAO, entity và state |
| [Activity Diagram](13-activity-diagrams.md) | Luồng thành công, từ chối và chuyển trạng thái |
| [Use Case Diagram](14-usecase-diagrams.md) | Quyền của Khách, Nhân viên và Admin |
| [GitHub workflow](15-github-workflow.md) | Issue, branch, commit, PR và ownership |
| [Product Backlog](16-product-backlog.md) | Ưu tiên demo tuần 2 và MVP tuần 9 |
| [Sprint Backlog](17-sprint-backlog.md) | Phân việc bốn sprint và tuần bàn giao |
| [Bắt đầu phát triển Android](18-android-implementation.md) | Thứ tự khởi tạo và cổng kiểm tra |
| [Rà soát Android và routing](19-android-review-routing.md) | Phát hiện từ mã hiện tại, refactor và cây điều hướng đích |
| [Ba use case resort](20-resort-usecases.md) | Nhắn tức thì và push Android giữa khách, nhân viên và Admin, xe đưa đón, địa điểm/chỉ đường và tùy chỉnh |
| [ADR-001 — Lựa chọn công nghệ](21-adr-001-cong-nghe-mvp.md) | Công nghệ đã cấu hình, quyết định thiết kế và hệ quả vận hành |
| [UML riêng cho instant messaging](22-instant-messaging-uml.md) | Class, state và năm sequence diagram của US-R01 |

## Quyết định chung

- Android là nền tảng mobile duy nhất; dự án dùng cấu trúc Gradle Android tiêu chuẩn.
- NestJS + PostgreSQL giữ dữ liệu nghiệp vụ chính. Room chỉ là cache đọc; Android và Waku đều ghi qua API.
- Admin dùng cả màn Android và Waku WebUI với cùng `/admin/*` contract.
- Sprint 1 (tuần 1–2) đã hoàn thành với APK demo tương tác bằng fake repository. Từ tuần 3 nối từng lát cắt Android → API → PostgreSQL → đọc lại kết quả.
- Thay đổi phạm vi hoặc contract phải cập nhật tài liệu, DTO và fixture trong cùng PR.

## Sơ đồ hệ thống

```mermaid
flowchart LR
  A[Ứng dụng Android<br/>Khách, Nhân viên, Admin] -->|HTTPS JSON| N[NestJS API]
  W[Waku Admin WebUI] -->|HTTPS JSON| N
  N --> P[(PostgreSQL)]
  N -->|WebSocket| A
  N -->|Gửi push sau commit| F[ntfy do resort vận hành]
  F -->|UnifiedPush qua ntfy Android| A
  N -->|Media riêng tư| M[(Volume tệp bền vững)]
```

Đọc [phạm vi](01-pham-vi.md), [kiến trúc Android](03-android.md) và [API contract](06-api-contract.md) trước khi nhận task.
