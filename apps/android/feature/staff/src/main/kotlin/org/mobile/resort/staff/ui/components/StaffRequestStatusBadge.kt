package org.mobile.resort.staff.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.mobile.resort.core.model.RequestStatus

@Composable
fun StaffRequestStatusBadge(
    status: RequestStatus,
    modifier: Modifier = Modifier,
) {
    val (label, containerColor, contentColor) =
        when (status) {
            RequestStatus.NEW ->
                Triple(
                    "Chờ tiếp nhận",
                    MaterialTheme.colorScheme.tertiaryContainer,
                    MaterialTheme.colorScheme.onTertiaryContainer,
                )
            RequestStatus.IN_PROGRESS ->
                Triple(
                    "Đang xử lý",
                    MaterialTheme.colorScheme.secondaryContainer,
                    MaterialTheme.colorScheme.onSecondaryContainer,
                )
            RequestStatus.DONE ->
                Triple(
                    "Đã xong",
                    MaterialTheme.colorScheme.primaryContainer,
                    MaterialTheme.colorScheme.onPrimaryContainer,
                )
            RequestStatus.CANCELLED ->
                Triple(
                    "Đã hủy",
                    MaterialTheme.colorScheme.errorContainer,
                    MaterialTheme.colorScheme.onErrorContainer,
                )
            RequestStatus.DECLINED ->
                Triple(
                    "Đã từ chối",
                    MaterialTheme.colorScheme.errorContainer,
                    MaterialTheme.colorScheme.onErrorContainer,
                )
        }

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = containerColor,
        contentColor = contentColor,
        modifier = modifier,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}
