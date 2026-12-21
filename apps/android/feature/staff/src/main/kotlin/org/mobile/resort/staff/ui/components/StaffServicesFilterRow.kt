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
import org.mobile.resort.core.model.ServiceBookingStatus

@Composable
fun StaffServicesFilterRow(
    selectedFilter: ServiceBookingStatus?,
    onFilterSelected: (ServiceBookingStatus?) -> Unit,
    totalCount: Int,
    bookedCount: Int,
    doneCount: Int,
    cancelledCount: Int,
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
            selected = selectedFilter == ServiceBookingStatus.BOOKED,
            onClick = { onFilterSelected(ServiceBookingStatus.BOOKED) },
            label = { Text("Chờ phục vụ ($bookedCount)") }
        )
        FilterChip(
            selected = selectedFilter == ServiceBookingStatus.DONE,
            onClick = { onFilterSelected(ServiceBookingStatus.DONE) },
            label = { Text("Đã xong ($doneCount)") }
        )
        FilterChip(
            selected = selectedFilter == ServiceBookingStatus.CANCELLED,
            onClick = { onFilterSelected(ServiceBookingStatus.CANCELLED) },
            label = { Text("Đã hủy ($cancelledCount)") }
        )
    }
}
