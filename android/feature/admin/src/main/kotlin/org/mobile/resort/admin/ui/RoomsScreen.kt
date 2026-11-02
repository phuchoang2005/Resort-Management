package org.mobile.resort.admin.ui

import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import org.mobile.resort.core.model.RoomStatus
import org.mobile.resort.core.network.dto.AdminRoomDto
import org.mobile.resort.core.network.dto.RoomInputDto

@Composable
fun RoomsScreen(uiState: RoomsUiState, onRefresh: () -> Unit, onSave: (String?, RoomInputDto) -> Unit) {
    AdminCatalogScreen(
        title = "Phòng",
        uiState = uiState,
        onRefresh = onRefresh,
        itemKey = { it.id },
        itemSummary = { "Phòng ${it.number} · ${it.status} · ${if (it.active) "Đang dùng" else "Tạm ngưng"}" },
    ) { item, dismiss -> RoomEditor(item, dismiss, onSave) }
}

@Composable
private fun RoomEditor(item: AdminRoomDto?, onDismiss: () -> Unit, onSave: (String?, RoomInputDto) -> Unit) {
    var number by remember(item) { mutableStateOf(item?.number.orEmpty()) }
    var roomTypeId by remember(item) { mutableStateOf(item?.roomTypeId ?: "44444444-4444-4444-8444-444444444444") }
    var status by remember(item) { mutableStateOf(item?.status ?: RoomStatus.AVAILABLE) }
    var active by remember(item) { mutableStateOf(item?.active ?: true) }
    EditorDialog(if (item == null) "Thêm phòng" else "Sửa phòng", onDismiss, {
        onSave(item?.id, RoomInputDto(number, roomTypeId, status, active))
        onDismiss()
    }) {
        OutlinedTextField(number, { number = it }, label = { Text("Số phòng") })
        OutlinedTextField(roomTypeId, { roomTypeId = it }, label = { Text("ID loại phòng") })
        RoomStatus.entries.forEach { value -> FilterChip(status == value, { status = value }, { Text(value.name) }) }
        Checkbox(checked = active, onCheckedChange = { active = it })
        Text("Đang kinh doanh")
    }
}
