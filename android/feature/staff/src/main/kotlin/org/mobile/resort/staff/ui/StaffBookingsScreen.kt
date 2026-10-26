package org.mobile.resort.staff.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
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
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.userMessage) {
        uiState.userMessage?.let {
            snackbarHostState.showSnackbar(it, duration = SnackbarDuration.Short)
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it, duration = SnackbarDuration.Short)
        }
    }

    Scaffold(
        containerColor = ResortColors.Background,
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(16.dp)
            ) { data ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ResortColors.TextPrimary,
                    contentColor = ResortColors.Surface,
                    shadowElevation = 2.dp,
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    Text(
                        text = data.visuals.message,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                }
            }
        },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Lễ tân — Đặt phòng",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = ResortColors.TextPrimary,
                            fontSize = 20.sp
                        )
                        Text(
                            text = "Ca sáng • Thứ Hai, 26/10",
                            style = MaterialTheme.typography.bodySmall,
                            color = ResortColors.TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onRefresh) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Làm mới",
                            tint = ResortColors.PrimaryMoss
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ResortColors.Background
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
            // Thanh Filter - Chip mềm mại không viền thô
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RusticFilterChip(
                    label = "Tất cả (${uiState.bookings.size})",
                    selected = uiState.selectedFilter == null,
                    onClick = { onFilterSelected(null) }
                )
                val confirmedCount = uiState.bookings.count { it.status == BookingStatus.CONFIRMED }
                RusticFilterChip(
                    label = "Chờ Check-in ($confirmedCount)",
                    selected = uiState.selectedFilter == BookingStatus.CONFIRMED,
                    onClick = { onFilterSelected(BookingStatus.CONFIRMED) }
                )
                val checkedInCount = uiState.bookings.count { it.status == BookingStatus.CHECKED_IN }
                RusticFilterChip(
                    label = "Đang ở ($checkedInCount)",
                    selected = uiState.selectedFilter == BookingStatus.CHECKED_IN,
                    onClick = { onFilterSelected(BookingStatus.CHECKED_IN) }
                )
                val checkedOutCount = uiState.bookings.count { it.status == BookingStatus.CHECKED_OUT }
                RusticFilterChip(
                    label = "Đã Check-out ($checkedOutCount)",
                    selected = uiState.selectedFilter == BookingStatus.CHECKED_OUT,
                    onClick = { onFilterSelected(BookingStatus.CHECKED_OUT) }
                )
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
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Không có đặt phòng nào",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ResortColors.TextSecondary
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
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
fun RusticFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (selected) ResortColors.PrimaryMossBg else Color.Transparent,
        border = BorderStroke(1.dp, if (selected) ResortColors.PrimaryMoss.copy(alpha = 0.2f) else ResortColors.BorderSubtle),
        modifier = modifier.clickable { onClick() }
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) ResortColors.PrimaryMoss else ResortColors.TextSecondary,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
        )
    }
}

@Composable
fun BookingItemCard(
    booking: StaffBookingItem,
    onCheckInClick: () -> Unit,
    onItemClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isCheckedOut = booking.status == BookingStatus.CHECKED_OUT

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = ResortColors.Surface),
        border = BorderStroke(1.dp, ResortColors.BorderSubtle),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (isCheckedOut) 0.75f else 1f)
            .clickable { onItemClick() }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Hàng 1: Góc trái là Số Phòng (Font to, đậm, xanh rêu) - Góc phải là chấm tròn kèm trạng thái nhẹ
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Phòng ${booking.roomNumber}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = ResortColors.PrimaryMoss
                )

                // Chấm tròn kèm chữ trạng thái
                BookingStatusDot(status = booking.status)
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Thân thẻ: Tên khách lớn, rõ ràng
            Text(
                text = "${booking.guestName} • ${booking.guests} khách",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                color = ResortColors.TextPrimary
            )

            // Dưới tên khách: Thời gian lưu trú tự nhiên + Mã đặt phòng in mờ
            Row(
                modifier = Modifier.padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formatStayPeriod(booking.checkInDate, booking.checkOutDate),
                    style = MaterialTheme.typography.bodySmall,
                    color = ResortColors.TextSecondary,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "#${booking.code}",
                    style = MaterialTheme.typography.bodySmall,
                    color = ResortColors.TextMuted,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = ResortColors.BorderSubtle, thickness = 0.8.dp)
            Spacer(modifier = Modifier.height(10.dp))

            // Chân thẻ: Giá tiền bên trái, nút thao tác bên phải
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Tổng dự tính",
                        style = MaterialTheme.typography.labelSmall,
                        color = ResortColors.TextMuted,
                        fontSize = 11.sp
                    )
                    Text(
                        text = formatVndAmount(booking.totalAmountVnd),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ResortColors.TextPrimary,
                        fontSize = 15.sp
                    )
                }

                when (booking.status) {
                    BookingStatus.CONFIRMED -> {
                        Button(
                            onClick = onCheckInClick,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ResortColors.PrimaryMoss,
                                contentColor = ResortColors.Surface
                            ),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Login,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Nhận phòng", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        }
                    }
                    BookingStatus.CHECKED_IN -> {
                        OutlinedButton(
                            onClick = onItemClick,
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = ResortColors.PrimaryMoss
                            ),
                            border = BorderStroke(1.dp, ResortColors.BorderSubtle),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Xem hóa đơn", fontWeight = FontWeight.Medium, fontSize = 13.sp)
                        }
                    }
                    BookingStatus.CHECKED_OUT -> {
                        // Thẻ đã Check-out không hiển thị nút giả gây nhầm lẫn, toàn bộ thẻ đã làm dịu opacity
                        Text(
                            text = "Đã trả phòng",
                            fontSize = 12.sp,
                            color = ResortColors.TextMuted
                        )
                    }
                    BookingStatus.CANCELLED -> {
                        Text(
                            text = "Đã hủy",
                            fontSize = 12.sp,
                            color = ResortColors.BrickRed
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BookingStatusDot(status: BookingStatus) {
    val (dotColor, label) = when (status) {
        BookingStatus.CONFIRMED -> Pair(ResortColors.PrimaryMoss, "Chờ nhận phòng")
        BookingStatus.CHECKED_IN -> Pair(ResortColors.Terracotta, "Đang ở")
        BookingStatus.CHECKED_OUT -> Pair(ResortColors.MutedStone, "Đã trả phòng")
        BookingStatus.CANCELLED -> Pair(ResortColors.BrickRed, "Đã hủy")
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .background(dotColor, CircleShape)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            color = dotColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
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
