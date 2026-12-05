# 22 — Thiết kế UML cho hệ thống nhắn tin tức thì

Tài liệu mô tả thiết kế US-R01 trên Android cho ba cặp Khách ↔ Nhân viên, Nhân viên ↔ Nhân viên và Admin ↔ Nhân viên. IM-01 và IM-02 mô tả cấu trúc dữ liệu và vòng đời tệp. IM-03 đến IM-07 là các sequence diagram, lần lượt mô tả mở hội thoại, truyền media, gửi tin, nhận thông báo nền và khôi phục lịch sử. [Use case](20-resort-usecases.md) · [Hợp đồng API](06-api-contract.md) · [ADR-001](21-adr-001-cong-nghe-mvp.md)

## IM-01. Class diagram — Hội thoại, tin nhắn và thiết bị

```mermaid
classDiagram
  direction TB
  class User {
    UUID id
    Role role
  }
  class Booking {
    UUID guestId
    BookingStatus status
  }
  class Conversation {
    UUID id
    long lastSeq
  }
  class Message {
    UUID id
    UUID senderId
    long seq
    String body
    UUID idempotencyKey
  }
  class Attachment {
    UUID uploaderId
    UUID uploadKey
    String storageKey
    String mimeType
    long byteSize
  }
  class PushJob {
    UUID recipientId
    Status status
    Instant retryAt
  }
  class PushDevice {
    UUID installationId
    String endpoint
  }
  User "2" -- "0..*" Conversation : thành viên
  Booking "0..1" -- "0..*" Conversation : kỳ lưu trú
  Conversation "1" *-- "0..*" Message : lịch sử
  Conversation "1" -- "0..*" Attachment : phạm vi upload
  Message "0..1" -- "0..1" Attachment : tệp đính kèm
  Message "1" -- "0..*" PushJob : báo tin
  User "1" -- "0..*" PushDevice : đăng ký
  PushDevice "1" -- "0..*" PushJob : thiết bị đích
```

Mỗi hội thoại có đúng hai thành viên. Cặp có khách gắn với một booking của khách đó. Hai cặp nội bộ độc lập với booking. PostgreSQL lưu thứ tự tin theo từng hội thoại và lưu metadata của tệp. NestJS dùng storageKey để đọc nội dung từ volume riêng sau khi kiểm quyền tải. [ERD PostgreSQL](08-server-erd.md)

## IM-02. State diagram — Vòng đời một tệp media

```mermaid
stateDiagram-v2
  state "Đang ghi tệp" as Writing
  state "Chờ gắn vào tin" as Pending
  state "Đã gắn vào tin" as Linked
  state "Đã dọn tệp tạm" as Removed
  [*] --> Writing
  Writing --> Pending : Đã ghi đủ byte và lưu metadata
  Writing --> Removed : Dọn phần ghi dở sau lỗi
  Pending --> Linked : Commit tin cùng attachmentId
  Pending --> Pending : Retry upload cùng khóa và byte
  Pending --> Removed : Quá 24 giờ và vẫn chưa gắn tin
  Linked --> Linked : Thành viên đọc hoặc phát lại
  Removed --> [*]
```

Điểm phân biệt là commit của tin nhắn. Upload thành công trả attachmentId để người gửi tiếp tục soạn. Tệp xuất hiện trong lịch sử khi transaction gắn tệp vào tin thành công. Tác vụ dọn phải kiểm lại trạng thái dưới khóa để tránh xóa tệp vừa được gửi. [Thiết kế lưu media](18-android-implementation.md)

## IM-03. Sequence — Chọn liên hệ và mở hội thoại

```mermaid
sequenceDiagram
  actor U as Người dùng
  participant A as Android
  participant N as NestJS
  participant D as PostgreSQL
  U->>A: Chọn liên hệ
  A->>N: GET /messaging/contacts với bookingId nếu có
  N->>D: Lọc liên hệ theo vai trò và kỳ ở
  N-->>A: Danh sách được phép nhắn
  A->>N: POST /conversations với peerId và bookingId nếu có
  N->>D: Kiểm lại cặp tài khoản và ngữ cảnh
  alt Sai cặp hoặc sai chủ booking
    N-->>A: 403 FORBIDDEN
  else Mở mới cho khách ngoài kỳ CHECKED_IN
    N-->>A: 409 INVALID_STATE
  else Hợp lệ
    N->>D: Tìm hoặc tạo theo cặp thành viên và booking
    N-->>A: 200 nếu đã có, 201 nếu vừa tạo
    A-->>U: Mở hội thoại theo conversationId
  end
```

Sau check-out, hai thành viên truy cập hội thoại cũ từ hộp thư để đọc lại. Quyền Admin cũng chỉ mở các hội thoại mà chính tài khoản Admin tham gia.

## IM-04. Sequence — Tải media lên và đọc lại từ thiết bị khác

```mermaid
sequenceDiagram
  participant A as Android người gửi
  participant N as NestJS
  participant V as Volume media
  participant D as PostgreSQL
  participant B as Android người nhận
  A->>N: POST attachments với multipart và khóa upload
  N->>D: Kiểm thành viên, kỳ ở và khóa upload
  alt Tệp quá lớn hoặc sai định dạng
    N-->>A: 413 hoặc 415
  else Upload mới hợp lệ
    N->>V: Ghi hoàn chỉnh stream vào tệp riêng
    N->>D: Lưu metadata chờ theo người gửi và hội thoại
    N-->>A: 201 Attachment
  else Retry cùng khóa và cùng byte
    N-->>A: Trả lại cùng attachmentId
  end
  Note over A,D: Sau khi gửi tin thành công ở IM-05
  B->>N: GET attachments/{attachmentId}/content với bearer
  N->>D: Kiểm người đọc và tệp đã gắn vào tin của hội thoại
  opt Được phép tải
    N->>V: Đọc toàn bộ hoặc một byte range
    N-->>B: 200 toàn tệp hoặc 206 một phần
  end
```

Mỗi tin có tối đa một ảnh, video hoặc tệp âm thanh, có thể kèm chú thích. Hai bước upload và gửi tin có khóa riêng, nên người gửi có thể thử gửi lại sau timeout bằng attachmentId đã nhận. WebSocket và push không vận chuyển byte media.

## IM-05. Sequence — Ghi tin, chống trùng và phát tức thì

```mermaid
sequenceDiagram
  participant A as Android người gửi
  participant N as NestJS
  participant D as PostgreSQL
  participant B as Android người nhận
  A->>N: POST messages với nội dung, ID tệp nếu có và khóa gửi
  N->>D: Mở transaction, kiểm quyền và tra khóa gửi
  alt Khóa đã dùng, cùng nội dung và tệp
    N-->>A: Trả lại tin đã lưu
  else Khóa đã dùng với payload khác
    N-->>A: 409 IDEMPOTENCY_KEY_REUSED
  else Khóa mới nhưng kỳ ở đã kết thúc
    N-->>A: 409 INVALID_STATE
  else Tin mới hợp lệ
    N->>D: Cấp seq, ghi Message, gắn tệp và tạo PushJob theo bản cài
    D-->>N: Commit
    par Xác nhận lệnh gửi
      N-->>A: 201 Message
    and Phát tới socket của hai thành viên đang kết nối
      N-->>A: message.created
      N-->>B: message.created
    end
  end
```

Với hội thoại có khách, server khóa booking rồi khóa conversation để tuần tự hóa việc gửi tin với check-out. Với hội thoại nội bộ, server chỉ cần khóa conversation cho bước cấp seq. Android hợp nhất response và sự kiện theo messageId để màn hình người gửi chỉ hiển thị một tin.

## IM-06. Sequence — Push nội bộ khi Android ở nền

```mermaid
sequenceDiagram
  participant A as App resort
  participant T as ntfy Android
  participant N as NestJS và worker
  participant D as PostgreSQL
  participant P as ntfy server resort
  A->>T: Đăng ký nhận qua UnifiedPush
  T-->>A: Endpoint của bản cài
  A->>N: PUT /me/push-devices/{installationId}
  N->>D: Gắn endpoint với tài khoản đã xác thực
  Note over N,D: Worker chỉ thấy job sau commit ở IM-05
  N->>D: Lấy job và kiểm tài khoản hiện tại của bản cài
  N->>P: Gửi conversationId, messageId và recipientId
  alt Relay tạm thời không sẵn sàng
    N->>D: Lên lịch retry có backoff
  else Relay tiếp nhận
    P-->>T: Tín hiệu qua kết nối của distributor
    T-->>A: UnifiedPush chuyển tín hiệu cho receiver
    opt Đúng phiên, app ở nền và có quyền thông báo
      A->>A: Hiện thông báo với tag theo messageId
      A->>N: Khi chạm, kiểm phiên và tải hội thoại
    end
  end
```

Push chỉ thông báo cho bản cài của người nhận. Khi logout, app thu hồi đăng ký và xóa thông báo cũ. Khi distributor ngừng chạy hoặc thiết bị mất mạng, người dùng vẫn có thể đọc phần lịch sử đã lưu theo IM-07.

## IM-07. Sequence — Mở lịch sử, cuộn trang cũ và kết nối lại

```mermaid
sequenceDiagram
  participant A as Android
  participant N as NestJS
  participant D as PostgreSQL
  A->>N: Mở WSS /ws/messages với bearer
  N-->>A: Socket gắn với tài khoản
  alt Mở hội thoại lần đầu trên thiết bị
    A->>N: GET messages không có cursor
    N->>D: Kiểm thành viên, lấy 50 tin mới nhất
    N-->>A: Trang tin theo seq tăng dần
    opt Người dùng cuộn lên
      A->>N: GET messages với beforeSeq nhỏ nhất đã tải
      N-->>A: Trang liền trước, tối đa 50 tin
    end
  else Kết nối lại sau gián đoạn
    loop Đến khi API trả trang rỗng
      A->>N: GET messages với afterSeq liên tục cuối cùng
      N->>D: Kiểm thành viên, đọc trang kế tiếp
      N-->>A: Tối đa 50 tin theo seq tăng dần
    end
  end
  Note over A,N: Sự kiện socket có thể đến trong lúc GET đang chạy
  A->>A: Hợp nhất theo messageId, sắp theo seq
```

Ví dụ, thiết bị đã đọc tới seq 40 và nhận sự kiện seq 43 ngay sau reconnect. Client vẫn gọi GET với afterSeq bằng 40 để lấy cả 41 và 42. Khi trang trả về chứa 43, client hợp nhất bản sao theo messageId. Cách này giữ đủ lịch sử khi đổi mạng hoặc khi phản hồi HTTP và sự kiện đến khác thứ tự.
