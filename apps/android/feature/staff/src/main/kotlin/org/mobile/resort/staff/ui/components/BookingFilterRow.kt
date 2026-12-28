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
import org.mobile.resort.core.model.BookingStatus

@Composable
fun BookingFilterRow(
    selectedFilter: BookingStatus?,
    onFilterSelected: (BookingStatus?) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilterChip(
            selected = selectedFilter == null,
            onClick = { onFilterSelected(null) },
            label = { Text("Tất cả") },
        )
        FilterChip(
            selected = selectedFilter == BookingStatus.CONFIRMED,
            onClick = { onFilterSelected(BookingStatus.CONFIRMED) },
            label = { Text("Chờ nhận phòng") },
        )
        FilterChip(
            selected = selectedFilter == BookingStatus.CHECKED_IN,
            onClick = { onFilterSelected(BookingStatus.CHECKED_IN) },
            label = { Text("Đang ở") },
        )
        FilterChip(
            selected = selectedFilter == BookingStatus.CHECKED_OUT,
            onClick = { onFilterSelected(BookingStatus.CHECKED_OUT) },
            label = { Text("Đã trả phòng") },
        )
    }
}
