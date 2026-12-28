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
import org.mobile.resort.staff.ui.StaffRequestActionType
import org.mobile.resort.staff.ui.model.StaffRequestItem

@Composable
fun StaffRequestConfirmDialog(
    request: StaffRequestItem,
    actionType: StaffRequestActionType,
    isSubmitting: Boolean,
    reason: String,
    onReasonChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val (title, description, confirmText) =
        when (actionType) {
            StaffRequestActionType.CLAIM ->
                Triple(
                    "Xác nhận tiếp nhận yêu cầu",
                    "Bạn có chắc chắn muốn tiếp nhận xử lý yêu cầu \"${request.title}\" cho khách ${request.guestName} (Phòng ${request.roomNumber})?",
                    "Tiếp nhận",
                )
            StaffRequestActionType.COMPLETE ->
                Triple(
                    "Xác nhận hoàn tất yêu cầu",
                    "Xác nhận yêu cầu \"${request.title}\" tại phòng ${request.roomNumber} đã được giải quyết hoàn tất cho khách ${request.guestName}?",
                    "Hoàn tất",
                )
            StaffRequestActionType.DECLINE ->
                Triple(
                    "Từ chối yêu cầu",
                    "Nhập lý do để khách biết vì sao yêu cầu chưa thể thực hiện.",
                    "Từ chối",
                )
        }

    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column {
                Text(text = description, style = MaterialTheme.typography.bodyMedium)
                if (actionType != StaffRequestActionType.CLAIM) {
                    OutlinedTextField(
                        value = reason,
                        onValueChange = onReasonChange,
                        enabled = !isSubmitting,
                        label = {
                            Text(if (actionType == StaffRequestActionType.COMPLETE) "Ghi chú hoàn thành" else "Lý do")
                        },
                        maxLines = 3,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = !isSubmitting && (actionType != StaffRequestActionType.DECLINE || reason.isNotBlank()),
            ) {
                Text(confirmText)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSubmitting) {
                Text("Hủy")
            }
        },
    )
}
