package org.mobile.resort.staff.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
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
        containerColor = ResortColors.Background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Lễ tân — Đặt phòng",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = ResortColors.PrimaryTeal
                        )
                        Text(
                            text = "Hệ thống quản lý lưu trú & thủ tục tại quầy",
                            style = MaterialTheme.typography.bodySmall,
                            color = ResortColors.TextSecondary
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onRefresh) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Làm mới",
                            tint = ResortColors.PrimaryTeal
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ResortColors.Surface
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
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = uiState.selectedFilter == null,
                    onClick = { onFilterSelected(null) },
                    label = { Text("Tất cả (${uiState.bookings.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ResortColors.PrimaryContainer,
                        selectedLabelColor = ResortColors.OnPrimaryContainer
                    )
                )
                val confirmedCount = uiState.bookings.count { it.status == BookingStatus.CONFIRMED }
                FilterChip(
                    selected = uiState.selectedFilter == BookingStatus.CONFIRMED,
                    onClick = { onFilterSelected(BookingStatus.CONFIRMED) },
                    label = { Text("Chờ Check-in ($confirmedCount)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ResortColors.StatusConfirmedBg,
                        selectedLabelColor = ResortColors.StatusConfirmedText
                    )
                )
                val checkedInCount = uiState.bookings.count { it.status == BookingStatus.CHECKED_IN }
                FilterChip(
                    selected = uiState.selectedFilter == BookingStatus.CHECKED_IN,
                    onClick = { onFilterSelected(BookingStatus.CHECKED_IN) },
                    label = { Text("Đang ở ($checkedInCount)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ResortColors.StatusOccupiedBg,
                        selectedLabelColor = ResortColors.StatusOccupiedText
                    )
                )
                val checkedOutCount = uiState.bookings.count { it.status == BookingStatus.CHECKED_OUT }
                FilterChip(
                    selected = uiState.selectedFilter == BookingStatus.CHECKED_OUT,
                    onClick = { onFilterSelected(BookingStatus.CHECKED_OUT) },
                    label = { Text("Đã Check-out ($checkedOutCount)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ResortColors.StatusCheckedOutBg,
                        selectedLabelColor = ResortColors.StatusCheckedOutText
                    )
                )
            }

            // Error or User Message Banners
            if (uiState.errorMessage != null) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.ErrorOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = uiState.errorMessage,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
            if (uiState.userMessage != null) {
                Surface(
                    color = ResortColors.StatusAvailableBg,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = ResortColors.StatusAvailableText,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = uiState.userMessage,
                            color = ResortColors.StatusAvailableText,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                    }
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
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Inbox,
                            contentDescription = null,
                            tint = ResortColors.TextMuted,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Không có đặt phòng nào phù hợp",
                            style = MaterialTheme.typography.bodyLarge,
                            color = ResortColors.TextSecondary
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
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
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ResortColors.Surface),
        border = BorderStroke(1.dp, ResortColors.BorderSubtle),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .clickable { onItemClick() }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row: Code + Room Number + Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = ResortColors.SurfaceVariant,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = booking.code,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = ResortColors.PrimaryTeal,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        color = ResortColors.PrimaryContainer,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MeetingRoom,
                                contentDescription = null,
                                tint = ResortColors.OnPrimaryContainer,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Phòng ${booking.roomNumber}",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                color = ResortColors.OnPrimaryContainer
                            )
                        }
                    }
                }
                BookingStatusBadge(status = booking.status)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Guest Name
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = ResortColors.PrimaryTeal,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = booking.guestName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ResortColors.TextPrimary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "(${booking.guests} khách)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ResortColors.TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Dates
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.DateRange,
                    contentDescription = null,
                    tint = ResortColors.TextSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${booking.checkInDate} ➔ ${booking.checkOutDate}",
                    style = MaterialTheme.typography.bodySmall,
                    color = ResortColors.TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = ResortColors.BorderSubtle, thickness = 1.dp)
            Spacer(modifier = Modifier.height(12.dp))

            // Bottom Actions & Price
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Tổng tiền dự tính",
                        style = MaterialTheme.typography.labelSmall,
                        color = ResortColors.TextMuted
                    )
                    Text(
                        text = formatVndAmount(booking.totalAmountVnd),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ResortColors.PrimaryTeal
                    )
                }

                when (booking.status) {
                    BookingStatus.CONFIRMED -> {
                        Button(
                            onClick = onCheckInClick,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ResortColors.PrimaryTeal,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Login,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Check-in ngay", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                    BookingStatus.CHECKED_IN -> {
                        FilledTonalButton(
                            onClick = onItemClick,
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = ResortColors.PrimaryContainer,
                                contentColor = ResortColors.OnPrimaryContainer
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Xem hóa đơn", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        }
                    }
                    BookingStatus.CHECKED_OUT -> {
                        Surface(
                            color = ResortColors.SurfaceVariant,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "Đã hoàn tất lưu trú",
                                fontSize = 12.sp,
                                color = ResortColors.TextSecondary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                    BookingStatus.CANCELLED -> {
                        Text(
                            text = "Đã hủy",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BookingStatusBadge(status: BookingStatus) {
    val (bgColor, textColor, label) = when (status) {
        BookingStatus.CONFIRMED -> Triple(ResortColors.StatusConfirmedBg, ResortColors.StatusConfirmedText, "Chờ Check-in")
        BookingStatus.CHECKED_IN -> Triple(ResortColors.StatusOccupiedBg, ResortColors.StatusOccupiedText, "Đang ở")
        BookingStatus.CHECKED_OUT -> Triple(ResortColors.StatusCheckedOutBg, ResortColors.StatusCheckedOutText, "Đã Check-out")
        BookingStatus.CANCELLED -> Triple(ResortColors.StatusMaintenanceBg, ResortColors.StatusMaintenanceText, "Đã Hủy")
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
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
