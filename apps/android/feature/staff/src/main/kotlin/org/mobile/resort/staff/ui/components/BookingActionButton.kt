package org.mobile.resort.staff.ui.components

import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.mobile.resort.core.model.BookingStatus

@Composable
fun BookingActionButton(
    status: BookingStatus,
    onCheckInClick: () -> Unit,
    onBookingClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (status) {
        BookingStatus.CONFIRMED -> {
            Button(onClick = onCheckInClick, modifier = modifier) {
                Text("Nhận phòng")
            }
        }
        BookingStatus.CHECKED_IN -> {
            OutlinedButton(onClick = onBookingClick, modifier = modifier) {
                Text("Xem hóa đơn")
            }
        }
        else -> {
            Text(
                text = "Đã hoàn tất",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.outline,
                modifier = modifier,
            )
        }
    }
}
