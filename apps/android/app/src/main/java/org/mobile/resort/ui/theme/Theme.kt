package org.mobile.resort.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val ColorScheme =
    lightColorScheme(
        primary = Ocean,
        onPrimary = White,
        primaryContainer = OceanLight,
        onPrimaryContainer = OceanDeep,
        inversePrimary = OceanBright,
        secondary = Slate,
        onSecondary = White,
        secondaryContainer = OceanSoft,
        onSecondaryContainer = SlateDeep,
        tertiary = Coral,
        onTertiary = White,
        tertiaryContainer = CoralLight,
        onTertiaryContainer = CoralDeep,
        background = Sand50,
        onBackground = Ink,
        surface = Sand50,
        onSurface = Ink,
        surfaceVariant = Sand300,
        onSurfaceVariant = InkSoft,
        surfaceTint = Ocean,
        surfaceBright = Sand50,
        surfaceDim = Sand400,
        surfaceContainerLowest = White,
        surfaceContainerLow = Sand100,
        // Tints the navigation bar and menus
        surfaceContainer = OceanMist,
        surfaceContainerHigh = Sand200,
        surfaceContainerHighest = Sand300,
        inverseSurface = InkSoft,
        inverseOnSurface = Sand100,
        error = Red,
        onError = White,
        errorContainer = RedLight,
        onErrorContainer = RedDeep,
        outline = Stone,
        outlineVariant = StoneLight,
        scrim = Black,
        primaryFixed = OceanLight,
        primaryFixedDim = OceanBright,
        onPrimaryFixed = OceanDeep,
        onPrimaryFixedVariant = Ocean,
        secondaryFixed = SlateLight,
        secondaryFixedDim = OceanSoft,
        onSecondaryFixed = SlateDeep,
        onSecondaryFixedVariant = Slate,
        tertiaryFixed = CoralLight,
        tertiaryFixedDim = CoralLight,
        onTertiaryFixed = CoralDeep,
        onTertiaryFixedVariant = Coral,
    )

@Composable
fun AndroidTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ColorScheme,
        typography = Typography,
        content = content,
    )
}
