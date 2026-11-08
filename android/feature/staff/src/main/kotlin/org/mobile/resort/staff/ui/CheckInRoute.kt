package org.mobile.resort.staff.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import org.mobile.resort.staff.ui.model.dummyStaffBookings
import org.mobile.resort.staff.ui.model.dummyStaffRoom

@Composable
fun CheckInRoute(onBack: () -> Unit, onOpenInvoice: () -> Unit) {
    var state by remember {
        mutableStateOf(CheckInUiState(booking = dummyStaffBookings.first(), room = dummyStaffRoom))
    }
    CheckInScreen(
        uiState = state,
        onConfirmCheckIn = { state = state.copy(isSuccess = true) },
        onBack = onBack,
        onNavigateToInvoice = onOpenInvoice,
    )
}
