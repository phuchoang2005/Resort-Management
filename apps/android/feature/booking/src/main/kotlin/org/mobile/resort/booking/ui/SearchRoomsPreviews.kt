package org.mobile.resort.booking.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import java.time.LocalDate
import org.mobile.resort.booking.data.fake.FakeBookingRepository
import org.mobile.resort.core.ui.Empty

@Preview(showBackground = true)
@Composable
private fun SearchRoomsDemoPreview() {
    PreviewSurface {
        SearchRoomsRoute(viewModel { SearchRoomsViewModel(FakeBookingRepository()) })
    }
}

@Preview(showBackground = true)
@Composable
private fun SearchRoomsDateErrorPreview() {
    val day = LocalDate.of(2026, 11, 2)
    PreviewSurface {
        SearchRoomsScreen(
            state = SearchRoomsUiState(checkIn = day, checkOut = day, checkOutError = "Ngày đi phải sau ngày đến"),
            onCheckInChange = {},
            onCheckOutChange = {},
            onGuestsChange = {},
            onSearch = {},
            onRoomSelected = {},
            onBook = {},
            onBookingDismissed = {},
            onBookingShown = {},
            onOpenBooking = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SearchRoomsEmptyPreview() {
    PreviewSurface {
        SearchRoomsScreen(
            state =
                SearchRoomsUiState(
                    checkIn = LocalDate.of(2026, 11, 2),
                    checkOut = LocalDate.of(2026, 11, 4),
                    guests = 6,
                    results = Empty,
                ),
            onCheckInChange = {},
            onCheckOutChange = {},
            onGuestsChange = {},
            onSearch = {},
            onRoomSelected = {},
            onBook = {},
            onBookingDismissed = {},
            onBookingShown = {},
            onOpenBooking = {},
        )
    }
}

@Composable
private fun PreviewSurface(content: @Composable () -> Unit) {
    MaterialTheme { Surface(content = content) }
}
