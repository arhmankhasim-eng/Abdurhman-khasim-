package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val AnimaDarkColorScheme = darkColorScheme(
    primary = ViceMagenta,
    onPrimary = TextPrimary,
    primaryContainer = ViceMagentaDark,
    onPrimaryContainer = TextPrimary,
    secondary = CyberCyan,
    onSecondary = ObsidianVoid,
    secondaryContainer = CyberCyanDark,
    onSecondaryContainer = TextPrimary,
    tertiary = SovereignGold,
    onTertiary = ObsidianVoid,
    background = ObsidianVoid,
    onBackground = TextPrimary,
    surface = MidnightAbyss,
    onSurface = TextPrimary,
    surfaceVariant = DeepSlate,
    onSurfaceVariant = TextSecondary,
    outline = GlassBorder,
    outlineVariant = GlassPanel,
    error = ErrorNeon,
    onError = TextPrimary
)

private val AnimaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AnimaCityTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = AnimaDarkColorScheme,
            typography = AnimaTypography,
            shapes = AnimaShapes,
            content = content
        )
    }
}
