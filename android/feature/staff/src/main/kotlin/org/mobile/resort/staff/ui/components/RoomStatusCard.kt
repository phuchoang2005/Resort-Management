package org.mobile.resort.staff.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.mobile.resort.core.model.RoomStatus
import org.mobile.resort.staff.ui.RoomActionType
import org.mobile.resort.staff.ui.model.StaffRoomItem

@Composable
fun RoomStatusCard(
    room: StaffRoomItem,
    onRequestAction: (StaffRoomItem, RoomActionType) -> Unit,
    onOpenCleaningRequests: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedCard(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Phòng ${room.number}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${room.roomTypeName} • ${room.capacity} khách",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                RoomStatusBadge(status = room.status)
            }

            Spacer(modifier = Modifier.height(12.dp))

            when (room.status) {
                RoomStatus.DIRTY -> {
                    Button(
                        onClick = { onOpenCleaningRequests(room.number) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Xem việc dọn phòng")
                    }
                }
                RoomStatus.AVAILABLE -> {
                    OutlinedButton(
                        onClick = { onRequestAction(room, RoomActionType.START_MAINTENANCE) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Chuyển sang bảo trì")
                    }
                }
                RoomStatus.MAINTENANCE -> {
                    OutlinedButton(
                        onClick = { onRequestAction(room, RoomActionType.FINISH_MAINTENANCE) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Hoàn tất bảo trì — Mở lại phòng")
                    }
                }
                RoomStatus.OCCUPIED -> {
                    Text(
                        text = "Phòng đang có khách lưu trú",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }
        }
    }
}
