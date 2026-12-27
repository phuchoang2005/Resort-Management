package org.mobile.resort.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

internal class StaffDestination(
    val title: String,
    val description: String,
    val count: Int?,
    val icon: Int,
    val onClick: () -> Unit,
)

@Composable
internal fun StaffStat(label: String, count: Int, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
        Column(Modifier.padding(16.dp)) {
            Text("$count", style = MaterialTheme.typography.headlineMedium)
            Text(label, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
internal fun StaffDestinationCard(destination: StaffDestination, failed: Boolean, onRetry: () -> Unit) {
    Card(onClick = destination.onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Icon(painterResource(destination.icon), contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Column(Modifier.weight(1f)) {
                Text(destination.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    if (failed) "Chưa tải được dữ liệu" else destination.description,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            if (failed) TextButton(onClick = onRetry) { Text("Tải lại") }
            else destination.count?.let { Text("$it", style = MaterialTheme.typography.titleLarge) }
        }
    }
}
