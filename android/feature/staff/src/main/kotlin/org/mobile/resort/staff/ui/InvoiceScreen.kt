package org.mobile.resort.staff.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
        topBar = {
            TopAppBar(
                title = { Text("Hóa đơn & Thanh toán", fontWeight = FontWeight.Bold) },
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
            } else if (uiState.isCheckOutSuccess) {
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
                            text = "✅ Check-out Thành Công!",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Khách đã trả phòng ${uiState.invoice?.roomNumber}. Hệ thống đã chuyển phòng sang trạng thái BẨN (DIRTY) và tạo yêu cầu dọn phòng.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(onClick = onBack) {
                            Text("Về danh sách đặt phòng")
                        }
                    }
                }
            } else if (uiState.invoice != null) {
                val invoice = uiState.invoice

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item {
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Mã: ${invoice.bookingCode}",
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = "Phòng ${invoice.roomNumber}",
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(text = "Khách hàng: ${invoice.guestName}")
                                }
                            }
                        }

                        item {
                            Text(
                                text = "Chi tiết các khoản phí",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        items(invoice.items) { item ->
                            Card(
                                shape = RoundedCornerShape(8.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = item.description, fontWeight = FontWeight.Medium)
                                        Text(
                                            text = if (item.type == "ROOM") "Tiền phòng" else "Dịch vụ phát sinh",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = formatVnd(item.amountVnd),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        item {
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Tổng hóa đơn:")
                                        Text(formatVnd(invoice.totalVnd), fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Đã thanh toán:")
                                        Text(formatVnd(invoice.paidVnd), color = Color(0xFF2E7D32), fontWeight = FontWeight.SemiBold)
                                    }
                                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Còn phải thu:", fontWeight = FontWeight.Bold)
                                        Text(
                                            text = formatVnd(invoice.balanceVnd),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp,
                                            color = if (invoice.balanceVnd > 0) MaterialTheme.colorScheme.error else Color(0xFF2E7D32)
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
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }

                        if (uiState.userMessage != null) {
                            item {
                                Surface(
                                    color = Color(0xFFD4EDDA),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = uiState.userMessage,
                                        color = Color(0xFF155724),
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Bottom Action Section
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (invoice.balanceVnd > 0) {
                            Text("Hình thức thanh toán tại quầy:", fontWeight = FontWeight.Medium)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                FilterChip(
                                    selected = uiState.selectedPaymentMethod == "CASH",
                                    onClick = { onSelectPaymentMethod("CASH") },
                                    label = { Text("💵 Tiền mặt") },
                                    modifier = Modifier.weight(1f)
                                )
                                FilterChip(
                                    selected = uiState.selectedPaymentMethod == "TRANSFER",
                                    onClick = { onSelectPaymentMethod("TRANSFER") },
                                    label = { Text("💳 Chuyển khoản") },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Button(
                                onClick = onRecordPayment,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Ghi nhận thanh toán (${formatVnd(invoice.balanceVnd)})")
                            }
                        } else {
                            Button(
                                onClick = onCheckOut,
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Tiến hành Check-out (Đã thanh toán đủ)")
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
