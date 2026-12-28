package org.mobile.resort.admin.ui

import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import org.mobile.resort.core.R
import org.mobile.resort.core.network.dto.AdminServiceDto
import org.mobile.resort.core.network.dto.ServiceInputDto
import org.mobile.resort.core.util.formatVnd

@Composable
fun ServicesScreen(
    uiState: ServicesUiState,
    onRefresh: () -> Unit,
    onSave: (String?, ServiceInputDto, ByteArray?) -> Unit,
) {
    AdminCatalogScreen(
        uiState = uiState,
        onRefresh = onRefresh,
        itemKey = { it.id },
        itemRow = {
            AdminRow(
                it.name,
                "${formatVnd(it.priceVnd)} · tối đa ${it.maxParticipants} người",
                if (it.active) "Đang mở" else "Tạm ngưng",
                needsAttention = !it.active,
            )
        },
    ) { item, dismiss ->
        ServiceEditor(item, uiState.options, dismiss, onSave)
    }
}

@Composable
private fun ServiceEditor(
    item: AdminServiceDto?,
    options: List<AdminOption>,
    onDismiss: () -> Unit,
    onSave: (String?, ServiceInputDto, ByteArray?) -> Unit,
) {
    var name by remember(item) { mutableStateOf(item?.name.orEmpty()) }
    var description by remember(item) { mutableStateOf(item?.description.orEmpty()) }
    var category by remember(item) { mutableStateOf(item?.category ?: "STANDARD") }
    var meetingPlaceId by remember(item) { mutableStateOf(item?.meetingPlaceId.orEmpty()) }
    var limit by remember(item) { mutableStateOf(item?.maxParticipants?.toString() ?: "1") }
    var price by remember(item) { mutableStateOf(item?.priceVnd?.toString() ?: "0") }
    var active by remember(item) { mutableStateOf(item?.active ?: true) }
    var newPhoto by remember(item) { mutableStateOf<ByteArray?>(null) }
    EditorDialog(
        if (item == null) "Thêm dịch vụ" else "Sửa dịch vụ",
        onDismiss,
        {
            onSave(
                item?.id,
                ServiceInputDto(
                    name,
                    description.ifBlank { null },
                    price.toLongOrNull() ?: 0,
                    active,
                    category,
                    meetingPlaceId.ifBlank { null },
                    limit.toIntOrNull() ?: 0,
                ),
                newPhoto,
            )
        },
    ) {
        PhotoPicker(newPhoto ?: item?.photo, R.drawable.resort_hero) { newPhoto = it }
        OutlinedTextField(name, { name = it }, label = { Text("Tên") })
        OutlinedTextField(description, { description = it }, label = { Text("Mô tả") })
        AdminSelect(
            "Loại",
            category,
            listOf(AdminOption("STANDARD", "Tiêu chuẩn"), AdminOption("EXPERIENCE", "Trải nghiệm")),
        ) {
            category = it
        }
        AdminSelect("Điểm gặp", meetingPlaceId, listOf(AdminOption("", "Không chọn")) + options) { meetingPlaceId = it }
        OutlinedTextField(limit, { limit = it }, label = { Text("Số người tối đa") }, keyboardOptions = numberKeyboard)
        OutlinedTextField(price, { price = it }, label = { Text("Giá (VND)") }, keyboardOptions = numberKeyboard)
        ActiveSwitch("Đang mở", active) { active = it }
    }
}
