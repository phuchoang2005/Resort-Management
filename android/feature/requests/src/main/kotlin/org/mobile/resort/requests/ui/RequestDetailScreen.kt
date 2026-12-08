package org.mobile.resort.requests.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.mobile.resort.core.model.RequestStatus
import org.mobile.resort.core.model.RequestType

@Composable
fun RequestDetailScreen(
    uiState: RequestDetailUiState,
    onBack: () -> Unit,
    onReload: () -> Unit,
    onCancel: () -> Unit,
) {
    when {
        uiState.isLoading -> LoadingRequestContent()
        uiState.request == null -> EmptyRequestContent("Không tìm thấy yêu cầu", uiState.errorMessage.orEmpty(), "Quay lại", onBack)
        else -> {
            val request = requireNotNull(uiState.request)
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Chi tiết yêu cầu", style = MaterialTheme.typography.headlineSmall)
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(request.type.displayName(), style = MaterialTheme.typography.titleLarge)
                        Text("Trạng thái: ${request.status.displayName()}")
                        Text(request.description)
                        Text("Cập nhật: ${request.updatedAt}", style = MaterialTheme.typography.bodySmall)
                    }
                }
                Text("Lịch sử", style = MaterialTheme.typography.titleMedium)
                request.history.forEach { item ->
                    Text("${item.changedAt}: ${item.fromStatus?.displayName() ?: "Tạo mới"} → ${item.toStatus.displayName()}")
                }
                uiState.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                if (request.status == RequestStatus.NEW) {
                    OutlinedButton(onClick = onCancel, enabled = !uiState.isCancelling, modifier = Modifier.fillMaxWidth()) {
                        if (uiState.isCancelling) CircularProgressIndicator() else Text("Hủy yêu cầu")
                    }
                }
                Button(onClick = onReload, modifier = Modifier.fillMaxWidth()) { Text("Tải lại") }
            }
        }
    }
}

internal fun RequestType.displayName(): String = when (this) {
    RequestType.HOUSEKEEPING -> "Dọn phòng"
    RequestType.AMENITY -> "Tiện nghi"
    RequestType.MAINTENANCE -> "Bảo trì"
    RequestType.TRANSFER -> "Xe đưa đón"
    RequestType.OTHER -> "Khác"
}

internal fun RequestStatus.displayName(): String = when (this) {
    RequestStatus.NEW -> "Mới"
    RequestStatus.IN_PROGRESS -> "Đang xử lý"
    RequestStatus.DONE -> "Hoàn tất"
    RequestStatus.DECLINED -> "Đã từ chối"
    RequestStatus.CANCELLED -> "Đã hủy"
}
