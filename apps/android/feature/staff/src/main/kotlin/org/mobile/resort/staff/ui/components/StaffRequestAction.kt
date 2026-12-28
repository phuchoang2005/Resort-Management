package org.mobile.resort.staff.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.mobile.resort.core.model.RequestStatus

@Composable
fun StaffRequestAction(
    status: RequestStatus,
    canComplete: Boolean,
    onClaimClick: () -> Unit,
    onCompleteClick: () -> Unit,
    onDeclineClick: () -> Unit,
    canDecline: Boolean = false,
    modifier: Modifier = Modifier,
) {
    when (status) {
        RequestStatus.NEW ->
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Button(onClick = onClaimClick, modifier = modifier) { Text("Tiếp nhận") }
                if (canDecline) Button(onClick = onDeclineClick) { Text("Từ chối") }
            }
        RequestStatus.IN_PROGRESS ->
            if (canComplete) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Button(onClick = onCompleteClick, modifier = modifier) { Text("Hoàn thành") }
                    if (canDecline) Button(onClick = onDeclineClick) { Text("Từ chối") }
                }
            } else {
                Text(
                    text = "Đang được xử lý",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = modifier,
                )
            }
        RequestStatus.DONE ->
            Text(
                text = "Đã hoàn thành",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.primary,
                modifier = modifier,
            )
        RequestStatus.CANCELLED ->
            Text(
                text = "Đã hủy bỏ",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.error,
                modifier = modifier,
            )
        RequestStatus.DECLINED -> Text("Đã từ chối", color = MaterialTheme.colorScheme.error, modifier = modifier)
    }
}
