package org.mobile.resort.staff.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
                    Column {
                        Text(
                            text = "Thủ tục Nhận phòng",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = ResortColors.TextPrimary,
                            fontSize = 20.sp
                        )
                        Text(
                            text = "Đối chiếu thông tin & bàn giao chìa khóa",
                            style = MaterialTheme.typography.bodySmall,
                            color = ResortColors.TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Quay lại",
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(
                    color = ResortColors.PrimaryMoss,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else if (uiState.isSuccess) {
                // Màn hình thành công mộc mạc
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = ResortColors.Surface),
                    border = BorderStroke(1.dp, ResortColors.BorderSubtle),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                        .align(Alignment.Center)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .background(ResortColors.SageGreenBg, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = ResortColors.SageGreen,
                                modifier = Modifier.size(32.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "Nhận phòng thành công!",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = ResortColors.TextPrimary
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Khách ${uiState.booking?.guestName} đã nhận phòng ${uiState.booking?.roomNumber}.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ResortColors.TextSecondary
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onNavigateToInvoice,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ResortColors.PrimaryMoss,
                                    contentColor = ResortColors.Surface
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(46.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Xem hóa đơn & Phụ thu", fontWeight = FontWeight.SemiBold)
                            }

                            OutlinedButton(
                                onClick = onBack,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, ResortColors.BorderSubtle),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = ResortColors.TextPrimary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(46.dp)
                            ) {
                                Text("Về danh sách đặt phòng")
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
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        // Thẻ 1: Thông tin khách
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = ResortColors.Surface),
                            border = BorderStroke(1.dp, ResortColors.BorderSubtle),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${booking.guestName} • ${booking.guests} khách",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = ResortColors.TextPrimary,
                                        fontSize = 16.sp
                                    )
                                    Text(
                                        text = "#${booking.code}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ResortColors.TextMuted,
                                        fontSize = 12.sp
                                    )
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(
                                    text = formatStayPeriod(booking.checkInDate, booking.checkOutDate),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ResortColors.TextSecondary,
                                    fontSize = 13.sp
                                )
                            }
                        }

                        // Thẻ 2: Tình trạng phòng thực tế
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = ResortColors.Surface),
                            border = BorderStroke(1.dp, ResortColors.BorderSubtle),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "Phòng ${booking.roomNumber}",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = ResortColors.PrimaryMoss
                                        )
                                        Text(
                                            text = room?.roomTypeName ?: "Phòng tiêu chuẩn",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ResortColors.TextSecondary,
                                            fontSize = 12.sp
                                        )
                                    }

                                    if (room != null) {
                                        RoomStatusDot(status = room.status)
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                if (isRoomReady) {
                                    Surface(
                                        color = ResortColors.SageGreenBg,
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
                                                tint = ResortColors.SageGreen,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Phòng sạch sẽ, sẵn sàng đón khách",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = ResortColors.SageGreen,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }
                                } else {
                                    Surface(
                                        color = ResortColors.BrickRedBg,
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
                                                tint = ResortColors.BrickRed,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Phòng chưa sẵn sàng, chưa thể nhận phòng lúc này!",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = ResortColors.BrickRed,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Checklist lễ tân
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = ResortColors.SurfaceVariant),
                            border = BorderStroke(1.dp, ResortColors.BorderSubtle),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "Đối chiếu tại quầy:",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ResortColors.TextPrimary,
                                    fontSize = 12.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "✓ Khách xuất trình CCCD / Hộ chiếu hợp lệ\n✓ Kiểm tra xác nhận đặt phòng\n✓ Bàn giao thẻ từ & hướng dẫn dịch vụ",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ResortColors.TextSecondary,
                                    lineHeight = 18.sp,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        if (uiState.errorMessage != null) {
                            Surface(
                                color = ResortColors.BrickRedBg,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = uiState.errorMessage,
                                    color = ResortColors.BrickRed,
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
                            containerColor = ResortColors.PrimaryMoss,
                            contentColor = ResortColors.Surface
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Xác nhận nhận phòng",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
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
