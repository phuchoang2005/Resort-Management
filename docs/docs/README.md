# Resort Management — tài liệu triển khai đồ án Android

Đây là **nguồn tài liệu hiện hành** cho đồ án khoảng 9 tuần. Mục tiêu là một ứng dụng Android chạy được với dữ liệu thật từ server, có luồng nghiệp vụ trọn vẹn để demo và đủ ranh giới code cho nhiều người làm song song. `staled-docs/` chỉ dùng để tham khảo ý tưởng; các yêu cầu và kiến trúc trong đó không tự động thuộc phạm vi đồ án này.

## Bắt đầu từ đâu

| Tài liệu | Quyết định cần đọc |
|---|---|
| [Phạm vi và tiêu chí hoàn thành](01-pham-vi.md) | Vai trò, ba luồng MVP, những phần hoãn lại |
| [Nghiệp vụ và tiêu chí chấp nhận](02-nghiep-vu.md) | Trạng thái, quy tắc, tình huống lỗi và kịch bản demo |
| [Kiến trúc Android](03-android.md) | Công nghệ tối giản, ranh giới feature, luồng dữ liệu |
| [NestJS và dữ liệu](04-server.md) | Server là Single Source of Truth, giao dịch và phân quyền |
| [Admin WebUI](05-admin-web.md) | Waku + Ant Design, chỉ quản lý dữ liệu nền |
| [Hợp đồng API](06-api-contract.md) | Endpoint, DTO, lỗi và cách làm song song |
| [Kế hoạch 9 tuần và làm việc nhóm](07-ke-hoach.md) | Mốc bàn giao, ownership, PR, kiểm thử và demo |
| [ERD PostgreSQL](08-server-erd.md) | Bảng, khóa ngoại, chỉ mục và transaction backend |
| [Cấu trúc thư mục Android](09-android-structure.md) | Cây dự án, module, ownership và chiều phụ thuộc |
| [ERD SQLite Android](10-android-sqlite.md) | Room cache quan hệ, đồng bộ đọc, xóa phiên |
| [Sequence Diagram Android](11-android-sequence.md) | Các luồng chính, lỗi, retry và logout |
| [Class Diagram Android](12-android-class.md) | ViewModel, repository, API, DAO, entity và state |
| [Activity Diagram MVP](13-activity-diagrams.md) | Các luồng thành công, từ chối và chuyển trạng thái theo vai trò |
| [Use Case Diagram MVP](14-usecase-diagrams.md) | Quyền và chức năng đầy đủ của Khách, Nhân viên, Admin |
| [Quy trình GitHub nhóm 6 người](15-github-workflow.md) | Issue, branch, commit, PR, review và ownership 5 Android + 1 backend/WebUI |
| [Product Backlog](16-product-backlog.md) | Danh sách ưu tiên cho demo UI tuần 2 và MVP tuần 9 |
| [Sprint Backlog](17-sprint-backlog.md) | Phân việc 4 sprint, owner, điều kiện qua mốc và tuần bàn giao |

## Quyết định chung

- **Android là sản phẩm chính với ba vai trò.** Khách tìm/đặt phòng, dịch vụ và gửi yêu cầu; Nhân viên vận hành lưu trú; Admin cấu hình dữ liệu nền trên Android hoặc WebUI.
- **Server NestJS + PostgreSQL là nơi giữ dữ liệu nghiệp vụ chính.** Android và Admin WebUI cùng gọi API. Android có SQLite/Room làm cache đọc; mọi thay đổi trạng thái, giá và quyền được kiểm tra tại server.
- **Admin WebUI Waku + Ant Design** và Admin Android dùng cùng `/admin/*` API để quản lý nhân viên, phòng, loại phòng, dịch vụ và slot. Không xây dashboard vận hành lớn.
- **Demo UI tương tác cuối tuần 2.** Android dùng fake repository có thể thay thế, không hardcode trong Screen; nhóm nói rõ dữ liệu mô phỏng. Từ tuần 3, nối từng luồng Android → API → cơ sở dữ liệu → đọc lại kết quả. Mỗi tuần phải có bản chạy được.
- **Tài liệu này là phạm vi đã rút gọn.** Khi một đặc tả cũ mâu thuẫn với tài liệu hiện hành, dùng tài liệu hiện hành. Thay đổi phạm vi cần sửa tài liệu và thống nhất API trước khi code.

## Sơ đồ hệ thống

```mermaid
flowchart LR
  A[Android Khách, Nhân viên, Admin] -->|HTTPS JSON| N[NestJS API]
  W[Waku Admin WebUI] -->|HTTPS JSON| N
  N --> P[(PostgreSQL)]
```

Đọc [phạm vi](01-pham-vi.md) trước khi nhận task. Dữ liệu mẫu, tài khoản demo và các ca kiểm thử cuối kỳ được quy định trong [kế hoạch](07-ke-hoach.md).
