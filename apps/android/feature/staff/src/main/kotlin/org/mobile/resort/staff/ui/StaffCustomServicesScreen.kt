package org.mobile.resort.staff.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.mobile.resort.core.model.CustomServiceStatus
import org.mobile.resort.staff.ui.components.StaffFeedbackBanner
import org.mobile.resort.staff.ui.components.StaffTopAppBar
import org.mobile.resort.staff.ui.model.StaffCustomServiceItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StaffCustomServicesScreen(
    uiState: StaffCustomServicesUiState,
    onFilterSelected: (CustomServiceStatus?) -> Unit,
    onOpenOffer: (StaffCustomServiceItem) -> Unit,
    onOpenDecline: (StaffCustomServiceItem) -> Unit,
    onOfferDescriptionChange: (String) -> Unit,
    onOfferStartsAtChange: (String) -> Unit,
    onOfferPriceChange: (String) -> Unit,
    onOfferExpiresAtChange: (String) -> Unit,
    onCapacityConfirmedChange: (Boolean) -> Unit,
    onDeclineReasonChange: (String) -> Unit,
    onConfirmOffer: () -> Unit,
    onConfirmDecline: () -> Unit,
    onDismissDialog: () -> Unit,
    onRetry: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        topBar = {
            StaffTopAppBar("Dịch vụ riêng", onBack, "${uiState.items.size} yêu cầu")
        },
        modifier = modifier,
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (uiState.errorMessage != null || uiState.successMessage != null) {
                        item {
                            StaffFeedbackBanner(uiState.errorMessage, uiState.successMessage, onRetry)
                        }
                    }

                    item {
                        CustomServiceSummaryRow(uiState)
                    }

                    item {
                        CustomServiceFilterRow(
                            selectedFilter = uiState.selectedFilter,
                            onFilterSelected = onFilterSelected,
                        )
                    }

                    if (uiState.filteredItems.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 32.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "Chưa có yêu cầu dịch vụ riêng nào",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    } else {
                        items(items = uiState.filteredItems, key = { it.id }) { item ->
                            CustomServiceCard(
                                item = item,
                                onOfferClick = { onOpenOffer(item) },
                                onDeclineClick = { onOpenDecline(item) },
                            )
                        }
                    }
                }
            }
        }
    }

    val pendingItem = uiState.pendingItem
    when (uiState.dialogMode) {
        CustomServiceDialogMode.OFFER -> if (pendingItem != null) {
            CustomServiceOfferDialog(
                item = pendingItem,
                form = uiState.offerForm,
                isSubmitting = uiState.isSubmitting,
                onDescriptionChange = onOfferDescriptionChange,
                onStartsAtChange = onOfferStartsAtChange,
                onPriceChange = onOfferPriceChange,
                onExpiresAtChange = onOfferExpiresAtChange,
                onCapacityConfirmedChange = onCapacityConfirmedChange,
                onConfirm = onConfirmOffer,
                onDismiss = onDismissDialog,
            )
        }
        CustomServiceDialogMode.DECLINE -> if (pendingItem != null) {
            CustomServiceDeclineDialog(
                item = pendingItem,
                reason = uiState.declineReason,
                isSubmitting = uiState.isSubmitting,
                onReasonChange = onDeclineReasonChange,
                onConfirm = onConfirmDecline,
                onDismiss = onDismissDialog,
            )
        }
        null -> Unit
    }
}
