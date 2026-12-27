package org.mobile.resort.services.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
internal fun CustomServiceRequestsUnavailableScreen(message: String, onBack: () -> Unit) {
    Column(Modifier.padding(20.dp)) {
        Text(message)
        TextButton(onClick = onBack) { Text("Quay lại") }
    }
}
