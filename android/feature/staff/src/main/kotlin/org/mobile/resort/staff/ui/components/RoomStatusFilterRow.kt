package org.mobile.resort.staff.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.mobile.resort.core.model.RoomStatus

@Composable
fun RoomStatusFilterRow(
    selectedFilter: RoomStatus?,
    onFilterSelected: (RoomStatus?) -> Unit,
    totalCount: Int,
    availableCount: Int,
    occupiedCount: Int,
    dirtyCount: Int,
    maintenanceCount: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(
            selected = selectedFilter == null,
            onClick = { onFilterSelected(null) },
            label = { Text("Tất cả ($totalCount)") }
        )
        FilterChip(
            selected = selectedFilter == RoomStatus.AVAILABLE,
            onClick = { onFilterSelected(RoomStatus.AVAILABLE) },
            label = { Text("Sẵn sàng ($availableCount)") }
        )
        FilterChip(
            selected = selectedFilter == RoomStatus.OCCUPIED,
            onClick = { onFilterSelected(RoomStatus.OCCUPIED) },
            label = { Text("Đang ở ($occupiedCount)") }
        )
        FilterChip(
            selected = selectedFilter == RoomStatus.DIRTY,
            onClick = { onFilterSelected(RoomStatus.DIRTY) },
            label = { Text("Cần dọn ($dirtyCount)") }
        )
        FilterChip(
            selected = selectedFilter == RoomStatus.MAINTENANCE,
            onClick = { onFilterSelected(RoomStatus.MAINTENANCE) },
            label = { Text("Bảo trì ($maintenanceCount)") }
        )
    }
}
