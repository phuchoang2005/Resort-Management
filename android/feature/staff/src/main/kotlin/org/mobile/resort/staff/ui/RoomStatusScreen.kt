package org.mobile.resort.staff.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.mobile.resort.core.model.RoomStatus
import org.mobile.resort.staff.data.StaffRoomItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoomStatusScreen(
    uiState: RoomStatusUiState,
    onFilterSelected: (RoomStatus?) -> Unit,
    onToggleMaintenance: (String, RoomStatus) -> Unit,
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
                            text = "Quản lý Buồng phòng",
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
            // Thanh Filter dạng rustic chip mộc mạc
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RusticFilterChip(
                    label = "Tất cả (${uiState.rooms.size})",
                    selected = uiState.selectedStatusFilter == null,
                    onClick = { onFilterSelected(null) }
                )
                val availableCount = uiState.rooms.count { it.status == RoomStatus.AVAILABLE }
                RusticFilterChip(
                    label = "Trống ($availableCount)",
                    selected = uiState.selectedStatusFilter == RoomStatus.AVAILABLE,
                    onClick = { onFilterSelected(RoomStatus.AVAILABLE) }
                )
                val occupiedCount = uiState.rooms.count { it.status == RoomStatus.OCCUPIED }
                RusticFilterChip(
                    label = "Đang ở ($occupiedCount)",
                    selected = uiState.selectedStatusFilter == RoomStatus.OCCUPIED,
                    onClick = { onFilterSelected(RoomStatus.OCCUPIED) }
                )
                val dirtyCount = uiState.rooms.count { it.status == RoomStatus.DIRTY }
                RusticFilterChip(
                    label = "Cần dọn ($dirtyCount)",
                    selected = uiState.selectedStatusFilter == RoomStatus.DIRTY,
                    onClick = { onFilterSelected(RoomStatus.DIRTY) }
                )
                val maintenanceCount = uiState.rooms.count { it.status == RoomStatus.MAINTENANCE }
                RusticFilterChip(
                    label = "Bảo trì ($maintenanceCount)",
                    selected = uiState.selectedStatusFilter == RoomStatus.MAINTENANCE,
                    onClick = { onFilterSelected(RoomStatus.MAINTENANCE) }
                )
            }

            val filteredList = if (uiState.selectedStatusFilter == null) {
                uiState.rooms
            } else {
                uiState.rooms.filter { it.status == uiState.selectedStatusFilter }
            }

            if (filteredList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Không có phòng nào trong danh mục này",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ResortColors.TextSecondary
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredList, key = { it.id }) { room ->
                        RoomItemCard(
                            room = room,
                            onToggleMaintenance = { onToggleMaintenance(room.id, room.status) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RoomItemCard(
    room: StaffRoomItem,
    onToggleMaintenance: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = ResortColors.Surface),
        border = BorderStroke(1.dp, ResortColors.BorderSubtle),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .padding(14.dp)
                .fillMaxWidth()
        ) {
            // Hàng đầu: Số phòng lớn (P.101) + Chấm trạng thái nhỏ góc phải
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "P.${room.number}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = ResortColors.PrimaryMoss
                )
                RoomStatusDot(status = room.status)
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Tên hạng phòng & Sức chứa
            Text(
                text = room.roomTypeName,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = ResortColors.TextPrimary,
                fontSize = 13.sp,
                maxLines = 1
            )
            Text(
                text = "${room.capacity} khách",
                style = MaterialTheme.typography.bodySmall,
                color = ResortColors.TextSecondary,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = ResortColors.BorderSubtle, thickness = 0.8.dp)
            Spacer(modifier = Modifier.height(10.dp))

            // Nút hành động ở đáy thẻ theo trạng thái thực tế
            when (room.status) {
                RoomStatus.AVAILABLE -> {
                    OutlinedButton(
                        onClick = onToggleMaintenance,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, ResortColors.BorderSubtle),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = ResortColors.TextSecondary
                        ),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Build, contentDescription = null, modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Bảo trì", fontSize = 12.sp)
                    }
                }
                RoomStatus.MAINTENANCE -> {
                    OutlinedButton(
                        onClick = onToggleMaintenance,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, ResortColors.SageGreen.copy(alpha = 0.5f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = ResortColors.SageGreen
                        ),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Mở lại phòng", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                RoomStatus.DIRTY -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CleaningServices,
                            contentDescription = null,
                            tint = ResortColors.WarmAmber,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Chờ dọn dẹp",
                            fontSize = 12.sp,
                            color = ResortColors.WarmAmber,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                RoomStatus.OCCUPIED -> {
                    // Không dùng nút giả xanh lá; hiển thị trạng thái nhẹ nhàng
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = ResortColors.Terracotta,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Đang lưu trú",
                            fontSize = 12.sp,
                            color = ResortColors.Terracotta,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RoomStatusDot(status: RoomStatus) {
    val (dotColor, label) = when (status) {
        RoomStatus.AVAILABLE -> Pair(ResortColors.SageGreen, "Trống")
        RoomStatus.OCCUPIED -> Pair(ResortColors.Terracotta, "Đang ở")
        RoomStatus.DIRTY -> Pair(ResortColors.WarmAmber, "Cần dọn")
        RoomStatus.MAINTENANCE -> Pair(ResortColors.BrickRed, "Bảo trì")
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
fun RoomStatusScreenPreview() {
    MaterialTheme {
        RoomStatusScreen(
            uiState = RoomStatusUiState(
                rooms = listOf(
                    StaffRoomItem("1", "101", "Deluxe Ocean View", 2, RoomStatus.AVAILABLE),
                    StaffRoomItem("2", "201", "Family Suite", 4, RoomStatus.OCCUPIED),
                    StaffRoomItem("3", "202", "Family Suite", 4, RoomStatus.DIRTY),
                    StaffRoomItem("4", "301", "Presidential Villa", 6, RoomStatus.MAINTENANCE)
                )
            ),
            onFilterSelected = {},
            onToggleMaintenance = { _, _ -> },
            onRefresh = {}
        )
    }
}
