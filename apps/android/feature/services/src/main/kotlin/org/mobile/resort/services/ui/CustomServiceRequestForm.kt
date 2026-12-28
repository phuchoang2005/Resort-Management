package org.mobile.resort.services.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.LocalTime
import org.mobile.resort.core.ui.DateField
import org.mobile.resort.core.ui.TimeField

@Composable
internal fun CustomServiceRequestForm(
    state: CustomServiceRequestsUiState,
    onDescription: (String) -> Unit,
    onDate: (LocalDate) -> Unit,
    onTime: (LocalTime) -> Unit,
    onParticipants: (String) -> Unit,
    onSubmit: () -> Unit,
) {
    val enabled = !state.isSubmitting
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Gửi yêu cầu dịch vụ riêng", style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(
            state.description,
            onDescription,
            label = { Text("Mô tả yêu cầu") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2,
            maxLines = 4,
            enabled = enabled,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            DateField("Ngày mong muốn", state.preferredDate, onDate, Modifier.weight(1f), enabled = enabled)
            TimeField("Giờ mong muốn", state.preferredTime, onTime, Modifier.weight(1f), enabled = enabled)
        }
        OutlinedTextField(
            state.participants,
            onParticipants,
            label = { Text("Số khách") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            enabled = enabled,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        )
        Button(onClick = onSubmit, enabled = enabled, modifier = Modifier.fillMaxWidth()) {
            Text(if (state.isSubmitting) "Đang gửi..." else "Gửi yêu cầu")
        }
    }
}
