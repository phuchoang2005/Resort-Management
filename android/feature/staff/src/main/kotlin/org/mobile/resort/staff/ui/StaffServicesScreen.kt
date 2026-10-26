package org.mobile.resort.staff.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
    Scaffold(
        containerColor = ResortColors.Background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Quản lý Dịch vụ Resort",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = ResortColors.PrimaryTeal
                        )
                        Text(
                            text = "Theo dõi & xác nhận phục vụ dịch vụ khách đặt",
                            style = MaterialTheme.typography.bodySmall,
                            color = ResortColors.TextSecondary
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onRefresh) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Làm mới",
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Filter row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = uiState.selectedFilter == null,
                    onClick = { onFilterSelected(null) },
                    label = { Text("Tất cả (${uiState.services.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ResortColors.PrimaryContainer,
                        selectedLabelColor = ResortColors.OnPrimaryContainer
                    )
                )
                val bookedCount = uiState.services.count { it.status == ServiceBookingStatus.BOOKED }
                FilterChip(
                    selected = uiState.selectedFilter == ServiceBookingStatus.BOOKED,
                    onClick = { onFilterSelected(ServiceBookingStatus.BOOKED) },
                    label = { Text("Chờ phục vụ ($bookedCount)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ResortColors.GoldContainer,
                        selectedLabelColor = ResortColors.OnGoldContainer
                    )
                )
                val doneCount = uiState.services.count { it.status == ServiceBookingStatus.DONE }
                FilterChip(
                    selected = uiState.selectedFilter == ServiceBookingStatus.DONE,
                    onClick = { onFilterSelected(ServiceBookingStatus.DONE) },
                    label = { Text("Đã xong ($doneCount)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ResortColors.StatusDoneBg,
                        selectedLabelColor = ResortColors.StatusDoneText
                    )
                )
            }

            if (uiState.errorMessage != null) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = uiState.errorMessage,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
            if (uiState.userMessage != null) {
                Surface(
                    color = ResortColors.StatusAvailableBg,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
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
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Không có dịch vụ nào trong danh sách",
                            style = MaterialTheme.typography.bodyLarge,
                            color = ResortColors.TextSecondary
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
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
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ResortColors.Surface),
        border = BorderStroke(1.dp, ResortColors.BorderSubtle),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = ResortColors.GoldContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Spa,
                                contentDescription = null,
                                tint = ResortColors.GoldAccent,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = service.serviceName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = ResortColors.TextPrimary
                        )
                        Surface(
                            color = ResortColors.PrimaryContainer,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = "Phòng ${service.roomNumber}",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp,
                                color = ResortColors.OnPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                ServiceStatusBadge(status = service.status)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = ResortColors.TextSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Khách: ${service.guestName}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ResortColors.TextPrimary
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.AccessTime,
                    contentDescription = null,
                    tint = ResortColors.TextSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Thời gian: ${service.startsAt}",
                    style = MaterialTheme.typography.bodySmall,
                    color = ResortColors.TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = ResortColors.BorderSubtle)
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Giá dịch vụ",
                        style = MaterialTheme.typography.labelSmall,
                        color = ResortColors.TextMuted
                    )
                    Text(
                        text = formatVndAmount(service.priceVnd),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ResortColors.PrimaryTeal
                    )
                }

                if (service.status == ServiceBookingStatus.BOOKED) {
                    Button(
                        onClick = onComplete,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ResortColors.PrimaryTeal,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Xác nhận hoàn thành", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                } else {
                    Surface(
                        color = ResortColors.StatusDoneBg,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = ResortColors.StatusDoneText,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Đã phục vụ",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ResortColors.StatusDoneText
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ServiceStatusBadge(status: ServiceBookingStatus) {
    val (bgColor, textColor, label) = when (status) {
        ServiceBookingStatus.BOOKED -> Triple(ResortColors.GoldContainer, ResortColors.OnGoldContainer, "Chờ phục vụ")
        ServiceBookingStatus.DONE -> Triple(ResortColors.StatusDoneBg, ResortColors.StatusDoneText, "Đã xong")
        ServiceBookingStatus.CANCELLED -> Triple(ResortColors.StatusMaintenanceBg, ResortColors.StatusMaintenanceText, "Đã hủy")
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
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
