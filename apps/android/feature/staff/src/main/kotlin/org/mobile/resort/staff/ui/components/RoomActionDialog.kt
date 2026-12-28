package org.mobile.resort.staff.ui.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import org.mobile.resort.staff.ui.RoomActionType
import org.mobile.resort.staff.ui.model.StaffRoomItem

@Composable
fun RoomActionDialog(
    room: StaffRoomItem,
    actionType: RoomActionType,
    isSubmitting: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val (title, description, confirmLabel) =
        when (actionType) {
            RoomActionType.START_MAINTENANCE ->
                Triple(
                    "Chuyển sang bảo trì",
                    "Phòng ${room.number} (${room.roomTypeName}) sẽ được tạm khóa để bảo trì thiết bị và không thể đặt phòng.",
                    "Bắt đầu bảo trì",
                )
            RoomActionType.FINISH_MAINTENANCE ->
                Triple(
                    "Mở lại phòng sau bảo trì",
                    "Công tác bảo trì tại phòng ${room.number} đã xong. Phòng sẽ chuyển sang trạng thái Sẵn sàng.",
                    "Mở lại phòng",
                )
        }

    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        confirmButton = {
            Button(onClick = onConfirm, enabled = !isSubmitting) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSubmitting) {
                Text("Hủy")
            }
        },
    )
}
