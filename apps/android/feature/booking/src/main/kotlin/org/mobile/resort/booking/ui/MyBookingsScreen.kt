package org.mobile.resort.booking.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import org.mobile.resort.booking.data.fake.FakeBookingRepository
import org.mobile.resort.booking.model.BookingSummary
import org.mobile.resort.core.model.BookingStatus
import org.mobile.resort.core.ui.Content
import org.mobile.resort.core.ui.Empty
import org.mobile.resort.core.ui.EmptyView
import org.mobile.resort.core.ui.Error
import org.mobile.resort.core.ui.ErrorView
import org.mobile.resort.core.ui.Loading
import org.mobile.resort.core.ui.LoadingView
import org.mobile.resort.core.ui.PrimaryActionButton
import org.mobile.resort.core.util.formatVnd

@Composable
fun MyBookingsScreen(
    state: MyBookingsUiState,
    onRetry: () -> Unit,
    onSearchRooms: () -> Unit,
    onOpenBooking: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        state.refreshError?.let { message ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Đang xem dữ liệu đã lưu. $message",
                    Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                )
                TextButton(onClick = onRetry) { Text("Thử lại") }
            }
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            when (val bookings = state.bookings) {
                Loading -> LoadingView()
                Empty -> EmptyView("Bạn chưa đặt phòng nào")
                is Error -> ErrorView(bookings, onRetry = onRetry)
                is Content ->
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(bookings.data, key = { it.id }) { BookingCard(it, onClick = { onOpenBooking(it.id) }) }
                    }
            }
        }
        PrimaryActionButton("Tìm phòng mới", onSearchRooms)
    }
}

@Composable
private fun BookingCard(booking: BookingSummary, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val nights = ChronoUnit.DAYS.between(booking.checkIn, booking.checkOut)
    Card(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(booking.code, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                StatusLabel(booking.status)
            }
            Text(
                "${formatDate(booking.checkIn)} – ${formatDate(booking.checkOut)} · $nights đêm · ${booking.guests} khách",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                formatVnd(booking.totalAmountVnd),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
internal fun StatusLabel(status: BookingStatus) {
    val (text, color) =
        when (status) {
            BookingStatus.CONFIRMED -> "Đã xác nhận" to MaterialTheme.colorScheme.primary
            BookingStatus.CHECKED_IN -> "Đang lưu trú" to MaterialTheme.colorScheme.tertiary
            BookingStatus.CHECKED_OUT -> "Đã trả phòng" to MaterialTheme.colorScheme.onSurfaceVariant
            BookingStatus.CANCELLED -> "Đã hủy" to MaterialTheme.colorScheme.error
        }
    Surface(shape = MaterialTheme.shapes.small, color = color.copy(alpha = 0.12f), contentColor = color) {
        Text(text, Modifier.padding(horizontal = 8.dp, vertical = 4.dp), style = MaterialTheme.typography.labelMedium)
    }
}

private val previewBookings =
    listOf(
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
        ),
        BookingSummary(
            id = "88888888-8888-4888-8888-888888888888",
            code = "BK-0001",
            guestId = "11111111-1111-4111-8111-111111111111",
            roomId = "55555555-5555-4555-8555-555555555555",
            checkIn = LocalDate.of(2026, 10, 27),
            checkOut = LocalDate.of(2026, 10, 30),
            guests = 2,
            status = BookingStatus.CHECKED_IN,
            nightlyPriceSnapshotVnd = 900_000,
            totalAmountVnd = 2_700_000,
        ),
    )

@Preview(showBackground = true)
@Composable
private fun MyBookingsDemoPreview() {
    MaterialTheme {
        Surface {
            MyBookingsRoute(
                viewModel { MyBookingsViewModel(FakeBookingRepository()) },
                onSearchRooms = {},
                onOpenBooking = {},
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MyBookingsContentPreview() {
    MaterialTheme {
        Surface { MyBookingsScreen(MyBookingsUiState(Content(previewBookings)), {}, {}, {}) }
    }
}

@Preview(showBackground = true)
@Composable
private fun MyBookingsEmptyPreview() {
    MaterialTheme {
        Surface { MyBookingsScreen(MyBookingsUiState(Empty), {}, {}, {}) }
    }
}

@Preview(showBackground = true)
@Composable
private fun MyBookingsOfflinePreview() {
    MaterialTheme {
        Surface {
            MyBookingsScreen(
                MyBookingsUiState(Content(previewBookings), refreshError = "Không kết nối được máy chủ"),
                {},
                {},
                {},
            )
        }
    }
}
