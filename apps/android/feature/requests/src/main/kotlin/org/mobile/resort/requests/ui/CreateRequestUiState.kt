package org.mobile.resort.requests.ui

import org.mobile.resort.core.model.RequestType
import org.mobile.resort.core.network.dto.SupportRequestDto
import org.mobile.resort.requests.data.RequestPlace
import org.mobile.resort.requests.data.StayingBooking

data class TransferDraft(
    val fromPlaceId: String? = null,
    val toPlaceId: String? = null,
    val date: String = "",
    val time: String = "",
    val passengers: String = "",
    val luggageNote: String = "",
)

data class CreateRequestUiState(
    val isLoading: Boolean = true,
    val bookings: List<StayingBooking> = emptyList(),
    val selectedBookingId: String? = null,
    val type: RequestType = RequestType.HOUSEKEEPING,
    val description: String = "",
    val transfer: TransferDraft = TransferDraft(),
    val places: List<RequestPlace> = emptyList(),
    val isLoadingPlaces: Boolean = false,
    val placesError: String? = null,
    val isSaving: Boolean = false,
    val retryPending: Boolean = false,
    val errorMessage: String? = null,
    val created: SupportRequestDto? = null,
) {
    val canEdit: Boolean
        get() = !isSaving && !retryPending
}
