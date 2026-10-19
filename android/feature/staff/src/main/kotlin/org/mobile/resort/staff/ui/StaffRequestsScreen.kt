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
import org.mobile.resort.core.model.RequestStatus
import org.mobile.resort.staff.data.StaffRequestItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StaffRequestsScreen(
    uiState: StaffRequestsUiState,
    onFilterSelected: (RequestStatus?) -> Unit,
    onClaimRequest: (String) -> Unit,
    onCompleteRequest: (String) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Yêu cầu Hỗ trợ & Dọn phòng", fontWeight = FontWeight.Bold) },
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
                    label = { Text("Tất cả (${uiState.requests.size})") }
                )
                FilterChip(
                    selected = uiState.selectedFilter == RequestStatus.NEW,
                    onClick = { onFilterSelected(RequestStatus.NEW) },
                    label = { Text("Mới") }
                )
                FilterChip(
                    selected = uiState.selectedFilter == RequestStatus.IN_PROGRESS,
                    onClick = { onFilterSelected(RequestStatus.IN_PROGRESS) },
                    label = { Text("Đang xử lý") }
                )
                FilterChip(
                    selected = uiState.selectedFilter == RequestStatus.DONE,
                    onClick = { onFilterSelected(RequestStatus.DONE) },
                    label = { Text("Hoàn thành") }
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

            val filteredRequests = if (uiState.selectedFilter == null) {
                uiState.requests
            } else {
                uiState.requests.filter { it.status == uiState.selectedFilter }
            }

            if (filteredRequests.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Không có yêu cầu nào", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredRequests, key = { it.id }) { item ->
                        RequestItemCard(
                            item = item,
                            onClaim = { onClaimRequest(item.id) },
                            onComplete = { onCompleteRequest(item.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RequestItemCard(
    item: StaffRequestItem,
    onClaim: () -> Unit,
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
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RequestTypeBadge(type = item.type)
                    if (item.source == "CHECKOUT") {
                        Surface(
                            color = Color(0xFFF3E5F5),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "CHECKOUT",
                                color = Color(0xFF7B1FA2),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                RequestStatusBadge(status = item.status)
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Phòng ${item.roomNumber}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = item.description,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (item.assignedToName != null) "Phụ trách: ${item.assignedToName}" else "Chưa có người nhận",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = item.createdAt,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                if (item.status == RequestStatus.NEW) {
                    Button(onClick = onClaim) {
                        Text("Nhận việc")
                    }
                } else if (item.status == RequestStatus.IN_PROGRESS) {
                    Button(
                        onClick = onComplete,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                    ) {
                        Text("Hoàn thành công việc")
                    }
                }
            }
        }
    }
}

@Composable
fun RequestTypeBadge(type: String) {
    val (bgColor, textColor, label) = when (type) {
        "HOUSEKEEPING" -> Triple(Color(0xFFE8F5E9), Color(0xFF1B5E20), "Dọn phòng")
        "AMENITY" -> Triple(Color(0xFFE3F2FD), Color(0xFF0D47A1), "Tiện nghi")
        "MAINTENANCE" -> Triple(Color(0xFFFFF3E0), Color(0xFFE65100), "Bảo trì")
        else -> Triple(Color(0xFFEEEEEE), Color(0xFF424242), "Khác")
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
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun RequestStatusBadge(status: RequestStatus) {
    val (bgColor, textColor, label) = when (status) {
        RequestStatus.NEW -> Triple(Color(0xFFE3F2FD), Color(0xFF0D47A1), "Mới")
        RequestStatus.IN_PROGRESS -> Triple(Color(0xFFFFF3E0), Color(0xFFE65100), "Đang làm")
        RequestStatus.DONE -> Triple(Color(0xFFE8F5E9), Color(0xFF1B5E20), "Đã xong")
        RequestStatus.CANCELLED -> Triple(Color(0xFFFFEBEE), Color(0xFFB71C1C), "Đã Hủy")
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
fun StaffRequestsScreenPreview() {
    MaterialTheme {
        StaffRequestsScreen(
            uiState = StaffRequestsUiState(
                requests = listOf(
                    StaffRequestItem(
                        id = "1",
                        bookingId = "b-1",
                        roomNumber = "202",
                        type = "HOUSEKEEPING",
                        source = "CHECKOUT",
                        description = "Dọn phòng sau check-out của khách Đặng Thu Hà",
                        status = RequestStatus.NEW,
                        assignedToName = null,
                        createdAt = "11:00 - 2026-10-19"
                    )
                )
            ),
            onFilterSelected = {},
            onClaimRequest = {},
            onCompleteRequest = {},
            onRefresh = {}
        )
    }
}
