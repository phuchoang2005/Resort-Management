package org.mobile.resort.staff.ui

import java.text.NumberFormat
import java.util.Locale

fun formatVnd(amount: Long): String {
    val formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN"))
    return "${formatter.format(amount)} ₫"
}
