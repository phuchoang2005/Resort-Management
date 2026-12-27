package org.mobile.resort.services.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ServiceCatalogHeader(onOpenHistory: () -> Unit, onOpenCustom: () -> Unit, customEnabled: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("Dịch vụ tại resort", style = MaterialTheme.typography.headlineSmall)
        OutlinedButton(onClick = onOpenHistory, modifier = Modifier.fillMaxWidth()) { Text("Lượt dịch vụ đã đặt") }
        OutlinedButton(onClick = onOpenCustom, enabled = customEnabled, modifier = Modifier.fillMaxWidth()) {
            Text("Yêu cầu riêng")
        }
    }
}
