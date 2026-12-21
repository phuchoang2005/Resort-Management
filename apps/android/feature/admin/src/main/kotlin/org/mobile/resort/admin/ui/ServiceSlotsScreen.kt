package org.mobile.resort.admin.ui

import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import org.mobile.resort.core.network.dto.AdminServiceSlotDto
import org.mobile.resort.core.network.dto.ServiceSlotInputDto

@Composable
fun ServiceSlotsScreen(uiState: ServiceSlotsUiState, onRefresh: () -> Unit, onSave: (String?, ServiceSlotInputDto) -> Unit) {
    AdminCatalogScreen(
        title = "Khung dịch vụ",
        uiState = uiState,
        onRefresh = onRefresh,
        itemKey = { it.id },
        itemSummary = { "${it.startsAt} · Còn ${it.remaining}/${it.capacity} chỗ" },
    ) { item, dismiss -> ServiceSlotEditor(item, dismiss, onSave) }
}

@Composable
private fun ServiceSlotEditor(item: AdminServiceSlotDto?, onDismiss: () -> Unit, onSave: (String?, ServiceSlotInputDto) -> Unit) {
    var serviceId by remember(item) { mutableStateOf(item?.serviceId ?: "66666666-6666-4666-8666-666666666666") }
    var startsAt by remember(item) { mutableStateOf(item?.startsAt ?: "2026-10-29T09:00:00+07:00") }
    var capacity by remember(item) { mutableStateOf(item?.capacity?.toString() ?: "1") }
    var active by remember(item) { mutableStateOf(item?.active ?: true) }
    EditorDialog(if (item == null) "Thêm khung dịch vụ" else "Sửa khung dịch vụ", onDismiss, {
        onSave(item?.id, ServiceSlotInputDto(serviceId, startsAt, capacity.toIntOrNull() ?: 0, active))
        onDismiss()
    }) {
        OutlinedTextField(serviceId, { serviceId = it }, label = { Text("ID dịch vụ") })
        OutlinedTextField(startsAt, { startsAt = it }, label = { Text("Bắt đầu (ISO 8601 + offset)") })
        OutlinedTextField(capacity, { capacity = it }, label = { Text("Sức chứa") })
        Checkbox(checked = active, onCheckedChange = { active = it })
        Text("Đang mở")
    }
}
