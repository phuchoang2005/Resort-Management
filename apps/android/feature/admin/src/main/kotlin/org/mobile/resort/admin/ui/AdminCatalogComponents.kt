package org.mobile.resort.admin.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import org.mobile.resort.admin.R

internal val numberKeyboard = KeyboardOptions(keyboardType = KeyboardType.Number)
private val LocalSaving = compositionLocalOf { false }
private val LocalAdminError = compositionLocalOf<String?> { null }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun <T> AdminCatalogScreen(
    uiState: AdminListUiState<T>,
    onRefresh: () -> Unit,
    itemKey: (T) -> String,
    itemRow: (T) -> AdminRow,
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
    if (editing)
        CompositionLocalProvider(LocalSaving provides uiState.saving, LocalAdminError provides uiState.errorMessage) {
            editor(selected) { editing = false }
        }

    PullToRefreshBox(isRefreshing = uiState.isLoading, onRefresh = onRefresh, modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            uiState.errorMessage?.let { message ->
                item {
                    Text(message, color = MaterialTheme.colorScheme.error)
                    OutlinedButton(onClick = onRefresh) { Text("Tải lại") }
                }
            }
            if (uiState.items.isEmpty() && !uiState.isLoading && uiState.errorMessage == null) {
                item { Text("Chưa có dữ liệu.") }
            }
            items(uiState.items, key = itemKey) { item ->
                AdminItemCard(itemRow(item)) {
                    selected = item
                    editing = true
                }
            }
        }
        ExtendedFloatingActionButton(
            onClick = {
                selected = null
                editing = true
            },
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
            containerColor = MaterialTheme.colorScheme.tertiary,
            contentColor = MaterialTheme.colorScheme.onTertiary,
            icon = { Icon(painterResource(R.drawable.ic_add), contentDescription = "Thêm mới") },
            text = { Text("Thêm mới") },
        )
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
internal fun ActiveSwitch(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().toggleable(checked, role = Role.Switch, onValueChange = onChange),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = null)
    }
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
                DropdownMenuItem(
                    text = { Text(option.name) },
                    onClick = {
                        onChange(option.id)
                        expanded = false
                    },
                )
            }
        }
    }
}
