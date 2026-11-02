package org.mobile.resort.staff.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.mobile.resort.staff.ui.model.StaffBookingItem
import java.text.NumberFormat
import java.util.Locale

@Composable
fun BookingItemCard(
    booking: StaffBookingItem,
    onCheckInClick: () -> Unit,
    onBookingClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val priceText = NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN"))
        .format(booking.totalAmountVnd) + " ₫"

    OutlinedCard(
        modifier = modifier.fillMaxWidth().clickable { onBookingClick() }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Phòng ${booking.roomNumber}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                BookingStatusBadge(status = booking.status)
            }
            Text(
                text = "${booking.guestName} • ${booking.guests} khách",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 4.dp)
            )
            Text(
                text = "${booking.checkInDate} – ${booking.checkOutDate} • #${booking.code}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline,
                modifier = Modifier.padding(top = 2.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = priceText,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                BookingActionButton(
                    status = booking.status,
                    onCheckInClick = onCheckInClick,
                    onBookingClick = onBookingClick
                )
            }
        }
    }
}
