package org.mobile.resort.staff.ui.components

import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import org.mobile.resort.core.model.RequestStatus

@Composable
fun StaffRequestAction(
    status: RequestStatus,
    canComplete: Boolean,
    onClaimClick: () -> Unit,
    onCompleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (status) {
        RequestStatus.NEW -> Button(
            onClick = onClaimClick,
            modifier = modifier
        ) {
            Text("Tiếp nhận")
        }
        RequestStatus.IN_PROGRESS -> if (canComplete) {
            Button(onClick = onCompleteClick, modifier = modifier) { Text("Hoàn thành") }
        } else {
            Text(
                text = "Đang được xử lý",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = modifier
            )
        }
        RequestStatus.DONE -> Text(
            text = "Đã hoàn thành",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.primary,
            modifier = modifier
        )
        RequestStatus.CANCELLED -> Text(
            text = "Đã hủy bỏ",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.error,
            modifier = modifier
        )
    }
}
