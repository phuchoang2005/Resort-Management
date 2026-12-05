# 12 — Class Diagram client Android

Các sơ đồ mô tả class/interface trong `src/main` để triển khai [cấu trúc Android](09-android-structure.md). Tên là hợp đồng thiết kế, có thể đổi nhất quán trong PR nếu API đổi. Hàm Compose như `LoginScreen`, `SearchRoomsScreen`, `StaffRequestsScreen` là **function**, nên nằm trong cây thư mục và sequence, không vẽ sai thành class. `Route` giữ ViewModel và điều hướng; `Screen` nhận state/callback. Không có Domain layer riêng cho MVP: quy tắc quyết định ở NestJS, repository dùng chung điều phối Ktor + Room.

## C1. Class phụ thuộc và trách nhiệm

```mermaid
classDiagram
  class AppContainer {
    +apiClientFactory
    +appDatabase
    +sessionManager
    +authRepository
    +bookingRepository
    +serviceRepository
    +requestRepository
    +staffRepository
    +adminRepository
  }
  class SecureSessionStore {
    <<interface>>
    +readSession()
    +saveSession()
    +clear()
  }
  class SessionManager {
    +onLogin()
    +onUnauthorized()
    +logout()
  }
  class ApiClientFactory {
    +createHttpClient()
    +installAuthPlugin()
  }
  class AppDatabase {
    +catalogDao()
    +bookingDao()
    +serviceDao()
    +invoiceDao()
    +requestDao()
    +clearAllTables()
  }
  class AuthRepository {
    +register()
    +login()
    +me()
  }
  class BookingRepository {
    <<interface>>
    +observeMineAndRefresh()
    +getBooking()
    +searchAvailable()
    +createBooking()
    +cancelBooking()
  }
  class DefaultBookingRepository {
    +observeMineAndRefresh()
    +getBooking()
    +searchAvailable()
    +createBooking()
    +cancelBooking()
  }
  class ServiceRepository {
    <<interface>>
    +loadCatalogAndSlots()
    +loadBookingServices()
    +bookService()
    +cancelService()
  }
  class DefaultServiceRepository {
    +loadCatalogAndSlots()
    +loadBookingServices()
    +bookService()
    +cancelService()
  }
  class RequestRepository {
    <<interface>>
    +observeAndRefresh()
    +createRequest()
    +cancelRequest()
  }
  class DefaultRequestRepository {
    +observeAndRefresh()
    +createRequest()
    +cancelRequest()
  }
  class StaffRepository {
    <<interface>>
    +loadBookings()
    +loadRooms()
    +loadServiceBookings()
    +loadRequests()
    +checkIn()
    +loadInvoice()
    +recordPayment()
    +checkOut()
    +completeService()
    +claimRequest()
    +completeRequest()
    +changeRoomStatus()
  }
  class DefaultStaffRepository {
    +loadBookings()
    +loadRooms()
    +loadServiceBookings()
    +loadRequests()
    +checkIn()
    +loadInvoice()
    +recordPayment()
    +checkOut()
    +completeService()
    +claimRequest()
    +completeRequest()
    +changeRoomStatus()
  }
  class AdminRepository {
    <<interface>>
    +loadRoomTypes()
    +saveRoomType()
    +loadRooms()
    +saveRoom()
    +loadServicesAndSlots()
    +saveServiceOrSlot()
    +loadStaffAccounts()
    +saveStaffAccount()
  }
  class DefaultAdminRepository {
    +loadRoomTypes()
    +saveRoomType()
    +loadRooms()
    +saveRoom()
    +loadServicesAndSlots()
    +saveServiceOrSlot()
    +loadStaffAccounts()
    +saveStaffAccount()
  }
  class LoginViewModel {
    +uiState
    +login()
  }
  class RegisterViewModel {
    +uiState
    +register()
  }
  class SearchRoomsViewModel {
    +uiState
    +search()
    +createBooking()
  }
  class MyBookingsViewModel {
    +uiState
    +refresh()
    +cancel()
  }
  class BookingDetailViewModel {
    +uiState
    +loadBooking()
    +cancel()
  }
  class ServiceCatalogViewModel {
    +uiState
    +loadSlots()
    +book()
  }
  class ServiceBookingDetailViewModel {
    +uiState
    +loadBookingServices()
    +cancel()
  }
  class CreateRequestViewModel {
    +uiState
    +create()
  }
  class MyRequestsViewModel {
    +uiState
    +refresh()
  }
  class RequestDetailViewModel {
    +uiState
    +loadHistory()
    +cancel()
  }
  class StaffBookingsViewModel {
    +uiState
    +loadBookings()
    +checkIn()
  }
  class InvoiceViewModel {
    +uiState
    +loadInvoice()
    +recordPayment()
    +checkOut()
  }
  class StaffServicesViewModel {
    +uiState
    +loadServiceBookings()
    +completeService()
  }
  class StaffRequestsViewModel {
    +uiState
    +loadRequests()
    +claimRequest()
    +completeRequest()
  }
  class RoomStatusViewModel {
    +uiState
    +loadRooms()
    +changeStatus()
  }
  class AdminCatalogViewModel {
    +uiState
    +load()
    +saveRoomTypeOrRoom()
    +saveServiceOrSlot()
  }
  class AdminStaffAccountsViewModel {
    +uiState
    +load()
    +saveStaffAccount()
  }

  AppContainer --> ApiClientFactory : tạo
  AppContainer --> AppDatabase : tạo
  AppContainer --> SessionManager : tạo
  AppContainer --> AuthRepository : cấp
  AppContainer --> BookingRepository : cấp
  AppContainer --> ServiceRepository : cấp
  AppContainer --> RequestRepository : cấp
  AppContainer --> StaffRepository : cấp
  AppContainer --> AdminRepository : cấp
  AuthRepository --> SessionManager : cập nhật phiên
  SessionManager --> SecureSessionStore : lưu token
  SessionManager --> AppDatabase : xóa cache
  LoginViewModel --> AuthRepository
  RegisterViewModel --> AuthRepository
  SearchRoomsViewModel --> BookingRepository
  MyBookingsViewModel --> BookingRepository
  BookingDetailViewModel --> BookingRepository
  ServiceCatalogViewModel --> ServiceRepository
  ServiceBookingDetailViewModel --> ServiceRepository
  CreateRequestViewModel --> RequestRepository
  MyRequestsViewModel --> RequestRepository
  RequestDetailViewModel --> RequestRepository
  StaffBookingsViewModel --> StaffRepository
  InvoiceViewModel --> StaffRepository
  StaffServicesViewModel --> StaffRepository
  StaffRequestsViewModel --> StaffRepository
  RoomStatusViewModel --> StaffRepository
  AdminCatalogViewModel --> AdminRepository
  AdminStaffAccountsViewModel --> AdminRepository
  DefaultBookingRepository ..|> BookingRepository
  DefaultServiceRepository ..|> ServiceRepository
  DefaultRequestRepository ..|> RequestRepository
  DefaultStaffRepository ..|> StaffRepository
  DefaultAdminRepository ..|> AdminRepository
```

Để không biến sơ đồ thành mạng đường nối khó đọc, các dependency API/DAO của implementation được chốt ở bảng dưới. Repository không tạo Ktor client hoặc Room bằng tay; `AppContainer` truyền vào constructor.

| Implementation | Remote API | Local DAO | Kết quả chính |
|---|---|---|---|
| `AuthRepository` | `AuthApi` | `SecureSessionStore` | token/role, xóa cache khi đổi user |
| `DefaultBookingRepository` | `BookingApi`, `CatalogApi` | `BookingDao`, `CatalogDao` | catalog, tìm/đặt/hủy phòng |
| `DefaultServiceRepository` | `ServiceApi` | `ServiceDao`, `InvoiceDao` | slot, lượt dịch vụ, khoản hóa đơn |
| `DefaultRequestRepository` | `RequestApi` | `RequestDao` | yêu cầu và lịch sử |
| `DefaultStaffRepository` | `StaffApi` | `BookingDao`, `ServiceDao`, `RequestDao`, `InvoiceDao` | vận hành check-in/out, thanh toán, công việc |
| `DefaultAdminRepository` | `AdminApi` | `CatalogDao`, `ServiceDao` chỉ cache đọc | CRUD phòng/loại phòng/dịch vụ/slot/nhân viên qua server; không cache tài khoản nhân viên |

## C2. API, Room DAO và cache entity

```mermaid
classDiagram
  class AuthApi {
    <<interface>>
    +register()
    +login()
    +me()
  }
  class CatalogApi {
    <<interface>>
    +getRoomTypes()
    +getAvailableRooms()
  }
  class BookingApi {
    <<interface>>
    +getMine()
    +getBooking()
    +createBooking()
    +cancelBooking()
    +getInvoice()
  }
  class ServiceApi {
    <<interface>>
    +getServices()
    +getSlots()
    +bookService()
    +getBookingServices()
    +cancelService()
  }
  class RequestApi {
    <<interface>>
    +createRequest()
    +getBookingRequests()
    +cancelRequest()
  }
  class StaffApi {
    <<interface>>
    +getBookings()
    +getRooms()
    +checkIn()
    +recordPayment()
    +checkOut()
    +getServiceBookings()
    +completeService()
    +getRequests()
    +claimRequest()
    +completeRequest()
    +changeRoomStatus()
  }
  class AdminApi {
    <<interface>>
    +getRoomTypes()
    +saveRoomType()
    +getRooms()
    +saveRoom()
    +getServices()
    +saveService()
    +getServiceSlots()
    +saveServiceSlot()
    +getStaffAccounts()
    +saveStaffAccount()
  }
  class CatalogDao {
    <<interface>>
    +observeRoomTypes()
    +upsertRoomTypes()
    +upsertRooms()
  }
  class BookingDao {
    <<interface>>
    +observeBookings()
    +upsertBookings()
  }
  class ServiceDao {
    <<interface>>
    +observeServices()
    +upsertServicesAndSlots()
    +upsertServiceBookings()
  }
  class InvoiceDao {
    <<interface>>
    +observeInvoice()
    +replaceInvoiceAndItems()
  }
  class RequestDao {
    <<interface>>
    +observeRequests()
    +replaceRequestsAndHistory()
  }
  class CacheSyncDao {
    <<interface>>
    +getLastRefresh()
    +setLastRefresh()
  }
  class CachedRoomTypeEntity {
    +id
    +name
    +capacity
    +nightlyPriceVnd
    +active
  }
  class CachedRoomEntity {
    +id
    +roomTypeId
    +number
    +status
    +active
  }
  class CachedBookingEntity {
    +id
    +code
    +guestId
    +roomId
    +checkIn
    +checkOut
    +status
    +totalAmountVnd
  }
  class CachedServiceEntity {
    +id
    +name
    +priceVnd
  }
  class CachedServiceSlotEntity {
    +id
    +serviceId
    +startsAtMs
    +capacity
    +remaining
  }
  class CachedServiceBookingEntity {
    +id
    +bookingId
    +slotId
    +status
    +priceSnapshotVnd
  }
  class CachedInvoiceEntity {
    +bookingId
    +totalVnd
    +paidVnd
    +balanceVnd
  }
  class CachedInvoiceItemEntity {
    +id
    +invoiceBookingId
    +type
    +amountVnd
    +active
  }
  class CachedSupportRequestEntity {
    +id
    +bookingId
    +type
    +source
    +status
    +assignedTo
  }
  class CachedRequestHistoryEntity {
    +id
    +requestId
    +fromStatus
    +toStatus
    +changedAtMs
  }
  class CacheSyncStateEntity {
    +resource
    +refreshedAtMs
  }

  AppDatabase --> CatalogDao
  AppDatabase --> BookingDao
  AppDatabase --> ServiceDao
  AppDatabase --> InvoiceDao
  AppDatabase --> RequestDao
  AppDatabase --> CacheSyncDao
  CatalogDao --> CachedRoomTypeEntity
  CatalogDao --> CachedRoomEntity
  BookingDao --> CachedBookingEntity
  ServiceDao --> CachedServiceEntity
  ServiceDao --> CachedServiceSlotEntity
  ServiceDao --> CachedServiceBookingEntity
  InvoiceDao --> CachedInvoiceEntity
  InvoiceDao --> CachedInvoiceItemEntity
  RequestDao --> CachedSupportRequestEntity
  RequestDao --> CachedRequestHistoryEntity
  CacheSyncDao --> CacheSyncStateEntity
  CachedRoomEntity --> CachedRoomTypeEntity : roomTypeId
  CachedServiceSlotEntity --> CachedServiceEntity : serviceId
  CachedServiceBookingEntity --> CachedBookingEntity : bookingId
  CachedInvoiceEntity --> CachedBookingEntity : bookingId
  CachedInvoiceItemEntity --> CachedInvoiceEntity : invoiceBookingId
  CachedSupportRequestEntity --> CachedBookingEntity : bookingId
  CachedRequestHistoryEntity --> CachedSupportRequestEntity : requestId
```

`AppDatabase` ở sơ đồ C2 là class đã định nghĩa trong C1; hai khối được vẽ riêng để dễ đọc. C2 chỉ liệt kê field đại diện trong hình; [ERD SQLite](10-android-sqlite.md) là danh sách cột đầy đủ. DTO network (`AuthDtos`, `BookingDtos`, `ServiceDtos`, `RequestDtos`, `InvoiceDtos`, `AdminDtos`) ánh xạ theo [API contract](06-api-contract.md), không dùng trực tiếp làm `@Entity` hay `UiState`. `AdminApi` dùng cùng `/admin/*` endpoint với Waku; tài khoản nhân viên không tạo bảng Room riêng. `ApiClientFactory`, entity, DAO, repository, database builder và `SecureSessionStore` đều là thành phần Android trong `src/main`.

## C3. State và enum màn hình

```mermaid
classDiagram
  class UiState {
    <<sealed>>
  }
  class Loading
  class Empty
  class Content {
    +data
    +isRefreshing
    +lastSyncedAt
  }
  class Error {
    +code
    +message
    +canRetry
  }
  class BookingStatus {
    <<enumeration>>
    CONFIRMED
    CHECKED_IN
    CHECKED_OUT
    CANCELLED
  }
  class RoomStatus {
    <<enumeration>>
    AVAILABLE
    OCCUPIED
    DIRTY
    MAINTENANCE
  }
  class ServiceBookingStatus {
    <<enumeration>>
    BOOKED
    DONE
    CANCELLED
  }
  class RequestStatus {
    <<enumeration>>
    NEW
    IN_PROGRESS
    DONE
    CANCELLED
  }
  UiState <|-- Loading
  UiState <|-- Empty
  UiState <|-- Content
  UiState <|-- Error
```

Mỗi ViewModel có `StateFlow<UiState>` riêng theo màn; `Content` không cho phép UI tự sửa trạng thái booking, tiền hoặc remaining slot. Enums phải khớp backend; mã lỗi HTTP map tập trung tại `ApiErrorMapper`. Khi API thêm enum/field, cập nhật contract, DTO, mapper, cache và UI trong cùng chuỗi PR nhỏ.

## C4. Messaging dùng chung cho ba vai trò

```mermaid
classDiagram
  ConversationViewModel --> MessagingRepository
  InboxViewModel --> MessagingRepository
  MessagingRepository --> MessagingApi
  MessagingRepository --> MessageSocket
  UnifiedPushReceiver --> NotificationRouter
  class MessagingApi {
    +openConversation(peerId, bookingId)
    +getMessages(id, afterSeq)
    +uploadAttachment(id, file, key)
    +loadAttachment(id, attachmentId)
    +sendMessage(id, body, attachmentIds, key)
    +registerDevice(endpoint)
  }
  class MessageSocket {
    +connect(session)
    +observeMessages()
    +disconnect()
  }
```

Repository hợp nhất sự kiện và response theo ID trong bộ nhớ của phiên. NotificationRouter kiểm tài khoản đích rồi mở hội thoại theo conversationId.
