package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val AnuPrimaryLightScheme = lightColorScheme(
    primary = RoyalPurple,
    onPrimary = HomeCardWhite,
    primaryContainer = HomeHeaderYellowBottom,
    onPrimaryContainer = InkDark,
    secondary = NeonPink,
    onSecondary = HomeCardWhite,
    tertiary = LuxuryGoldMid,
    onTertiary = InkDark,
    background = HomeCanvasLight,
    onBackground = InkDark,
    surface = HomeCardWhite,
    onSurface = InkDark,
    surfaceVariant = HomeSubtleBorder,
    onSurfaceVariant = InkMuted,
    outline = HomeSubtleBorder,
    error = CrimsonRose,
    onError = HomeCardWhite
)

val AnuShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun AnuLiveTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AnuPrimaryLightScheme,
        typography = AnuTypography,
        shapes = AnuShapes,
        content = content
    )
}
