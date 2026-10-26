package org.mobile.resort.staff.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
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
        containerColor = ResortColors.Background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Thủ tục Nhận phòng",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = ResortColors.PrimaryTeal
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Quay lại",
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(
                    color = ResortColors.PrimaryTeal,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else if (uiState.isSuccess) {
                // Success View
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = ResortColors.Surface),
                    border = BorderStroke(1.dp, ResortColors.BorderSubtle),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                        .align(Alignment.Center)
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = ResortColors.StatusAvailableBg,
                            modifier = Modifier.size(64.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = ResortColors.StatusAvailableText,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Check-in Thành Công!",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = ResortColors.PrimaryTeal
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Khách ${uiState.booking?.guestName} đã nhận phòng ${uiState.booking?.roomNumber}.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ResortColors.TextSecondary
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onNavigateToInvoice,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ResortColors.PrimaryTeal,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Xem hóa đơn & Phụ thu", fontWeight = FontWeight.Bold)
                            }

                            OutlinedButton(
                                onClick = onBack,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Text("Về danh sách đặt phòng", color = ResortColors.TextPrimary)
                            }
                        }
                    }
                }
            } else if (uiState.booking != null) {
                val booking = uiState.booking
                val room = uiState.room
                val isRoomReady = room?.status == RoomStatus.AVAILABLE

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        // Card 1: Thông tin khách & Đặt phòng
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = ResortColors.Surface),
                            border = BorderStroke(1.dp, ResortColors.BorderSubtle)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "THÔNG TIN KHÁCH HÀNG",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = ResortColors.TextMuted
                                    )
                                    Surface(
                                        color = ResortColors.SurfaceVariant,
                                        shape = RoundedCornerShape(4.dp)
                                    ) {
                                        Text(
                                            text = booking.code,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = ResortColors.PrimaryTeal,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = null,
                                        tint = ResortColors.PrimaryTeal,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = booking.guestName,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = ResortColors.TextPrimary
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(
                                            text = "Ngày đến (Check-in)",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ResortColors.TextSecondary
                                        )
                                        Text(
                                            text = booking.checkInDate,
                                            fontWeight = FontWeight.SemiBold,
                                            color = ResortColors.TextPrimary
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "Ngày đi (Check-out)",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ResortColors.TextSecondary
                                        )
                                        Text(
                                            text = booking.checkOutDate,
                                            fontWeight = FontWeight.SemiBold,
                                            color = ResortColors.TextPrimary
                                        )
                                    }
                                }
                            }
                        }

                        // Card 2: Kiểm tra tình trạng phòng thực tế
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = ResortColors.Surface),
                            border = BorderStroke(1.dp, ResortColors.BorderSubtle)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "KIỂM TRA PHÒNG",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = ResortColors.TextMuted
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.MeetingRoom,
                                            contentDescription = null,
                                            tint = ResortColors.PrimaryTeal,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = "Phòng ${booking.roomNumber}",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = room?.roomTypeName ?: "Phòng tiêu chuẩn",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = ResortColors.TextSecondary
                                            )
                                        }
                                    }

                                    if (room != null) {
                                        RoomStatusBadge(status = room.status)
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                if (isRoomReady) {
                                    Surface(
                                        color = ResortColors.StatusAvailableBg,
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                tint = ResortColors.StatusAvailableText,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "Phòng đã sẵn sàng, sạch sẽ để đón khách",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = ResortColors.StatusAvailableText,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }
                                } else {
                                    Surface(
                                        color = MaterialTheme.colorScheme.errorContainer,
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Warning,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "Phòng đang ${room?.status ?: "bận"}, chưa thể nhận phòng lúc này!",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onErrorContainer,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Checklist lễ tân
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = ResortColors.SurfaceVariant.copy(alpha = 0.6f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "Quy trình đối chiếu tại quầy:",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = ResortColors.TextPrimary
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "✓ Khách xuất trình CCCD / Hộ chiếu hợp lệ\n✓ Kiểm tra tiền đặt cọc hoặc xác nhận thanh toán\n✓ Bàn giao thẻ từ & hướng dẫn dịch vụ nội khu",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ResortColors.TextSecondary,
                                    lineHeight = 20.sp
                                )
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
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }

                    // Button Action
                    Button(
                        onClick = onConfirmCheckIn,
                        enabled = isRoomReady,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ResortColors.PrimaryTeal,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Xác nhận Check-in",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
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
                room = StaffRoomItem(
                    id = "r-1",
                    number = "101",
                    roomTypeName = "Deluxe Ocean View",
                    capacity = 2,
                    status = RoomStatus.AVAILABLE
                )
            ),
            onConfirmCheckIn = {},
            onBack = {},
            onNavigateToInvoice = {}
        )
    }
}
