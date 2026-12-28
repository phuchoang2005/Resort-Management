package org.mobile.resort.staff.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import org.mobile.resort.staff.ui.StaffServiceActionType
import org.mobile.resort.staff.ui.model.StaffServiceItem

@Composable
fun StaffServiceConfirmDialog(
    service: StaffServiceItem,
    isSubmitting: Boolean,
    actionType: StaffServiceActionType,
    reason: String,
    onReasonChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        title = {
            Text(
                text =
                    if (actionType == StaffServiceActionType.CANCEL) "Hủy lượt dịch vụ"
                    else "Xác nhận hoàn thành dịch vụ",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column {
                Text(
                    text =
                        if (actionType == StaffServiceActionType.CANCEL)
                            "Hủy \"${service.serviceName}\" cho khách ${service.guestName}?"
                        else
                            "Xác nhận dịch vụ \"${service.serviceName}\" cho khách ${service.guestName} (Phòng ${service.roomNumber}) đã được phục vụ hoàn tất?",
                    style = MaterialTheme.typography.bodyMedium,
                )
                if (actionType == StaffServiceActionType.CANCEL)
                    OutlinedTextField(
                        value = reason,
                        onValueChange = onReasonChange,
                        label = { Text("Lý do hủy") },
                        maxLines = 3,
                    )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = !isSubmitting && (actionType != StaffServiceActionType.CANCEL || reason.isNotBlank()),
            ) {
                Text(if (actionType == StaffServiceActionType.CANCEL) "Hủy dịch vụ" else "Xác nhận")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSubmitting) {
                Text("Hủy")
            }
        },
    )
}
