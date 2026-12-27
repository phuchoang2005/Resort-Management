package org.mobile.resort.staff.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.mobile.resort.core.model.BookingStatus
import org.mobile.resort.staff.ui.components.BookingFilterRow
import org.mobile.resort.staff.ui.components.BookingItemCard
import org.mobile.resort.staff.ui.components.BookingsEmptyView
import org.mobile.resort.staff.ui.components.StaffTopAppBar
import org.mobile.resort.staff.ui.model.StaffBookingItem
import org.mobile.resort.staff.ui.model.dummyStaffBookings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StaffBookingsScreen(
    uiState: StaffBookingsUiState,
    onFilterSelected: (BookingStatus?) -> Unit,
    onCheckInClick: (String) -> Unit,
    onBookingClick: (StaffBookingItem) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = { StaffTopAppBar("Đặt phòng", onBack) },
        modifier = modifier
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    BookingFilterRow(
                        selectedFilter = uiState.selectedFilter,
                        onFilterSelected = onFilterSelected
                    )
                    uiState.errorMessage?.let { message ->
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = message,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                    if (uiState.filteredBookings.isEmpty()) {
                        BookingsEmptyView()
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(uiState.filteredBookings, key = { it.id }) { booking ->
                                BookingItemCard(
                                    booking = booking,
                                    onCheckInClick = { onCheckInClick(booking.id) },
                                    onBookingClick = { onBookingClick(booking) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun StaffBookingsScreenPreview() {
    var filter by remember { mutableStateOf<BookingStatus?>(null) }
    MaterialTheme {
        StaffBookingsScreen(
            onBack = {},
            uiState = StaffBookingsUiState(
                bookings = dummyStaffBookings,
                selectedFilter = filter
            ),
            onFilterSelected = { filter = it },
            onCheckInClick = {},
            onBookingClick = {}
        )
    }
}
