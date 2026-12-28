package org.mobile.resort.services.ui

internal fun String.customServiceStatusLabel(): String =
    when (this) {
        "PENDING_REVIEW" -> "Đang chờ nhân viên xem"
        "OFFERED" -> "Đã có phương án"
        "ACCEPTED" -> "Đã chấp nhận"
        "DECLINED" -> "Đã từ chối"
        "EXPIRED" -> "Đã hết hạn"
        else -> "Đang xử lý"
    }
