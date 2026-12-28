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

    init {
        load()
    }

    fun load() = reload(null)

    private fun reload(warning: String?) {
        uiState = uiState.copy(isLoading = true)
        viewModelScope.launch {
            runCatching { loader() to options() }
                .onSuccess {
                    uiState =
                        uiState.copy(isLoading = false, items = it.first, options = it.second, errorMessage = warning)
                }
                .onFailure { uiState = uiState.copy(isLoading = false, errorMessage = ApiErrorMapper.display(it)) }
        }
    }

    protected fun <R> save(uploadPhoto: (suspend (R) -> Unit)? = null, action: suspend () -> R) {
        if (uiState.saving) return
        uiState = uiState.copy(saving = true, errorMessage = null)
        viewModelScope.launch {
            runCatching { action() }
                .onSuccess { saved ->
                    // The record exists now, so a failed photo must not keep the form open and create it twice.
                    val photoError = uploadPhoto?.let { upload -> runCatching { upload(saved) }.exceptionOrNull() }
                    uiState = uiState.copy(saving = false, saveVersion = uiState.saveVersion + 1)
                    reload(photoError?.let { "Đã lưu nhưng chưa tải được ảnh: ${ApiErrorMapper.display(it)}" })
                }
                .onFailure { uiState = uiState.copy(saving = false, errorMessage = ApiErrorMapper.display(it)) }
        }
    }
}
