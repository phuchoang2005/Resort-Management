package org.mobile.resort.booking.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun MyBookingsRoute(
    viewModel: MyBookingsViewModel,
    onSearchRooms: () -> Unit = {},
    onOpenBooking: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    MyBookingsScreen(
        state = state,
        onRetry = viewModel::load,
        onSearchRooms = onSearchRooms,
        onOpenBooking = onOpenBooking,
        modifier = modifier,
    )
}
