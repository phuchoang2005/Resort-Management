package org.mobile.resort.staff.ui

import androidx.compose.ui.graphics.Color
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

/**
 * Triết lý thiết kế "Warm Minimalist & Rustic Hospitality"
 * (Mộc mạc, giản dị, ấm áp, đậm tính con người và tối ưu thao tác cho nhân viên).
 */
object ResortColors {
    // 1. Nền chính & Bề mặt mộc mạc (Earthy & Warm Surfaces)
    val Background = Color(0xFFF7F4EF)          // Kem cát ấm / vải lanh tự nhiên (dịu mắt ngoài nắng)
    val Surface = Color(0xFFFFFFFF)             // Trắng ngà ấm
    val SurfaceVariant = Color(0xFFFDFBF7)      // Kem ngà dịu nhẹ
    val SurfaceHighlight = Color(0xFFFAF7F0)    // Nền highlight thẻ
    val BorderSubtle = Color(0xFFE6E0D6)        // Viền mảnh tinh tế 1px
    val BorderStrong = Color(0xFFD6CEBF)

    // 2. Màu chữ (Typography Colors - Than gỗ & Nâu đất)
    val TextPrimary = Color(0xFF2C2623)         // Than gỗ ấm (ấm áp, không dùng đen tuyền #000)
    val TextSecondary = Color(0xFF786F68)       // Nâu xám đất
    val TextMuted = Color(0xFF8C827A)           // Nâu đá nhạt
    val TextHint = Color(0xFFAEA79F)            // Gợi ý mờ

    // 3. Màu nhấn thương hiệu (Forest Moss & Earth Tones)
    val PrimaryMoss = Color(0xFF2E5A44)         // Xanh rêu rừng (Chính)
    val PrimaryMossDark = Color(0xFF1E3D2E)
    val PrimaryMossLight = Color(0xFF437A5E)
    val PrimaryMossBg = Color(0xFFE8F0EB)       // Nền xanh lá trà nhạt

    // 4. Màu trạng thái mộc mạc (Semantic Earth Tones)
    // Đang ở (Occupied) - Nâu đất nung ấm cúng
    val Terracotta = Color(0xFFC86D51)
    val TerracottaBg = Color(0xFFF9EBE6)

    // Trống / Sẵn sàng (Available) - Xanh lá xô thơm thanh thoát
    val SageGreen = Color(0xFF4A7C59)
    val SageGreenBg = Color(0xFFEAF2EC)

    // Cần dọn / Cảnh báo (Cleaning / Warning) - Vàng đất hổ phách
    val WarmAmber = Color(0xFFB4690E)
    val WarmAmberBg = Color(0xFFFDF3E7)

    // Bảo trì / Khẩn cấp (Maintenance / Error) - Đỏ gạch trầm
    val BrickRed = Color(0xFFA8383B)
    val BrickRedBg = Color(0xFFFBECEB)

    // Đã xong / Đã trả phòng (Done / Checked Out) - Cẩm thạch nhạt
    val MutedStone = Color(0xFF8C827A)
    val MutedStoneBg = Color(0xFFEFECE6)

    // Tương thích ngược với các token cũ
    val PrimaryTeal = PrimaryMoss
    val PrimaryContainer = PrimaryMossBg
    val OnPrimaryContainer = PrimaryMoss
    val GoldAccent = WarmAmber
    val GoldContainer = WarmAmberBg
    val OnGoldContainer = WarmAmber
    val StatusAvailableBg = SageGreenBg
    val StatusAvailableText = SageGreen
    val StatusOccupiedBg = TerracottaBg
    val StatusOccupiedText = Terracotta
    val StatusDirtyBg = WarmAmberBg
    val StatusDirtyText = WarmAmber
    val StatusMaintenanceBg = BrickRedBg
    val StatusMaintenanceText = BrickRed
    val StatusConfirmedBg = PrimaryMossBg
    val StatusConfirmedText = PrimaryMoss
    val StatusCheckedOutBg = MutedStoneBg
    val StatusCheckedOutText = MutedStone
    val StatusNewBg = Color(0xFFF4EEFB)
    val StatusNewText = Color(0xFF6B4596)
    val StatusInProgressBg = Color(0xFFE5F0FA)
    val StatusInProgressText = Color(0xFF2C6B9E)
    val StatusDoneBg = SageGreenBg
    val StatusDoneText = SageGreen
    val StatusSuccessBg = SageGreenBg
    val StatusSuccessText = SageGreen
    val StatusErrorBg = BrickRedBg
    val StatusErrorText = BrickRed
}

/**
 * Định dạng tiền tệ VND: 1.800.000 ₫
 */
fun formatVndAmount(amount: Long): String {
    val formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN"))
    return "${formatter.format(amount)} ₫"
}

/**
 * Đổi khoảng ngày tháng thành ngôn ngữ tự nhiên:
 * "2026-10-20" -> "2026-10-22" thành "20 Th10 – 22 Th10 (2 đêm)"
 */
fun formatStayPeriod(checkIn: String, checkOut: String): String {
    return try {
        val checkInDate = LocalDate.parse(checkIn)
        val checkOutDate = LocalDate.parse(checkOut)
        val nights = ChronoUnit.DAYS.between(checkInDate, checkOutDate).coerceAtLeast(1)

        val checkInStr = "${checkInDate.dayOfMonth} Th${checkInDate.monthValue}"
        val checkOutStr = "${checkOutDate.dayOfMonth} Th${checkOutDate.monthValue}"

        "$checkInStr – $checkOutStr ($nights đêm)"
    } catch (_: Exception) {
        "$checkIn – $checkOut"
    }
}
