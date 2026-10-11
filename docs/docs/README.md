# Resort Management — tài liệu triển khai Kotlin Multiplatform

Đây là **nguồn tài liệu duy nhất** cho đồ án khoảng 9 tuần. Mục tiêu là một ứng dụng di động chạy trên Android và iOS, chia sẻ logic lẫn giao diện bằng Kotlin Multiplatform và Compose Multiplatform, dùng dữ liệu thật từ server và có đủ ranh giới code để nhiều người làm song song.

## Bắt đầu từ đâu

| Tài liệu | Quyết định cần đọc |
|---|---|
| [Phạm vi và tiêu chí hoàn thành](01-pham-vi.md) | Vai trò, ba luồng MVP, những phần hoãn lại |
| [Nghiệp vụ và tiêu chí chấp nhận](02-nghiep-vu.md) | Trạng thái, quy tắc, tình huống lỗi và kịch bản demo |
| [Kiến trúc Kotlin Multiplatform](03-android.md) | Nền tảng đích, công nghệ, source set, ranh giới feature và luồng dữ liệu |
| [NestJS và dữ liệu](04-server.md) | Server là Single Source of Truth, giao dịch và phân quyền |
| [Admin WebUI](05-admin-web.md) | Waku + Ant Design, chỉ quản lý dữ liệu nền |
| [Hợp đồng API](06-api-contract.md) | Endpoint, DTO, lỗi và cách làm song song |
| [Kế hoạch 9 tuần và làm việc nhóm](07-ke-hoach.md) | Mốc bàn giao, ownership, PR, kiểm thử và demo |
| [ERD PostgreSQL](08-server-erd.md) | Bảng, khóa ngoại, chỉ mục và transaction backend |
| [Cấu trúc dự án KMP](09-android-structure.md) | Module, source set, ứng dụng Android/iOS, ownership và chiều phụ thuộc |
| [ERD SQLite đa nền tảng](10-android-sqlite.md) | Room KMP, cache quan hệ, đồng bộ đọc và xóa phiên |
| [Sequence Diagram client](11-android-sequence.md) | Các luồng Compose Multiplatform, lỗi, retry và logout |
| [Class Diagram client](12-android-class.md) | ViewModel, repository, Ktor, DAO, entity và state dùng chung |
| [Activity Diagram MVP](13-activity-diagrams.md) | Các luồng thành công, từ chối và chuyển trạng thái theo vai trò |
| [Use Case Diagram MVP](14-usecase-diagrams.md) | Quyền và chức năng đầy đủ của Khách, Nhân viên, Admin |
| [Quy trình GitHub nhóm 6 người](15-github-workflow.md) | Issue, branch, commit, PR, review và ownership 5 KMP + 1 backend/WebUI |
| [Product Backlog](16-product-backlog.md) | Danh sách ưu tiên cho demo UI tuần 2 và MVP tuần 9 |
| [Sprint Backlog](17-sprint-backlog.md) | Phân việc 4 sprint, owner, điều kiện qua mốc và tuần bàn giao |
| [Hướng dẫn bắt đầu phát triển KMP](18-kmp-implementation.md) | Thứ tự khởi tạo, boundary, cổng build và lát cắt đầu tiên |

## Quyết định chung

- **Ứng dụng KMP/CMP là sản phẩm chính với ba vai trò.** Android và iOS dùng chung `commonMain` cho model, repository, ViewModel và phần lớn giao diện Compose; chỉ entry point, HTTP engine, đường dẫn database và kho token là mã theo nền tảng.
- **Server NestJS + PostgreSQL là nơi giữ dữ liệu nghiệp vụ chính.** Ứng dụng di động và Admin WebUI cùng gọi API. Room KMP/SQLite chỉ làm cache đọc; mọi thay đổi trạng thái, giá và quyền được kiểm tra tại server.
- **Admin WebUI Waku + Ant Design** và màn Admin trong ứng dụng dùng cùng `/admin/*` API để quản lý nhân viên, phòng, loại phòng, dịch vụ và slot. Không xây dashboard vận hành lớn.
- **Demo UI tương tác cuối tuần 2.** Hai app dùng fake repository có thể thay thế, không hardcode trong composable. Android là nền tảng tích hợp hằng ngày; iOS phải build và chạy smoke test từ tuần 1. Từ tuần 3, nối từng luồng client → API → cơ sở dữ liệu → đọc lại kết quả.
- **Tài liệu này là nguồn sự thật.** Thay đổi phạm vi cần sửa tài liệu và thống nhất API trước khi code. Không duy trì một bộ đặc tả cũ song song.

## Sơ đồ hệ thống

```mermaid
flowchart LR
  A[Ứng dụng Android và iOS<br/>Khách, Nhân viên, Admin] -->|HTTPS JSON| N[NestJS API]
  W[Waku Admin WebUI] -->|HTTPS JSON| N
  N --> P[(PostgreSQL)]
```

Đọc [phạm vi](01-pham-vi.md) và [kiến trúc KMP](03-android.md) trước khi nhận task. Dữ liệu mẫu, tài khoản demo và ma trận kiểm thử hai nền tảng được quy định trong [kế hoạch](07-ke-hoach.md).
