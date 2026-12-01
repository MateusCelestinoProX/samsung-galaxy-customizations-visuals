package com.mateus.glasswallsync.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object GlassColors {
    val White = Color(0xFFFFFFFF)
    val TextPrimary = Color(0xFFF7F9FC)
    val TextSecondary = Color(0xCCEEF2F8)
    val TextTertiary = Color(0x8CE2E8F0)

    val GlassSurfaceTop = Color(0x38FFFFFF)
    val GlassSurfaceBottom = Color(0x14FFFFFF)
    val GlassDarkFrost = Color(0x4D0D1321)

    val RimHighlight = Color(0x8FFFFFFF)
    val RimMid = Color(0x28FFFFFF)
    val RimBottom = Color(0x52FFFFFF)

    val AppleBlue = Color(0xFF4DA3FF)
    val AppleCyan = Color(0xFF64D2FF)
    val AppleMint = Color(0xFF34D399)
    val AppleAmber = Color(0xFFFBBF24)
    val AppleIndigo = Color(0xFF818CF8)
}

private val GlassColorScheme = darkColorScheme(
    primary = GlassColors.AppleBlue,
    secondary = GlassColors.AppleCyan,
    tertiary = GlassColors.AppleMint,
    background = Color(0xFF070B14),
    surface = Color(0x22FFFFFF),
    onPrimary = Color.White,
    onBackground = GlassColors.TextPrimary,
    onSurface = GlassColors.TextPrimary
)

private val GlassTypography = Typography(
    headlineMedium = TextStyle(
        fontSize = 28.sp,
        lineHeight = 34.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.5).sp,
        color = GlassColors.TextPrimary
    ),
    titleLarge = TextStyle(
        fontSize = 20.sp,
        lineHeight = 26.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.2).sp,
        color = GlassColors.TextPrimary
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.SemiBold,
        color = GlassColors.TextPrimary
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Normal,
        color = GlassColors.TextSecondary
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Medium,
        color = GlassColors.TextSecondary
    ),
    labelSmall = TextStyle(
        fontSize = 11.sp,
        lineHeight = 14.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.2.sp,
        color = GlassColors.TextPrimary
    )
)

@Composable
fun GlassWallTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GlassColorScheme,
        typography = GlassTypography,
        content = content
    )
}
