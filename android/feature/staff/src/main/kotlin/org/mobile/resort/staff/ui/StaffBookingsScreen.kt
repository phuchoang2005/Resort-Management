package org.mobile.resort.staff.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.mobile.resort.core.model.BookingStatus
import org.mobile.resort.staff.data.StaffBookingItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StaffBookingsScreen(
    uiState: StaffBookingsUiState,
    onFilterSelected: (BookingStatus?) -> Unit,
    onCheckInClick: (String) -> Unit,
    onBookingClick: (StaffBookingItem) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Lễ tân — Đặt phòng",
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Filter row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = uiState.selectedFilter == null,
                    onClick = { onFilterSelected(null) },
                    label = { Text("Tất cả (${uiState.bookings.size})") }
                )
                FilterChip(
                    selected = uiState.selectedFilter == BookingStatus.CONFIRMED,
                    onClick = { onFilterSelected(BookingStatus.CONFIRMED) },
                    label = { Text("Chờ Check-in") }
                )
                FilterChip(
                    selected = uiState.selectedFilter == BookingStatus.CHECKED_IN,
                    onClick = { onFilterSelected(BookingStatus.CHECKED_IN) },
                    label = { Text("Đang ở") }
                )
                FilterChip(
                    selected = uiState.selectedFilter == BookingStatus.CHECKED_OUT,
                    onClick = { onFilterSelected(BookingStatus.CHECKED_OUT) },
                    label = { Text("Đã Check-out") }
                )
            }

            // Error or Success Banner
            if (uiState.errorMessage != null) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = uiState.errorMessage,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
            if (uiState.userMessage != null) {
                Surface(
                    color = Color(0xFFD4EDDA),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = uiState.userMessage,
                        color = Color(0xFF155724),
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            val filteredList = if (uiState.selectedFilter == null) {
                uiState.bookings
            } else {
                uiState.bookings.filter { it.status == uiState.selectedFilter }
            }

            if (filteredList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Không có đặt phòng nào phù hợp",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredList, key = { it.id }) { booking ->
                        BookingItemCard(
                            booking = booking,
                            onCheckInClick = { onCheckInClick(booking.id) },
                            onItemClick = { onBookingClick(booking) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BookingItemCard(
    booking: StaffBookingItem,
    onCheckInClick: () -> Unit,
    onItemClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = modifier
            .fillMaxWidth()
            .clickable { onItemClick() }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = booking.code,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                BookingStatusBadge(status = booking.status)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Khách: ${booking.guestName}",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "Phòng ${booking.roomNumber} • ${booking.guests} khách",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Thời gian: ${booking.checkInDate} ➔ ${booking.checkOutDate}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formatVnd(booking.totalAmountVnd),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                if (booking.status == BookingStatus.CONFIRMED) {
                    Button(
                        onClick = onCheckInClick,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("Check-in ngay")
                    }
                } else if (booking.status == BookingStatus.CHECKED_IN) {
                    OutlinedButton(onClick = onItemClick) {
                        Text("Xem hóa đơn")
                    }
                }
            }
        }
    }
}

@Composable
fun BookingStatusBadge(status: BookingStatus) {
    val (bgColor, textColor, label) = when (status) {
        BookingStatus.CONFIRMED -> Triple(Color(0xFFE3F2FD), Color(0xFF0D47A1), "Chờ Check-in")
        BookingStatus.CHECKED_IN -> Triple(Color(0xFFE8F5E9), Color(0xFF1B5E20), "Đang ở")
        BookingStatus.CHECKED_OUT -> Triple(Color(0xFFEEEEEE), Color(0xFF616161), "Đã Check-out")
        BookingStatus.CANCELLED -> Triple(Color(0xFFFFEBEE), Color(0xFFB71C1C), "Đã Hủy")
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(16.dp)
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun StaffBookingsScreenPreview() {
    val sampleBookings = listOf(
        StaffBookingItem(
            id = "1",
            code = "BK-0001",
            guestName = "Trần Văn An",
            roomNumber = "101",
            checkInDate = "2026-10-20",
            checkOutDate = "2026-10-22",
            guests = 2,
            status = BookingStatus.CONFIRMED,
            totalAmountVnd = 1800000L
        ),
        StaffBookingItem(
            id = "2",
            code = "BK-0002",
            guestName = "Lê Thị Bình",
            roomNumber = "201",
            checkInDate = "2026-10-18",
            checkOutDate = "2026-10-20",
            guests = 4,
            status = BookingStatus.CHECKED_IN,
            totalAmountVnd = 3600000L
        )
    )
    MaterialTheme {
        StaffBookingsScreen(
            uiState = StaffBookingsUiState(bookings = sampleBookings),
            onFilterSelected = {},
            onCheckInClick = {},
            onBookingClick = {},
            onRefresh = {}
        )
    }
}
