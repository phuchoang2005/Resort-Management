package org.mobile.resort.staff.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
                    Text(
                        text = "Hóa đơn & Quyết toán",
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
            } else if (uiState.isCheckOutSuccess) {
                // Success Checkout View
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
                            text = "Check-out Hoàn Tất!",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = ResortColors.PrimaryTeal
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Khách đã trả phòng thành công và thanh toán đủ hóa đơn.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ResortColors.TextSecondary
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Surface(
                            color = ResortColors.StatusDirtyBg,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "⚡ Tự động cập nhật hệ thống:",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = ResortColors.StatusDirtyText
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "• Phòng đã chuyển sang trạng thái Cần dọn (DIRTY)\n• Đã tạo 1 yêu cầu HOUSEKEEPING trong hàng đợi nhân viên",
                                    fontSize = 12.sp,
                                    color = ResortColors.StatusDirtyText
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = onBack,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ResortColors.PrimaryTeal,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text("Quay lại danh sách", fontWeight = FontWeight.Bold)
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
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Header Folio Card
                        item {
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
                                        Column {
                                            Text(
                                                text = "PHIẾU THANH TOÁN LƯU TRÚ",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = ResortColors.TextMuted
                                            )
                                            Text(
                                                text = invoice.guestName,
                                                style = MaterialTheme.typography.titleLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = ResortColors.TextPrimary
                                            )
                                        }

                                        Surface(
                                            color = ResortColors.PrimaryContainer,
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(
                                                text = "Phòng ${invoice.roomNumber}",
                                                fontWeight = FontWeight.Bold,
                                                color = ResortColors.OnPrimaryContainer,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Mã đặt phòng: ${invoice.bookingCode}",
                                        fontFamily = FontFamily.Monospace,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ResortColors.TextSecondary
                                    )
                                }
                            }
                        }

                        // Danh sách dịch vụ & phòng
                        item {
                            Text(
                                text = "CHI TIẾT DỊCH VỤ & TIỀN PHÒNG",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = ResortColors.TextSecondary
                            )
                        }

                        items(invoice.items, key = { it.id }) { item ->
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = ResortColors.Surface),
                                border = BorderStroke(1.dp, ResortColors.BorderSubtle)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Surface(
                                            color = if (item.type == "ROOM") ResortColors.PrimaryContainer else ResortColors.GoldContainer,
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = if (item.type == "ROOM") Icons.Default.Hotel else Icons.Default.RoomService,
                                                    contentDescription = null,
                                                    tint = if (item.type == "ROOM") ResortColors.PrimaryTeal else ResortColors.GoldAccent,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                text = item.description,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = ResortColors.TextPrimary
                                            )
                                            Text(
                                                text = if (item.type == "ROOM") "Tiền phòng chính" else "Dịch vụ phụ trợ",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = ResortColors.TextSecondary
                                            )
                                        }
                                    }

                                    Text(
                                        text = formatVndAmount(item.amountVnd),
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = ResortColors.TextPrimary
                                    )
                                }
                            }
                        }

                        // Tổng kết tài chính
                        item {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = ResortColors.SurfaceVariant),
                                border = BorderStroke(1.dp, ResortColors.BorderSubtle)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Tổng hóa đơn:", color = ResortColors.TextSecondary)
                                        Text(formatVndAmount(invoice.totalVnd), fontWeight = FontWeight.SemiBold)
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Đã thanh toán:", color = ResortColors.TextSecondary)
                                        Text(
                                            formatVndAmount(invoice.paidVnd),
                                            fontWeight = FontWeight.SemiBold,
                                            color = ResortColors.StatusAvailableText
                                        )
                                    }
                                    HorizontalDivider(color = ResortColors.BorderSubtle)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Còn phải thu:",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = formatVndAmount(invoice.balanceVnd),
                                            style = MaterialTheme.typography.headlineSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isPaidInFull) ResortColors.StatusAvailableText else MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }

                        if (uiState.errorMessage != null) {
                            item {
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

                        if (uiState.userMessage != null) {
                            item {
                                Surface(
                                    color = ResortColors.StatusAvailableBg,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = uiState.userMessage,
                                        color = ResortColors.StatusAvailableText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Bottom Action Section
                    Card(
                        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                        colors = CardDefaults.cardColors(containerColor = ResortColors.Surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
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
                                    text = "Hình thức thanh toán tại quầy:",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = ResortColors.TextPrimary
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    FilterChip(
                                        selected = uiState.selectedPaymentMethod == "CASH",
                                        onClick = { onSelectPaymentMethod("CASH") },
                                        leadingIcon = { Icon(Icons.Default.Payments, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                        label = { Text("Tiền mặt (CASH)") },
                                        modifier = Modifier.weight(1f)
                                    )
                                    FilterChip(
                                        selected = uiState.selectedPaymentMethod == "TRANSFER",
                                        onClick = { onSelectPaymentMethod("TRANSFER") },
                                        leadingIcon = { Icon(Icons.Default.CreditCard, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                        label = { Text("Chuyển khoản (QR)") },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Button(
                                    onClick = onRecordPayment,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ResortColors.PrimaryTeal,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                ) {
                                    Icon(Icons.Default.Receipt, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Ghi nhận thanh toán (${formatVndAmount(invoice.balanceVnd)})", fontWeight = FontWeight.Bold)
                                }
                            } else {
                                Button(
                                    onClick = onCheckOut,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ResortColors.GoldAccent,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Tiến hành Check-out (Đã trả đủ tiền)", fontWeight = FontWeight.Bold, fontSize = 15.sp)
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
