package org.mobile.resort.staff

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mobile.resort.core.model.CustomServiceStatus
import org.mobile.resort.staff.ui.CustomServiceOfferForm
import org.mobile.resort.staff.ui.StaffCustomServicesUiState
import org.mobile.resort.staff.ui.model.dummyStaffCustomServicesList

class StaffCustomServicesUiStateTest {

    @Test
    fun countsAndFilterMatchStatuses() {
        val state = StaffCustomServicesUiState(
            items = dummyStaffCustomServicesList,
            selectedFilter = CustomServiceStatus.PENDING_REVIEW,
        )
        assertEquals(1, state.pendingReviewCount)
        assertEquals(1, state.offeredCount)
        assertEquals(1, state.acceptedCount)
        assertEquals(0, state.closedCount)
        assertEquals(1, state.filteredItems.size)
        assertEquals("csr-001", state.filteredItems.single().id)
    }

    @Test
    fun offerFormRequiresCapacityConfirmationAndValidFields() {
        val unconfirmed = CustomServiceOfferForm(
            description = "BBQ bãi biển",
            startsAt = "2026-10-20T18:30:00+07:00",
            priceVndText = "1500000",
            expiresAt = "2026-10-20T12:00:00+07:00",
            capacityConfirmed = false,
        )
        assertFalse(unconfirmed.isValid)
        assertNotNull(unconfirmed.validationError)

        val valid = unconfirmed.copy(capacityConfirmed = true)
        assertTrue(valid.isValid)
        assertNull(valid.validationError)
        assertEquals(1500000L, valid.parsedPriceVnd)
    }
}
