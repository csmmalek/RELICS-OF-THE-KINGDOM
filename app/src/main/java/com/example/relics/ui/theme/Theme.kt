package com.example.relics.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.example.relics.model.GameLanguage

private val RelicsDarkColorScheme = darkColorScheme(
    primary = RoyalColors.Gold,
    onPrimary = RoyalColors.NavyDeep,
    primaryContainer = RoyalColors.GoldDeep,
    onPrimaryContainer = RoyalColors.Cream,
    secondary = RoyalColors.Cyan,
    onSecondary = RoyalColors.NavyDeep,
    secondaryContainer = RoyalColors.NavyElevated,
    onSecondaryContainer = RoyalColors.Cream,
    tertiary = RoyalColors.Emerald,
    onTertiary = RoyalColors.NavyDeep,
    error = RoyalColors.Crimson,
    onError = RoyalColors.Cream,
    background = RoyalColors.RoyalPurpleDeep,
    onBackground = RoyalColors.Cream,
    surface = RoyalColors.NavySurface,
    onSurface = RoyalColors.Cream,
    surfaceVariant = RoyalColors.NavyElevated,
    onSurfaceVariant = RoyalColors.CreamMuted,
    outline = RoyalColors.Gold.copy(alpha = 0.55f)
)

private val RelicsShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun RelicsTheme(
    language: GameLanguage = GameLanguage.AR,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = RelicsDarkColorScheme,
        typography = relicsTypographyFor(language),
        shapes = RelicsShapes,
        content = content
    )
}
