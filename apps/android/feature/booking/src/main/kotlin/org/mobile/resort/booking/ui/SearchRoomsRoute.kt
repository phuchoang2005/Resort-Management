package org.mobile.resort.booking.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun SearchRoomsRoute(
    viewModel: SearchRoomsViewModel,
    onOpenBooking: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    SearchRoomsScreen(
        state = state,
        onCheckInChange = viewModel::onCheckInChange,
        onCheckOutChange = viewModel::onCheckOutChange,
        onGuestsChange = viewModel::onGuestsChange,
        onSearch = viewModel::search,
        onRoomSelected = viewModel::onRoomSelected,
        onBook = viewModel::book,
        onBookingDismissed = viewModel::onBookingDismissed,
        onBookingShown = viewModel::onBookingShown,
        onOpenBooking = { id ->
            viewModel.onBookingShown()
            onOpenBooking(id)
        },
        modifier = modifier,
    )
}
