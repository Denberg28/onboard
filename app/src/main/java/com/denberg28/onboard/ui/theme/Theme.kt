package com.denberg28.onboard.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// UI — Theme colors (Professional Aerospace / Avionics Instrument Palette)
// Edit these authoritative palette tokens to adjust brand, surface, outline, and semantic colors globally.
// Verify WCAG AA contrast (>= 4.5:1 for normal text) in both Light and Dark color schemes after changes.
object OnboardColors {
    // Primary Deep Aviation Navy (light) & Instrument Sky (dark)
    val NavyPrimaryLight = Color(0xFF0F3D6E)
    val NavyContainerLight = Color(0xFFE6EEF8)
    val OnNavyContainerLight = Color(0xFF0A2747)
    val AvionicsTealLight = Color(0xFF0E7490)

    val SkyPrimaryDark = Color(0xFF60A5FA)
    val SkyContainerDark = Color(0xFF152847)
    val OnSkyContainerDark = Color(0xFFDCEBFF)
    val AvionicsTealDark = Color(0xFF2DD4BF)

    // Neutral outdoor-legible light surfaces & cockpit dark surfaces
    val BackgroundLight = Color(0xFFF4F6F9)
    val SurfaceLight = Color(0xFFFFFFFF)
    val SurfaceVariantLight = Color(0xFFE9EEF5)
    val OutlineLight = Color(0xFFD6DFEA)
    val OnSurfaceLight = Color(0xFF0F172A)
    val OnSurfaceMutedLight = Color(0xFF475569)

    val BackgroundDark = Color(0xFF090E1A)
    val SurfaceDark = Color(0xFF111827)
    val SurfaceVariantDark = Color(0xFF1B2436)
    val OutlineDark = Color(0xFF27344A)
    val OnSurfaceDark = Color(0xFFF1F5F9)
    val OnSurfaceMutedDark = Color(0xFF94A3B8)

    // Semantic engineering status colors (Safety Critical, Caution/Regulatory, Verified/Optimal)
    val SafetyCritical = Color(0xFFB91C1C)
    val SafetyCriticalDark = Color(0xFFF87171)
    val SafetyCriticalBgLight = Color(0xFFFEF2F2)
    val SafetyCriticalBgDark = Color(0xFF3B0F14)

    val CautionAmber = Color(0xFFB45309)
    val CautionAmberDark = Color(0xFFFBBF24)
    val CautionAmberBgLight = Color(0xFFFFFBEB)
    val CautionAmberBgDark = Color(0xFF38230A)

    val VerifiedEmerald = Color(0xFF047857)
    val VerifiedEmeraldDark = Color(0xFF34D399)
    val VerifiedEmeraldBgLight = Color(0xFFECFDF5)
    val VerifiedEmeraldBgDark = Color(0xFF083327)
}

// UI — Spacing (padding inside containers; margin/gap outside between siblings)
// Edit spacing and corner tokens here (dp) to tune global screen rhythm and visual density.
object OnboardSpacing {
    val ScreenHorizontalPadding = 16.dp
    val ScreenVerticalPadding = 12.dp
    val CardInnerPadding = 14.dp
    val SectionGap = 14.dp
    val ItemGap = 10.dp
    val CompactGap = 6.dp
    val CardCornerRadius = 14.dp
}

// UI — Typography (size in sp and font weight)
// Edit text styles here to scale headings, body copy, and technical labels across all screens.
val OnboardTypography = Typography(
    headlineSmall = TextStyle(
        fontSize = 22.sp,
        lineHeight = 28.sp,
        fontWeight = FontWeight.Bold
    ),
    titleLarge = TextStyle(
        fontSize = 18.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.SemiBold
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.SemiBold
    ),
    titleSmall = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.SemiBold
    ),
    bodyLarge = TextStyle(
        fontSize = 15.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.Normal
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Normal
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.SemiBold
    ),
    labelSmall = TextStyle(
        fontSize = 11.sp,
        lineHeight = 14.sp,
        fontWeight = FontWeight.Medium
    )
)

private val LightColorScheme = lightColorScheme(
    primary = OnboardColors.NavyPrimaryLight,
    onPrimary = Color.White,
    primaryContainer = OnboardColors.NavyContainerLight,
    onPrimaryContainer = OnboardColors.OnNavyContainerLight,
    secondary = OnboardColors.AvionicsTealLight,
    onSecondary = Color.White,
    background = OnboardColors.BackgroundLight,
    onBackground = OnboardColors.OnSurfaceLight,
    surface = OnboardColors.SurfaceLight,
    onSurface = OnboardColors.OnSurfaceLight,
    surfaceVariant = OnboardColors.SurfaceVariantLight,
    onSurfaceVariant = OnboardColors.OnSurfaceMutedLight,
    outlineVariant = OnboardColors.OutlineLight,
    error = OnboardColors.SafetyCritical,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = OnboardColors.SkyPrimaryDark,
    onPrimary = Color(0xFF091426),
    primaryContainer = OnboardColors.SkyContainerDark,
    onPrimaryContainer = OnboardColors.OnSkyContainerDark,
    secondary = OnboardColors.AvionicsTealDark,
    onSecondary = Color(0xFF062522),
    background = OnboardColors.BackgroundDark,
    onBackground = OnboardColors.OnSurfaceDark,
    surface = OnboardColors.SurfaceDark,
    onSurface = OnboardColors.OnSurfaceDark,
    surfaceVariant = OnboardColors.SurfaceVariantDark,
    onSurfaceVariant = OnboardColors.OnSurfaceMutedDark,
    outlineVariant = OnboardColors.OutlineDark,
    error = OnboardColors.SafetyCriticalDark,
    onError = OnboardColors.SafetyCriticalBgDark
)

@Composable
fun OnboardTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = OnboardTypography,
        content = content
    )
}
