package org.mobile.resort.staff.ui.components

import androidx.compose.foundation.layout.Column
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
    onCancelClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (status) {
        ServiceBookingStatus.BOOKED ->
            Column {
                Button(onClick = onCompleteClick, modifier = modifier) { Text("Xác nhận phục vụ") }
                Button(onClick = onCancelClick) { Text("Hủy có lý do") }
            }
        ServiceBookingStatus.DONE ->
            Text(
                text = "Đã hoàn thành",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.primary,
                modifier = modifier,
            )
        ServiceBookingStatus.CANCELLED ->
            Text(
                text = "Đã hủy bỏ",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.error,
                modifier = modifier,
            )
    }
}
