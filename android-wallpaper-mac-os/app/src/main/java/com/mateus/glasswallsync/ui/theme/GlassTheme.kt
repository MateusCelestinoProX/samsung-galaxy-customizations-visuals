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
    val Black = Color(0xFF000000)
    val Surface = Color(0xFF0A0A0C)
    val SurfaceAlt = Color(0xFF121215)
    val Hairline = Color(0xFF222226)

    val TextPrimary = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFFB0B0B6)
    val TextTertiary = Color(0xFF6E6E73)

    // Kept for backwards reference compatibility across screens
    val AppleBlue = Color(0xFFFFFFFF)
    val AppleCyan = Color(0xFFB0B0B6)
    val AppleMint = Color(0xFF22C55E)
    val AppleAmber = Color(0xFFEAB308)
    val AppleIndigo = Color(0xFFFFFFFF)
}

private val MinimalColorScheme = darkColorScheme(
    primary = Color.White,
    secondary = Color(0xFFB0B0B6),
    tertiary = Color(0xFF22C55E),
    background = Color.Black,
    surface = Color(0xFF0A0A0C),
    onPrimary = Color.Black,
    onBackground = Color.White,
    onSurface = Color.White
)

private val MinimalTypography = Typography(
    headlineMedium = TextStyle(
        fontSize = 22.sp,
        lineHeight = 28.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.4).sp,
        color = GlassColors.TextPrimary
    ),
    titleLarge = TextStyle(
        fontSize = 17.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.2).sp,
        color = GlassColors.TextPrimary
    ),
    titleMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Medium,
        color = GlassColors.TextPrimary
    ),
    bodyMedium = TextStyle(
        fontSize = 13.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.Normal,
        color = GlassColors.TextSecondary
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Normal,
        color = GlassColors.TextTertiary
    ),
    labelSmall = TextStyle(
        fontSize = 11.sp,
        lineHeight = 14.sp,
        fontWeight = FontWeight.Medium,
        color = GlassColors.TextSecondary
    )
)

@Composable
fun GlassWallTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MinimalColorScheme,
        typography = MinimalTypography,
        content = content
    )
}
