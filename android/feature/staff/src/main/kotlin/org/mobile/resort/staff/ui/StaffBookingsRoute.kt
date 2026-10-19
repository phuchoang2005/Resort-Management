package org.mobile.resort.staff.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import org.mobile.resort.core.model.BookingStatus
import org.mobile.resort.staff.data.StaffBookingItem

@Composable
fun StaffBookingsRoute(
    viewModel: StaffBookingsViewModel,
    onNavigateToCheckIn: (String) -> Unit,
    onNavigateToInvoice: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    StaffBookingsScreen(
        uiState = uiState,
        onFilterSelected = { viewModel.setFilter(it) },
        onCheckInClick = { bookingId ->
            viewModel.checkIn(bookingId)
        },
        onBookingClick = { booking: StaffBookingItem ->
            if (booking.status == BookingStatus.CONFIRMED) {
                onNavigateToCheckIn(booking.id)
            } else {
                onNavigateToInvoice(booking.id)
            }
        },
        onRefresh = { viewModel.loadBookings() },
        modifier = modifier
    )
}
