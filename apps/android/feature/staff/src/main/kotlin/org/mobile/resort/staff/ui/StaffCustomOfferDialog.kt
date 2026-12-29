package org.mobile.resort.staff.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.time.LocalTime
import org.mobile.resort.core.ui.DateField
import org.mobile.resort.core.ui.TimeField
import org.mobile.resort.staff.ui.model.StaffCustomServiceItem

@Composable
internal fun CustomServiceOfferDialog(
    item: StaffCustomServiceItem,
    form: CustomServiceOfferForm,
    isSubmitting: Boolean,
    onDescriptionChange: (String) -> Unit,
    onStartsAtChange: (String) -> Unit,
    onPriceChange: (String) -> Unit,
    onExpiresAtChange: (String) -> Unit,
    onCapacityConfirmedChange: (Boolean) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        title = { Text("Gửi phương án báo giá") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Yêu cầu: ${item.description} (${item.participants} khách)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = form.description,
                    onValueChange = onDescriptionChange,
                    label = { Text("Mô tả phương án (1–500 ký tự)") },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isSubmitting,
                )
                OutlinedTextField(
                    value = form.priceVndText,
                    onValueChange = onPriceChange,
                    label = { Text("Giá trọn gói (VND)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isSubmitting,
                )
                OfferTimeFields("Ngày thực hiện", "Giờ", form.startsAt, onStartsAtChange, !isSubmitting)
                OfferTimeFields("Hạn phản hồi", "Giờ", form.expiresAt, onExpiresAtChange, !isSubmitting)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier =
                        Modifier.fillMaxWidth()
                            .toggleable(
                                value = form.capacityConfirmed,
                                enabled = !isSubmitting,
                                role = Role.Checkbox,
                                onValueChange = onCapacityConfirmedChange,
                            ),
                ) {
                    Checkbox(
                        checked = form.capacityConfirmed,
                        onCheckedChange = null,
                        enabled = !isSubmitting,
                    )
                    Text(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
                        text = "Đã xác nhận năng lực & nguồn lực phục vụ",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                form.validationError?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = !isSubmitting && form.isValid,
            ) {
                Text(if (isSubmitting) "Đang gửi..." else "Gửi báo giá")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSubmitting) {
                Text("Hủy")
            }
        },
    )
}

@Composable
private fun OfferTimeFields(
    dateLabel: String,
    timeLabel: String,
    value: String,
    onValueChange: (String) -> Unit,
    enabled: Boolean,
) {
    val current = parseVietnamTime(value)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        DateField(
            dateLabel,
            current?.toLocalDate(),
            { date ->
                onValueChange(date.atTime(current?.toLocalTime() ?: LocalTime.of(9, 0)).toVietnamIso())
            },
            Modifier.weight(3f),
            enabled = enabled,
        )
        TimeField(
            timeLabel,
            current?.toLocalTime(),
            { time ->
                current?.let { onValueChange(it.toLocalDate().atTime(time).toVietnamIso()) }
            },
            Modifier.weight(2f),
            enabled = enabled && current != null,
        )
    }
}
