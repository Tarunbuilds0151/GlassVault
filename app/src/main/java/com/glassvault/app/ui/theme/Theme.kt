package com.glassvault.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object VaultColors {
    // Luminous Light iOS Frosted Glass Palette
    val PearlCanvas = Color(0xFFF4F5F8)
    val PureWhiteGlow = Color(0xFFFFFFFF)
    val GlassTopFill = Color(0xD9FFFFFF)      // #FFFFFF @ 85%
    val GlassBottomFill = Color(0xC2FFFFFF)   // #FFFFFF @ 76%
    val GlassSheen = Color(0xEBFFFFFF)        // #FFFFFF @ 92%
    val GlassRimBright = Color(0xE6FFFFFF)    // #FFFFFF @ 90%
    val GlassRimDim = Color(0x80E2E5EC)       // #E2E5EC @ 50%

    val CardWhite = Color(0xFFFFFFFF)
    val CardHairline = Color(0xFFE8EAF0)
    val DividerHairline = Color(0xFFEFEFF4)
    val SegmentedTrack = Color(0xFFE6E8EE)
    val AmbientShadow = Color(0x0F000000)     // Black @ 6%

    val TextPrimary = Color(0xFF111114)
    val TextSecondary = Color(0xFF4A4D57)
    val TextMuted = Color(0xFF868994)
    val IconCharcoal = Color(0xFF1C1C1E)
    val IconSilver = Color(0xFFA1A5B0)

    // Matte Obsidian Primary Action Pill
    val ObsidianCtaTop = Color(0xFF2A2A2F)
    val ObsidianCtaBottom = Color(0xFF1C1C1F)

    // Vibrant Translucent iOS Category Palette
    val CatPhotos = Color(0xFF38A1FF)         // Sky Azure
    val CatAudio = Color(0xFF6366F1)          // Periwinkle Indigo
    val CatVideos = Color(0xFFC04CFD)         // Vivid Purple
    val CatDocuments = Color(0xFFF43F5E)      // Coral Red
    val CatCache = Color(0xFFFB923C)          // Warm Amber
    val AccentEmerald = Color(0xFF10B981)

    // Full-screen Photo Viewer Dark Backdrop
    val PhotoBackdrop = Color(0xFF0A0A0C)
}

val LocalEnhancedBlur = staticCompositionLocalOf { false }

private val LightPalette = lightColorScheme(
    primary = VaultColors.ObsidianCtaBottom,
    onPrimary = Color.White,
    secondary = VaultColors.CatPhotos,
    onSecondary = Color.White,
    background = VaultColors.PearlCanvas,
    onBackground = VaultColors.TextPrimary,
    surface = VaultColors.CardWhite,
    onSurface = VaultColors.TextPrimary,
    surfaceVariant = Color(0xFFECEEF3),
    onSurfaceVariant = VaultColors.TextMuted,
    error = VaultColors.CatDocuments
)

private val VaultTypography = Typography(
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        letterSpacing = (-0.4).sp,
        color = VaultColors.TextPrimary
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        letterSpacing = (-0.2).sp,
        color = VaultColors.TextPrimary
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        color = VaultColors.TextPrimary
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        color = VaultColors.TextPrimary
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        color = VaultColors.TextMuted
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        color = VaultColors.TextMuted
    )
)

@Composable
fun GlassVaultTheme(
    enhancedBlur: Boolean = false,
    content: @Composable () -> Unit
) {
    val reducedMotion = rememberReducedMotion()
    CompositionLocalProvider(
        LocalEnhancedBlur provides enhancedBlur,
        LocalReducedMotion provides reducedMotion
    ) {
        MaterialTheme(
            colorScheme = LightPalette,
            typography = VaultTypography,
            content = content
        )
    }
}
