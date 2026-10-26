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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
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
                            text = "Yêu cầu & Dọn phòng",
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
                    label = "Tất cả (${uiState.requests.size})",
                    selected = uiState.selectedFilter == null,
                    onClick = { onFilterSelected(null) }
                )
                val newCount = uiState.requests.count { it.status == RequestStatus.NEW }
                RusticFilterChip(
                    label = "Mới ($newCount)",
                    selected = uiState.selectedFilter == RequestStatus.NEW,
                    onClick = { onFilterSelected(RequestStatus.NEW) }
                )
                val inProgCount = uiState.requests.count { it.status == RequestStatus.IN_PROGRESS }
                RusticFilterChip(
                    label = "Đang xử lý ($inProgCount)",
                    selected = uiState.selectedFilter == RequestStatus.IN_PROGRESS,
                    onClick = { onFilterSelected(RequestStatus.IN_PROGRESS) }
                )
                val doneCount = uiState.requests.count { it.status == RequestStatus.DONE }
                RusticFilterChip(
                    label = "Đã xong ($doneCount)",
                    selected = uiState.selectedFilter == RequestStatus.DONE,
                    onClick = { onFilterSelected(RequestStatus.DONE) }
                )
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
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Không có yêu cầu nào trong danh sách",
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

    // Màu dải viền bên trái theo loại công việc
    val stripeColor = when (request.type) {
        "MAINTENANCE" -> ResortColors.Terracotta // Cam đất
        "HOUSEKEEPING" -> ResortColors.WarmAmber // Vàng ấm
        "AMENITY" -> ResortColors.PrimaryMoss   // Xanh rêu
        else -> ResortColors.BorderStrong
    }

    val typeLabel = when (request.type) {
        "MAINTENANCE" -> "Bảo trì"
        "HOUSEKEEPING" -> "Dọn phòng"
        "AMENITY" -> "Vật tư"
        else -> "Yêu cầu"
    }

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = ResortColors.Surface),
        border = BorderStroke(1.dp, ResortColors.BorderSubtle),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            // Dải màu dọc 4px bên trái thể hiện tactile note card
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(stripeColor)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(14.dp)
            ) {
                // Hàng 1: Số phòng nổi bật + Loại yêu cầu + Thời gian ngắn gọn + Chấm trạng thái
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Phòng ${request.roomNumber}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = ResortColors.PrimaryMoss
                        )
                        Text(
                            text = "• $typeLabel",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = stripeColor
                        )
                        Text(
                            text = "• ${request.createdAt}",
                            fontSize = 12.sp,
                            color = ResortColors.TextMuted
                        )
                    }

                    RequestStatusDot(status = request.status)
                }

                // Dòng checkout: Rút gọn thành dòng chữ nghiêng nhỏ gọn
                if (isCheckoutHousekeeping) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "↻ Tự động tạo sau khi trả phòng",
                        fontSize = 11.sp,
                        fontStyle = FontStyle.Italic,
                        color = ResortColors.WarmAmber
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Nội dung yêu cầu: Chữ rõ ràng, dễ đọc
                Text(
                    text = request.description,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = ResortColors.TextPrimary,
                    fontSize = 14.sp
                )

                // Người phụ trách (gần gũi, human-centric)
                val assigneeDisplay = request.assignedToName?.let {
                    if (it.contains("Trung")) "Anh Trung" else it
                }
                if (assigneeDisplay != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Người nhận: $assigneeDisplay",
                        style = MaterialTheme.typography.bodySmall,
                        color = ResortColors.TextSecondary,
                        fontSize = 12.sp
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Xử lý nút bấm:
                // Nếu ĐÃ XONG: Không dùng nút lớn màu xanh, chỉ hiển thị dòng chữ nhỏ ở chân thẻ
                when (request.status) {
                    RequestStatus.DONE -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = ResortColors.SageGreen,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${assigneeDisplay ?: "Nhân viên"} đã hoàn tất",
                                fontSize = 12.sp,
                                color = ResortColors.SageGreen,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                    RequestStatus.NEW -> {
                        Button(
                            onClick = onClaim,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ResortColors.PrimaryMoss,
                                contentColor = ResortColors.Surface
                            ),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Handyman, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Nhận việc", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        }
                    }
                    RequestStatus.IN_PROGRESS -> {
                        Button(
                            onClick = onComplete,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ResortColors.SageGreen,
                                contentColor = ResortColors.Surface
                            ),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isCheckoutHousekeeping) "Hoàn tất dọn ➔ Phòng Trống" else "Đánh dấu hoàn thành",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                        }
                    }
                    RequestStatus.CANCELLED -> {
                        Text(
                            text = "Đã hủy",
                            fontSize = 12.sp,
                            color = ResortColors.BrickRed
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RequestStatusDot(status: RequestStatus) {
    val (dotColor, label) = when (status) {
        RequestStatus.NEW -> Pair(ResortColors.PrimaryMoss, "Mới")
        RequestStatus.IN_PROGRESS -> Pair(ResortColors.WarmAmber, "Đang xử lý")
        RequestStatus.DONE -> Pair(ResortColors.SageGreen, "Đã xong")
        RequestStatus.CANCELLED -> Pair(ResortColors.BrickRed, "Đã hủy")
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
fun StaffRequestsScreenPreview() {
    MaterialTheme {
        StaffRequestsScreen(
            uiState = StaffRequestsUiState(
                requests = listOf(
                    StaffRequestItem("1", "b-1", "201", "AMENITY", "GUEST", "Xin thêm 2 khăn tắm lớn và 1 bộ bàn chải", RequestStatus.NEW, null, "10:15"),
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
