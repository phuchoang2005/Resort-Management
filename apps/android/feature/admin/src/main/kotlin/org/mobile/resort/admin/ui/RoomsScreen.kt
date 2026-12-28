package org.mobile.resort.admin.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import org.mobile.resort.core.model.RoomStatus
import org.mobile.resort.core.network.dto.AdminRoomDto
import org.mobile.resort.core.network.dto.RoomInputDto

@Composable
fun RoomsScreen(uiState: RoomsUiState, onRefresh: () -> Unit, onSave: (String?, RoomInputDto) -> Unit) {
    AdminCatalogScreen(
        uiState = uiState,
        onRefresh = onRefresh,
        itemKey = { it.id },
        itemRow = { room ->
            AdminRow(
                title = "Phòng ${room.number}",
                detail = uiState.options.find { it.id == room.roomTypeId }?.name.orEmpty(),
                status = if (room.active) room.status.label() else "Tạm ngưng",
                needsAttention =
                    !room.active || room.status == RoomStatus.DIRTY || room.status == RoomStatus.MAINTENANCE,
            )
        },
    ) { item, dismiss ->
        RoomEditor(item, uiState.options, dismiss, onSave)
    }
}

@Composable
private fun RoomEditor(
    item: AdminRoomDto?,
    options: List<AdminOption>,
    onDismiss: () -> Unit,
    onSave: (String?, RoomInputDto) -> Unit,
) {
    var number by remember(item) { mutableStateOf(item?.number.orEmpty()) }
    var roomTypeId by remember(item) { mutableStateOf(item?.roomTypeId.orEmpty()) }
    var status by remember(item) { mutableStateOf(item?.status ?: RoomStatus.AVAILABLE) }
    var active by remember(item) { mutableStateOf(item?.active ?: true) }
    EditorDialog(
        if (item == null) "Thêm phòng" else "Sửa phòng",
        onDismiss,
        {
            onSave(item?.id, RoomInputDto(number, roomTypeId, status, active))
        },
    ) {
        OutlinedTextField(number, { number = it }, label = { Text("Số phòng") })
        AdminSelect("Loại phòng", roomTypeId, options) { roomTypeId = it }
        if (status == RoomStatus.AVAILABLE || status == RoomStatus.MAINTENANCE) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(RoomStatus.AVAILABLE, RoomStatus.MAINTENANCE).forEach { value ->
                    FilterChip(status == value, { status = value }, { Text(value.label()) })
                }
            }
        } else {
            Text("${status.label()}. Trạng thái này đổi khi trả phòng hoặc dọn xong.")
        }
        ActiveSwitch("Đang kinh doanh", active) { active = it }
    }
}

private fun RoomStatus.label() =
    when (this) {
        RoomStatus.AVAILABLE -> "Trống"
        RoomStatus.OCCUPIED -> "Có khách"
        RoomStatus.DIRTY -> "Cần dọn"
        RoomStatus.MAINTENANCE -> "Bảo trì"
    }
