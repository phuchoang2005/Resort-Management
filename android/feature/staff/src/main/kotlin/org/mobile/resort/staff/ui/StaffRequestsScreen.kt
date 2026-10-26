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
        containerColor = ResortColors.Background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Yêu cầu & Dọn phòng",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = ResortColors.PrimaryTeal
                        )
                        Text(
                            text = "Hàng đợi tiếp nhận việc dọn phòng & hỗ trợ khách",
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
                    label = { Text("Tất cả (${uiState.requests.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ResortColors.PrimaryContainer,
                        selectedLabelColor = ResortColors.OnPrimaryContainer
                    )
                )
                val newCount = uiState.requests.count { it.status == RequestStatus.NEW }
                FilterChip(
                    selected = uiState.selectedFilter == RequestStatus.NEW,
                    onClick = { onFilterSelected(RequestStatus.NEW) },
                    label = { Text("Mới ($newCount)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ResortColors.StatusNewBg,
                        selectedLabelColor = ResortColors.StatusNewText
                    )
                )
                val inProgCount = uiState.requests.count { it.status == RequestStatus.IN_PROGRESS }
                FilterChip(
                    selected = uiState.selectedFilter == RequestStatus.IN_PROGRESS,
                    onClick = { onFilterSelected(RequestStatus.IN_PROGRESS) },
                    label = { Text("Đang xử lý ($inProgCount)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ResortColors.StatusInProgressBg,
                        selectedLabelColor = ResortColors.StatusInProgressText
                    )
                )
                val doneCount = uiState.requests.count { it.status == RequestStatus.DONE }
                FilterChip(
                    selected = uiState.selectedFilter == RequestStatus.DONE,
                    onClick = { onFilterSelected(RequestStatus.DONE) },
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
                uiState.requests
            } else {
                uiState.requests.filter { it.status == uiState.selectedFilter }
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
                            imageVector = Icons.Default.CleaningServices,
                            contentDescription = null,
                            tint = ResortColors.TextMuted,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Không có yêu cầu nào trong danh sách",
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
                    items(filteredList, key = { it.id }) { request ->
                        RequestItemCard(
                            request = request,
                            onClaim = { onClaimRequest(request.id) },
                            onComplete = { onCompleteRequest(request.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RequestItemCard(
    request: StaffRequestItem,
    onClaim: () -> Unit,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isCheckoutHousekeeping = request.type == "HOUSEKEEPING" && request.source == "CHECKOUT"

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ResortColors.Surface),
        border = BorderStroke(
            1.dp,
            if (isCheckoutHousekeeping && request.status != RequestStatus.DONE) ResortColors.GoldAccent else ResortColors.BorderSubtle
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row: Type + Room + Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = when (request.type) {
                            "HOUSEKEEPING" -> ResortColors.GoldContainer
                            "MAINTENANCE" -> ResortColors.StatusMaintenanceBg
                            "AMENITY" -> ResortColors.PrimaryContainer
                            else -> ResortColors.SurfaceVariant
                        },
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = when (request.type) {
                                "HOUSEKEEPING" -> "DỌN PHÒNG"
                                "MAINTENANCE" -> "BẢO TRÌ"
                                "AMENITY" -> "VẬT TƯ / TIỆN NGHI"
                                else -> "YÊU CẦU KHÁC"
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = when (request.type) {
                                "HOUSEKEEPING" -> ResortColors.OnGoldContainer
                                "MAINTENANCE" -> ResortColors.StatusMaintenanceText
                                "AMENITY" -> ResortColors.OnPrimaryContainer
                                else -> ResortColors.TextPrimary
                            },
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    Surface(
                        color = ResortColors.PrimaryContainer,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "Phòng ${request.roomNumber}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = ResortColors.OnPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                RequestStatusBadge(status = request.status)
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Special Checkout Notice
            if (isCheckoutHousekeeping) {
                Surface(
                    color = ResortColors.GoldContainer.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoMode,
                            contentDescription = null,
                            tint = ResortColors.OnGoldContainer,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Tự động sinh từ hệ thống sau khi khách Check-out",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ResortColors.OnGoldContainer
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            // Description
            Text(
                text = request.description,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = ResortColors.TextPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Metadata row: Time & Assignee
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AccessTime,
                        contentDescription = null,
                        tint = ResortColors.TextMuted,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = request.createdAt,
                        style = MaterialTheme.typography.bodySmall,
                        color = ResortColors.TextSecondary
                    )
                }

                if (request.assignedToName != null) {
                    Text(
                        text = "Phụ trách: ${request.assignedToName}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = ResortColors.PrimaryTeal
                    )
                } else {
                    Text(
                        text = "Chưa tiếp nhận",
                        style = MaterialTheme.typography.bodySmall,
                        color = ResortColors.TextMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = ResortColors.BorderSubtle)
            Spacer(modifier = Modifier.height(12.dp))

            // Actions
            when (request.status) {
                RequestStatus.NEW -> {
                    Button(
                        onClick = onClaim,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ResortColors.PrimaryTeal,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Handyman, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Tiếp nhận xử lý (Claim)", fontWeight = FontWeight.Bold)
                    }
                }
                RequestStatus.IN_PROGRESS -> {
                    Button(
                        onClick = onComplete,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ResortColors.StatusAvailableText,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isCheckoutHousekeeping) "Hoàn tất dọn ➔ Phòng AVAILABLE" else "Đánh dấu hoàn thành",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                RequestStatus.DONE -> {
                    Surface(
                        color = ResortColors.StatusDoneBg,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = ResortColors.StatusDoneText,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Yêu cầu đã được giải quyết",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ResortColors.StatusDoneText
                            )
                        }
                    }
                }
                RequestStatus.CANCELLED -> {
                    Text(
                        text = "Đã hủy bởi khách",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
fun RequestStatusBadge(status: RequestStatus) {
    val (bgColor, textColor, label) = when (status) {
        RequestStatus.NEW -> Triple(ResortColors.StatusNewBg, ResortColors.StatusNewText, "Mới")
        RequestStatus.IN_PROGRESS -> Triple(ResortColors.StatusInProgressBg, ResortColors.StatusInProgressText, "Đang xử lý")
        RequestStatus.DONE -> Triple(ResortColors.StatusDoneBg, ResortColors.StatusDoneText, "Đã xong")
        RequestStatus.CANCELLED -> Triple(ResortColors.StatusMaintenanceBg, ResortColors.StatusMaintenanceText, "Đã hủy")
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
fun StaffRequestsScreenPreview() {
    MaterialTheme {
        StaffRequestsScreen(
            uiState = StaffRequestsUiState(
                requests = listOf(
                    StaffRequestItem("1", "b-1", "201", "AMENITY", "GUEST", "Xin thêm 2 khăn tắm lớn", RequestStatus.NEW, null, "10:15"),
                    StaffRequestItem("2", "b-2", "202", "HOUSEKEEPING", "CHECKOUT", "Dọn phòng sau check-out", RequestStatus.IN_PROGRESS, "Trung (Staff)", "11:00")
                )
            ),
            onFilterSelected = {},
            onClaimRequest = {},
            onCompleteRequest = {},
            onRefresh = {}
        )
    }
}
