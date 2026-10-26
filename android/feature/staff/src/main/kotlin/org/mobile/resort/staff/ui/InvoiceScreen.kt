package org.mobile.resort.staff.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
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
import org.mobile.resort.staff.data.StaffInvoiceItem
import org.mobile.resort.staff.data.StaffInvoiceLineItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InvoiceScreen(
    uiState: InvoiceUiState,
    onSelectPaymentMethod: (String) -> Unit,
    onRecordPayment: () -> Unit,
    onCheckOut: () -> Unit,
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
                            text = "Hóa đơn & Quyết toán",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = ResortColors.TextPrimary,
                            fontSize = 20.sp
                        )
                        Text(
                            text = "Kiểm tra chi phí & thu ngân tại quầy",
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
            } else if (uiState.isCheckOutSuccess) {
                // Màn hình hoàn tất Check-out mộc mạc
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
                            text = "Check-out hoàn tất!",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = ResortColors.TextPrimary
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Khách đã trả phòng thành công và thanh toán đủ hóa đơn.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ResortColors.TextSecondary
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Surface(
                            color = ResortColors.WarmAmberBg,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, ResortColors.WarmAmber.copy(alpha = 0.2f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "↻ Cập nhật hệ thống:",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp,
                                    color = ResortColors.WarmAmber
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "• Phòng đã chuyển sang trạng thái Cần dọn (DIRTY)\n• Đã tạo 1 việc dọn phòng trong hàng đợi",
                                    fontSize = 12.sp,
                                    color = ResortColors.TextPrimary,
                                    lineHeight = 18.sp
                                )
                            }
                        }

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
            } else if (uiState.invoice != null) {
                val invoice = uiState.invoice
                val isPaidInFull = invoice.balanceVnd <= 0L

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Thẻ thông tin phiếu thanh toán
                        item {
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
                                                text = "Khách hàng",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = ResortColors.TextMuted,
                                                fontSize = 11.sp
                                            )
                                            Text(
                                                text = invoice.guestName,
                                                style = MaterialTheme.typography.titleLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = ResortColors.TextPrimary,
                                                fontSize = 18.sp
                                            )
                                        }

                                        Text(
                                            text = "Phòng ${invoice.roomNumber}",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = ResortColors.PrimaryMoss
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Mã đặt: #${invoice.bookingCode}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ResortColors.TextMuted,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }

                        // Danh sách chi tiết
                        item {
                            Text(
                                text = "CHI TIẾT TIỀN PHÒNG & DỊCH VỤ",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = ResortColors.TextSecondary,
                                fontSize = 12.sp
                            )
                        }

                        items(invoice.items, key = { it.id }) { item ->
                            Card(
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(containerColor = ResortColors.Surface),
                                border = BorderStroke(1.dp, ResortColors.BorderSubtle),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.description,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium,
                                            color = ResortColors.TextPrimary,
                                            fontSize = 14.sp
                                        )
                                        Text(
                                            text = if (item.type == "ROOM") "Tiền lưu trú chính" else "Dịch vụ phát sinh",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ResortColors.TextMuted,
                                            fontSize = 11.sp
                                        )
                                    }

                                    Text(
                                        text = formatVndAmount(item.amountVnd),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = ResortColors.TextPrimary,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }

                        // Tổng kết tài chính
                        item {
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = ResortColors.SurfaceVariant),
                                border = BorderStroke(1.dp, ResortColors.BorderSubtle),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Tổng hóa đơn:", color = ResortColors.TextSecondary, fontSize = 13.sp)
                                        Text(formatVndAmount(invoice.totalVnd), fontWeight = FontWeight.Medium, color = ResortColors.TextPrimary)
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Đã thanh toán:", color = ResortColors.TextSecondary, fontSize = 13.sp)
                                        Text(
                                            formatVndAmount(invoice.paidVnd),
                                            fontWeight = FontWeight.Medium,
                                            color = ResortColors.SageGreen
                                        )
                                    }
                                    HorizontalDivider(color = ResortColors.BorderSubtle, thickness = 0.8.dp)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Còn phải thu:",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = ResortColors.TextPrimary
                                        )
                                        Text(
                                            text = formatVndAmount(invoice.balanceVnd),
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isPaidInFull) ResortColors.SageGreen else ResortColors.Terracotta
                                        )
                                    }
                                }
                            }
                        }

                        if (uiState.errorMessage != null) {
                            item {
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

                        if (uiState.userMessage != null) {
                            item {
                                Surface(
                                    color = ResortColors.SageGreenBg,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = uiState.userMessage,
                                        color = ResortColors.SageGreen,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Phần đáy: Chọn phương thức và nút hành động
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = ResortColors.Surface),
                        border = BorderStroke(1.dp, ResortColors.BorderSubtle),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (!isPaidInFull) {
                                Text(
                                    text = "Phương thức thanh toán:",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ResortColors.TextPrimary,
                                    fontSize = 12.sp
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    RusticFilterChip(
                                        label = "Tiền mặt (CASH)",
                                        selected = uiState.selectedPaymentMethod == "CASH",
                                        onClick = { onSelectPaymentMethod("CASH") },
                                        modifier = Modifier.weight(1f)
                                    )
                                    RusticFilterChip(
                                        label = "Chuyển khoản (QR)",
                                        selected = uiState.selectedPaymentMethod == "TRANSFER",
                                        onClick = { onSelectPaymentMethod("TRANSFER") },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Button(
                                    onClick = onRecordPayment,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ResortColors.PrimaryMoss,
                                        contentColor = ResortColors.Surface
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(46.dp)
                                ) {
                                    Icon(Icons.Default.Receipt, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Ghi nhận thu (${formatVndAmount(invoice.balanceVnd)})", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                }
                            } else {
                                Button(
                                    onClick = onCheckOut,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ResortColors.PrimaryMoss,
                                        contentColor = ResortColors.Surface
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(46.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Tiến hành trả phòng (Check-out)", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                }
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
fun InvoiceScreenPreview() {
    MaterialTheme {
        InvoiceScreen(
            uiState = InvoiceUiState(
                invoice = StaffInvoiceItem(
                    bookingId = "b-1",
                    bookingCode = "BK-0002",
                    guestName = "Lê Thị Bình",
                    roomNumber = "201",
                    totalVnd = 4200000L,
                    paidVnd = 0L,
                    balanceVnd = 4200000L,
                    items = listOf(
                        StaffInvoiceLineItem("1", "ROOM", "Tiền phòng Family Suite (2 đêm)", 3600000L),
                        StaffInvoiceLineItem("2", "SERVICE", "Spa Đá Nóng Hoàng Gia", 600000L)
                    )
                )
            ),
            onSelectPaymentMethod = {},
            onRecordPayment = {},
            onCheckOut = {},
            onBack = {}
        )
    }
}
