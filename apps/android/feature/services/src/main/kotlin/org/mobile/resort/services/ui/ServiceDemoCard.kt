package org.mobile.resort.services.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.text.NumberFormat
import java.util.Locale
import org.mobile.resort.core.R
import org.mobile.resort.core.ui.CatalogPhoto
import org.mobile.resort.services.data.ServiceDemoModel

@Composable
fun ServiceDemoCard(service: ServiceDemoModel, onClick: () -> Unit = {}) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        CatalogPhoto(service.photo, R.drawable.resort_hero, Modifier.fillMaxWidth().height(140.dp))
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(service.name, style = MaterialTheme.typography.titleLarge)
            Text(service.description, style = MaterialTheme.typography.bodyMedium)
            Text(
                if (service.category == org.mobile.resort.services.data.ServiceCategory.EXPERIENCE)
                    "Trải nghiệm · Tối đa ${service.maxParticipants} người"
                else "Dịch vụ · Tối đa ${service.maxParticipants} người",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary,
            )
            if (service.meetingPlaceId != null) Text("Có điểm hẹn", style = MaterialTheme.typography.labelSmall)
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    formatVnd(service.priceVnd),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text("Xem khung giờ", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

private fun formatVnd(value: Long): String = "${NumberFormat.getNumberInstance(Locale("vi", "VN")).format(value)} ₫"
