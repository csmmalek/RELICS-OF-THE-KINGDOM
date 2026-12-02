package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val RoyalFantasyColorScheme = darkColorScheme(
    primary = GildedGold,
    onPrimary = RoyalMidnight,
    primaryContainer = RoyalCobalt,
    onPrimaryContainer = GildedGoldBright,
    secondary = SapphireAction,
    onSecondary = WarmIvory,
    secondaryContainer = RoyalPanelLight,
    onSecondaryContainer = WarmIvory,
    tertiary = EmeraldPlay,
    onTertiary = RoyalMidnight,
    background = RoyalMidnight,
    onBackground = WarmIvory,
    surface = RoyalNavy,
    onSurface = WarmIvory,
    surfaceVariant = RoyalCobalt,
    onSurfaceVariant = SkySilver,
    outline = RoyalBorderBlue,
    error = CrimsonAction,
    onError = WarmIvory
)

private val RoyalShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Immutable
data class RoyalExtendedColors(
    val gold: Color = GildedGold,
    val goldBright: Color = GildedGoldBright,
    val goldDeep: Color = GildedGoldDeep,
    val goldShadow: Color = GildedBrownShadow,
    val emerald: Color = EmeraldPlay,
    val emeraldTop: Color = EmeraldPlayTop,
    val emeraldDark: Color = EmeraldPlayDark,
    val sapphire: Color = SapphireAction,
    val sapphireTop: Color = SapphireActionTop,
    val sapphireDark: Color = SapphireActionDark,
    val crimson: Color = CrimsonAction,
    val crimsonTop: Color = CrimsonActionTop,
    val crimsonDark: Color = CrimsonActionDark,
    val slotDark: Color = BoardSlotDark,
    val slotAlt: Color = BoardSlotAlt,
    val panelLight: Color = RoyalPanelLight,
    val mutedText: Color = MutedSlateBlue
)

val LocalRoyalColors = staticCompositionLocalOf { RoyalExtendedColors() }

@Composable
fun RelicsTheme(
    isArabic: Boolean,
    content: @Composable () -> Unit
) {
    val direction = if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
    CompositionLocalProvider(
        LocalLayoutDirection provides direction,
        LocalRoyalColors provides RoyalExtendedColors()
    ) {
        MaterialTheme(
            colorScheme = RoyalFantasyColorScheme,
            typography = relicsTypography(isArabic),
            shapes = RoyalShapes,
            content = content
        )
    }
}
