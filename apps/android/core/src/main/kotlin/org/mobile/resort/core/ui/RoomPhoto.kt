package org.mobile.resort.core.ui

import org.mobile.resort.core.R

fun roomPhoto(roomTypeName: String): Int {
    fun has(vararg words: String) = words.any { roomTypeName.contains(it, ignoreCase = true) }
    return when {
        has("Superior", "Biển") -> R.drawable.room_sea
        has("Family", "Bungalow") -> R.drawable.room_family
        has("Suite") -> R.drawable.room_suite
        else -> R.drawable.room_garden
    }
}
