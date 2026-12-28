package org.mobile.resort.requests.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.time.Clock
import java.time.DateTimeException
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.mobile.resort.core.model.RequestType
import org.mobile.resort.core.network.ApiException
import org.mobile.resort.core.network.dto.CreateSupportRequestDto
import org.mobile.resort.core.network.dto.TransferDto
import org.mobile.resort.requests.data.RequestRepository
import org.mobile.resort.requests.data.RequestValidationException
import org.mobile.resort.requests.data.resortZone

class CreateRequestViewModel(
    private val repository: RequestRepository,
    private val preferredBookingId: String? = null,
    initialType: RequestType = RequestType.HOUSEKEEPING,
    private val clock: Clock = Clock.systemUTC(),
    private val newKey: () -> String = { UUID.randomUUID().toString() },
) : ViewModel() {
    private data class Pending(val bookingId: String, val key: String, val body: CreateSupportRequestDto)

    var uiState by mutableStateOf(CreateRequestUiState(type = initialType))
        private set

    private var pending: Pending? = null
    private var loading: Job? = null
    private var loadingPlaces: Job? = null

    init {
        load()
        if (initialType == RequestType.TRANSFER) loadPlaces()
    }

    fun load() {
        if (loading?.isActive == true) return
        uiState = uiState.copy(isLoading = true, errorMessage = null)
        loading = viewModelScope.launch {
            try {
                val bookings = repository.stayingBookings()
                val selected = uiState.selectedBookingId ?: preferredBookingId
                uiState =
                    uiState.copy(
                        isLoading = false,
                        bookings = bookings,
                        selectedBookingId =
                            bookings.firstOrNull { it.id == selected }?.id ?: bookings.firstOrNull()?.id,
                    )
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                uiState = uiState.copy(isLoading = false, errorMessage = requestError(error))
            }
        }
    }

    fun loadPlaces() {
        if (loadingPlaces?.isActive == true) return
        uiState = uiState.copy(isLoadingPlaces = true, placesError = null)
        loadingPlaces = viewModelScope.launch {
            try {
                val places = repository.places()
                uiState =
                    uiState.copy(
                        places = places,
                        isLoadingPlaces = false,
                        placesError = if (places.size < 2) "Hiện chưa có đủ điểm hoạt động để yêu cầu xe." else null,
                    )
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                uiState = uiState.copy(isLoadingPlaces = false, placesError = requestError(error))
            }
        }
    }

    fun selectBooking(id: String) {
        if (!uiState.canEdit || uiState.bookings.none { it.id == id }) return
        uiState = uiState.copy(selectedBookingId = id, errorMessage = null)
    }

    fun selectType(type: RequestType) {
        if (!uiState.canEdit || type == uiState.type) return
        uiState = uiState.copy(type = type, transfer = TransferDraft(), errorMessage = null)
        if (type == RequestType.TRANSFER && uiState.places.isEmpty()) loadPlaces()
    }

    fun updateDescription(value: String) {
        if (uiState.canEdit) uiState = uiState.copy(description = value, errorMessage = null)
    }

    fun updateTransfer(draft: TransferDraft) {
        if (uiState.canEdit) uiState = uiState.copy(transfer = draft, errorMessage = null)
    }

    fun submit() {
        if (uiState.isSaving || uiState.created != null) return
        val intent =
            try {
                pending ?: newIntent()
            } catch (error: RequestValidationException) {
                uiState = uiState.copy(errorMessage = requestError(error))
                return
            }
        pending = intent
        uiState = uiState.copy(isSaving = true, errorMessage = null)
        viewModelScope.launch {
            try {
                val created = repository.create(intent.bookingId, intent.key, intent.body)
                pending = null
                uiState = uiState.copy(isSaving = false, retryPending = false, created = created)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                // A transport or server failure can happen after the create transaction commits.
                val rejected =
                    error is ApiException &&
                        (error.code in
                            setOf(
                                "VALIDATION_ERROR",
                                "INVALID_STATE",
                                "IDEMPOTENCY_KEY_REUSED",
                                "FORBIDDEN",
                                "NOT_FOUND",
                            ) || error.code.startsWith("HTTP_4") && error.code != "HTTP_429")
                if (rejected) pending = null
                uiState =
                    uiState.copy(isSaving = false, retryPending = pending != null, errorMessage = requestError(error))
            }
        }
    }

    fun consumeCreatedRequest() {
        uiState = uiState.copy(created = null)
    }

    private fun newIntent(): Pending {
        val booking = uiState.selectedBookingId ?: invalid("Chọn kỳ ở đang lưu trú trước khi gửi.")
        val description = uiState.description.trim()
        if (description.codePoints().count() !in 1L..500L) invalid("Chi tiết yêu cầu phải có 1–500 ký tự.")
        val transfer = if (uiState.type == RequestType.TRANSFER) validatedTransfer() else null
        return Pending(booking, newKey(), CreateSupportRequestDto(uiState.type, description, transfer))
    }

    private fun validatedTransfer(): TransferDto {
        val draft = uiState.transfer
        val from = draft.fromPlaceId ?: invalid("Chọn điểm đón.")
        val to = draft.toPlaceId ?: invalid("Chọn điểm đến.")
        if (from == to || uiState.places.none { it.id == from } || uiState.places.none { it.id == to }) {
            invalid("Điểm đón và điểm đến phải khác nhau và đang hoạt động.")
        }
        val pickup =
            try {
                LocalDate.parse(draft.date).atTime(LocalTime.parse(draft.time)).atZone(resortZone).toOffsetDateTime()
            } catch (_: DateTimeException) {
                invalid("Chọn ngày và giờ đón.")
            }
        if (!pickup.toInstant().isAfter(clock.instant())) invalid("Giờ đón phải ở tương lai.")
        val passengers =
            draft.passengers.toIntOrNull()?.takeIf { it > 0 } ?: invalid("Số khách phải là số nguyên dương.")
        val luggage = draft.luggageNote.trim().takeIf { it.isNotEmpty() }
        if (luggage != null && luggage.codePoints().count() > 200) invalid("Ghi chú hành lý tối đa 200 ký tự.")
        return TransferDto(from, to, pickup.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME), passengers, luggage)
    }

    private fun invalid(message: String): Nothing = throw RequestValidationException(message)
}
