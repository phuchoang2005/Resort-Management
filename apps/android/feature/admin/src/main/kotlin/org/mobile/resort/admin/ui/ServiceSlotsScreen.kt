package org.mobile.resort.admin.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import org.mobile.resort.core.network.dto.AdminServiceSlotDto
import org.mobile.resort.core.network.dto.ServiceSlotInputDto
import org.mobile.resort.core.ui.DateField
import org.mobile.resort.core.ui.TimeField

@Composable
fun ServiceSlotsScreen(
    uiState: ServiceSlotsUiState,
    onRefresh: () -> Unit,
    onSave: (String?, ServiceSlotInputDto) -> Unit,
) {
    AdminCatalogScreen(
        uiState = uiState,
        onRefresh = onRefresh,
        itemKey = { it.id },
        itemRow = { slot ->
            AdminRow(
                title = uiState.options.find { it.id == slot.serviceId }?.name ?: "Dịch vụ",
                detail = "${displaySlotTime(slot.startsAt)} · còn ${slot.remaining}/${slot.capacity} chỗ",
                status = if (slot.active) "Đang mở" else "Tạm ngưng",
                needsAttention = !slot.active,
            )
        },
    ) { item, dismiss ->
        ServiceSlotEditor(item, uiState.options, dismiss, onSave)
    }
}

@Composable
private fun ServiceSlotEditor(
    item: AdminServiceSlotDto?,
    options: List<AdminOption>,
    onDismiss: () -> Unit,
    onSave: (String?, ServiceSlotInputDto) -> Unit,
) {
    var serviceId by remember(item) { mutableStateOf(item?.serviceId.orEmpty()) }
    val start = remember(item) { item?.startsAt?.let(::slotLocalTime) }
    var date by remember(item) { mutableStateOf(start?.toLocalDate()) }
    var time by remember(item) { mutableStateOf(start?.toLocalTime()) }
    var timeError by remember(item) { mutableStateOf(false) }
    var capacity by remember(item) { mutableStateOf(item?.capacity?.toString() ?: "1") }
    var active by remember(item) { mutableStateOf(item?.active ?: true) }
    EditorDialog(
        if (item == null) "Thêm khung dịch vụ" else "Sửa khung dịch vụ",
        onDismiss,
        {
            val timestamp = date?.let { day -> time?.let { slotTimestamp(day, it) } }
            timeError = timestamp == null
            if (timestamp != null)
                onSave(item?.id, ServiceSlotInputDto(serviceId, timestamp, capacity.toIntOrNull() ?: 0, active))
        },
    ) {
        AdminSelect("Dịch vụ", serviceId, options) { serviceId = it }
        DateField("Ngày", date, { date = it })
        TimeField("Giờ bắt đầu", time, { time = it })
        if (timeError) Text("Chọn ngày và giờ bắt đầu", color = MaterialTheme.colorScheme.error)
        OutlinedTextField(capacity, { capacity = it }, label = { Text("Sức chứa") }, keyboardOptions = numberKeyboard)
        ActiveSwitch("Đang mở", active) { active = it }
    }
}
