package org.mobile.resort.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import org.mobile.resort.R

private val BeVietnamPro =
    FontFamily(
        Font(R.font.be_vietnam_pro_regular, FontWeight.Normal),
        Font(R.font.be_vietnam_pro_medium, FontWeight.Medium),
        Font(R.font.be_vietnam_pro_semibold, FontWeight.SemiBold),
    )

private fun TextStyle.inBrand(weight: FontWeight? = fontWeight) =
    copy(fontFamily = BeVietnamPro, fontWeight = weight, letterSpacing = 0.sp)

private val default = Typography()

val Typography =
    Typography(
        displayLarge = default.displayLarge.inBrand(),
        displayMedium = default.displayMedium.inBrand(),
        displaySmall = default.displaySmall.inBrand(),
        headlineLarge = default.headlineLarge.inBrand(FontWeight.SemiBold),
        headlineMedium = default.headlineMedium.inBrand(FontWeight.SemiBold),
        headlineSmall = default.headlineSmall.inBrand(FontWeight.SemiBold).copy(fontSize = 22.sp),
        titleLarge = default.titleLarge.inBrand(FontWeight.SemiBold).copy(fontSize = 20.sp),
        titleMedium = default.titleMedium.inBrand(FontWeight.SemiBold),
        titleSmall = default.titleSmall.inBrand(),
        bodyLarge = default.bodyLarge.inBrand(),
        bodyMedium = default.bodyMedium.inBrand(),
        bodySmall = default.bodySmall.inBrand(),
        labelLarge = default.labelLarge.inBrand(),
        labelMedium = default.labelMedium.inBrand(),
        labelSmall = default.labelSmall.inBrand().copy(fontSize = 12.sp),
    )
