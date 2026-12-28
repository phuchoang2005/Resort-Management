package org.mobile.resort.services.ui

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.mobile.resort.core.network.ApiException
import org.mobile.resort.services.data.CustomServiceRepository

internal class CustomServiceRequestsActions(
    private val repository: CustomServiceRepository,
    private val bookingId: String,
    private val checkedIn: Boolean,
    private val state: MutableStateFlow<CustomServiceRequestsUiState>,
) {
    fun refresh(scope: CoroutineScope) {
        state.update { it.copy(isLoading = true, errorMessage = null) }
        scope.launch {
            repository
                .loadRequests(bookingId)
                .fold(
                    { rows -> state.update { it.copy(isLoading = false, requests = rows) } },
                    { error -> state.update { it.copy(isLoading = false, errorMessage = error.guestMessage()) } },
                )
        }
    }

    fun submit(scope: CoroutineScope) {
        if (state.value.isSubmitting) return
        val input = runCatching {
            state.value.toInput(checkedIn)
        }
            .getOrElse { error ->
                state.update { current -> current.copy(errorMessage = error.message) }
                return
            }
        state.update { it.copy(isSubmitting = true, errorMessage = null, infoMessage = null) }
        scope.launch {
            repository
                .createRequest(
                    bookingId,
                    null,
                    input.description,
                    input.preferredAt,
                    input.participants,
                )
                .fold(
                    { row ->
                        state.update {
                            it.copy(
                                isSubmitting = false,
                                description = "",
                                requests = listOf(row) + it.requests,
                                infoMessage = "Yêu cầu đã được gửi đến nhân viên.",
                            )
                        }
                    },
                    { error -> state.update { it.copy(isSubmitting = false, errorMessage = error.guestMessage()) } },
                )
        }
    }

    fun accept(id: String, scope: CoroutineScope) = change(id, true, scope)

    fun decline(id: String, scope: CoroutineScope) = change(id, false, scope)

    private fun change(id: String, accept: Boolean, scope: CoroutineScope) {
        if (state.value.actionRequestId != null || (accept && !checkedIn)) return
        state.update { it.copy(actionRequestId = id, errorMessage = null, infoMessage = null) }
        scope.launch {
            (if (accept) repository.acceptOffer(id) else repository.declineOffer(id)).fold(
                { row ->
                    state.update { current ->
                        current.copy(
                            actionRequestId = null,
                            requests = current.requests.map { if (it.id == id) row else it },
                            infoMessage = if (accept) "Đã chấp nhận phương án." else "Đã từ chối phương án.",
                        )
                    }
                },
                { error ->
                    val rows = repository.loadRequests(bookingId).getOrNull()
                    state.update {
                        it.copy(
                            actionRequestId = null,
                            requests = rows ?: it.requests,
                            errorMessage = error.guestMessage(),
                        )
                    }
                },
            )
        }
    }

    private fun Throwable.guestMessage() =
        if (this is ApiException) message else "Không thể kết nối máy chủ. Vui lòng thử lại."
}
