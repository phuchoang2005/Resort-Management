package org.mobile.resort.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// Placeholder, change later.
@Composable
fun RoleHome(
    title: String,
    fullName: String,
    onLogout: () -> Unit,
    actions: List<RoleHomeAction> = emptyList(),
) {
    Column(
        Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(title, style = MaterialTheme.typography.headlineMedium)
        Text(fullName)
        actions.forEach { action ->
            Button(onClick = action.onClick) { Text(action.label) }
        }
        Button(onClick = onLogout) { Text("Đăng xuất") }
    }
}

data class RoleHomeAction(val label: String, val onClick: () -> Unit)
