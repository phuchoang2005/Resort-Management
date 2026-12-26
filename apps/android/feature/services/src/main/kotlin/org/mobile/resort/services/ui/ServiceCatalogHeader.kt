package org.mobile.resort.services.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

@Composable
fun ServiceCatalogHeader(onOpenHistory: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("DỊCH VỤ RESORT", style = MaterialTheme.typography.titleLarge)
        Text("Khám phá dịch vụ")
        TextButton(onClick = onOpenHistory) { Text("Lượt dịch vụ đã đặt") }
    }
}
