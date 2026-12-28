package org.mobile.resort.booking.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import org.mobile.resort.booking.model.BookingSummary
import org.mobile.resort.core.model.BookingStatus
import org.mobile.resort.core.ui.Content
import org.mobile.resort.core.ui.Empty
import org.mobile.resort.core.ui.EmptyView
import org.mobile.resort.core.ui.Error
import org.mobile.resort.core.ui.ErrorView
import org.mobile.resort.core.ui.Loading
import org.mobile.resort.core.ui.LoadingView
import org.mobile.resort.core.util.formatVnd

@Composable
fun BookingDetailScreen(
    state: BookingDetailUiState,
    onRetry: () -> Unit,
    onCancelClick: () -> Unit,
    onCancelConfirm: () -> Unit,
    onCancelDismissed: () -> Unit,
    onOpenInvoice: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.weight(1f).fillMaxWidth()) {
            when (val booking = state.booking) {
                Loading -> LoadingView()
                Empty -> EmptyView("Không tìm thấy đơn đặt phòng")
                is Error -> ErrorView(booking, onRetry = onRetry)
                is Content -> BookingDetailContent(booking.data, onCancelClick, onOpenInvoice)
            }
        }
    }
    val booking = (state.booking as? Content)?.data
    if (state.showCancelConfirm && booking != null) {
        CancelBookingDialog(booking, state.isCancelling, state.cancelError, onCancelConfirm, onCancelDismissed)
    }
}

@Composable
private fun BookingDetailContent(
    booking: BookingSummary,
    onCancelClick: () -> Unit,
    onOpenInvoice: (String) -> Unit,
) {
    val nights = ChronoUnit.DAYS.between(booking.checkIn, booking.checkOut)
    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(booking.code, Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
            StatusLabel(booking.status)
        }
        Card {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DetailRow("Ngày đến", formatDate(booking.checkIn))
                DetailRow("Ngày đi", formatDate(booking.checkOut))
                DetailRow("Số đêm", "$nights")
                DetailRow("Số khách", "${booking.guests}")
                DetailRow("Giá một đêm", formatVnd(booking.nightlyPriceSnapshotVnd))
                HorizontalDivider()
                Row {
                    Text("Tổng tiền", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                    Text(
                        formatVnd(booking.totalAmountVnd),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
        if (booking.status == BookingStatus.CONFIRMED) {
            OutlinedButton(
                onClick = onCancelClick,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Hủy đặt phòng")
            }
        }
        if (booking.status == BookingStatus.CHECKED_IN || booking.status == BookingStatus.CHECKED_OUT) {
            Button(onClick = { onOpenInvoice(booking.id) }, modifier = Modifier.fillMaxWidth()) { Text("Xem hóa đơn") }
        }
    }
}

@Composable
internal fun DetailRow(label: String, value: String) {
    Row {
        Text(label, Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun CancelBookingDialog(
    booking: BookingSummary,
    isCancelling: Boolean,
    error: String?,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Hủy đặt phòng?") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    "Đơn ${booking.code} (${formatDate(booking.checkIn)} – ${formatDate(booking.checkOut)}) sẽ bị hủy."
                )
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm, enabled = !isCancelling) {
                if (isCancelling) CircularProgressIndicator(Modifier.padding(2.dp)) else Text("Hủy đặt phòng")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isCancelling) { Text("Giữ lại") }
        },
    )
}

private val previewBooking =
    BookingSummary(
        id = "b-preview-2",
        code = "BK-0002",
        guestId = "11111111-1111-4111-8111-111111111111",
        roomId = "r-201",
        checkIn = LocalDate.of(2026, 11, 10),
        checkOut = LocalDate.of(2026, 11, 12),
        guests = 2,
        status = BookingStatus.CONFIRMED,
        nightlyPriceSnapshotVnd = 900_000,
        totalAmountVnd = 1_800_000,
    )

@Composable
private fun PreviewDetail(state: BookingDetailUiState) {
    MaterialTheme {
        Surface {
            BookingDetailScreen(
                state,
                onRetry = {},
                onCancelClick = {},
                onCancelConfirm = {},
                onCancelDismissed = {},
                onOpenInvoice = {},
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BookingDetailConfirmedPreview() {
    PreviewDetail(BookingDetailUiState(Content(previewBooking)))
}

@Preview(showBackground = true)
@Composable
private fun BookingDetailCancelConfirmPreview() {
    PreviewDetail(BookingDetailUiState(Content(previewBooking), showCancelConfirm = true))
}

@Preview(showBackground = true)
@Composable
private fun BookingDetailCancelledPreview() {
    PreviewDetail(BookingDetailUiState(Content(previewBooking.copy(status = BookingStatus.CANCELLED))))
}

@Preview(showBackground = true)
@Composable
private fun BookingDetailCheckedInPreview() {
    PreviewDetail(BookingDetailUiState(Content(previewBooking.copy(status = BookingStatus.CHECKED_IN))))
}
