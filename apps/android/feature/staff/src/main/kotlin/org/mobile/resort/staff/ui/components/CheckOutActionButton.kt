package org.mobile.resort.staff.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun CheckOutActionButton(
    canCheckOut: Boolean,
    isPaidInFull: Boolean,
    hasPendingServices: Boolean,
    onConfirmCheckOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onConfirmCheckOut,
        enabled = canCheckOut,
        shape = MaterialTheme.shapes.small,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
    ) {
        val buttonText = when {
            !isPaidInFull -> "Chưa thanh toán đủ — Không thể trả phòng"
            hasPendingServices -> "Còn dịch vụ chưa xong — Không thể trả phòng"
            canCheckOut -> "Xác nhận Trả phòng"
            else -> "Vui lòng hoàn tất danh mục kiểm tra"
        }
        Text(
            text = buttonText,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
        )
    }
}
