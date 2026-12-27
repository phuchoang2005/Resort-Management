package org.mobile.resort.core.util

import java.util.Locale

fun formatVnd(amount: Long): String = "%,d ₫".format(Locale.US, amount).replace(',', '.')
