package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun PiyushFashionTheme(
    brandPreset: BrandThemePreset = BrandThemePreset.DEEP_BLUE_ORANGE,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = brandPreset.primaryContainer,
            onPrimary = brandPreset.onPrimaryContainer,
            primaryContainer = brandPreset.primary,
            onPrimaryContainer = brandPreset.onPrimary,
            secondary = brandPreset.secondary,
            onSecondary = brandPreset.onSecondary,
            secondaryContainer = brandPreset.secondaryContainer,
            onSecondaryContainer = brandPreset.onSecondaryContainer,
            background = DarkCanvas,
            onBackground = Color(0xFFF1F5F9),
            surface = DarkSurface,
            onSurface = Color(0xFFF1F5F9),
            surfaceVariant = DarkSurfaceVariant,
            onSurfaceVariant = Color(0xFFCBD5E1),
            outline = Color(0xFF334155),
        )
    } else {
        lightColorScheme(
            primary = brandPreset.primary,
            onPrimary = brandPreset.onPrimary,
            primaryContainer = brandPreset.primaryContainer,
            onPrimaryContainer = brandPreset.onPrimaryContainer,
            secondary = brandPreset.secondary,
            onSecondary = brandPreset.onSecondary,
            secondaryContainer = brandPreset.secondaryContainer,
            onSecondaryContainer = brandPreset.onSecondaryContainer,
            background = AppCanvas,
            onBackground = InkPrimary,
            surface = CardSurface,
            onSurface = InkPrimary,
            surfaceVariant = SoftSurfaceVariant,
            onSurfaceVariant = InkSecondary,
            outline = BorderSubtle,
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}
