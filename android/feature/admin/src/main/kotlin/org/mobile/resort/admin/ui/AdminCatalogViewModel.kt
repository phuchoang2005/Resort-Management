package org.mobile.resort.admin.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import org.mobile.resort.core.network.ApiErrorMapper

data class AdminListUiState<T>(
    val isLoading: Boolean = true,
    val items: List<T> = emptyList(),
    val errorMessage: String? = null,
    val saveVersion: Int = 0,
)

abstract class AdminCatalogViewModel<T>(private val loader: suspend () -> List<T>) : ViewModel() {
    var uiState by mutableStateOf(AdminListUiState<T>())
        private set

    init { load() }

    fun load() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true)
            runCatching { loader() }
                .onSuccess { uiState = uiState.copy(isLoading = false, items = it, errorMessage = null) }
                .onFailure { uiState = uiState.copy(isLoading = false, errorMessage = ApiErrorMapper.display(it)) }
        }
    }

    protected fun save(action: suspend () -> Unit) {
        viewModelScope.launch {
            runCatching { action() }
                .onSuccess { uiState = uiState.copy(saveVersion = uiState.saveVersion + 1, errorMessage = null); load() }
                .onFailure { uiState = uiState.copy(errorMessage = ApiErrorMapper.display(it)) }
        }
    }
}
