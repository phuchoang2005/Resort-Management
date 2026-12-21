# ADR-001 — Lựa chọn công nghệ cho MVP Resort Management

| Thuộc tính | Giá trị |
|---|---|
| Ngày ghi nhận | 05/12/2026 |
| Trạng thái quyết định | Đã chọn cho thiết kế MVP |
| Phạm vi | Ứng dụng Android, Admin WebUI, backend, dữ liệu, nhắn tin nội bộ, kiểm thử và vận hành |
| Cách đọc hiện trạng | **Đã cấu hình** nghĩa là có khai báo hoặc mã nguồn trong repository. **Theo thiết kế** nghĩa là hạng mục còn cần tích hợp và nghiệm thu. |

## Bối cảnh

Trong chín tuần, nhóm cần giao một ứng dụng Android cho Khách, Nhân viên và Admin, cùng giao diện web để Admin quản lý dữ liệu nền. Khi hai khách cùng đặt phòng, hoặc hai nhân viên cùng nhận việc, hệ thống phải đưa ra một kết quả nhất quán trên mọi thiết bị.
US-R01 còn yêu cầu nhắn tức thì, lưu lịch sử và gửi media, với hạ tầng thông báo do resort vận hành. [Phạm vi MVP](01-pham-vi.md) · [Use case resort](20-resort-usecases.md)

## Quyết định

Tập trung quy tắc nghiệp vụ và kiểm tra quyền tại một ứng dụng NestJS. Android và WebUI dùng chung hợp đồng HTTP. PostgreSQL lưu trạng thái đã xác nhận. Android dùng Room cho dữ liệu cần đọc lại trên thiết bị.
Riêng với tin nhắn, tách đường ghi bền vững, đường báo tin tức thì và đường thông báo nền để một lần rớt kết nối không làm mất lịch sử. [Hợp đồng API](06-api-contract.md)

### Ứng dụng và dữ liệu

| Thành phần | Công nghệ được chọn | Lý do và hệ quả | Hiện trạng |
|---|---|---|---|
| Android | Kotlin, Jetpack Compose, Material 3, Navigation Compose, AndroidX ViewModel, Coroutines và StateFlow | Một ứng dụng phục vụ ba vai trò. Màn hình quan sát trạng thái từ ViewModel, còn navigation và cấp dependency tập trung tại app. | Đã cấu hình nền Compose và navigation. Việc nối dữ liệu thật được nghiệm thu theo từng luồng. |
| Build Android | Gradle Wrapper, Kotlin DSL, Android Gradle Plugin, version catalog và KSP | Các module dùng chung phiên bản. KSP phục vụ sinh mã cho Room. | Đã cấu hình Gradle 9.6.0, AGP 9.3.0 và Kotlin 2.2.10 trong cấu hình dự án. |
| Kết nối và cache | Ktor Client trên OkHttp, ContentNegotiation, kotlinx.serialization, Room và SQLite | DTO mô tả hợp đồng mạng. Room giữ bản sao dữ liệu đã được server xác nhận. Khi gửi lệnh bị timeout, client giữ khóa gửi để thử lại an toàn. | Đã khai báo Ktor 3.6.1 và Room 2.8.5. Chính sách cache và retry thuộc tiêu chí tích hợp. |
| Backend | Node.js, TypeScript, NestJS với Express, Swagger/OpenAPI | Module chia theo nghiệp vụ. Android và WebUI dùng chung quy tắc, mã lỗi và endpoint dưới `/api/v1`. | Đã cấu hình NestJS 12 và xuất mô tả API tại `/api/docs-json`. |
| Dữ liệu nghiệp vụ | PostgreSQL, Prisma Client, Prisma Migrate và seed | Transaction và ràng buộc trong DB bảo vệ các thao tác như đặt phòng hoặc nhận việc. Migration và seed tái tạo dữ liệu demo trên máy khác. | Đã cấu hình Prisma 6 và PostgreSQL 17. Schema phát triển theo từng sprint. |
| Tài khoản và phiên | Bearer JWT, bcryptjs, kiểm tra vai trò và quyền trên từng bản ghi. Android chọn Keystore để bảo vệ khóa dùng cho lưu phiên. | Cùng vai trò Khách vẫn chỉ được đọc booking hoặc hội thoại mình tham gia. | Server có mã ký và kiểm JWT HS256, băm mật khẩu bằng bcryptjs. Android hiện mới có interface SecureSessionStore. |
| Admin WebUI | Waku, React, TypeScript và Ant Design | Waku tổ chức trang quản trị. Ant Design cung cấp bảng và biểu mẫu cho năm nhóm dữ liệu nền. Các thao tác ghi đi qua NestJS như trên Android. | Đã khai báo Waku 1.0.0-rc.3, React 19 và Ant Design 6. |

Nguồn đối chiếu phiên bản là [Android version catalog](../apps/android/gradle/libs.versions.toml), [Gradle Wrapper](../apps/android/gradle/wrapper/gradle-wrapper.properties), [server manifest](../apps/server/package.json), [Prisma schema](../apps/server/prisma/schema.prisma) và [WebUI manifest](../apps/admin-web-ui/package.json). Thiết kế chi tiết nằm tại [Android](03-android.md), [server](04-server.md) và [Admin WebUI](05-admin-web.md).

### Nhắn tin và media trên hạ tầng resort

| Nhu cầu | Quyết định và lý do | Hiện trạng |
|---|---|---|
| Hội thoại và lịch sử | NestJS ghi tin qua HTTPS. PostgreSQL lưu thành viên, nội dung, khóa gửi và số thứ tự trong từng hội thoại. Sau reconnect, thiết bị tải bù theo số thứ tự và đối chiếu ID để loại tin trùng. | Theo thiết kế US-R01 cho ba cặp Khách–Nhân viên, Nhân viên–Nhân viên và Admin–Nhân viên. |
| Nhận tin tức thì | Ktor WebSockets kết nối WSS tới NestJS WsAdapter. Server phát sự kiện sau khi transaction lưu tin thành công. Một instance NestJS giữ danh sách socket theo tài khoản trong MVP. | Theo thiết kế Sprint 3. |
| Thông báo nền | Worker NestJS đọc PushJob trong PostgreSQL và gửi tín hiệu tới ntfy do resort tự host. Distributor ntfy trên Android chuyển tín hiệu qua UnifiedPush. Điện thoại cần được cấu hình distributor và truy cập được mạng của resort. | Theo thiết kế Sprint 3, cần nghiệm thu trên thiết bị thật khi ngắt Internet công cộng. |
| Ảnh, video và âm thanh | Android dùng Photo Picker hoặc bộ chọn tài liệu. NestJS nhận multipart, lưu tệp trên volume riêng và lưu metadata trong PostgreSQL. Tải tệp qua endpoint kiểm quyền thành viên. | Theo thiết kế. Sprint 3 kiểm tra đọc lại trên thiết bị khác và sau khôi phục DB cùng volume. |

[Hợp đồng media và lịch sử](06-api-contract.md) · [ERD](08-server-erd.md) · [Triển khai Android và push](18-android-implementation.md) · [Sprint Backlog](17-sprint-backlog.md)

### Kiểm thử, tích hợp và tài liệu

| Khu vực | Công nghệ và mục đích | Cấu hình đối chiếu |
|---|---|---|
| Android | JUnit 4, coroutine test, Ktor MockEngine, Room testing, AndroidX Test, Espresso và Compose UI Test phục vụ kiểm tra repository, migration, màn hình và navigation. | [Version catalog](../apps/android/gradle/libs.versions.toml) · [Android CI](../.github/workflows/android-ci.yml) |
| Backend và WebUI | Vitest và Supertest cho server. WebUI kiểm fixture, chạy TypeScript typecheck rồi build Waku. GitHub Actions tách workflow Android và workflow web/server. | [Web/server CI](../.github/workflows/web-server-ci.yml) · [Quy trình GitHub](15-github-workflow.md) |
| Môi trường chạy | CI dùng Java 17 cho Android và Node.js 24 cho web/server. Docker Compose hiện khởi tạo PostgreSQL với named volume. ntfy, TLS và volume media là các thành phần cần bổ sung khi triển khai US-R01. | [Docker Compose](../apps/server/compose.yaml) · [Kế hoạch giao hàng](07-ke-hoach.md) |
| Tài liệu thiết kế | Markdown lưu quyết định và API contract cạnh mã nguồn. Mermaid mô tả ERD, sequence và class. PlantUML lưu nguồn use case và activity để render lại sau mỗi thay đổi. | [Sequence](11-android-sequence.md) · [Activity](13-activity-diagrams.md) · [Use case](14-usecase-diagrams.md) |

## Hệ quả và điều kiện xem xét lại

Mọi thao tác ghi nghiệp vụ cần kết nối tới server. Thiết bị chưa cấu hình distributor vẫn đọc được lịch sử và nhận tin khi mở ứng dụng. Đội vận hành chịu trách nhiệm máy chủ ntfy, chứng chỉ TLS và bản sao lưu nhất quán giữa DB với thư mục media. Vì vậy, nghiệm thu cần chứng minh cả việc mở thông báo trên điện thoại lẫn việc phục hồi tin và tệp sau sự cố.

Xem xét lại quyết định khi cần chạy nhiều instance NestJS, khi volume media vượt khả năng sao lưu tại một máy chủ, hoặc khi khách phải nhận thông báo nền mà chỉ cài một APK. Ba thay đổi này lần lượt tác động đến định tuyến WebSocket, lưu trữ tệp và cách phân phối push trên Android.
