package org.mobile.resort.staff.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.mobile.resort.core.model.CustomServiceStatus

@Composable
internal fun CustomServiceSummaryRow(uiState: StaffCustomServicesUiState) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SummaryStatCard("Chờ xử lý", uiState.pendingReviewCount, Modifier.weight(1f))
        SummaryStatCard("Đã báo giá", uiState.offeredCount, Modifier.weight(1f))
        SummaryStatCard("Đã nhận", uiState.acceptedCount, Modifier.weight(1f))
        SummaryStatCard("Đã đóng", uiState.closedCount, Modifier.weight(1f))
    }
}

@Composable
private fun SummaryStatCard(label: String, count: Int, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        tonalElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(count.toString(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
internal fun CustomServiceFilterRow(
    selectedFilter: CustomServiceStatus?,
    onFilterSelected: (CustomServiceStatus?) -> Unit,
) {
    val filters: List<Pair<CustomServiceStatus?, String>> =
        listOf(
            null to "Tất cả",
            CustomServiceStatus.PENDING_REVIEW to "Chờ duyệt",
            CustomServiceStatus.OFFERED to "Đã báo giá",
            CustomServiceStatus.ACCEPTED to "Đã chấp nhận",
            CustomServiceStatus.DECLINED to "Từ chối",
            CustomServiceStatus.EXPIRED to "Hết hạn",
        )
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        filters.forEach { (status, label) ->
            FilterChip(
                selected = selectedFilter == status,
                onClick = { onFilterSelected(status) },
                label = { Text(label) },
            )
        }
    }
}
