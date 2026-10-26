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
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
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
                    Text(
                        text = "Thủ tục Check-out",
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
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                        .align(Alignment.Center),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = ResortColors.Surface),
                    border = BorderStroke(1.dp, ResortColors.BorderSubtle),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .background(ResortColors.StatusSuccessBg, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = ResortColors.StatusSuccessText,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Check-out Thành Công!",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = ResortColors.PrimaryTeal
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Khách đã hoàn tất trả phòng ${uiState.booking?.roomNumber ?: ""}. Hệ thống đã tự động chuyển phòng sang trạng thái BẨN (DIRTY) và tạo phiếu dọn phòng cho buồng phòng.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ResortColors.TextMuted,
                            lineHeight = 22.sp
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = onBack,
                            colors = ButtonDefaults.buttonColors(containerColor = ResortColors.PrimaryTeal),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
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
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        // Guest & Room Summary Card
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = ResortColors.Surface),
                            border = BorderStroke(1.dp, ResortColors.BorderSubtle),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = booking.guestName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = ResortColors.PrimaryTeal
                                    )
                                    Surface(
                                        color = ResortColors.PrimaryTeal.copy(alpha = 0.08f),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = booking.code,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold,
                                            color = ResortColors.PrimaryTeal
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                HorizontalDivider(color = ResortColors.BorderSubtle)
                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.MeetingRoom,
                                            contentDescription = null,
                                            tint = ResortColors.PrimaryTeal,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "Phòng ${booking.roomNumber}",
                                            fontWeight = FontWeight.SemiBold,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Person,
                                            contentDescription = null,
                                            tint = ResortColors.TextMuted,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "${booking.guests} khách",
                                            color = ResortColors.TextMuted,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                }
                            }
                        }

                        // Debt Status Card
                        if (invoice != null) {
                            val isDebtClear = invoice.balanceVnd <= 0L
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = ResortColors.Surface),
                                border = BorderStroke(
                                    1.dp,
                                    if (isDebtClear) ResortColors.BorderSubtle else ResortColors.StatusErrorBg
                                ),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(20.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Tình trạng công nợ",
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = ResortColors.PrimaryTeal
                                        )
                                        Surface(
                                            color = if (isDebtClear) ResortColors.StatusSuccessBg else ResortColors.StatusErrorBg,
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(
                                                text = if (isDebtClear) "Đã thanh toán đủ" else "Còn nợ",
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isDebtClear) ResortColors.StatusSuccessText else ResortColors.StatusErrorText
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))
                                    HorizontalDivider(color = ResortColors.BorderSubtle)
                                    Spacer(modifier = Modifier.height(12.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Tổng tiền chi tiêu:", color = ResortColors.TextMuted)
                                        Text(formatVndAmount(invoice.totalVnd), fontWeight = FontWeight.SemiBold)
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Đã thanh toán:", color = ResortColors.TextMuted)
                                        Text(formatVndAmount(invoice.paidVnd), fontWeight = FontWeight.SemiBold)
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Số dư cần thu:", fontWeight = FontWeight.Bold)
                                        Text(
                                            text = formatVndAmount(invoice.balanceVnd),
                                            fontWeight = FontWeight.Bold,
                                            color = if (invoice.balanceVnd > 0) ResortColors.StatusErrorText else ResortColors.StatusSuccessText,
                                            fontSize = 16.sp
                                        )
                                    }
                                }
                            }
                        }

                        // Error Banner
                        if (uiState.errorMessage != null) {
                            Surface(
                                color = ResortColors.StatusErrorBg,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, ResortColors.StatusErrorText.copy(alpha = 0.3f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        Icons.Default.ErrorOutline,
                                        contentDescription = null,
                                        tint = ResortColors.StatusErrorText,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = uiState.errorMessage,
                                        color = ResortColors.StatusErrorText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium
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
                            containerColor = if (canCheckOut) ResortColors.PrimaryTeal else Color.Gray,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(14.dp),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                    ) {
                        Text(
                            text = if (canCheckOut) "Xác nhận Check-out & Trả phòng" else "Vui lòng thu đủ công nợ trước khi Check-out",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
