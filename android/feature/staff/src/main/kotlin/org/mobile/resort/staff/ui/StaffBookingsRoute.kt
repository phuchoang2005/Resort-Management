package org.mobile.resort.staff.ui

import androidx.compose.runtime.Composable

@Composable
fun StaffBookingsRoute(onCheckIn: () -> Unit, onOpenInvoice: () -> Unit) {
    StaffBookingsScreen(
        onCheckInClick = { onCheckIn() },
        onBookingClick = { onOpenInvoice() },
    )
}
