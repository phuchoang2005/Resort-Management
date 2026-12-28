package org.mobile.resort.admin.ui

import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import org.mobile.resort.core.network.dto.RoomTypeDto
import org.mobile.resort.core.network.dto.RoomTypeInputDto
import org.mobile.resort.core.ui.roomPhoto
import org.mobile.resort.core.util.formatVnd

@Composable
fun RoomTypesScreen(
    uiState: RoomTypesUiState,
    onRefresh: () -> Unit,
    onSave: (String?, RoomTypeInputDto, ByteArray?) -> Unit,
) {
    AdminCatalogScreen(
        uiState = uiState,
        onRefresh = onRefresh,
        itemKey = { it.id },
        itemRow = {
            AdminRow(
                it.name,
                "${it.capacity} khách · ${formatVnd(it.nightlyPriceVnd)} / đêm",
                if (it.active) "Đang mở" else "Tạm ngưng",
                needsAttention = !it.active,
            )
        },
    ) { item, dismiss ->
        RoomTypeEditor(item, dismiss, onSave)
    }
}

@Composable
private fun RoomTypeEditor(
    item: RoomTypeDto?,
    onDismiss: () -> Unit,
    onSave: (String?, RoomTypeInputDto, ByteArray?) -> Unit,
) {
    var name by remember(item) { mutableStateOf(item?.name.orEmpty()) }
    var description by remember(item) { mutableStateOf(item?.description.orEmpty()) }
    var capacity by remember(item) { mutableStateOf(item?.capacity?.toString() ?: "2") }
    var price by remember(item) { mutableStateOf(item?.nightlyPriceVnd?.toString() ?: "900000") }
    var active by remember(item) { mutableStateOf(item?.active ?: true) }
    var newPhoto by remember(item) { mutableStateOf<ByteArray?>(null) }
    EditorDialog(
        if (item == null) "Thêm loại phòng" else "Sửa loại phòng",
        onDismiss,
        {
            onSave(
                item?.id,
                RoomTypeInputDto(
                    name,
                    description.ifBlank { null },
                    capacity.toIntOrNull() ?: 0,
                    price.toLongOrNull() ?: 0,
                    active,
                ),
                newPhoto,
            )
        },
    ) {
        PhotoPicker(newPhoto ?: item?.photo, roomPhoto(name)) { newPhoto = it }
        OutlinedTextField(name, { name = it }, label = { Text("Tên") })
        OutlinedTextField(description, { description = it }, label = { Text("Mô tả") })
        OutlinedTextField(capacity, { capacity = it }, label = { Text("Sức chứa") }, keyboardOptions = numberKeyboard)
        OutlinedTextField(
            price,
            { price = it },
            label = { Text("Giá một đêm (VND)") },
            keyboardOptions = numberKeyboard,
        )
        ActiveSwitch("Đang kinh doanh", active) { active = it }
    }
}
