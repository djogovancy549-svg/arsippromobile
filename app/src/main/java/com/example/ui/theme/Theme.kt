package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class ThemeMode(val label: String) {
    SYSTEM("Ikuti Sistem"),
    DARK("Gelap (Navy)"),
    LIGHT("Terang")
}

@Immutable
data class ArsipExtendedColors(
    val isDark: Boolean,
    val verified: Color,
    val verifiedContainer: Color,
    val pending: Color,
    val pendingContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val danger: Color,
    val dangerContainer: Color,
    val cardBorder: Color,
    val heroGradientStart: Color,
    val heroGradientEnd: Color
)

val LocalArsipColors = staticCompositionLocalOf {
    ArsipExtendedColors(
        isDark = true,
        verified = StatusVerified,
        verifiedContainer = StatusVerifiedBgDark,
        pending = StatusPending,
        pendingContainer = StatusPendingBgDark,
        warning = StatusWarning,
        warningContainer = StatusWarningBgDark,
        danger = StatusDanger,
        dangerContainer = StatusDangerBgDark,
        cardBorder = NavyBorder,
        heroGradientStart = NavyCard,
        heroGradientEnd = NavyMidnight
    )
}

private val DarkColorScheme = darkColorScheme(
    primary = SkyCyan,
    onPrimary = NavyMidnight,
    primaryContainer = CobaltPrimary,
    onPrimaryContainer = TextIce,
    secondary = CobaltPrimary,
    onSecondary = Color.White,
    secondaryContainer = NavySurfaceVariant,
    onSecondaryContainer = SkyCyanSoft,
    tertiary = StatusVerified,
    onTertiary = NavyMidnight,
    background = NavyMidnight,
    onBackground = TextIce,
    surface = NavyDeep,
    onSurface = TextIce,
    surfaceVariant = NavyCard,
    onSurfaceVariant = TextMutedDark,
    outline = NavyBorder,
    outlineVariant = NavySurfaceVariant,
    error = StatusDanger,
    onError = Color.White,
    errorContainer = StatusDangerBgDark,
    onErrorContainer = Color(0xFFFECACA)
)

private val LightColorScheme = lightColorScheme(
    primary = CobaltLightPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = NavyInk,
    secondary = TealAccentLight,
    onSecondary = Color.White,
    secondaryContainer = SlateSurfaceVariant,
    onSecondaryContainer = NavyInk,
    tertiary = Color(0xFF15803D),
    onTertiary = Color.White,
    background = IceBackground,
    onBackground = NavyInk,
    surface = WhiteSurface,
    onSurface = NavyInk,
    surfaceVariant = SlateSurfaceVariant,
    onSurfaceVariant = SlateMutedLight,
    outline = SlateBorder,
    outlineVariant = Color(0xFFE2E8F0),
    error = Color(0xFFDC2626),
    onError = Color.White,
    errorContainer = StatusDangerBgLight,
    onErrorContainer = Color(0xFF7F1D1D)
)

private val ArsipShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun ArsipMaproTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }

    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) {
        ArsipExtendedColors(
            isDark = true,
            verified = StatusVerified,
            verifiedContainer = StatusVerifiedBgDark,
            pending = StatusPending,
            pendingContainer = StatusPendingBgDark,
            warning = StatusWarning,
            warningContainer = StatusWarningBgDark,
            danger = StatusDanger,
            dangerContainer = StatusDangerBgDark,
            cardBorder = NavyBorder,
            heroGradientStart = NavyCard,
            heroGradientEnd = NavyMidnight
        )
    } else {
        ArsipExtendedColors(
            isDark = false,
            verified = Color(0xFF15803D),
            verifiedContainer = StatusVerifiedBgLight,
            pending = Color(0xFF0284C7),
            pendingContainer = StatusPendingBgLight,
            warning = Color(0xFFD97706),
            warningContainer = StatusWarningBgLight,
            danger = Color(0xFFDC2626),
            dangerContainer = StatusDangerBgLight,
            cardBorder = SlateBorder,
            heroGradientStart = NavyCard,
            heroGradientEnd = Color(0xFF163682)
        )
    }

    CompositionLocalProvider(LocalArsipColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = ArsipShapes,
            content = content
        )
    }
}
