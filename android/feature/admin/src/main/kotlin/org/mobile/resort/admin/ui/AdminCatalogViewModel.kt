package org.mobile.resort.admin.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

data class AdminListUiState<T>(
    val isLoading: Boolean = true,
    val items: List<T> = emptyList(),
    val errorMessage: String? = null,
)

abstract class AdminCatalogViewModel<T>(private val loader: () -> List<T>) : ViewModel() {
    var uiState by mutableStateOf(AdminListUiState<T>())
        private set

    init { load() }

    fun load() {
        runCatching(loader)
            .onSuccess { uiState = AdminListUiState(isLoading = false, items = it) }
            .onFailure { uiState = AdminListUiState(isLoading = false, errorMessage = "Không thể tải dữ liệu. Hãy thử lại.") }
    }

    protected fun save(action: () -> Unit) {
        runCatching(action)
            .onSuccess { load() }
            .onFailure { uiState = uiState.copy(errorMessage = it.message ?: "Không thể lưu thay đổi.") }
    }
}
