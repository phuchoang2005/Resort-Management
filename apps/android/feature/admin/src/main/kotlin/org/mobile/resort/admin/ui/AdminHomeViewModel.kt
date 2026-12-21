package org.mobile.resort.admin.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class AdminHomeViewModel : ViewModel() {
    var uiState by mutableStateOf(AdminHomeUiState())
        private set
}
