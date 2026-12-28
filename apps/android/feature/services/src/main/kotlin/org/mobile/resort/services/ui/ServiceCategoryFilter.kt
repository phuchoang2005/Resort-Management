package org.mobile.resort.services.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.mobile.resort.services.data.ServiceCategory

@Composable
fun ServiceCategoryFilter(
    selected: ServiceCategory?,
    onSelected: (ServiceCategory?) -> Unit,
) {
    Row(
        Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilterChip(
            selected == null,
            { onSelected(null) },
            label = { Text("Tất cả") },
        )

        FilterChip(
            selected == ServiceCategory.STANDARD,
            { onSelected(ServiceCategory.STANDARD) },
            label = { Text("Thông thường") },
        )

        FilterChip(
            selected == ServiceCategory.EXPERIENCE,
            { onSelected(ServiceCategory.EXPERIENCE) },
            label = { Text("Trải nghiệm") },
        )
    }
}
