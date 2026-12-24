package com.fitfuel.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.fitfuel.app.R

object FitFonts {
    val display: FontFamily = FontFamily(
        Font(R.font.dm_serif_display, FontWeight.Normal)
    )
    val body: FontFamily = FontFamily(
        Font(R.font.plus_jakarta_regular, FontWeight.Normal),
        Font(R.font.plus_jakarta_medium, FontWeight.Medium),
        Font(R.font.plus_jakarta_semibold, FontWeight.SemiBold),
        Font(R.font.plus_jakarta_bold, FontWeight.Bold)
    )
}

private val FitFuelTypography = Typography(
    displayLarge = TextStyle(fontFamily = FitFonts.display, fontWeight = FontWeight.Normal, fontSize = 32.sp, fontFeatureSettings = "tnum"),
    headlineMedium = TextStyle(fontFamily = FitFonts.display, fontWeight = FontWeight.Normal, fontSize = 26.sp, fontFeatureSettings = "tnum"),
    titleLarge = TextStyle(fontFamily = FitFonts.body, fontWeight = FontWeight.Bold, fontSize = 18.sp, fontFeatureSettings = "tnum"),
    titleMedium = TextStyle(fontFamily = FitFonts.body, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, fontFeatureSettings = "tnum"),
    bodyLarge = TextStyle(fontFamily = FitFonts.body, fontWeight = FontWeight.Normal, fontSize = 14.sp, fontFeatureSettings = "tnum"),
    bodyMedium = TextStyle(fontFamily = FitFonts.body, fontWeight = FontWeight.Normal, fontSize = 13.sp, fontFeatureSettings = "tnum"),
    bodySmall = TextStyle(fontFamily = FitFonts.body, fontWeight = FontWeight.Medium, fontSize = 11.sp, fontFeatureSettings = "tnum"),
    labelLarge = TextStyle(fontFamily = FitFonts.body, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, fontFeatureSettings = "tnum"),
    labelMedium = TextStyle(fontFamily = FitFonts.body, fontWeight = FontWeight.Medium, fontSize = 11.sp, fontFeatureSettings = "tnum"),
    labelSmall = TextStyle(fontFamily = FitFonts.body, fontWeight = FontWeight.Bold, fontSize = 10.sp, fontFeatureSettings = "tnum")
)

enum class FitFuelThemePreset(val label: String, val tagline: String) {
    COASTAL_SUNNY("Coastal Sunny", "Light blue, sunny yellow & ocean ink"),
    MATCHA_CREAM("Matcha Cream", "Warm linen, sage & terracotta"),
    BLUSH_BERRY("Blush Berry", "Soft rose cream & plum"),
    ESPRESSO_SAGE("Espresso Sage", "Cozy cocoa dark & sage"),
    ELECTRIC_LIME("Electric Lime", "Sporty obsidian & lime"),
    OCEAN_MINT("Ocean Mint", "Deep navy & coastal mint");

    companion object {
        fun fromName(name: String): FitFuelThemePreset = when (name) {
            "CLEAN_LIGHT" -> MATCHA_CREAM
            "SUNSET_PULSE" -> BLUSH_BERRY
            else -> entries.firstOrNull { it.name == name } ?: COASTAL_SUNNY
        }
    }
}

object CoastalTokens {
    val LightBlue = Color(0xFF8ECAE6)
    val SunnyYellow = Color(0xFFFFB703)
    val SunnyGlow = Color(0xFFFFCC3D)
    val SkyBlue = Color(0xFF2571BC)
    val OceanBlue = Color(0xFF003060)
    val AiryCanvas = Color(0xFFEAF5FC)
    val SoftBlueTint = Color(0xFFDDF0FA)
    val SoftYellowTint = Color(0xFFFFF4D2)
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
    val cardTintWarm: Color,
    val cardTintCool: Color,
    val cardTintRose: Color,
    val cardTintSage: Color,
    val isLight: Boolean = false
)

fun paletteFor(preset: FitFuelThemePreset): FitFuelPalette = when (preset) {
    FitFuelThemePreset.COASTAL_SUNNY -> FitFuelPalette(
        bg = Color(0xFFEAF5FC),
        surface = Color(0xFFFFFFFF),
        surfaceElevated = Color(0xFFDDF0FA),
        border = Color(0xFFC7E2F2),
        primary = Color(0xFF2571BC),
        primaryDim = Color(0xFFDCEEFB),
        onPrimary = Color(0xFFFFFFFF),
        protein = Color(0xFF2571BC),
        carbs = Color(0xFFFFB703),
        fat = Color(0xFF5FA8D3),
        steps = Color(0xFF2571BC),
        danger = Color(0xFFD9534F),
        textPrimary = Color(0xFF003060),
        textSecondary = Color(0xFF3E6186),
        textMuted = Color(0xFF6A8EB3),
        heroGlowStart = Color(0xFFFFCC3D),
        heroGlowEnd = Color(0xFFFFB703),
        cardTintWarm = Color(0xFFFFF4D2),
        cardTintCool = Color(0xFFDDF0FA),
        cardTintRose = Color(0xFFE7F3FC),
        cardTintSage = Color(0xFFD5ECFA),
        isLight = true
    )

    FitFuelThemePreset.MATCHA_CREAM -> FitFuelPalette(
        bg = Color(0xFFFDF8F1),
        surface = Color(0xFFFFFFFF),
        surfaceElevated = Color(0xFFF5EFE4),
        border = Color(0xFFEDE4D5),
        primary = Color(0xFF3E704D),
        primaryDim = Color(0xFFE3F1E6),
        onPrimary = Color(0xFFFFFFFF),
        protein = Color(0xFF3F7BB6),
        carbs = Color(0xFFE58F32),
        fat = Color(0xFFD8615C),
        steps = Color(0xFF458768),
        danger = Color(0xFFC94444),
        textPrimary = Color(0xFF28211A),
        textSecondary = Color(0xFF6B6053),
        textMuted = Color(0xFF968A7B),
        heroGlowStart = Color(0xFFEDF6EE),
        heroGlowEnd = Color(0xFFFFF8EC),
        cardTintWarm = Color(0xFFFFF0DA),
        cardTintCool = Color(0xFFE8F2FC),
        cardTintRose = Color(0xFFFEEAE8),
        cardTintSage = Color(0xFFE6F3E9),
        isLight = true
    )

    FitFuelThemePreset.BLUSH_BERRY -> FitFuelPalette(
        bg = Color(0xFFFCF6F6),
        surface = Color(0xFFFFFFFF),
        surfaceElevated = Color(0xFFF5EAEC),
        border = Color(0xFFEAD7DA),
        primary = Color(0xFFB34E6F),
        primaryDim = Color(0xFFF5E0E7),
        onPrimary = Color(0xFFFFFFFF),
        protein = Color(0xFF7B6DA8),
        carbs = Color(0xFFD88856),
        fat = Color(0xFFC85B7B),
        steps = Color(0xFF56948A),
        danger = Color(0xFFC7434E),
        textPrimary = Color(0xFF2B1D23),
        textSecondary = Color(0xFF755D66),
        textMuted = Color(0xFFA08991),
        heroGlowStart = Color(0xFFF8E8EC),
        heroGlowEnd = Color(0xFFFFFFFF),
        cardTintWarm = Color(0xFFFBEEE5),
        cardTintCool = Color(0xFFEEEAF6),
        cardTintRose = Color(0xFFF9E6EC),
        cardTintSage = Color(0xFFE6F1EE),
        isLight = true
    )

    FitFuelThemePreset.ESPRESSO_SAGE -> FitFuelPalette(
        bg = Color(0xFF161210),
        surface = Color(0xFF211B18),
        surfaceElevated = Color(0xFF2D2521),
        border = Color(0xFF3E342E),
        primary = Color(0xFF8CB996),
        primaryDim = Color(0xFF273429),
        onPrimary = Color(0xFF121A14),
        protein = Color(0xFF87B0D1),
        carbs = Color(0xFFEAB768),
        fat = Color(0xFFE58C72),
        steps = Color(0xFF6AB8AA),
        danger = Color(0xFFEA6E6E),
        textPrimary = Color(0xFFF7F1E7),
        textSecondary = Color(0xFFC2B5A5),
        textMuted = Color(0xFF8D8072),
        heroGlowStart = Color(0xFF263128),
        heroGlowEnd = Color(0xFF211B18),
        cardTintWarm = Color(0xFF2E2419),
        cardTintCool = Color(0xFF1D2630),
        cardTintRose = Color(0xFF30211D),
        cardTintSage = Color(0xFF1F2B22),
        isLight = false
    )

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
        heroGlowEnd = Color(0xFF141B26),
        cardTintWarm = Color(0xFF262013),
        cardTintCool = Color(0xFF132230),
        cardTintRose = Color(0xFF29171E),
        cardTintSage = Color(0xFF132620),
        isLight = false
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
        heroGlowEnd = Color(0xFF0F1E2E),
        cardTintWarm = Color(0xFF1C1D35),
        cardTintCool = Color(0xFF11263B),
        cardTintRose = Color(0xFF29182D),
        cardTintSage = Color(0xFF0E2B2E),
        isLight = false
    )
}

val LocalFitFuelPalette = compositionLocalOf { paletteFor(FitFuelThemePreset.COASTAL_SUNNY) }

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
    val cardTintWarm: Color @Composable @ReadOnlyComposable get() = LocalFitFuelPalette.current.cardTintWarm
    val cardTintCool: Color @Composable @ReadOnlyComposable get() = LocalFitFuelPalette.current.cardTintCool
    val cardTintRose: Color @Composable @ReadOnlyComposable get() = LocalFitFuelPalette.current.cardTintRose
    val cardTintSage: Color @Composable @ReadOnlyComposable get() = LocalFitFuelPalette.current.cardTintSage
    val isLight: Boolean @Composable @ReadOnlyComposable get() = LocalFitFuelPalette.current.isLight
}

@Composable
fun FitFuelTheme(
    preset: FitFuelThemePreset = FitFuelThemePreset.COASTAL_SUNNY,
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
            typography = FitFuelTypography,
            content = content
        )
    }
}
