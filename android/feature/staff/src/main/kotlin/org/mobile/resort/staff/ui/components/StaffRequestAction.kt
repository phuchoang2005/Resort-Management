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
        RequestStatus.IN_PROGRESS -> Button(
            onClick = onCompleteClick,
            modifier = modifier
        ) {
            Text("Hoàn thành")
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
