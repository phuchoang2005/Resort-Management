package org.mobile.resort.staff.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.mobile.resort.core.model.BookingStatus
import org.mobile.resort.core.model.RoomStatus
import org.mobile.resort.staff.data.StaffBookingItem
import org.mobile.resort.staff.data.StaffRoomItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckInScreen(
    uiState: CheckInUiState,
    onConfirmCheckIn: () -> Unit,
    onBack: () -> Unit,
    onNavigateToInvoice: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Xác nhận Check-in", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("← Quay lại")
                    }
                }
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (uiState.isSuccess) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                        .align(Alignment.Center),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "🎉 Check-in Thành Công!",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Khách ${uiState.booking?.guestName} đã nhận phòng ${uiState.booking?.roomNumber}.",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(onClick = onBack) {
                                Text("Về danh sách")
                            }
                            Button(onClick = onNavigateToInvoice) {
                                Text("Xem hóa đơn")
                            }
                        }
                    }
                }
            } else if (uiState.booking != null) {
                val booking = uiState.booking
                val room = uiState.room

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Mã đặt phòng: ${booking.code}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(text = "Họ tên khách: ${booking.guestName}", fontWeight = FontWeight.Medium)
                                Text(text = "Số lượng khách: ${booking.guests} người")
                                Text(text = "Thời gian lưu trú: ${booking.checkInDate} đến ${booking.checkOutDate}")
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Tổng tiền dự kiến: ${formatVnd(booking.totalAmountVnd)}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Card(
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Thông tin phòng gán",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(text = "Số phòng: ${booking.roomNumber}", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                                if (room != null) {
                                    Text(text = "Loại phòng: ${room.roomTypeName} (Sức chứa: ${room.capacity} người)")
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(text = "Trạng thái phòng: ")
                                        RoomStatusBadge(status = room.status)
                                    }
                                }
                            }
                        }

                        if (uiState.errorMessage != null) {
                            Surface(
                                color = MaterialTheme.colorScheme.errorContainer,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = uiState.errorMessage,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }

                    val canCheckIn = room == null || room.status == RoomStatus.AVAILABLE
                    Button(
                        onClick = onConfirmCheckIn,
                        enabled = canCheckIn,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = if (canCheckIn) "Xác nhận nhận phòng" else "Phòng chưa sẵn sàng (${room?.status})",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CheckInScreenPreview() {
    MaterialTheme {
        CheckInScreen(
            uiState = CheckInUiState(
                booking = StaffBookingItem(
                    id = "b-1",
                    code = "BK-0001",
                    guestName = "Trần Văn An",
                    roomNumber = "101",
                    checkInDate = "2026-10-20",
                    checkOutDate = "2026-10-22",
                    guests = 2,
                    status = BookingStatus.CONFIRMED,
                    totalAmountVnd = 1800000L
                ),
                room = StaffRoomItem("r-1", "101", "Deluxe Ocean View", 2, RoomStatus.AVAILABLE)
            ),
            onConfirmCheckIn = {},
            onBack = {},
            onNavigateToInvoice = {}
        )
    }
}
