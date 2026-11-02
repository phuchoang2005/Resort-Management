package org.mobile.resort.services.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.mobile.resort.services.data.ServiceDemoData

@Composable
fun ServiceCatalogScreen(state: ServiceCatalogUiState, onRetry: () -> Unit) {
    LazyColumn(
        Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("DỊCH VỤ RESORT", color = MaterialTheme.colorScheme.primary)
                Text("Khám phá dịch vụ", style = MaterialTheme.typography.headlineMedium)
            }
        }
        when {
            state.isLoading -> item { CircularProgressIndicator() }
            state.error != null -> item {
                Column {
                    Text(state.error, color = MaterialTheme.colorScheme.error)
                    Button(onClick = onRetry) { Text("Thử lại") }
                }
            }
            state.services.isEmpty() -> item { Text("Hiện chưa có dịch vụ.") }
            else -> items(state.services, key = { it.id }) { ServiceDemoCard(it) }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ServiceCatalogScreenPreview() {
    MaterialTheme {
        ServiceCatalogScreen(
            state = ServiceCatalogUiState(
                isLoading = false,
                services = ServiceDemoData.services
            ),
            onRetry = {}
        )
    }
}