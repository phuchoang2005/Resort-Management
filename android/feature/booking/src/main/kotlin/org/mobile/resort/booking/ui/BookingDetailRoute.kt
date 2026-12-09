package org.mobile.resort.booking.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun BookingDetailRoute(
    viewModel: BookingDetailViewModel,
    onOpenInvoice: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    BookingDetailScreen(
        state = state,
        onRetry = viewModel::load,
        onCancelClick = viewModel::onCancelClick,
        onCancelConfirm = viewModel::cancel,
        onCancelDismissed = viewModel::onCancelDismissed,
        onOpenInvoice = onOpenInvoice,
        modifier = modifier,
    )
}
