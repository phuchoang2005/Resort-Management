package org.mobile.resort.booking.ui

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

internal fun formatVnd(amount: Long): String =
    "%,d đ".format(Locale.US, amount).replace(',', '.')

internal fun formatDate(date: LocalDate): String = date.format(dateFormatter)
