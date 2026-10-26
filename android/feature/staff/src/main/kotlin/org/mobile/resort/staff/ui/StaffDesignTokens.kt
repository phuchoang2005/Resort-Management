package org.mobile.resort.staff.ui

import androidx.compose.ui.graphics.Color
import java.text.NumberFormat
import java.util.Locale

/**
 * Design Tokens sang trọng dành riêng cho hệ thống quản trị Resort & Hospitality.
 * Bảng màu tone Ocean Teal, Sand Gold, Crisp White và các badge mềm mại.
 */
object ResortColors {
    // Brand & Theme
    val PrimaryTeal = Color(0xFF0F4C5C)          // Deep Ocean Teal
    val PrimaryTealDark = Color(0xFF082D37)
    val PrimaryTealLight = Color(0xFF1B6A78)
    val PrimaryContainer = Color(0xFFE6F4F1)      // Soft Sea Foam
    val OnPrimaryContainer = Color(0xFF08333D)

    val GoldAccent = Color(0xFFD97706)            // Warm Sand / Gold
    val GoldContainer = Color(0xFFFEF3C7)
    val OnGoldContainer = Color(0xFF78350F)

    // Surfaces & Backgrounds
    val Background = Color(0xFFF8FAFC)           // Off-white slate
    val Surface = Color(0xFFFFFFFF)              // Pure White
    val SurfaceVariant = Color(0xFFF1F5F9)       // Pearl Light Gray
    val BorderSubtle = Color(0xFFE2E8F0)         // Slate 200

    // Text
    val TextPrimary = Color(0xFF0F172A)          // Slate 900
    val TextSecondary = Color(0xFF64748B)        // Slate 500
    val TextMuted = Color(0xFF94A3B8)            // Slate 400

    // Status Badges (Background + Foreground)
    val StatusAvailableBg = Color(0xFFDCFCE7)
    val StatusAvailableText = Color(0xFF15803D)   // Green 700

    val StatusOccupiedBg = Color(0xFFDBEAFE)
    val StatusOccupiedText = Color(0xFF1D4ED8)    // Blue 700

    val StatusDirtyBg = Color(0xFFFEF3C7)
    val StatusDirtyText = Color(0xFFB45309)       // Amber 700

    val StatusMaintenanceBg = Color(0xFFFFE4E6)
    val StatusMaintenanceText = Color(0xFFBE123C) // Rose 700

    val StatusConfirmedBg = Color(0xFFEEF2FF)
    val StatusConfirmedText = Color(0xFF4338CA)   // Indigo 700

    val StatusCheckedOutBg = Color(0xFFF1F5F9)
    val StatusCheckedOutText = Color(0xFF475569)  // Slate 600

    val StatusNewBg = Color(0xFFF3E8FF)
    val StatusNewText = Color(0xFF7E22CE)          // Purple 700

    val StatusInProgressBg = Color(0xFFE0F2FE)
    val StatusInProgressText = Color(0xFF0369A1)   // Sky 700

    val StatusDoneBg = Color(0xFFDCFCE7)
    val StatusDoneText = Color(0xFF15803D)         // Green 700

    val StatusSuccessBg = Color(0xFFDCFCE7)
    val StatusSuccessText = Color(0xFF15803D)

    val StatusErrorBg = Color(0xFFFEE2E2)
    val StatusErrorText = Color(0xFFDC2626)
}

/**
 * Định dạng tiền tệ VND chuẩn Việt Nam: 1.800.000 ₫
 */
fun formatVndAmount(amount: Long): String {
    val formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN"))
    return "${formatter.format(amount)} ₫"
}
