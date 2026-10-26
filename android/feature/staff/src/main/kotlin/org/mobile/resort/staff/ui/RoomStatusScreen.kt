package org.mobile.resort.staff.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
    Scaffold(
        containerColor = ResortColors.Background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Quản lý Buồng phòng",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = ResortColors.PrimaryTeal
                        )
                        Text(
                            text = "Kiểm soát tình trạng phòng & lịch bảo trì",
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
                    selected = uiState.selectedStatusFilter == null,
                    onClick = { onFilterSelected(null) },
                    label = { Text("Tất cả (${uiState.rooms.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ResortColors.PrimaryContainer,
                        selectedLabelColor = ResortColors.OnPrimaryContainer
                    )
                )
                val availableCount = uiState.rooms.count { it.status == RoomStatus.AVAILABLE }
                FilterChip(
                    selected = uiState.selectedStatusFilter == RoomStatus.AVAILABLE,
                    onClick = { onFilterSelected(RoomStatus.AVAILABLE) },
                    label = { Text("Trống ($availableCount)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ResortColors.StatusAvailableBg,
                        selectedLabelColor = ResortColors.StatusAvailableText
                    )
                )
                val occupiedCount = uiState.rooms.count { it.status == RoomStatus.OCCUPIED }
                FilterChip(
                    selected = uiState.selectedStatusFilter == RoomStatus.OCCUPIED,
                    onClick = { onFilterSelected(RoomStatus.OCCUPIED) },
                    label = { Text("Đang ở ($occupiedCount)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ResortColors.StatusOccupiedBg,
                        selectedLabelColor = ResortColors.StatusOccupiedText
                    )
                )
                val dirtyCount = uiState.rooms.count { it.status == RoomStatus.DIRTY }
                FilterChip(
                    selected = uiState.selectedStatusFilter == RoomStatus.DIRTY,
                    onClick = { onFilterSelected(RoomStatus.DIRTY) },
                    label = { Text("Cần dọn ($dirtyCount)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ResortColors.StatusDirtyBg,
                        selectedLabelColor = ResortColors.StatusDirtyText
                    )
                )
                val maintenanceCount = uiState.rooms.count { it.status == RoomStatus.MAINTENANCE }
                FilterChip(
                    selected = uiState.selectedStatusFilter == RoomStatus.MAINTENANCE,
                    onClick = { onFilterSelected(RoomStatus.MAINTENANCE) },
                    label = { Text("Bảo trì ($maintenanceCount)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ResortColors.StatusMaintenanceBg,
                        selectedLabelColor = ResortColors.StatusMaintenanceText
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
                        style = MaterialTheme.typography.bodyLarge,
                        color = ResortColors.TextSecondary
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(16.dp),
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
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ResortColors.Surface),
        border = BorderStroke(1.dp, ResortColors.BorderSubtle),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "P.${room.number}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = ResortColors.PrimaryTeal
                )
                RoomStatusBadge(status = room.status)
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = room.roomTypeName,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = ResortColors.TextPrimary,
                maxLines = 1
            )
            Text(
                text = "Tối đa ${room.capacity} người",
                style = MaterialTheme.typography.bodySmall,
                color = ResortColors.TextSecondary
            )

            Spacer(modifier = Modifier.height(12.dp))

            when (room.status) {
                RoomStatus.AVAILABLE -> {
                    OutlinedButton(
                        onClick = onToggleMaintenance,
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Build, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Bảo trì", fontSize = 12.sp)
                    }
                }
                RoomStatus.MAINTENANCE -> {
                    Button(
                        onClick = onToggleMaintenance,
                        colors = ButtonDefaults.buttonColors(containerColor = ResortColors.StatusAvailableText),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Mở lại phòng", fontSize = 12.sp)
                    }
                }
                RoomStatus.DIRTY -> {
                    Surface(
                        color = ResortColors.StatusDirtyBg,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 6.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CleaningServices,
                                contentDescription = null,
                                tint = ResortColors.StatusDirtyText,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Chờ dọn phòng",
                                fontSize = 12.sp,
                                color = ResortColors.StatusDirtyText,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                RoomStatus.OCCUPIED -> {
                    Surface(
                        color = ResortColors.StatusOccupiedBg,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 6.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = ResortColors.StatusOccupiedText,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Khách đang ở",
                                fontSize = 12.sp,
                                color = ResortColors.StatusOccupiedText,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RoomStatusBadge(status: RoomStatus) {
    val (bgColor, textColor, label) = when (status) {
        RoomStatus.AVAILABLE -> Triple(ResortColors.StatusAvailableBg, ResortColors.StatusAvailableText, "Trống")
        RoomStatus.OCCUPIED -> Triple(ResortColors.StatusOccupiedBg, ResortColors.StatusOccupiedText, "Đang ở")
        RoomStatus.DIRTY -> Triple(ResortColors.StatusDirtyBg, ResortColors.StatusDirtyText, "Cần dọn")
        RoomStatus.MAINTENANCE -> Triple(ResortColors.StatusMaintenanceBg, ResortColors.StatusMaintenanceText, "Bảo trì")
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
