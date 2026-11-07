package org.mobile.resort.staff.ui.components

import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import org.mobile.resort.core.model.ServiceBookingStatus

@Composable
fun StaffServiceAction(
    status: ServiceBookingStatus,
    onCompleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (status) {
        ServiceBookingStatus.BOOKED -> Button(
            onClick = onCompleteClick,
            modifier = modifier
        ) {
            Text("Xác nhận phục vụ")
        }
        ServiceBookingStatus.DONE -> Text(
            text = "Đã hoàn thành",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.primary,
            modifier = modifier
        )
        ServiceBookingStatus.CANCELLED -> Text(
            text = "Đã hủy bỏ",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.error,
            modifier = modifier
        )
    }
}
