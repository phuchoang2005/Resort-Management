package org.mobile.resort.services.ui

import java.time.OffsetDateTime
import org.mobile.resort.services.data.toCustomServiceOffset

internal data class CustomServiceRequestInput(
    val description: String,
    val preferredAt: String,
    val participants: Int,
)

internal fun CustomServiceRequestsUiState.toInput(checkedIn: Boolean): CustomServiceRequestInput {
    require(checkedIn) { "Bạn cần nhận phòng trước khi gửi yêu cầu." }
    val text = description.trim()
    require(text.length in 1..500) { "Mô tả phải có từ 1 đến 500 ký tự." }
    val time = toCustomServiceOffset(preferredDate, preferredTime)
    require(OffsetDateTime.parse(time).isAfter(OffsetDateTime.now())) { "Thời gian mong muốn phải ở tương lai." }
    val count =
        participants.toIntOrNull()?.takeIf { it > 0 }
            ?: throw IllegalArgumentException("Số khách phải là số nguyên dương.")
    return CustomServiceRequestInput(text, time, count)
}
