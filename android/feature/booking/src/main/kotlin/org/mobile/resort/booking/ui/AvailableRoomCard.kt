package org.mobile.resort.booking.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import org.mobile.resort.booking.model.AvailableRoom
import org.mobile.resort.booking.model.RoomType

@Composable
internal fun AvailableRoomCard(room: AvailableRoom, modifier: Modifier = Modifier) {
    val nights = ChronoUnit.DAYS.between(room.checkIn, room.checkOut)
    Card(modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Phòng ${room.number}", style = MaterialTheme.typography.titleMedium)
            Text(
                "${room.roomType.name} · tối đa ${room.roomType.capacity} khách",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text("${formatVnd(room.nightlyPriceVnd)} / đêm", style = MaterialTheme.typography.bodyMedium)
            Text(
                "Tạm tính ${formatVnd(room.totalVnd)} cho $nights đêm",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Preview
@Composable
private fun AvailableRoomCardPreview() {
    val checkIn = LocalDate.of(2026, 11, 2)
    MaterialTheme {
        AvailableRoomCard(
            AvailableRoom(
                id = "r-201",
                number = "201",
                roomType = RoomType("rt-deluxe", "Deluxe hướng biển", 2),
                nightlyPriceVnd = 900_000,
                totalVnd = 1_800_000,
                checkIn = checkIn,
                checkOut = checkIn.plusDays(2),
            ),
        )
    }
}
