package org.mobile.resort.services.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import java.time.LocalDate
import java.time.ZoneId
import org.mobile.resort.services.data.ServiceDemoData
import org.mobile.resort.services.data.ServiceSlotDemoData

@Preview(name = "F3 - Xác nhận đặt dịch vụ", showBackground = true, showSystemUi = true)
@Composable
fun ServiceCatalogBookingPreview() {
    val service = ServiceDemoData.services.first { it.active }
    val date = LocalDate.now(ZoneId.of("Asia/Ho_Chi_Minh")).plusDays(1)
    val slot = ServiceSlotDemoData.slots.first { it.serviceId == service.id && it.remaining > 0 }
    MaterialTheme {
        ServiceCatalogScreen(
            ServiceCatalogUiState(
                services = ServiceDemoData.services.filter { it.active },
                selectedServiceId = service.id,
                selectedDate = date,
                slots = listOf(slot),
                selectedSlotId = slot.id,
                selectedBookingId = org.mobile.resort.services.data.ServiceGuestDemoContext.SAMPLE_BOOKING_ID,
                isGuestCheckedIn = true,
                bookingGuests = 4,
            ),
            {},
            onServiceSelected = {},
            onDateSelected = {},
            onSlotSelected = {},
        )
    }
}
