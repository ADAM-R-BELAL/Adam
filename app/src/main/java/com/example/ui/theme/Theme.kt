package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val SugarBloomColorScheme = lightColorScheme(
    primary = BerryMagenta,
    onPrimary = Color.White,
    primaryContainer = SoftPeach,
    onPrimaryContainer = BerryMagentaDark,
    secondary = HoneyGold,
    onSecondary = DeepPlum,
    secondaryContainer = Color(0xFFFFF3C4),
    onSecondaryContainer = Color(0xFF6B4200),
    tertiary = SkySapphire,
    onTertiary = Color.White,
    background = SoftLavender,
    onBackground = TextPrimaryDark,
    surface = CreamSugar,
    onSurface = TextPrimaryDark,
    surfaceVariant = Color(0xFFEDE4FA),
    onSurfaceVariant = TextSecondaryDark,
    error = DangerRose,
    onError = Color.White,
)

val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

@Composable
fun SugarBloomTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SugarBloomColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
