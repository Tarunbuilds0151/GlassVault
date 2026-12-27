package com.glassvault.app.ui.theme

import android.app.Activity
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.glassvault.app.model.ThemeMode

@Immutable
data class GlassPalette(
    val isDark: Boolean,
    val canvas: Color,
    val canvasGlowPrimary: Color,
    val canvasGlowSecondary: Color,
    val cardBg: Color,
    val cardBorder: Color,
    val divider: Color,
    val glassTopFill: Color,
    val glassBottomFill: Color,
    val glassSheen: Color,
    val glassRimBright: Color,
    val glassRimDim: Color,
    val glassRefractionBottom: Color,
    val dockTopFill: Color,
    val dockBottomFill: Color,
    val dockIndicatorBg: Color,
    val dockIndicatorRimTop: Color,
    val dockIndicatorRimBottom: Color,
    val dockShadow: Color,
    val ambientShadow: Color,
    val segmentedTrack: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val iconPrimary: Color,
    val iconMuted: Color,
    val ctaBgTop: Color,
    val ctaBgBottom: Color,
    val ctaText: Color,
    val ctaBorder: Color,
    val folderBackTop: Color,
    val folderBackBottom: Color,
    val folderPocketTop: Color,
    val folderPocketBottom: Color,
    val folderLipHighlight: Color,
    val folderSheetNeutral: Color,
    val progressTrack: Color,
    val sheetTopFill: Color,
    val sheetBottomFill: Color,
    val sheetHandle: Color,
    val sheetScrim: Color,
    val shimmerBase: Color,
    val shimmerHighlight: Color,
    val heroGlow: Color
)

object VaultColors {
    // Vibrant Translucent iOS Category Palette
    val CatPhotos = Color(0xFF38A1FF)         // Sky Azure
    val CatAudio = Color(0xFF6366F1)          // Periwinkle Indigo
    val CatVideos = Color(0xFFC04CFD)         // Vivid Purple
    val CatDocuments = Color(0xFFF43F5E)      // Coral Red
    val CatCache = Color(0xFFFB923C)          // Warm Amber
    val AccentEmerald = Color(0xFF10B981)
    val PhotoBackdrop = Color(0xFF0A0A0C)

    val LightStudio = GlassPalette(
        isDark = false,
        canvas = Color(0xFFECEFF5),
        canvasGlowPrimary = Color(0xFFFFFFFF),
        canvasGlowSecondary = Color(0x99F8FAFF),
        cardBg = Color(0xFFFFFFFF),
        cardBorder = Color(0xFFD8DFEB),
        divider = Color(0xFFE6EAF2),
        glassTopFill = Color(0xE8FFFFFF),
        glassBottomFill = Color(0xD4FFFFFF),
        glassSheen = Color(0xF5FFFFFF),
        glassRimBright = Color(0xFFFFFFFF),
        glassRimDim = Color(0xB8D8DFEB),
        glassRefractionBottom = Color(0x66C7D1E2),
        dockTopFill = Color(0xB8FFFFFF),       // #FFFFFF @ 72%
        dockBottomFill = Color(0xAEF7F9FD),
        dockIndicatorBg = Color(0xFFFFFFFF),
        dockIndicatorRimTop = Color(0xFFFFFFFF),
        dockIndicatorRimBottom = Color(0x99D8DFEB),
        dockShadow = Color(0x1A0F172A),
        ambientShadow = Color(0x140F172A),     // ~8% soft diffused shadow
        segmentedTrack = Color(0xFFE1E5EE),
        textPrimary = Color(0xFF111318),
        textSecondary = Color(0xFF424754),
        textMuted = Color(0xFF6B7280),
        iconPrimary = Color(0xFF16181F),
        iconMuted = Color(0xFF8C94A3),
        ctaBgTop = Color(0xFF282A31),
        ctaBgBottom = Color(0xFF14151A),
        ctaText = Color(0xFFFFFFFF),
        ctaBorder = Color(0x28FFFFFF),
        folderBackTop = Color(0xFFDDE1E8),
        folderBackBottom = Color(0xFFCCD2DC),
        folderPocketTop = Color(0xFAFFFFFF),
        folderPocketBottom = Color(0xECF3F5F8),
        folderLipHighlight = Color(0xFFFFFFFF),
        folderSheetNeutral = Color(0xF5FFFFFF),
        progressTrack = Color(0xFFE1E6F0),
        sheetTopFill = Color(0xFAFFFFFF),
        sheetBottomFill = Color(0xF2F3F5FA),
        sheetHandle = Color(0xFFCBD2E0),
        sheetScrim = Color(0x470F172A),
        shimmerBase = Color(0xFFE2E6EF),
        shimmerHighlight = Color(0xFFF9FAFD),
        heroGlow = Color(0x2038A1FF)
    )

    val ObsidianDark = GlassPalette(
        isDark = true,
        canvas = Color(0xFF07080D),
        canvasGlowPrimary = Color(0xFF131C3A),
        canvasGlowSecondary = Color(0xFF11182F),
        cardBg = Color(0xD1151926),            // #151926 @ 82%
        cardBorder = Color(0x29FFFFFF),        // White @ 16%
        divider = Color(0x14FFFFFF),
        glassTopFill = Color(0xD91A1F30),
        glassBottomFill = Color(0xD1121624),
        glassSheen = Color(0x24FFFFFF),
        glassRimBright = Color(0x29FFFFFF),    // White @ 16%
        glassRimDim = Color(0x0AFFFFFF),       // White @ 4%
        glassRefractionBottom = Color(0x14FFFFFF),
        dockTopFill = Color(0xB81B2030),       // #1B2030 @ 72%
        dockBottomFill = Color(0xB8111522),
        dockIndicatorBg = Color(0x30FFFFFF),
        dockIndicatorRimTop = Color(0x4DFFFFFF),
        dockIndicatorRimBottom = Color(0x10FFFFFF),
        dockShadow = Color(0x99000000),
        ambientShadow = Color(0x66000000),
        segmentedTrack = Color(0xFF181D2B),
        textPrimary = Color(0xFFFFFFFF),
        textSecondary = Color(0xFFC2C8D8),
        textMuted = Color(0xFF8E94A5),
        iconPrimary = Color(0xFFFFFFFF),
        iconMuted = Color(0xFF7B8296),
        ctaBgTop = Color(0xFFFFFFFF),
        ctaBgBottom = Color(0xFFE7EBF3),
        ctaText = Color(0xFF111318),
        ctaBorder = Color(0x40FFFFFF),
        folderBackTop = Color(0xFF282B34),
        folderBackBottom = Color(0xFF1B1E25),
        folderPocketTop = Color(0xF020232B),
        folderPocketBottom = Color(0xF013151B),
        folderLipHighlight = Color(0x5CE8ECF5),
        folderSheetNeutral = Color(0x3DE8ECF4),
        progressTrack = Color(0xFF23293B),
        sheetTopFill = Color(0xF5151A28),
        sheetBottomFill = Color(0xFA0C0F19),
        sheetHandle = Color(0x47FFFFFF),
        sheetScrim = Color(0x99000000),
        shimmerBase = Color(0xFF161B29),
        shimmerHighlight = Color(0xFF22293D),
        heroGlow = Color(0x3038A1FF)
    )
}

val LocalEnhancedBlur = staticCompositionLocalOf { false }
val LocalGlassPalette = staticCompositionLocalOf { VaultColors.LightStudio }

val GlassColors: GlassPalette
    @Composable
    @ReadOnlyComposable
    get() = LocalGlassPalette.current

@Composable
private fun animatePalette(target: GlassPalette): GlassPalette {
    val spec = tween<Color>(durationMillis = 260)
    val canvas by animateColorAsState(target.canvas, spec, label = "cCanvas")
    val glow1 by animateColorAsState(target.canvasGlowPrimary, spec, label = "cGlow1")
    val glow2 by animateColorAsState(target.canvasGlowSecondary, spec, label = "cGlow2")
    val cardBg by animateColorAsState(target.cardBg, spec, label = "cCardBg")
    val cardBorder by animateColorAsState(target.cardBorder, spec, label = "cCardBorder")
    val divider by animateColorAsState(target.divider, spec, label = "cDivider")
    val glassTop by animateColorAsState(target.glassTopFill, spec, label = "cGlassTop")
    val glassBot by animateColorAsState(target.glassBottomFill, spec, label = "cGlassBot")
    val dockTop by animateColorAsState(target.dockTopFill, spec, label = "cDockTop")
    val dockBot by animateColorAsState(target.dockBottomFill, spec, label = "cDockBot")
    val dockIndBg by animateColorAsState(target.dockIndicatorBg, spec, label = "cDockInd")
    val textPrimary by animateColorAsState(target.textPrimary, spec, label = "cTxtP")
    val textSecondary by animateColorAsState(target.textSecondary, spec, label = "cTxtS")
    val textMuted by animateColorAsState(target.textMuted, spec, label = "cTxtM")
    val iconPrimary by animateColorAsState(target.iconPrimary, spec, label = "cIcoP")
    val iconMuted by animateColorAsState(target.iconMuted, spec, label = "cIcoM")
    val ctaTop by animateColorAsState(target.ctaBgTop, spec, label = "cCtaT")
    val ctaBot by animateColorAsState(target.ctaBgBottom, spec, label = "cCtaB")
    val ctaText by animateColorAsState(target.ctaText, spec, label = "cCtaTxt")
    val track by animateColorAsState(target.segmentedTrack, spec, label = "cTrack")
    val progressTrack by animateColorAsState(target.progressTrack, spec, label = "cProg")

    return target.copy(
        canvas = canvas,
        canvasGlowPrimary = glow1,
        canvasGlowSecondary = glow2,
        cardBg = cardBg,
        cardBorder = cardBorder,
        divider = divider,
        glassTopFill = glassTop,
        glassBottomFill = glassBot,
        dockTopFill = dockTop,
        dockBottomFill = dockBot,
        dockIndicatorBg = dockIndBg,
        textPrimary = textPrimary,
        textSecondary = textSecondary,
        textMuted = textMuted,
        iconPrimary = iconPrimary,
        iconMuted = iconMuted,
        ctaBgTop = ctaTop,
        ctaBgBottom = ctaBot,
        ctaText = ctaText,
        segmentedTrack = track,
        progressTrack = progressTrack
    )
}

private fun typographyFor(textPrimary: Color, textMuted: Color): Typography = Typography(
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        letterSpacing = (-0.4).sp,
        color = textPrimary
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        letterSpacing = (-0.2).sp,
        color = textPrimary
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        color = textPrimary
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        color = textPrimary
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        color = textMuted
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        color = textMuted
    )
)

@Composable
fun GlassVaultTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    enhancedBlur: Boolean = false,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val isDark = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> systemDark
    }
    val reducedMotion = rememberReducedMotion()
    val rawPalette = if (isDark) VaultColors.ObsidianDark else VaultColors.LightStudio
    val palette = if (reducedMotion) rawPalette else animatePalette(rawPalette)

    val view = LocalView.current
    SideEffect {
        val window = (view.context as? Activity)?.window ?: return@SideEffect
        val controller = WindowCompat.getInsetsController(window, view)
        controller.isAppearanceLightStatusBars = !isDark
        controller.isAppearanceLightNavigationBars = !isDark
    }

    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = VaultColors.CatPhotos,
            onPrimary = Color.White,
            secondary = VaultColors.CatAudio,
            onSecondary = Color.White,
            background = palette.canvas,
            onBackground = palette.textPrimary,
            surface = palette.cardBg,
            onSurface = palette.textPrimary,
            surfaceVariant = Color(0xFF1D2233),
            onSurfaceVariant = palette.textMuted,
            error = VaultColors.CatDocuments
        )
    } else {
        lightColorScheme(
            primary = palette.ctaBgBottom,
            onPrimary = Color.White,
            secondary = VaultColors.CatPhotos,
            onSecondary = Color.White,
            background = palette.canvas,
            onBackground = palette.textPrimary,
            surface = palette.cardBg,
            onSurface = palette.textPrimary,
            surfaceVariant = Color(0xFFE3E7F0),
            onSurfaceVariant = palette.textMuted,
            error = VaultColors.CatDocuments
        )
    }

    CompositionLocalProvider(
        LocalEnhancedBlur provides enhancedBlur,
        LocalReducedMotion provides reducedMotion,
        LocalGlassPalette provides palette
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typographyFor(palette.textPrimary, palette.textMuted),
            content = content
        )
    }
}
