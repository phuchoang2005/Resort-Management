package org.mobile.resort.admin.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

private val LocalSaving = compositionLocalOf { false }
private val LocalAdminError = compositionLocalOf<String?> { null }

@Composable
internal fun <T> AdminCatalogScreen(
    title: String,
    uiState: AdminListUiState<T>,
    onRefresh: () -> Unit,
    itemKey: (T) -> String,
    itemSummary: (T) -> String,
    editor: @Composable (T?, () -> Unit) -> Unit,
) {
    var editing by remember {
        mutableStateOf(false)
    }
    var selected by remember {
        mutableStateOf<T?>(null)
    }
    LaunchedEffect(uiState.saveVersion) {
        if (uiState.saveVersion > 0) editing = false
    }
    if (editing) CompositionLocalProvider(LocalSaving provides uiState.saving, LocalAdminError provides uiState.errorMessage) {
        editor(selected) { editing = false }
    }

    when {
        uiState.isLoading -> Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator()
        }
        else -> LazyColumn(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text(title, style = MaterialTheme.typography.headlineSmall)
                Button(onClick = { selected = null; editing = true }, modifier = Modifier.padding(top = 8.dp)) { Text("Thêm mới") }
                uiState.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp)) }
            }
            if (uiState.items.isEmpty()) {
                item {
                    Text("Chưa có dữ liệu.")
                }
            }
            items(uiState.items, key = itemKey) { item ->
                Card(Modifier.fillMaxWidth().clickable {
                    selected = item; editing = true
                }) {
                    Text(itemSummary(item), modifier = Modifier.padding(16.dp))
                }
            }
            item {
                OutlinedButton(onClick = onRefresh, modifier = Modifier.fillMaxWidth()) {
                    Text("Tải lại")
                }
            }
        }
    }
}

@Composable
internal fun EditorDialog(title: String, onDismiss: () -> Unit, onSave: () -> Unit, content: @Composable () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(title)
        },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                content()
                LocalAdminError.current?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            Button(onClick = onSave, enabled = !LocalSaving.current) {
                Text("Lưu")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Hủy")
            }
        },
    )
}

@Composable
internal fun AdminSelect(label: String, value: String, options: List<AdminOption>, onChange: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }, enabled = options.isNotEmpty()) {
            Text("$label: ${options.find { it.id == value }?.name ?: value.ifEmpty { "Chọn" }}")
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(text = { Text(option.name) }, onClick = {
                    onChange(option.id)
                    expanded = false
                })
            }
        }
    }
}
