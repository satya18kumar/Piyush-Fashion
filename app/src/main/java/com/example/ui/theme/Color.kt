package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// ============================================================================
// Central Brand Colours for Piyush Fashion
// Change colours here to restyle the entire app quickly.
// ============================================================================

// Primary Brand: Deep Blue & Vibrant Orange
val DeepBlue = Color(0xFF0F294A)
val DeepBlueDark = Color(0xFF091B33)
val DeepBlueContainer = Color(0xFFD9E6F7)
val OnDeepBlueContainer = Color(0xFF0A1E38)

val BrandOrange = Color(0xFFF97316)
val BrandOrangeDark = Color(0xFFEA580C)
val BrandOrangeContainer = Color(0xFFFFEDD5)
val OnBrandOrangeContainer = Color(0xFF7C2D12)

// Neutral Surfaces & Text
val AppCanvas = Color(0xFFF6F8FB)
val CardSurface = Color(0xFFFFFFFF)
val SoftSurfaceVariant = Color(0xFFEDF1F7)
val BorderSubtle = Color(0xFFE2E8F0)

val InkPrimary = Color(0xFF0F172A)
val InkSecondary = Color(0xFF475569)
val InkMuted = Color(0xFF64748B)

// Dark Mode Surfaces
val DarkCanvas = Color(0xFF0B1320)
val DarkSurface = Color(0xFF131F33)
val DarkSurfaceVariant = Color(0xFF1E2D45)

// Status Semantic Colours
val StatusGreen = Color(0xFF15803D)
val StatusGreenBg = Color(0xFFDCFCE7)
val StatusAmber = Color(0xFFB45309)
val StatusAmberBg = Color(0xFFFEF3C7)
val StatusRed = Color(0xFFB91C1C)
val StatusRedBg = Color(0xFFFEE2E2)
val StatusBlue = Color(0xFF1D4ED8)
val StatusBlueBg = Color(0xFFDBEAFE)
val WhatsAppGreen = Color(0xFF16A34A)

/**
 * Reusable colour themes that the shop owner can switch from Owner -> Settings.
 */
enum class BrandThemePreset(
    val id: String,
    val label: String,
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val secondary: Color,
    val onSecondary: Color,
    val secondaryContainer: Color,
    val onSecondaryContainer: Color,
) {
    DEEP_BLUE_ORANGE(
        id = "deep_blue_orange",
        label = "Deep Blue & Orange",
        primary = DeepBlue,
        onPrimary = Color.White,
        primaryContainer = DeepBlueContainer,
        onPrimaryContainer = OnDeepBlueContainer,
        secondary = BrandOrange,
        onSecondary = Color.White,
        secondaryContainer = BrandOrangeContainer,
        onSecondaryContainer = OnBrandOrangeContainer,
    ),
    ROYAL_INDIGO_GOLD(
        id = "royal_indigo_gold",
        label = "Royal Indigo & Gold",
        primary = Color(0xFF1E1B4B),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFE0E7FF),
        onPrimaryContainer = Color(0xFF1E1B4B),
        secondary = Color(0xFFD97706),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFFEF3C7),
        onSecondaryContainer = Color(0xFF78350F),
    ),
    FOREST_TERRACOTTA(
        id = "forest_terracotta",
        label = "Forest & Terracotta",
        primary = Color(0xFF14532D),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFDCFCE7),
        onPrimaryContainer = Color(0xFF14532D),
        secondary = Color(0xFFEA580C),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFFFEDD5),
        onSecondaryContainer = Color(0xFF7C2D12),
    ),
    CHARCOAL_CORAL(
        id = "charcoal_coral",
        label = "Charcoal & Coral",
        primary = Color(0xFF1E293B),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFE2E8F0),
        onPrimaryContainer = Color(0xFF0F172A),
        secondary = Color(0xFFE11D48),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFFFE4E6),
        onSecondaryContainer = Color(0xFF881337),
    ),
    MAROON_AMBER(
        id = "maroon_amber",
        label = "Maroon & Amber",
        primary = Color(0xFF7F1D1D),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFFEE2E2),
        onPrimaryContainer = Color(0xFF7F1D1D),
        secondary = Color(0xFFF59E0B),
        onSecondary = Color(0xFF1F2937),
        secondaryContainer = Color(0xFFFEF3C7),
        onSecondaryContainer = Color(0xFF78350F),
    );

    companion object {
        fun fromId(id: String): BrandThemePreset =
            entries.firstOrNull { it.id == id } ?: DEEP_BLUE_ORANGE
    }
}
