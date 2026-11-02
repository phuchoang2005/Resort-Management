package org.mobile.resort.staff.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.mobile.resort.core.model.BookingStatus
import org.mobile.resort.staff.ui.components.BookingFilterRow
import org.mobile.resort.staff.ui.components.BookingItemCard
import org.mobile.resort.staff.ui.components.BookingsEmptyView
import org.mobile.resort.staff.ui.model.StaffBookingItem
import org.mobile.resort.staff.ui.model.dummyStaffBookings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StaffBookingsScreen(
    bookings: List<StaffBookingItem> = dummyStaffBookings,
    onCheckInClick: (String) -> Unit = {},
    onBookingClick: (StaffBookingItem) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedFilter by remember { mutableStateOf<BookingStatus?>(null) }
    val filteredList = remember(bookings, selectedFilter) {
        if (selectedFilter == null) bookings else bookings.filter { it.status == selectedFilter }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Quản lý đặt phòng") }) },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            BookingFilterRow(
                selectedFilter = selectedFilter,
                onFilterSelected = { selectedFilter = it }
            )
            if (filteredList.isEmpty()) {
                BookingsEmptyView()
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredList, key = { it.id }) { booking ->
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

@Preview(showBackground = true)
@Composable
fun StaffBookingsScreenPreview() {
    StaffBookingsScreen()
}
