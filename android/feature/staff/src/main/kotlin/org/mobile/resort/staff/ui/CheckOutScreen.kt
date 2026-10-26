package org.mobile.resort.staff.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckOutScreen(
    uiState: CheckOutUiState,
    onConfirmCheckOut: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        containerColor = ResortColors.Background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Thủ tục Trả phòng",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = ResortColors.TextPrimary,
                            fontSize = 20.sp
                        )
                        Text(
                            text = "Kiểm tra công nợ & thu hồi thẻ phòng",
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
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                        .align(Alignment.Center),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = ResortColors.Surface),
                    border = BorderStroke(1.dp, ResortColors.BorderSubtle),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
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
                            text = "Trả phòng thành công!",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = ResortColors.TextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Khách đã hoàn tất trả phòng ${uiState.booking?.roomNumber ?: ""}. Hệ thống đã tự động chuyển phòng sang Cần dọn (DIRTY) và tạo phiếu dọn phòng.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ResortColors.TextSecondary,
                            lineHeight = 20.sp
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = onBack,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ResortColors.PrimaryMoss,
                                contentColor = ResortColors.Surface
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                        ) {
                            Text("Về danh sách đặt phòng", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            } else if (uiState.booking != null) {
                val booking = uiState.booking
                val invoice = uiState.invoice

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        // Thẻ tóm tắt thông tin phòng & khách
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = ResortColors.Surface),
                            border = BorderStroke(1.dp, ResortColors.BorderSubtle),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                            modifier = Modifier.fillMaxWidth()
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

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Phòng ${booking.roomNumber}",
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp,
                                        color = ResortColors.PrimaryMoss
                                    )
                                    Text(
                                        text = formatStayPeriod(booking.checkInDate, booking.checkOutDate),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ResortColors.TextSecondary
                                    )
                                }
                            }
                        }

                        // Thẻ tình trạng công nợ
                        if (invoice != null) {
                            val isDebtClear = invoice.balanceVnd <= 0L
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = ResortColors.Surface),
                                border = BorderStroke(1.dp, ResortColors.BorderSubtle),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Tình trạng thanh toán",
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = ResortColors.TextPrimary,
                                            fontSize = 15.sp
                                        )

                                        Surface(
                                            color = if (isDebtClear) ResortColors.SageGreenBg else ResortColors.TerracottaBg,
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = if (isDebtClear) "Đã thanh toán đủ" else "Còn nợ",
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (isDebtClear) ResortColors.SageGreen else ResortColors.Terracotta
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))
                                    HorizontalDivider(color = ResortColors.BorderSubtle, thickness = 0.8.dp)
                                    Spacer(modifier = Modifier.height(10.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Tổng chi tiêu:", color = ResortColors.TextSecondary, fontSize = 13.sp)
                                        Text(formatVndAmount(invoice.totalVnd), fontWeight = FontWeight.Medium, color = ResortColors.TextPrimary)
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Đã thanh toán:", color = ResortColors.TextSecondary, fontSize = 13.sp)
                                        Text(formatVndAmount(invoice.paidVnd), fontWeight = FontWeight.Medium, color = ResortColors.SageGreen)
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Số dư cần thu:", fontWeight = FontWeight.Bold, color = ResortColors.TextPrimary)
                                        Text(
                                            text = formatVndAmount(invoice.balanceVnd),
                                            fontWeight = FontWeight.Bold,
                                            color = if (invoice.balanceVnd > 0) ResortColors.Terracotta else ResortColors.SageGreen,
                                            fontSize = 15.sp
                                        )
                                    }
                                }
                            }
                        }

                        // Banner lỗi nếu có
                        if (uiState.errorMessage != null) {
                            Surface(
                                color = ResortColors.BrickRedBg,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        Icons.Default.ErrorOutline,
                                        contentDescription = null,
                                        tint = ResortColors.BrickRed,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = uiState.errorMessage,
                                        color = ResortColors.BrickRed,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }

                    val canCheckOut = invoice == null || invoice.balanceVnd == 0L
                    Button(
                        onClick = onConfirmCheckOut,
                        enabled = canCheckOut,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (canCheckOut) ResortColors.PrimaryMoss else ResortColors.BorderStrong,
                            contentColor = ResortColors.Surface
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (canCheckOut) "Xác nhận trả phòng" else "Vui lòng thu đủ tiền trước khi Check-out",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}
