package org.mobile.resort.services.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
internal fun CustomServiceRequestForm(
    state: CustomServiceRequestsUiState,
    onDescription: (String) -> Unit,
    onPreferredAt: (String) -> Unit,
    onParticipants: (String) -> Unit,
    onSubmit: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Gửi yêu cầu dịch vụ riêng")
        OutlinedTextField(state.description, onDescription, label = { Text("Mô tả yêu cầu") },
            modifier = Modifier.fillMaxWidth(), minLines = 2, maxLines = 4, enabled = !state.isSubmitting)
        OutlinedTextField(state.preferredAt, onPreferredAt, label = { Text("Thời gian mong muốn (YYYY-MM-DDTHH:mm)") },
            modifier = Modifier.fillMaxWidth(), singleLine = true, enabled = !state.isSubmitting)
        OutlinedTextField(state.participants, onParticipants, label = { Text("Số khách") },
            modifier = Modifier.fillMaxWidth(), singleLine = true, enabled = !state.isSubmitting)
        Button(onClick = onSubmit, enabled = !state.isSubmitting) {
            Text(if (state.isSubmitting) "Đang gửi..." else "Gửi yêu cầu")
        }
    }
}
