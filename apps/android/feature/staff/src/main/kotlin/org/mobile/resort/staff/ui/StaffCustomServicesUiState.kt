package org.mobile.resort.staff.ui

import org.mobile.resort.core.model.CustomServiceStatus
import org.mobile.resort.staff.ui.model.StaffCustomServiceItem

/** Loại hộp thoại đang mở trên màn dịch vụ riêng của nhân viên. */
enum class CustomServiceDialogMode { OFFER, DECLINE }

/** Dữ liệu form lập phương án báo giá dịch vụ riêng (S4-05 / PB-27). */
data class CustomServiceOfferForm(
    val description: String = "",
    val startsAt: String = "",
    val priceVndText: String = "",
    val expiresAt: String = "",
    val capacityConfirmed: Boolean = false,
) {
    val parsedPriceVnd: Long?
        get() = priceVndText.trim().takeIf { it.isNotEmpty() }?.toLongOrNull()

    val validationError: String?
        get() = when {
            !capacityConfirmed -> "Cần xác nhận khả năng phục vụ trước khi gửi phương án"
            description.trim().isEmpty() -> "Vui lòng nhập mô tả phương án"
            description.trim().length > 500 -> "Mô tả phương án tối đa 500 ký tự"
            startsAt.trim().isEmpty() -> "Vui lòng nhập giờ thực hiện (ISO 8601)"
            parsedPriceVnd == null || parsedPriceVnd!! < 0L -> "Giá trọn gói VND không hợp lệ"
            expiresAt.trim().isEmpty() -> "Vui lòng nhập hạn phản hồi (ISO 8601)"
            else -> null
        }

    val isValid: Boolean
        get() = validationError == null
}

/** Trạng thái UI của màn hàng đợi dịch vụ riêng (PB-27). */
data class StaffCustomServicesUiState(
    val items: List<StaffCustomServiceItem> = emptyList(),
    val selectedFilter: CustomServiceStatus? = null,
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val pendingItem: StaffCustomServiceItem? = null,
    val dialogMode: CustomServiceDialogMode? = null,
    val offerForm: CustomServiceOfferForm = CustomServiceOfferForm(),
    val declineReason: String = "",
    val errorMessage: String? = null,
    val successMessage: String? = null,
) {
    val filteredItems: List<StaffCustomServiceItem>
        get() = if (selectedFilter == null) items else items.filter { it.status == selectedFilter }

    val pendingReviewCount: Int get() = items.count { it.status == CustomServiceStatus.PENDING_REVIEW }
    val offeredCount: Int get() = items.count { it.status == CustomServiceStatus.OFFERED }
    val acceptedCount: Int get() = items.count { it.status == CustomServiceStatus.ACCEPTED }
    val closedCount: Int get() = items.count {
        it.status == CustomServiceStatus.DECLINED || it.status == CustomServiceStatus.EXPIRED
    }
}
