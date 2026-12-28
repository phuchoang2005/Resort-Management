package org.mobile.resort.staff.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.mobile.resort.core.model.CustomServiceStatus
import org.mobile.resort.core.util.formatVnd
import org.mobile.resort.staff.ui.model.StaffCustomServiceItem

@Composable
internal fun CustomServiceCard(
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
                    text =
                        listOfNotNull(item.guestName, item.roomNumber?.let { "Phòng $it" })
                            .joinToString(" • ")
                            .ifEmpty { "Đặt phòng ${item.bookingId.take(8)}" },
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
                text = "Thời gian mong muốn: ${formatVietnamTime(item.preferredAt)} • ${item.participants} khách",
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
                            text =
                                "Bắt đầu: ${formatVietnamTime(offer.startsAt)}\n" +
                                    "Hạn phản hồi: ${formatVietnamTime(offer.expiresAt)}",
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

private fun CustomServiceStatus.toVietnameseLabel(): String =
    when (this) {
        CustomServiceStatus.PENDING_REVIEW -> "Chờ duyệt"
        CustomServiceStatus.OFFERED -> "Đã báo giá"
        CustomServiceStatus.ACCEPTED -> "Đã chấp nhận"
        CustomServiceStatus.DECLINED -> "Từ chối"
        CustomServiceStatus.EXPIRED -> "Hết hạn"
    }
