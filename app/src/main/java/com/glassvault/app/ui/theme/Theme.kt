package com.glassvault.app.ui.theme

import android.app.Activity
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalView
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
    val heroGlow: Color,
    val accentPrimary: Color,
    val accentSuccess: Color,
    val accentDanger: Color,
    val catPhotos: Color,
    val catAudio: Color,
    val catVideos: Color,
    val catDocuments: Color,
    val catCache: Color
)

fun contrastTintFor(background: Color): Color =
    if (background.luminance() > 0.45f) Color(0xFF0A0A0A) else Color.White

object VaultColors {
    val PhotoBackdrop = Color(0xFF050505)

    // Vibrant iOS Translucent Category Accents (used when "With Colors" is selected)
    val ColorPhotos = Color(0xFF38A1FF)
    val ColorVideos = Color(0xFFC04CFD)
    val ColorDocuments = Color(0xFFF43F5E)
    val ColorAudio = Color(0xFF6366F1)
    val ColorCache = Color(0xFFFB923C)
    val ColorSuccess = Color(0xFF10B981)

    // Titanium Grey Theme (Main / Light mode)
    val LightStudio = GlassPalette(
        isDark = false,
        canvas = Color(0xFFDDE0E5),
        canvasGlowPrimary = Color(0xFFECEEF1),
        canvasGlowSecondary = Color(0x99CFD3DA),
        cardBg = Color(0xFFF0F2F5),
        cardBorder = Color(0xFFC5CAD2),
        divider = Color(0xFFD4D8DF),
        glassTopFill = Color(0xE6EEF0F3),
        glassBottomFill = Color(0xD8E2E5EA),
        glassSheen = Color(0xCCFFFFFF),
        glassRimBright = Color(0xE6FFFFFF),
        glassRimDim = Color(0xFFBFC5CE),
        glassRefractionBottom = Color(0x529EA6B3),
        dockTopFill = Color(0xCCF2F3F6),
        dockBottomFill = Color(0xC2DFE3E9),
        dockIndicatorBg = Color(0xFFF8F9FA),
        dockIndicatorRimTop = Color(0xFFFFFFFF),
        dockIndicatorRimBottom = Color(0xB8C5CBD4),
        dockShadow = Color(0x2614171D),
        ambientShadow = Color(0x1F14171D),
        segmentedTrack = Color(0xFFCFD3DA),
        textPrimary = Color(0xFF14161A),
        textSecondary = Color(0xFF3F444D),
        textMuted = Color(0xFF606670),
        iconPrimary = Color(0xFF181A1F),
        iconMuted = Color(0xFF727882),
        ctaBgTop = Color(0xFF2E3138),
        ctaBgBottom = Color(0xFF17191D),
        ctaText = Color(0xFFF5F6F8),
        ctaBorder = Color(0x2BFFFFFF),
        folderBackTop = Color(0xFFC8CDD6),
        folderBackBottom = Color(0xFFB7BDC7),
        folderPocketTop = Color(0xF5F3F4F6),
        folderPocketBottom = Color(0xECE5E8ED),
        folderLipHighlight = Color(0xE6FFFFFF),
        folderSheetNeutral = Color(0xEDF0F2F5),
        progressTrack = Color(0xFFCFD4DC),
        sheetTopFill = Color(0xF7F1F2F4),
        sheetBottomFill = Color(0xF2E2E5EA),
        sheetHandle = Color(0xFFB5BBC4),
        sheetScrim = Color(0x52121418),
        shimmerBase = Color(0xFFD2D6DD),
        shimmerHighlight = Color(0xFFEBEDF1),
        heroGlow = Color(0x245C6470),
        accentPrimary = Color(0xFF2F343D),
        accentSuccess = Color(0xFF454C58),
        accentDanger = Color(0xFF25282E),
        catPhotos = Color(0xFF2B2F36),
        catAudio = Color(0xFF4D5460),
        catVideos = Color(0xFF6E7684),
        catDocuments = Color(0xFF8F97A4),
        catCache = Color(0xFFB2B8C2)
    )

    // Pure Monochromatic Dark Theme
    val ObsidianDark = GlassPalette(
        isDark = true,
        canvas = Color(0xFF050505),
        canvasGlowPrimary = Color(0xFF1A1A1A),
        canvasGlowSecondary = Color(0xFF121212),
        cardBg = Color(0xD9121212),
        cardBorder = Color(0x2BFFFFFF),
        divider = Color(0x18FFFFFF),
        glassTopFill = Color(0xDF181818),
        glassBottomFill = Color(0xD90E0E0E),
        glassSheen = Color(0x29FFFFFF),
        glassRimBright = Color(0x38FFFFFF),
        glassRimDim = Color(0x0DFFFFFF),
        glassRefractionBottom = Color(0x1AFFFFFF),
        dockTopFill = Color(0xC2171717),
        dockBottomFill = Color(0xC20C0C0C),
        dockIndicatorBg = Color(0x2EFFFFFF),
        dockIndicatorRimTop = Color(0x52FFFFFF),
        dockIndicatorRimBottom = Color(0x14FFFFFF),
        dockShadow = Color(0xB3000000),
        ambientShadow = Color(0x80000000),
        segmentedTrack = Color(0xFF151515),
        textPrimary = Color(0xFFFFFFFF),
        textSecondary = Color(0xFFD0D0D0),
        textMuted = Color(0xFF8C8C8C),
        iconPrimary = Color(0xFFFFFFFF),
        iconMuted = Color(0xFF7A7A7A),
        ctaBgTop = Color(0xFFFFFFFF),
        ctaBgBottom = Color(0xFFE0E0E0),
        ctaText = Color(0xFF080808),
        ctaBorder = Color(0x55FFFFFF),
        folderBackTop = Color(0xFF262626),
        folderBackBottom = Color(0xFF181818),
        folderPocketTop = Color(0xF21D1D1D),
        folderPocketBottom = Color(0xF2101010),
        folderLipHighlight = Color(0x5CFFFFFF),
        folderSheetNeutral = Color(0x3DFFFFFF),
        progressTrack = Color(0xFF242424),
        sheetTopFill = Color(0xF7141414),
        sheetBottomFill = Color(0xFA0A0A0A),
        sheetHandle = Color(0x4DFFFFFF),
        sheetScrim = Color(0xA6000000),
        shimmerBase = Color(0xFF141414),
        shimmerHighlight = Color(0xFF242424),
        heroGlow = Color(0x26FFFFFF),
        accentPrimary = Color(0xFFFFFFFF),
        accentSuccess = Color(0xFFD4D4D4),
        accentDanger = Color(0xFFA8A8A8),
        catPhotos = Color(0xFFF2F2F2),
        catAudio = Color(0xFFC7C7C7),
        catVideos = Color(0xFF969696),
        catDocuments = Color(0xFF666666),
        catCache = Color(0xFF3E3E3E)
    )
}

val LocalEnhancedBlur = staticCompositionLocalOf { false }
val LocalColorfulAccents = staticCompositionLocalOf { true }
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
    val accentPrimary by animateColorAsState(target.accentPrimary, spec, label = "cAccP")
    val accentSuccess by animateColorAsState(target.accentSuccess, spec, label = "cAccS")
    val accentDanger by animateColorAsState(target.accentDanger, spec, label = "cAccD")
    val catPhotos by animateColorAsState(target.catPhotos, spec, label = "cCatPh")
    val catAudio by animateColorAsState(target.catAudio, spec, label = "cCatAu")
    val catVideos by animateColorAsState(target.catVideos, spec, label = "cCatVi")
    val catDocuments by animateColorAsState(target.catDocuments, spec, label = "cCatDo")
    val catCache by animateColorAsState(target.catCache, spec, label = "cCatCa")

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
        progressTrack = progressTrack,
        accentPrimary = accentPrimary,
        accentSuccess = accentSuccess,
        accentDanger = accentDanger,
        catPhotos = catPhotos,
        catAudio = catAudio,
        catVideos = catVideos,
        catDocuments = catDocuments,
        catCache = catCache
    )
}

@Composable
fun GlassVaultTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    appFont: AppFont = AppFont.SF_PRO_TEXT,
    useColorfulAccents: Boolean = true,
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
    val basePalette = if (isDark) VaultColors.ObsidianDark else VaultColors.LightStudio
    val rawPalette = if (useColorfulAccents) {
        basePalette.copy(
            accentPrimary = VaultColors.ColorPhotos,
            accentSuccess = VaultColors.ColorSuccess,
            accentDanger = VaultColors.ColorDocuments,
            catPhotos = VaultColors.ColorPhotos,
            catAudio = VaultColors.ColorAudio,
            catVideos = VaultColors.ColorVideos,
            catDocuments = VaultColors.ColorDocuments,
            catCache = VaultColors.ColorCache
        )
    } else {
        basePalette
    }
    val palette = if (reducedMotion) rawPalette else animatePalette(rawPalette)
    val appTypography = buildAppTypography(appFont)

    val view = LocalView.current
    SideEffect {
        val window = (view.context as? Activity)?.window ?: return@SideEffect
        val controller = WindowCompat.getInsetsController(window, view)
        controller.isAppearanceLightStatusBars = !isDark
        controller.isAppearanceLightNavigationBars = !isDark
    }

    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = palette.accentPrimary,
            onPrimary = contrastTintFor(palette.accentPrimary),
            secondary = palette.catAudio,
            onSecondary = contrastTintFor(palette.catAudio),
            background = palette.canvas,
            onBackground = palette.textPrimary,
            surface = palette.cardBg,
            onSurface = palette.textPrimary,
            surfaceVariant = Color(0xFF1A1A1A),
            onSurfaceVariant = palette.textMuted,
            error = palette.accentDanger
        )
    } else {
        lightColorScheme(
            primary = palette.ctaBgBottom,
            onPrimary = Color.White,
            secondary = palette.accentPrimary,
            onSecondary = Color.White,
            background = palette.canvas,
            onBackground = palette.textPrimary,
            surface = palette.cardBg,
            onSurface = palette.textPrimary,
            surfaceVariant = Color(0xFFD2D6DD),
            onSurfaceVariant = palette.textMuted,
            error = palette.accentDanger
        )
    }

    CompositionLocalProvider(
        LocalEnhancedBlur provides enhancedBlur,
        LocalColorfulAccents provides useColorfulAccents,
        LocalReducedMotion provides reducedMotion,
        LocalGlassPalette provides palette
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = appTypography,
            content = content
        )
    }
}
