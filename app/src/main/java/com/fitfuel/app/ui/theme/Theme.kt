package com.fitfuel.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color

enum class FitFuelThemePreset(val label: String, val tagline: String) {
    ELECTRIC_LIME("Electric Lime", "Bold obsidian & lime energy"),
    SUNSET_PULSE("Sunset Pulse", "Warm charcoal, coral & gold"),
    OCEAN_MINT("Ocean Mint", "Deep navy with mint glow"),
    CLEAN_LIGHT("Clean Light", "Bright crisp emerald day mode");

    companion object {
        fun fromName(name: String): FitFuelThemePreset =
            entries.firstOrNull { it.name == name } ?: ELECTRIC_LIME
    }
}

data class FitFuelPalette(
    val bg: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val border: Color,
    val primary: Color,
    val primaryDim: Color,
    val onPrimary: Color,
    val protein: Color,
    val carbs: Color,
    val fat: Color,
    val steps: Color,
    val danger: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val heroGlowStart: Color,
    val heroGlowEnd: Color,
    val isLight: Boolean = false
)

fun paletteFor(preset: FitFuelThemePreset): FitFuelPalette = when (preset) {
    FitFuelThemePreset.ELECTRIC_LIME -> FitFuelPalette(
        bg = Color(0xFF0A0E14),
        surface = Color(0xFF141B26),
        surfaceElevated = Color(0xFF1D2736),
        border = Color(0xFF283447),
        primary = Color(0xFFA3E635),
        primaryDim = Color(0xFF24360E),
        onPrimary = Color(0xFF0D1408),
        protein = Color(0xFF38BDF8),
        carbs = Color(0xFFFBBF24),
        fat = Color(0xFFFB7185),
        steps = Color(0xFF34D399),
        danger = Color(0xFFEF4444),
        textPrimary = Color(0xFFF8FAFC),
        textSecondary = Color(0xFF94A3B8),
        textMuted = Color(0xFF64748B),
        heroGlowStart = Color(0xFF1E3216),
        heroGlowEnd = Color(0xFF141B26)
    )

    FitFuelThemePreset.SUNSET_PULSE -> FitFuelPalette(
        bg = Color(0xFF110D12),
        surface = Color(0xFF1C161E),
        surfaceElevated = Color(0xFF271F2B),
        border = Color(0xFF392D3F),
        primary = Color(0xFFFB923C),
        primaryDim = Color(0xFF3D2212),
        onPrimary = Color(0xFF1A0D06),
        protein = Color(0xFFF472B6),
        carbs = Color(0xFFFACC15),
        fat = Color(0xFF38BDF8),
        steps = Color(0xFFFB7185),
        danger = Color(0xFFEF4444),
        textPrimary = Color(0xFFFFF7ED),
        textSecondary = Color(0xFFC4B5C9),
        textMuted = Color(0xFF8B7A94),
        heroGlowStart = Color(0xFF3B1D24),
        heroGlowEnd = Color(0xFF1C161E)
    )

    FitFuelThemePreset.OCEAN_MINT -> FitFuelPalette(
        bg = Color(0xFF07111C),
        surface = Color(0xFF0F1E2E),
        surfaceElevated = Color(0xFF162A3E),
        border = Color(0xFF223C56),
        primary = Color(0xFF2DD4BF),
        primaryDim = Color(0xFF103537),
        onPrimary = Color(0xFF061A1B),
        protein = Color(0xFF60A5FA),
        carbs = Color(0xFFA78BFA),
        fat = Color(0xFFF472B6),
        steps = Color(0xFF38BDF8),
        danger = Color(0xFFF87171),
        textPrimary = Color(0xFFF0F9FF),
        textSecondary = Color(0xFF93C5FD),
        textMuted = Color(0xFF6082A3),
        heroGlowStart = Color(0xFF113245),
        heroGlowEnd = Color(0xFF0F1E2E)
    )

    FitFuelThemePreset.CLEAN_LIGHT -> FitFuelPalette(
        bg = Color(0xFFF4F7FB),
        surface = Color(0xFFFFFFFF),
        surfaceElevated = Color(0xFFECF2F8),
        border = Color(0xFFD5E0EC),
        primary = Color(0xFF16A34A),
        primaryDim = Color(0xFFDCFCE7),
        onPrimary = Color(0xFFFFFFFF),
        protein = Color(0xFF2563EB),
        carbs = Color(0xFFEA580C),
        fat = Color(0xFFE11D48),
        steps = Color(0xFF0D9488),
        danger = Color(0xFFDC2626),
        textPrimary = Color(0xFF0F172A),
        textSecondary = Color(0xFF475569),
        textMuted = Color(0xFF64748B),
        heroGlowStart = Color(0xFFE6FAED),
        heroGlowEnd = Color(0xFFFFFFFF),
        isLight = true
    )
}

val LocalFitFuelPalette = compositionLocalOf { paletteFor(FitFuelThemePreset.ELECTRIC_LIME) }

object FitColors {
    val bg: Color @Composable @ReadOnlyComposable get() = LocalFitFuelPalette.current.bg
    val surface: Color @Composable @ReadOnlyComposable get() = LocalFitFuelPalette.current.surface
    val surfaceElevated: Color @Composable @ReadOnlyComposable get() = LocalFitFuelPalette.current.surfaceElevated
    val border: Color @Composable @ReadOnlyComposable get() = LocalFitFuelPalette.current.border
    val primary: Color @Composable @ReadOnlyComposable get() = LocalFitFuelPalette.current.primary
    val primaryDim: Color @Composable @ReadOnlyComposable get() = LocalFitFuelPalette.current.primaryDim
    val onPrimary: Color @Composable @ReadOnlyComposable get() = LocalFitFuelPalette.current.onPrimary
    val protein: Color @Composable @ReadOnlyComposable get() = LocalFitFuelPalette.current.protein
    val carbs: Color @Composable @ReadOnlyComposable get() = LocalFitFuelPalette.current.carbs
    val fat: Color @Composable @ReadOnlyComposable get() = LocalFitFuelPalette.current.fat
    val steps: Color @Composable @ReadOnlyComposable get() = LocalFitFuelPalette.current.steps
    val danger: Color @Composable @ReadOnlyComposable get() = LocalFitFuelPalette.current.danger
    val textPrimary: Color @Composable @ReadOnlyComposable get() = LocalFitFuelPalette.current.textPrimary
    val textSecondary: Color @Composable @ReadOnlyComposable get() = LocalFitFuelPalette.current.textSecondary
    val textMuted: Color @Composable @ReadOnlyComposable get() = LocalFitFuelPalette.current.textMuted
    val heroGlowStart: Color @Composable @ReadOnlyComposable get() = LocalFitFuelPalette.current.heroGlowStart
    val heroGlowEnd: Color @Composable @ReadOnlyComposable get() = LocalFitFuelPalette.current.heroGlowEnd
    val isLight: Boolean @Composable @ReadOnlyComposable get() = LocalFitFuelPalette.current.isLight
}

@Composable
fun FitFuelTheme(
    preset: FitFuelThemePreset = FitFuelThemePreset.ELECTRIC_LIME,
    content: @Composable () -> Unit
) {
    val palette = paletteFor(preset)
    val colorScheme = if (palette.isLight) {
        lightColorScheme(
            primary = palette.primary,
            onPrimary = palette.onPrimary,
            secondary = palette.protein,
            onSecondary = Color.White,
            tertiary = palette.carbs,
            onTertiary = Color.White,
            background = palette.bg,
            onBackground = palette.textPrimary,
            surface = palette.surface,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.surfaceElevated,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.border,
            error = palette.danger,
            onError = Color.White
        )
    } else {
        darkColorScheme(
            primary = palette.primary,
            onPrimary = palette.onPrimary,
            secondary = palette.protein,
            onSecondary = Color(0xFF0F172A),
            tertiary = palette.carbs,
            onTertiary = Color(0xFF0F172A),
            background = palette.bg,
            onBackground = palette.textPrimary,
            surface = palette.surface,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.surfaceElevated,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.border,
            error = palette.danger,
            onError = Color.White
        )
    }

    CompositionLocalProvider(LocalFitFuelPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}
