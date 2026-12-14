package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val GameDarkColorScheme = darkColorScheme(
    primary = AquaGlow,
    onPrimary = MidnightAbyss,
    primaryContainer = AquaDeep,
    onPrimaryContainer = TextPrimary,
    secondary = AmberGold,
    onSecondary = MidnightAbyss,
    secondaryContainer = ElevatedGlass,
    onSecondaryContainer = AmberGold,
    tertiary = CoralPop,
    onTertiary = TextPrimary,
    tertiaryContainer = SlateGlass,
    onTertiaryContainer = CoralPop,
    background = MidnightAbyss,
    onBackground = TextPrimary,
    surface = DeepIndigo,
    onSurface = TextPrimary,
    surfaceVariant = SlateGlass,
    onSurfaceVariant = TextSecondary,
    outline = GlassBorder,
    error = CoralPop,
    onError = TextPrimary
)

val GameShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun ColorSortMasterTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = GameDarkColorScheme,
        typography = AppTypography,
        shapes = GameShapes,
        content = content
    )
}
