package org.mobile.resort.staff.ui

import org.mobile.resort.staff.ui.model.StaffCheckOutItem

data class CheckOutUiState(
    val isLoading: Boolean = false,
    val checkOutItem: StaffCheckOutItem? = null,
    val keyCardReturned: Boolean = false,
    val roomInspected: Boolean = false,
    val minibarSettled: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null,
) {
    val canConfirmCheckOut: Boolean
        get() =
            !isLoading &&
                checkOutItem != null &&
                checkOutItem.isPaidInFull &&
                checkOutItem.pendingServicesCount == 0 &&
                keyCardReturned &&
                roomInspected &&
                minibarSettled
}
