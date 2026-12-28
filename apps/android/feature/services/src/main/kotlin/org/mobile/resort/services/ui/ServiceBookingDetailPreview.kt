package org.mobile.resort.services.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import java.time.LocalDate
import java.time.ZoneId
import org.mobile.resort.core.model.ServiceBookingStatus
import org.mobile.resort.services.data.ServiceBookingDemoModel
import org.mobile.resort.services.data.ServiceDemoData
import org.mobile.resort.services.data.ServiceSlotDemoData

@Preview(name = "F4 - Lịch sử đặt dịch vụ", showBackground = true, showSystemUi = true)
@Composable
fun ServiceBookingDetailPreview() {
    val service = ServiceDemoData.services.first()
    val slot = ServiceSlotDemoData.slots.first { it.serviceId == service.id }
    val sample =
        listOf(
            ServiceBookingDemoModel(
                "preview-1",
                "room-1",
                service.id,
                service.name,
                slot.id,
                slot.startsAt,
                ServiceBookingStatus.BOOKED,
                service.priceVnd,
            ),
            ServiceBookingDemoModel(
                "preview-2",
                "room-1",
                service.id,
                service.name,
                "past-slot",
                LocalDate.now(ZoneId.of("Asia/Ho_Chi_Minh"))
                    .minusDays(1)
                    .atStartOfDay(ZoneId.of("Asia/Ho_Chi_Minh"))
                    .toOffsetDateTime()
                    .toString(),
                ServiceBookingStatus.DONE,
                service.priceVnd,
            ),
            ServiceBookingDemoModel(
                "preview-3",
                "room-1",
                service.id,
                service.name,
                "cancelled-slot",
                slot.startsAt,
                ServiceBookingStatus.CANCELLED,
                service.priceVnd,
            ),
        )
    MaterialTheme {
        ServiceBookingDetailScreen(
            ServiceBookingDetailUiState(bookings = sample, isGuestCheckedIn = true),
            {},
            {},
            {},
        )
    }
}
