package org.mobile.resort.staff.ui

import java.time.OffsetDateTime
import org.mobile.resort.core.model.CustomServiceStatus
import org.mobile.resort.staff.ui.model.StaffCustomServiceItem

/** Loại hộp thoại đang mở trên màn dịch vụ riêng của nhân viên. */
enum class CustomServiceDialogMode {
    OFFER,
    DECLINE,
}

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
        get() {
            val start = runCatching { OffsetDateTime.parse(startsAt) }.getOrNull()
            val deadline = runCatching { OffsetDateTime.parse(expiresAt) }.getOrNull()
            val now = OffsetDateTime.now()
            return when {
                !capacityConfirmed -> "Cần xác nhận khả năng phục vụ trước khi gửi phương án"
                description.trim().isEmpty() -> "Vui lòng nhập mô tả phương án"
                description.trim().length > 500 -> "Mô tả phương án tối đa 500 ký tự"
                parsedPriceVnd.let { it == null || it < 0L } -> "Giá trọn gói phải là số nguyên từ 0 trở lên"
                start == null -> "Vui lòng chọn giờ thực hiện"
                deadline == null -> "Vui lòng chọn hạn phản hồi"
                !start.isAfter(now) -> "Giờ thực hiện phải ở tương lai"
                !deadline.isAfter(now) -> "Hạn phản hồi phải ở tương lai"
                deadline.isAfter(start) -> "Hạn phản hồi không được sau giờ thực hiện"
                else -> null
            }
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

    val pendingReviewCount: Int
        get() = items.count { it.status == CustomServiceStatus.PENDING_REVIEW }

    val offeredCount: Int
        get() = items.count { it.status == CustomServiceStatus.OFFERED }

    val acceptedCount: Int
        get() = items.count { it.status == CustomServiceStatus.ACCEPTED }

    val closedCount: Int
        get() = items.count {
            it.status == CustomServiceStatus.DECLINED || it.status == CustomServiceStatus.EXPIRED
        }
}
