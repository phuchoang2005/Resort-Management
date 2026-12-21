package org.mobile.resort.core.ui

data class Error(val message: String, val canRetry: Boolean = true) : UiState<Nothing>
