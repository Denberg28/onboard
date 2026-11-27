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

// UI — Theme colors
// Edit these authoritative palette tokens to adjust brand, surface, outline, and safety colors globally.
// Verify WCAG AA contrast (>= 4.5:1 for normal text) in both Light and Dark schemes after edits.
object OnboardColors {
    val CobaltLight = Color(0xFF155EEF)
    val CobaltDark = Color(0xFF60A5FA)
    val CobaltContainerLight = Color(0xFFEFF6FF)
    val CobaltContainerDark = Color(0xFF172554)

    val BackgroundLight = Color(0xFFF8FAFC)
    val SurfaceLight = Color(0xFFFFFFFF)
    val SurfaceVariantLight = Color(0xFFF1F5F9)
    val OutlineLight = Color(0xFFE2E8F0)
    val OnSurfaceLight = Color(0xFF0F172A)
    val OnSurfaceMutedLight = Color(0xFF475569)

    val BackgroundDark = Color(0xFF0B1120)
    val SurfaceDark = Color(0xFF111827)
    val SurfaceVariantDark = Color(0xFF1E293B)
    val OutlineDark = Color(0xFF334155)
    val OnSurfaceDark = Color(0xFFF8FAFC)
    val OnSurfaceMutedDark = Color(0xFF94A3B8)

    val SafetyCritical = Color(0xFFDC2626)
    val SafetyCriticalBgLight = Color(0xFFFEF2F2)
    val SafetyCriticalBgDark = Color(0xFF450A0A)

    val CautionAmber = Color(0xFFD97706)
    val CautionAmberBgLight = Color(0xFFFFFBEB)
    val CautionAmberBgDark = Color(0xFF451A03)

    val VerifiedEmerald = Color(0xFF059669)
    val VerifiedEmeraldBgLight = Color(0xFFECFDF5)
    val VerifiedEmeraldBgDark = Color(0xFF064E3B)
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
    primary = OnboardColors.CobaltLight,
    onPrimary = Color.White,
    primaryContainer = OnboardColors.CobaltContainerLight,
    onPrimaryContainer = Color(0xFF1E3A8A),
    secondary = Color(0xFF0284C7),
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
    primary = OnboardColors.CobaltDark,
    onPrimary = Color(0xFF0B1120),
    primaryContainer = OnboardColors.CobaltContainerDark,
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = Color(0xFF38BDF8),
    onSecondary = Color(0xFF0B1120),
    background = OnboardColors.BackgroundDark,
    onBackground = OnboardColors.OnSurfaceDark,
    surface = OnboardColors.SurfaceDark,
    onSurface = OnboardColors.OnSurfaceDark,
    surfaceVariant = OnboardColors.SurfaceVariantDark,
    onSurfaceVariant = OnboardColors.OnSurfaceMutedDark,
    outlineVariant = OnboardColors.OutlineDark,
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A)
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
