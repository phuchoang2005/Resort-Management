package org.mobile.resort.booking.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import org.mobile.resort.booking.model.AvailableRoom
import org.mobile.resort.booking.model.RoomType
import org.mobile.resort.core.ui.roomPhoto
import org.mobile.resort.core.util.formatVnd

@Composable
internal fun AvailableRoomCard(room: AvailableRoom, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Image(
            painterResource(roomPhoto(room.roomType.name)),
            contentDescription = null,
            modifier = Modifier.fillMaxWidth().height(160.dp),
            contentScale = ContentScale.Crop,
        )
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(room.roomType.name, style = MaterialTheme.typography.titleLarge)
            Text(
                "Phòng ${room.number} · tối đa ${room.roomType.capacity} khách",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(Modifier.padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "${formatVnd(room.nightlyPriceVnd)} / đêm",
                    Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text("Xem phòng", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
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
            onClick = {},
        )
    }
}
