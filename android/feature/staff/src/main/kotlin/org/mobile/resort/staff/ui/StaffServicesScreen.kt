package org.mobile.resort.staff.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
        topBar = {
            TopAppBar(
                title = { Text("Quản lý Dịch vụ Resort", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = uiState.selectedFilter == null,
                    onClick = { onFilterSelected(null) },
                    label = { Text("Tất cả (${uiState.services.size})") }
                )
                FilterChip(
                    selected = uiState.selectedFilter == ServiceBookingStatus.BOOKED,
                    onClick = { onFilterSelected(ServiceBookingStatus.BOOKED) },
                    label = { Text("Chờ xử lý") }
                )
                FilterChip(
                    selected = uiState.selectedFilter == ServiceBookingStatus.DONE,
                    onClick = { onFilterSelected(ServiceBookingStatus.DONE) },
                    label = { Text("Đã hoàn thành") }
                )
            }

            if (uiState.errorMessage != null) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = uiState.errorMessage,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
            if (uiState.userMessage != null) {
                Surface(
                    color = Color(0xFFD4EDDA),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = uiState.userMessage,
                        color = Color(0xFF155724),
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            val filteredServices = if (uiState.selectedFilter == null) {
                uiState.services
            } else {
                uiState.services.filter { it.status == uiState.selectedFilter }
            }

            if (filteredServices.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Không có dịch vụ nào", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredServices, key = { it.id }) { item ->
                        ServiceItemCard(
                            item = item,
                            onComplete = { onCompleteService(item.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ServiceItemCard(
    item: StaffServiceBookingItem,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.serviceName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                ServiceStatusBadge(status = item.status)
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(text = "Khách: ${item.guestName} • Phòng: ${item.roomNumber}", fontWeight = FontWeight.Medium)
            Text(
                text = "Thời gian: ${item.startsAt}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formatVnd(item.priceVnd),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                if (item.status == ServiceBookingStatus.BOOKED) {
                    Button(
                        onClick = onComplete,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("Đánh dấu hoàn thành")
                    }
                }
            }
        }
    }
}

@Composable
fun ServiceStatusBadge(status: ServiceBookingStatus) {
    val (bgColor, textColor, label) = when (status) {
        ServiceBookingStatus.BOOKED -> Triple(Color(0xFFFFF3E0), Color(0xFFE65100), "Chờ phục vụ")
        ServiceBookingStatus.DONE -> Triple(Color(0xFFE8F5E9), Color(0xFF1B5E20), "Đã phục vụ")
        ServiceBookingStatus.CANCELLED -> Triple(Color(0xFFFFEBEE), Color(0xFFB71C1C), "Đã Hủy")
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(16.dp)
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
                    StaffServiceBookingItem(
                        id = "1",
                        serviceName = "Spa Đá Nóng Hoàng Gia",
                        guestName = "Lê Thị Bình",
                        roomNumber = "201",
                        startsAt = "14:00 - 2026-10-19",
                        priceVnd = 600000L,
                        status = ServiceBookingStatus.BOOKED
                    )
                )
            ),
            onFilterSelected = {},
            onCompleteService = {},
            onRefresh = {}
        )
    }
}
