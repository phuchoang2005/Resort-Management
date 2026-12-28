package org.mobile.resort.services.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import java.time.LocalDate
import java.time.ZoneId
import org.mobile.resort.services.data.ServiceDemoData
import org.mobile.resort.services.data.ServiceSlotDemoData

@Preview(name = "F2 - Xem và chọn khung giờ", showBackground = true, showSystemUi = true)
@Composable
fun ServiceCatalogF2Preview() {
    val zone = ZoneId.of("Asia/Ho_Chi_Minh")
    val services = ServiceDemoData.services.filter { it.active }

    // Lấy dịch vụ đầu tiên (Spa) làm mặc định đang chọn
    val selectedService = services.firstOrNull()
    val selectedDate = LocalDate.now(zone).plusDays(1)

    // Lọc các slot tương ứng với dịch vụ và ngày mẫu
    val sampleSlots =
        if (selectedService != null) {
            ServiceSlotDemoData.slots.filter { it.serviceId == selectedService.id }
        } else {
            emptyList()
        }

    val state =
        ServiceCatalogUiState(
            services = services,
            isLoading = false,
            selectedServiceId = selectedService?.id,
            selectedDate = selectedDate,
            slots = sampleSlots,
            selectedSlotId = sampleSlots.firstOrNull { it.remaining > 0 }?.id,
            isLoadingSlots = false,
        )

    MaterialTheme {
        ServiceCatalogScreen(
            state = state,
            onRetry = {},
            onServiceSelected = {},
            onDateSelected = {},
            onSlotSelected = {},
            onRetrySlots = {},
        )
    }
}
