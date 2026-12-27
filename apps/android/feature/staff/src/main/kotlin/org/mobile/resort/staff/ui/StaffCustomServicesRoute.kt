package org.mobile.resort.staff.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/** Route kết nối [StaffCustomServicesViewModel] với [StaffCustomServicesScreen] (PB-27). */
@Composable
fun StaffCustomServicesRoute(
    viewModel: StaffCustomServicesViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    StaffCustomServicesScreen(
        uiState = uiState,
        onFilterSelected = viewModel::selectFilter,
        onOpenOffer = viewModel::openOfferDialog,
        onOpenDecline = viewModel::openDeclineDialog,
        onOfferDescriptionChange = viewModel::updateOfferDescription,
        onOfferStartsAtChange = viewModel::updateOfferStartsAt,
        onOfferPriceChange = viewModel::updateOfferPrice,
        onOfferExpiresAtChange = viewModel::updateOfferExpiresAt,
        onCapacityConfirmedChange = viewModel::updateCapacityConfirmed,
        onDeclineReasonChange = viewModel::updateDeclineReason,
        onConfirmOffer = viewModel::confirmOffer,
        onConfirmDecline = viewModel::confirmDecline,
        onDismissDialog = viewModel::dismissDialog,
        onRetry = viewModel::loadRequests,
        onBack = onBack,
        modifier = modifier,
    )
}
