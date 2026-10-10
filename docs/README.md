# Resort Management Documentation

Bộ tài liệu thống nhất từ yêu cầu nghiệp vụ đến thiết kế giải pháp cho hệ thống quản lý resort.

| Nhóm | Nội dung |
|---|---|
| [Business Analyst](Business-Analyst/README.md) | Yêu cầu Product Owner, use case, user story và sơ đồ nghiệp vụ |
| [Solution Architecture](Solution-Architecture/README.md) | Thiết kế Android, backend, dữ liệu, bảo mật, API và quyết định kiến trúc |
| [Documentation utility](util/README.md) | Cách chạy website tài liệu, ReDoc và build diagram |

## Nguyên tắc truy vết

ID `Rxx`, `UCxx`, `USxx` thuộc tài liệu BA. Các quyết định kiến trúc dùng `ADR-xxx`; endpoint và schema dùng duy nhất nguồn [OpenAPI](Solution-Architecture/03-backend-api/openapi.yaml). Mọi tài liệu kiến trúc phải chỉ ra quy tắc nghiệp vụ được bảo vệ thay vì lặp lại định nghĩa kỹ thuật.
