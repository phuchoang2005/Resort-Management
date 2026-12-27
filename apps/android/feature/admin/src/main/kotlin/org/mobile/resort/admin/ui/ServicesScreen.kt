package org.mobile.resort.admin.ui

import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import org.mobile.resort.core.network.dto.AdminServiceDto
import org.mobile.resort.core.network.dto.ServiceInputDto

@Composable
fun ServicesScreen(uiState: ServicesUiState, onRefresh: () -> Unit, onSave: (String?, ServiceInputDto) -> Unit) {
    AdminCatalogScreen(
        title = "Dịch vụ",
        uiState = uiState,
        onRefresh = onRefresh,
        itemKey = { it.id },
        itemSummary = { "${it.name} · ${it.priceVnd} VND · ${if (it.active) "Đang mở" else "Tạm ngưng"}" },
    ) { item, dismiss -> ServiceEditor(item, uiState.options, dismiss, onSave) }
}

@Composable
private fun ServiceEditor(item: AdminServiceDto?, options: List<AdminOption>, onDismiss: () -> Unit, onSave: (String?, ServiceInputDto) -> Unit) {
    var name by remember(item) { mutableStateOf(item?.name.orEmpty()) }
    var description by remember(item) { mutableStateOf(item?.description.orEmpty()) }
    var category by remember(item) { mutableStateOf(item?.category ?: "STANDARD") }
    var meetingPlaceId by remember(item) { mutableStateOf(item?.meetingPlaceId.orEmpty()) }
    var limit by remember(item) { mutableStateOf(item?.maxParticipants?.toString() ?: "1") }
    var price by remember(item) { mutableStateOf(item?.priceVnd?.toString() ?: "0") }
    var active by remember(item) { mutableStateOf(item?.active ?: true) }
    EditorDialog(if (item == null) "Thêm dịch vụ" else "Sửa dịch vụ", onDismiss, {
        onSave(item?.id, ServiceInputDto(name, description.ifBlank { null }, price.toLongOrNull() ?: 0, active,
            category, meetingPlaceId.ifBlank { null }, limit.toIntOrNull() ?: 0))
    }) {
        OutlinedTextField(name, { name = it }, label = { Text("Tên") })
        OutlinedTextField(description, { description = it }, label = { Text("Mô tả") })
        AdminSelect("Loại", category, listOf(AdminOption("STANDARD", "Tiêu chuẩn"), AdminOption("EXPERIENCE", "Trải nghiệm"))) { category = it }
        AdminSelect("Điểm gặp", meetingPlaceId, listOf(AdminOption("", "Không chọn")) + options) { meetingPlaceId = it }
        OutlinedTextField(limit, { limit = it }, label = { Text("Số người tối đa") })
        OutlinedTextField(price, { price = it }, label = { Text("Giá (VND)") })
        Checkbox(checked = active, onCheckedChange = { active = it })
        Text("Đang mở")
    }
}
