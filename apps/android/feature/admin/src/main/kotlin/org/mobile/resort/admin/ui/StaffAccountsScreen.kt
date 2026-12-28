package org.mobile.resort.admin.ui

import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import org.mobile.resort.core.network.dto.CreateStaffAccountDto
import org.mobile.resort.core.network.dto.StaffAccountDto
import org.mobile.resort.core.network.dto.UpdateStaffAccountDto

@Composable
fun StaffAccountsScreen(
    uiState: StaffAccountsUiState,
    onRefresh: () -> Unit,
    onCreate: (CreateStaffAccountDto) -> Unit,
    onUpdate: (String, UpdateStaffAccountDto) -> Unit,
) {
    AdminCatalogScreen(
        uiState = uiState,
        onRefresh = onRefresh,
        itemKey = { it.id },
        itemRow = {
            AdminRow(it.fullName, it.email, if (it.active) "Hoạt động" else "Tạm ngưng", needsAttention = !it.active)
        },
    ) { item, dismiss ->
        StaffEditor(item, dismiss, onCreate, onUpdate)
    }
}

@Composable
private fun StaffEditor(
    item: StaffAccountDto?,
    onDismiss: () -> Unit,
    onCreate: (CreateStaffAccountDto) -> Unit,
    onUpdate: (String, UpdateStaffAccountDto) -> Unit,
) {
    var name by remember(item) { mutableStateOf(item?.fullName.orEmpty()) }
    var email by remember(item) { mutableStateOf(item?.email.orEmpty()) }
    var initialPassword by remember(item) { mutableStateOf("") }
    var active by remember(item) { mutableStateOf(item?.active ?: true) }
    EditorDialog(
        if (item == null) "Thêm nhân viên" else "Sửa nhân viên",
        onDismiss,
        {
            if (item == null) onCreate(CreateStaffAccountDto(name, email, initialPassword, active))
            else onUpdate(item.id, UpdateStaffAccountDto(name, active))
        },
    ) {
        OutlinedTextField(name, { name = it }, label = { Text("Họ tên") })
        OutlinedTextField(email, { email = it }, enabled = item == null, label = { Text("Email") })
        if (item == null)
            OutlinedTextField(
                initialPassword,
                visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                onValueChange = { initialPassword = it },
                label = { Text("Mật khẩu khởi tạo") },
            )
        ActiveSwitch("Đang hoạt động", active) { active = it }
    }
}
