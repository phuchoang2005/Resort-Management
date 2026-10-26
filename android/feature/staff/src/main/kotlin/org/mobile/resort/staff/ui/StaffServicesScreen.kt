package org.mobile.resort.staff.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.mobile.resort.core.model.ServiceBookingStatus
import org.mobile.resort.staff.data.StaffServiceBookingItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StaffServicesScreen(
    uiState: StaffServicesUiState,
    onFilterSelected: (ServiceBookingStatus?) -> Unit,
    onCompleteService: (String) -> Unit,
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
                            text = "Quản lý Dịch vụ",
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
            // Thanh Filter dạng rustic chip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RusticFilterChip(
                    label = "Tất cả (${uiState.services.size})",
                    selected = uiState.selectedFilter == null,
                    onClick = { onFilterSelected(null) }
                )
                val bookedCount = uiState.services.count { it.status == ServiceBookingStatus.BOOKED }
                RusticFilterChip(
                    label = "Chờ phục vụ ($bookedCount)",
                    selected = uiState.selectedFilter == ServiceBookingStatus.BOOKED,
                    onClick = { onFilterSelected(ServiceBookingStatus.BOOKED) }
                )
                val doneCount = uiState.services.count { it.status == ServiceBookingStatus.DONE }
                RusticFilterChip(
                    label = "Đã xong ($doneCount)",
                    selected = uiState.selectedFilter == ServiceBookingStatus.DONE,
                    onClick = { onFilterSelected(ServiceBookingStatus.DONE) }
                )
            }

            val filteredList = if (uiState.selectedFilter == null) {
                uiState.services
            } else {
                uiState.services.filter { it.status == uiState.selectedFilter }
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
                            imageVector = Icons.Default.RoomService,
                            contentDescription = null,
                            tint = ResortColors.TextMuted,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Không có dịch vụ nào trong danh sách",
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
                    items(filteredList, key = { it.id }) { service ->
                        ServiceItemCard(
                            service = service,
                            onComplete = { onCompleteService(service.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ServiceItemCard(
    service: StaffServiceBookingItem,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = ResortColors.Surface),
        border = BorderStroke(1.dp, ResortColors.BorderSubtle),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Hàng đầu: Tên dịch vụ + Phòng + Chấm trạng thái
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = service.serviceName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ResortColors.TextPrimary,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "• P.${service.roomNumber}",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = ResortColors.PrimaryMoss
                    )
                }

                ServiceStatusDot(status = service.status)
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Khách & Thời gian
            Text(
                text = "Khách: ${service.guestName}",
                style = MaterialTheme.typography.bodyMedium,
                color = ResortColors.TextPrimary,
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Thời gian: ${service.startsAt}",
                style = MaterialTheme.typography.bodySmall,
                color = ResortColors.TextSecondary,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = ResortColors.BorderSubtle, thickness = 0.8.dp)
            Spacer(modifier = Modifier.height(10.dp))

            // Chân thẻ: Giá tiền bên trái, nút hành động bên phải
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Giá dịch vụ",
                        style = MaterialTheme.typography.labelSmall,
                        color = ResortColors.TextMuted,
                        fontSize = 11.sp
                    )
                    Text(
                        text = formatVndAmount(service.priceVnd),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ResortColors.TextPrimary,
                        fontSize = 15.sp
                    )
                }

                if (service.status == ServiceBookingStatus.BOOKED) {
                    Button(
                        onClick = onComplete,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ResortColors.PrimaryMoss,
                            contentColor = ResortColors.Surface
                        ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Xác nhận phục vụ", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = ResortColors.SageGreen,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Đã phục vụ",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = ResortColors.SageGreen
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ServiceStatusDot(status: ServiceBookingStatus) {
    val (dotColor, label) = when (status) {
        ServiceBookingStatus.BOOKED -> Pair(ResortColors.WarmAmber, "Chờ phục vụ")
        ServiceBookingStatus.DONE -> Pair(ResortColors.SageGreen, "Đã xong")
        ServiceBookingStatus.CANCELLED -> Pair(ResortColors.BrickRed, "Đã hủy")
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .background(dotColor, CircleShape)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            color = dotColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Preview(showBackground = true)
@Composable
fun StaffServicesScreenPreview() {
    MaterialTheme {
        StaffServicesScreen(
            uiState = StaffServicesUiState(
                services = listOf(
                    StaffServiceBookingItem("1", "Spa Đá Nóng Hoàng Gia", "Lê Thị Bình", "201", "14:00 - 2026-10-19", 600000L, ServiceBookingStatus.BOOKED),
                    StaffServiceBookingItem("2", "Buffet BBQ Hải Sản Tối", "Lê Thị Bình", "201", "18:30 - 2026-10-19", 1200000L, ServiceBookingStatus.DONE)
                )
            ),
            onFilterSelected = {},
            onCompleteService = {},
            onRefresh = {}
        )
    }
}
