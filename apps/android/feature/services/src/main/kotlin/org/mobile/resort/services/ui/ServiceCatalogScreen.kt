package org.mobile.resort.services.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import java.time.LocalDate
import org.mobile.resort.services.data.ServiceCategory
import org.mobile.resort.services.data.ServiceDemoData

@Composable
fun ServiceCatalogScreen(
    state: ServiceCatalogUiState,
    onRetry: () -> Unit,
    onServiceSelected: (String) -> Unit = {},
    onDateSelected: (LocalDate) -> Unit = {},
    onSlotSelected: (String) -> Unit = {},
    onRetrySlots: () -> Unit = {},
    onCreateBooking: (String) -> Unit = {},
    onOpenHistory: () -> Unit = {},
    onCategorySelected: (ServiceCategory?) -> Unit = {},
    onParticipantsChanged: (Int) -> Unit = {},
    onInstructionsChanged: (String) -> Unit = {},
    onOpenCustom: () -> Unit = {},
) {
    ServiceCatalogScreenContent(
        state,
        onRetry,
        onServiceSelected,
        onDateSelected,
        onSlotSelected,
        onRetrySlots,
        onCreateBooking,
        onOpenHistory,
        onCategorySelected,
        onParticipantsChanged,
        onInstructionsChanged,
        onOpenCustom,
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ServiceCatalogScreenPreview() {
    MaterialTheme {
        ServiceCatalogScreen(
            ServiceCatalogUiState(services = ServiceDemoData.services.filter { it.active }),
            {},
        )
    }
}
