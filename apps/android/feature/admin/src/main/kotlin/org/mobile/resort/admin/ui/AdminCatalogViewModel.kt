package org.mobile.resort.admin.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import org.mobile.resort.core.network.ApiErrorMapper

data class AdminOption(val id: String, val name: String)

data class AdminListUiState<T>(
    val options: List<AdminOption> = emptyList(),
    val saving: Boolean = false,
    val isLoading: Boolean = true,
    val items: List<T> = emptyList(),
    val errorMessage: String? = null,
    val saveVersion: Int = 0,
)

abstract class AdminCatalogViewModel<T>(
    private val loader: suspend () -> List<T>,
    private val options: suspend () -> List<AdminOption> = { emptyList() },
) : ViewModel() {
    var uiState by mutableStateOf(AdminListUiState<T>())
        private set

    init { load() }

    fun load() {
        uiState = uiState.copy(isLoading = true)
        viewModelScope.launch {
            runCatching { loader() to options() }
                .onSuccess { uiState = uiState.copy(isLoading = false, items = it.first, options = it.second, errorMessage = null) }
                .onFailure { uiState = uiState.copy(isLoading = false, errorMessage = ApiErrorMapper.display(it)) }
        }
    }

    protected fun save(action: suspend () -> Unit) {
        if (uiState.saving) return
        uiState = uiState.copy(saving = true, errorMessage = null)
        viewModelScope.launch {
            runCatching { action() }
                .onSuccess { uiState = uiState.copy(saving = false, saveVersion = uiState.saveVersion + 1, errorMessage = null); load() }
                .onFailure { uiState = uiState.copy(saving = false, errorMessage = ApiErrorMapper.display(it)) }
        }
    }
}
