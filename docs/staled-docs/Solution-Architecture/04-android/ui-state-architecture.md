# UI State Architecture

## Unidirectional data flow

```mermaid
flowchart LR
  UI[Compose UI] -->|UiAction| VM[ViewModel]
  VM -->|Use case / repository| Domain[Domain/Application port]
  Domain --> Data[Local + remote adapters]
  Data -->|Flow domain model| VM
  VM -->|StateFlow UiState| UI
  VM -->|Effect channel| Effect[Navigation / snackbar / launcher]
```

```kotlin
data class BookingUiState(
    val content: BookingContent? = null,
    val isRefreshing: Boolean = false,
    val submit: SubmitState = SubmitState.Idle,
    val sync: SyncBadge = SyncBadge.Synced,
    val error: UiProblem? = null,
)

sealed interface BookingAction {
    data object Refresh : BookingAction
    data class Confirm(val form: BookingForm) : BookingAction
    data object Retry : BookingAction
}
```

## Phân loại

| Loại | Lưu ở đâu | Ví dụ |
|---|---|---|
| Durable business state | Room/backend; expose qua Flow | Booking, task, invoice |
| Screen state | ViewModel `StateFlow` | filter, selection, loading |
| Restorable input | `SavedStateHandle` có giới hạn | draft text nhỏ, selected tab |
| Ephemeral effect | Effect stream xử lý một lần | navigation, snackbar, permission launcher |

Không nhét navigation/snackbar vào durable `UiState` bằng boolean dễ phát lại. UI render đầy đủ từ state và gửi action; Composable không gọi repository trực tiếp.

## Loading/error/content

- Giữ content cũ khi refresh; chỉ full-screen loading khi chưa có dữ liệu.
- Error có `code`, message phù hợp người dùng và recovery action; không hiển thị exception/raw server detail.
- Command phải có trạng thái `Submitting → PendingSync/Success/Rejected`; chặn double tap và vẫn gửi idempotency key.
- Validation tức thời ở client giúp UX; quyết định cuối ở backend, field error map về form.

## State ownership

State được hoist tới owner nhỏ nhất cần chia sẻ. Cross-feature state (session, unread count) qua dedicated store/repository, không qua global mutable singleton. ViewModel không giữ `Activity`, `NavController`, view hoặc mutable DTO.

## Testing

Dùng turbine/coroutine test để kiểm tra chuỗi state cho happy/error/retry/conflict; Compose test chỉ kiểm tra semantics và action wiring. Clock/dispatcher/UUID là injectable để state deterministic.
