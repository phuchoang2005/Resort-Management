package org.mobile.resort.admin.ui

import java.time.OffsetDateTime
import java.time.ZoneId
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

private fun resortTime(value: String): String =
    OffsetDateTime.parse(value).atZoneSameInstant(ZoneId.of("Asia/Ho_Chi_Minh"))
        .format(java.time.format.DateTimeFormatter.ISO_OFFSET_DATE_TIME)

@Composable
fun ServiceSlotsScreen(uiState: ServiceSlotsUiState, onRefresh: () -> Unit, onSave: (String?, ServiceSlotInputDto) -> Unit) {
    AdminCatalogScreen(
        title = "Khung dịch vụ",
        uiState = uiState,
        onRefresh = onRefresh,
        itemKey = { it.id },
        itemSummary = { "${resortTime(it.startsAt)} · Còn ${it.remaining}/${it.capacity} chỗ" },
    ) { item, dismiss -> ServiceSlotEditor(item, uiState.options, dismiss, onSave) }
}

@Composable
private fun ServiceSlotEditor(item: AdminServiceSlotDto?, options: List<AdminOption>, onDismiss: () -> Unit, onSave: (String?, ServiceSlotInputDto) -> Unit) {
    var serviceId by remember(item) { mutableStateOf(item?.serviceId.orEmpty()) }
    var startsAt by remember(item) { mutableStateOf(item?.startsAt?.let(::resortTime).orEmpty()) }
    var timeError by remember(item) { mutableStateOf(false) }
    var capacity by remember(item) { mutableStateOf(item?.capacity?.toString() ?: "1") }
    var active by remember(item) { mutableStateOf(item?.active ?: true) }
    EditorDialog(if (item == null) "Thêm khung dịch vụ" else "Sửa khung dịch vụ", onDismiss, {
        val timestamp = runCatching { resortTime(startsAt.trim()) }.getOrNull()
        timeError = timestamp == null
        if (timestamp != null) onSave(item?.id, ServiceSlotInputDto(serviceId, timestamp, capacity.toIntOrNull() ?: 0, active))
    }) {
        AdminSelect("Dịch vụ", serviceId, options) { serviceId = it }
        OutlinedTextField(startsAt, { startsAt = it }, label = { Text("Bắt đầu (ISO 8601 + offset)") })
        if (timeError) Text("Ví dụ: 2027-01-15T09:00:00+07:00")
        OutlinedTextField(capacity, { capacity = it }, label = { Text("Sức chứa") })
        Checkbox(checked = active, onCheckedChange = { active = it })
        Text("Đang mở")
    }
}
