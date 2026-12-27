package org.mobile.resort.staff.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.text.NumberFormat
import java.util.Locale
import org.mobile.resort.core.model.CustomServiceStatus
import org.mobile.resort.staff.ui.components.StaffFeedbackBanner
import org.mobile.resort.staff.ui.components.StaffTopAppBar
import org.mobile.resort.staff.ui.model.StaffCustomServiceItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StaffCustomServicesScreen(
    uiState: StaffCustomServicesUiState,
    onFilterSelected: (CustomServiceStatus?) -> Unit,
    onOpenOffer: (StaffCustomServiceItem) -> Unit,
    onOpenDecline: (StaffCustomServiceItem) -> Unit,
    onOfferDescriptionChange: (String) -> Unit,
    onOfferStartsAtChange: (String) -> Unit,
    onOfferPriceChange: (String) -> Unit,
    onOfferExpiresAtChange: (String) -> Unit,
    onCapacityConfirmedChange: (Boolean) -> Unit,
    onDeclineReasonChange: (String) -> Unit,
    onConfirmOffer: () -> Unit,
    onConfirmDecline: () -> Unit,
    onDismissDialog: () -> Unit,
    onRetry: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        topBar = {
            StaffTopAppBar("Dịch vụ riêng", onBack, "${uiState.items.size} yêu cầu")
        },
        modifier = modifier,
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (uiState.errorMessage != null || uiState.successMessage != null) {
                        item {
                            StaffFeedbackBanner(uiState.errorMessage, uiState.successMessage, onRetry)
                        }
                    }

                    item {
                        CustomServiceSummaryRow(uiState)
                    }

                    item {
                        CustomServiceFilterRow(
                            selectedFilter = uiState.selectedFilter,
                            onFilterSelected = onFilterSelected,
                        )
                    }

                    if (uiState.filteredItems.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 32.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "Chưa có yêu cầu dịch vụ riêng nào",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    } else {
                        items(items = uiState.filteredItems, key = { it.id }) { item ->
                            CustomServiceCard(
                                item = item,
                                onOfferClick = { onOpenOffer(item) },
                                onDeclineClick = { onOpenDecline(item) },
                            )
                        }
                    }
                }
            }
        }
    }

    val pendingItem = uiState.pendingItem
    when (uiState.dialogMode) {
        CustomServiceDialogMode.OFFER -> if (pendingItem != null) {
            CustomServiceOfferDialog(
                item = pendingItem,
                form = uiState.offerForm,
                isSubmitting = uiState.isSubmitting,
                onDescriptionChange = onOfferDescriptionChange,
                onStartsAtChange = onOfferStartsAtChange,
                onPriceChange = onOfferPriceChange,
                onExpiresAtChange = onOfferExpiresAtChange,
                onCapacityConfirmedChange = onCapacityConfirmedChange,
                onConfirm = onConfirmOffer,
                onDismiss = onDismissDialog,
            )
        }
        CustomServiceDialogMode.DECLINE -> if (pendingItem != null) {
            CustomServiceDeclineDialog(
                item = pendingItem,
                reason = uiState.declineReason,
                isSubmitting = uiState.isSubmitting,
                onReasonChange = onDeclineReasonChange,
                onConfirm = onConfirmDecline,
                onDismiss = onDismissDialog,
            )
        }
        null -> Unit
    }
}

@Composable
private fun CustomServiceSummaryRow(uiState: StaffCustomServicesUiState) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SummaryStatCard("Chờ xử lý", uiState.pendingReviewCount, Modifier.weight(1f))
        SummaryStatCard("Đã báo giá", uiState.offeredCount, Modifier.weight(1f))
        SummaryStatCard("Đã nhận", uiState.acceptedCount, Modifier.weight(1f))
        SummaryStatCard("Đã đóng", uiState.closedCount, Modifier.weight(1f))
    }
}

@Composable
private fun SummaryStatCard(label: String, count: Int, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        tonalElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(count.toString(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun CustomServiceFilterRow(
    selectedFilter: CustomServiceStatus?,
    onFilterSelected: (CustomServiceStatus?) -> Unit,
) {
    val filters: List<Pair<CustomServiceStatus?, String>> = listOf(
        null to "Tất cả",
        CustomServiceStatus.PENDING_REVIEW to "Chờ duyệt",
        CustomServiceStatus.OFFERED to "Đã báo giá",
        CustomServiceStatus.ACCEPTED to "Đã chấp nhận",
        CustomServiceStatus.DECLINED to "Từ chối",
        CustomServiceStatus.EXPIRED to "Hết hạn",
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        filters.forEach { (status, label) ->
            FilterChip(
                selected = selectedFilter == status,
                onClick = { onFilterSelected(status) },
                label = { Text(label) },
            )
        }
    }
}

@Composable
private fun CustomServiceCard(
    item: StaffCustomServiceItem,
    onOfferClick: () -> Unit,
    onDeclineClick: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = listOfNotNull(item.guestName, item.roomNumber?.let { "Phòng $it" })
                        .joinToString(" • ")
                        .ifEmpty { "Booking ${item.bookingId.take(8)}" },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = item.status.toVietnameseLabel(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            Text(item.description, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = "Thời gian mong muốn: ${item.preferredAt} • ${item.participants} khách",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            item.offer?.let { offer ->
                Surface(
                    shape = MaterialTheme.shapes.small,
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "Phương án: ${formatVnd(offer.priceVnd)}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(offer.description, style = MaterialTheme.typography.bodySmall)
                        Text(
                            text = "Bắt đầu: ${offer.startsAt} • Hạn phản hồi: ${offer.expiresAt}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            item.declineReason?.let { reason ->
                Text(
                    text = "Lý do từ chối: $reason",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            if (item.status == CustomServiceStatus.PENDING_REVIEW || item.status == CustomServiceStatus.OFFERED) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (item.status == CustomServiceStatus.PENDING_REVIEW) {
                        Button(onClick = onOfferClick, modifier = Modifier.weight(1f)) {
                            Text("Gửi phương án")
                        }
                    }
                    OutlinedButton(onClick = onDeclineClick, modifier = Modifier.weight(1f)) {
                        Text("Từ chối")
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomServiceOfferDialog(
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
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                OutlinedTextField(
                    value = form.startsAt,
                    onValueChange = onStartsAtChange,
                    label = { Text("Giờ thực hiện (ISO 8601)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isSubmitting,
                )
                OutlinedTextField(
                    value = form.expiresAt,
                    onValueChange = onExpiresAtChange,
                    label = { Text("Hạn phản hồi (ISO 8601)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isSubmitting,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Checkbox(
                        checked = form.capacityConfirmed,
                        onCheckedChange = onCapacityConfirmedChange,
                        enabled = !isSubmitting,
                    )
                    Text(
                        text = "Đã xác nhận năng lực & nguồn lực phục vụ",
                        style = MaterialTheme.typography.bodySmall,
                    )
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
private fun CustomServiceDeclineDialog(
    item: StaffCustomServiceItem,
    reason: String,
    isSubmitting: Boolean,
    onReasonChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        title = { Text("Từ chối yêu cầu dịch vụ riêng") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(item.description, style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(
                    value = reason,
                    onValueChange = onReasonChange,
                    label = { Text("Lý do từ chối (bắt buộc)") },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isSubmitting,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = !isSubmitting && reason.trim().isNotEmpty(),
            ) {
                Text(if (isSubmitting) "Đang xử lý..." else "Xác nhận từ chối")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSubmitting) {
                Text("Hủy")
            }
        },
    )
}

private fun CustomServiceStatus.toVietnameseLabel(): String = when (this) {
    CustomServiceStatus.PENDING_REVIEW -> "Chờ duyệt"
    CustomServiceStatus.OFFERED -> "Đã báo giá"
    CustomServiceStatus.ACCEPTED -> "Đã chấp nhận"
    CustomServiceStatus.DECLINED -> "Từ chối"
    CustomServiceStatus.EXPIRED -> "Hết hạn"
}

private fun formatVnd(amount: Long): String {
    val formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN"))
    return "${formatter.format(amount)} đ"
}
