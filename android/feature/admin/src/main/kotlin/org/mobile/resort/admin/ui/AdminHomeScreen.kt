package org.mobile.resort.admin.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun AdminHomeScreen(
    uiState: AdminHomeUiState,
    onRoomTypes: () -> Unit,
    onRooms: () -> Unit,
    onServices: () -> Unit,
    onServiceSlots: () -> Unit,
    onStaff: () -> Unit,
    onLogout: () -> Unit,
    onMessages: (() -> Unit)? = null,
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(uiState.title, style = MaterialTheme.typography.headlineSmall)
        Text("Dữ liệu mô phỏng cho Sprint 1", style = MaterialTheme.typography.bodyMedium)
        listOf(
            "Loại phòng" to onRoomTypes,
            "Phòng" to onRooms,
            "Dịch vụ" to onServices,
            "Khung dịch vụ" to onServiceSlots,
            "Nhân viên" to onStaff,
        ).forEach { (label, action) ->
            Button(onClick = action, modifier = Modifier.fillMaxWidth()) { Text(label) }
        }
        onMessages?.let { action -> Button(onClick = action, modifier = Modifier.fillMaxWidth()) { Text("Tin nhắn") } }
        Button(onClick = onLogout, modifier = Modifier.fillMaxWidth()) { Text("Đăng xuất") }
    }
}
