package org.mobile.resort.booking.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun InvoiceRoute(viewModel: InvoiceViewModel, modifier: Modifier = Modifier) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    InvoiceScreen(state = state, onRetry = viewModel::load, modifier = modifier)
}
