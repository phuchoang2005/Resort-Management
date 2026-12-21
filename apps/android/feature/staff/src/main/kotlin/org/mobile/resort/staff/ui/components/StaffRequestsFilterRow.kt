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
import org.mobile.resort.core.model.RequestStatus

@Composable
fun StaffRequestsFilterRow(
    selectedFilter: RequestStatus?,
    onFilterSelected: (RequestStatus?) -> Unit,
    totalCount: Int,
    newCount: Int,
    inProgressCount: Int,
    doneCount: Int,
    cancelledCount: Int,
    declinedCount: Int = 0,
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
            selected = selectedFilter == RequestStatus.NEW,
            onClick = { onFilterSelected(RequestStatus.NEW) },
            label = { Text("Chờ nhận ($newCount)") }
        )
        FilterChip(
            selected = selectedFilter == RequestStatus.IN_PROGRESS,
            onClick = { onFilterSelected(RequestStatus.IN_PROGRESS) },
            label = { Text("Đang xử lý ($inProgressCount)") }
        )
        FilterChip(
            selected = selectedFilter == RequestStatus.DONE,
            onClick = { onFilterSelected(RequestStatus.DONE) },
            label = { Text("Đã xong ($doneCount)") }
        )
        FilterChip(
            selected = selectedFilter == RequestStatus.CANCELLED,
            onClick = { onFilterSelected(RequestStatus.CANCELLED) },
            label = { Text("Đã hủy ($cancelledCount)") }
        )
        FilterChip(
            selected = selectedFilter == RequestStatus.DECLINED,
            onClick = { onFilterSelected(RequestStatus.DECLINED) },
            label = { Text("Từ chối ($declinedCount)") }
        )
    }
}
