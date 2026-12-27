package org.mobile.resort.services.ui

import java.time.OffsetDateTime
import java.time.ZoneId
import org.mobile.resort.services.data.toCustomServiceOffset

internal data class CustomServiceRequestInput(
    val description: String,
    val preferredAt: String,
    val participants: Int,
)

internal fun CustomServiceRequestsUiState.toInput(checkedIn: Boolean): CustomServiceRequestInput {
    require(checkedIn) { "Chỉ có thể gửi yêu cầu khi đang CHECKED_IN." }
    val text = description.trim()
    require(text.length in 1..500) { "Mô tả phải có từ 1 đến 500 ký tự." }
    val time = toCustomServiceOffset(preferredAt.trim())
        ?: throw IllegalArgumentException("Thời gian cần theo dạng YYYY-MM-DDTHH:mm.")
    require(OffsetDateTime.parse(time).isAfter(OffsetDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh")))) {
        "Thời gian mong muốn phải ở tương lai."
    }
    val count = participants.toIntOrNull()?.takeIf { it > 0 }
        ?: throw IllegalArgumentException("Số khách phải là số nguyên dương.")
    return CustomServiceRequestInput(text, time, count)
}
