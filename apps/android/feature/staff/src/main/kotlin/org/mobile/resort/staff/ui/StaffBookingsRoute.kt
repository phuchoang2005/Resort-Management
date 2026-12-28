package org.mobile.resort.staff.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.mobile.resort.staff.ui.model.StaffBookingItem

@Composable
fun StaffBookingsRoute(
    viewModel: StaffBookingsViewModel,
    onCheckInClick: (String) -> Unit,
    onBookingClick: (StaffBookingItem) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    StaffBookingsScreen(
        uiState = uiState,
        onFilterSelected = viewModel::selectFilter,
        onCheckInClick = onCheckInClick,
        onBookingClick = onBookingClick,
        onBack = onBack,
        modifier = modifier,
    )
}
