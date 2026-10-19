package org.mobile.resort.staff.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
        topBar = {
            TopAppBar(
                title = { Text("Quản lý Buồng phòng", fontWeight = FontWeight.Bold) },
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
            // Filter row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = uiState.selectedStatusFilter == null,
                    onClick = { onFilterSelected(null) },
                    label = { Text("Tất cả (${uiState.rooms.size})") }
                )
                FilterChip(
                    selected = uiState.selectedStatusFilter == RoomStatus.AVAILABLE,
                    onClick = { onFilterSelected(RoomStatus.AVAILABLE) },
                    label = { Text("Trống") }
                )
                FilterChip(
                    selected = uiState.selectedStatusFilter == RoomStatus.OCCUPIED,
                    onClick = { onFilterSelected(RoomStatus.OCCUPIED) },
                    label = { Text("Đang ở") }
                )
                FilterChip(
                    selected = uiState.selectedStatusFilter == RoomStatus.DIRTY,
                    onClick = { onFilterSelected(RoomStatus.DIRTY) },
                    label = { Text("Cần dọn") }
                )
                FilterChip(
                    selected = uiState.selectedStatusFilter == RoomStatus.MAINTENANCE,
                    onClick = { onFilterSelected(RoomStatus.MAINTENANCE) },
                    label = { Text("Bảo trì") }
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

            val filteredRooms = if (uiState.selectedStatusFilter == null) {
                uiState.rooms
            } else {
                uiState.rooms.filter { it.status == uiState.selectedStatusFilter }
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredRooms, key = { it.id }) { room ->
                    RoomItemCard(
                        room = room,
                        onToggleMaintenance = { onToggleMaintenance(room.id, room.status) }
                    )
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
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Phòng ${room.number}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                RoomStatusBadge(status = room.status)
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = room.roomTypeName,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Tối đa: ${room.capacity} khách",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            when (room.status) {
                RoomStatus.AVAILABLE -> {
                    OutlinedButton(
                        onClick = onToggleMaintenance,
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(4.dp)
                    ) {
                        Text("Bảo trì", fontSize = 12.sp)
                    }
                }
                RoomStatus.MAINTENANCE -> {
                    Button(
                        onClick = onToggleMaintenance,
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(4.dp)
                    ) {
                        Text("Mở lại phòng", fontSize = 12.sp)
                    }
                }
                RoomStatus.DIRTY -> {
                    Text(
                        text = "⏳ Chờ dọn phòng",
                        fontSize = 12.sp,
                        color = Color(0xFFE65100),
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(vertical = 6.dp)
                    )
                }
                RoomStatus.OCCUPIED -> {
                    Text(
                        text = "👤 Khách đang ở",
                        fontSize = 12.sp,
                        color = Color(0xFF1565C0),
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun RoomStatusBadge(status: RoomStatus) {
    val (bgColor, textColor, label) = when (status) {
        RoomStatus.AVAILABLE -> Triple(Color(0xFFE8F5E9), Color(0xFF1B5E20), "Trống")
        RoomStatus.OCCUPIED -> Triple(Color(0xFFE3F2FD), Color(0xFF0D47A1), "Đang ở")
        RoomStatus.DIRTY -> Triple(Color(0xFFFFF3E0), Color(0xFFE65100), "Cần dọn")
        RoomStatus.MAINTENANCE -> Triple(Color(0xFFEEEEEE), Color(0xFF616161), "Bảo trì")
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
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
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
