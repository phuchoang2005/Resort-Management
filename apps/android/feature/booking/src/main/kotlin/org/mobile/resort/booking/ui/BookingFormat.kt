package org.mobile.resort.booking.ui

import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

internal fun formatDate(date: LocalDate): String = date.format(dateFormatter)
