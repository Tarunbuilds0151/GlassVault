package com.glassvault.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object VaultColors {
    val ObsidianCanvas = Color(0xFF07080D)
    val SapphireGlow = Color(0xFF111936)
    val GlassTopFill = Color(0xB8181C2C)      // #181C2C @ 72%
    val GlassBottomFill = Color(0xD10F121D)   // #0F121D @ 82%
    val GlassSheen = Color(0x14FFFFFF)        // White @ 8%
    val GlassRimBright = Color(0x38FFFFFF)    // White @ 22%
    val GlassRimDim = Color(0x0AFFFFFF)       // White @ 4%

    val TextPrimary = Color(0xFFFFFFFF)
    val TextMuted = Color(0xFF8E94A5)
    val TextIce = Color(0xFFB8C2E0)
    val TextSubtleBlue = Color(0xFFA8B3D1)

    val HeroBlueDeep = Color(0xFF12172C)
    val HeroBlueDark = Color(0xFF1B2754)
    val HeroBlueMid = Color(0xFF3850A8)

    val AmberCtaStart = Color(0xFFC83E24)
    val AmberCtaMid = Color(0xFFF07238)
    val AmberCtaEnd = Color(0xFFA82E1C)

    val AccentBlue = Color(0xFF5694FF)
    val AccentCyan = Color(0xFF3CD2D8)
    val AccentViolet = Color(0xFFA27BFF)
    val AccentCoral = Color(0xFFFF6D5A)
    val AccentEmerald = Color(0xFF4BE0A8)
    val AccentAmber = Color(0xFFFFB24A)
}

val LocalEnhancedBlur = staticCompositionLocalOf { false }

private val DarkPalette = darkColorScheme(
    primary = VaultColors.HeroBlueMid,
    onPrimary = VaultColors.TextPrimary,
    secondary = VaultColors.AmberCtaMid,
    onSecondary = VaultColors.TextPrimary,
    background = VaultColors.ObsidianCanvas,
    onBackground = VaultColors.TextPrimary,
    surface = Color(0xFF0E111C),
    onSurface = VaultColors.TextPrimary,
    surfaceVariant = Color(0xFF181C2C),
    onSurfaceVariant = VaultColors.TextMuted,
    error = VaultColors.AccentCoral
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
            colorScheme = DarkPalette,
            typography = VaultTypography,
            content = content
        )
    }
}
