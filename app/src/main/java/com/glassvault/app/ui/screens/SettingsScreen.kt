package com.glassvault.app.ui.screens

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.glassvault.app.model.ThemeMode
import com.glassvault.app.ui.VaultUiState
import com.glassvault.app.ui.theme.AppFont
import com.glassvault.app.ui.theme.GlassColors
import com.glassvault.app.ui.theme.GlassSurfaceBox
import com.glassvault.app.ui.theme.LocalReducedMotion
import com.glassvault.app.ui.theme.MotionTokens
import com.glassvault.app.ui.theme.VaultColors
import com.glassvault.app.ui.theme.contrastTintFor
import com.glassvault.app.ui.theme.liquidDropletPress
import com.glassvault.app.ui.theme.rubberBandOffset
import com.glassvault.app.ui.theme.staggeredGlassReveal
import com.glassvault.app.ui.theme.toFontFamily
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    state: VaultUiState,
    onOpenPermissionSettings: () -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onColorfulAccentsChange: (Boolean) -> Unit,
    onAppFontChange: (AppFont) -> Unit,
    onToggleShowHidden: (Boolean) -> Unit,
    onToggleEnhancedBlur: (Boolean) -> Unit
) {
    val palette = GlassColors
    val uriHandler = LocalUriHandler.current
    val supportsRenderEffect = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val cardShape = remember { RoundedCornerShape(24.dp) }
    var showFontPicker by remember { mutableStateOf(false) }

    if (showFontPicker) {
        AppFontPickerSheet(
            currentFont = state.settings.appFont,
            onSelectFont = { font ->
                onAppFontChange(font)
            },
            onDismiss = { showFontPicker = false }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 12.dp,
            bottom = 112.dp + navBottom
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "settings_header", contentType = "header") {
            Text(
                text = "Settings",
                color = palette.textPrimary,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.6).sp
            )
        }

        // Theme, Accent Style & App Font Appearance Card
        item(key = "theme_card", contentType = "card") {
            GlassSurfaceBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .staggeredGlassReveal(index = 0),
                shape = cardShape,
                topColor = palette.cardBg,
                bottomColor = palette.cardBg,
                rimBright = palette.glassRimBright,
                rimDim = palette.cardBorder,
                shadowElevation = 8.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(palette.catAudio),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Contrast,
                                    contentDescription = null,
                                    tint = contrastTintFor(palette.catAudio),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(Modifier.width(14.dp))
                            Column {
                                Text(
                                    text = "Appearance",
                                    color = palette.textPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Choose Titanium Grey, Monochromatic Dark, or System",
                                    color = palette.textMuted,
                                    fontSize = 12.sp
                                )
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        ThemeSegmentedSelector(
                            current = state.settings.themeMode,
                            onSelect = onThemeModeChange
                        )
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = "Accent Style",
                            color = palette.textSecondary,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(start = 2.dp, bottom = 8.dp)
                        )
                        AccentStyleSegmentedSelector(
                            useColorfulAccents = state.settings.useColorfulAccents,
                            onSelect = onColorfulAccentsChange
                        )
                    }

                    HorizontalDivider(
                        thickness = 0.5.dp,
                        color = palette.divider,
                        modifier = Modifier.padding(start = 70.dp, end = 18.dp)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .liquidDropletPress(haptic = true, shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                            .clickable { showFontPicker = true }
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(palette.catPhotos),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.TextFields,
                                contentDescription = null,
                                tint = contrastTintFor(palette.catPhotos),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "App Font",
                                color = palette.textPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = state.settings.appFont.subtitle,
                                color = palette.textMuted,
                                fontSize = 12.sp
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = state.settings.appFont.displayName,
                                color = palette.textSecondary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "Choose font",
                                tint = palette.iconMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // Storage Permission Card
        item(key = "perm_card", contentType = "card") {
            GlassSurfaceBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .staggeredGlassReveal(index = 1)
                    .liquidDropletPress(haptic = true, shape = cardShape)
                    .clickable(onClick = onOpenPermissionSettings),
                shape = cardShape,
                topColor = palette.cardBg,
                bottomColor = palette.cardBg,
                rimBright = palette.glassRimBright,
                rimDim = palette.cardBorder,
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val permColor = if (state.hasPermission) palette.accentSuccess else palette.accentDanger
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(permColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Security,
                            contentDescription = null,
                            tint = contrastTintFor(permColor),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Storage Permission",
                            color = palette.textPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = if (state.hasPermission) {
                                "All local device files accessible • Tap to manage"
                            } else {
                                "Missing permission • Tap to grant access"
                            },
                            color = palette.textMuted,
                            fontSize = 12.sp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(permColor.copy(alpha = 0.16f))
                            .border(1.dp, permColor.copy(alpha = 0.34f), CircleShape)
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = if (state.hasPermission) "Granted" else "Missing",
                            color = permColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Toggle Cards
        item(key = "toggle_card", contentType = "card") {
            GlassSurfaceBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .staggeredGlassReveal(index = 2),
                shape = cardShape,
                topColor = palette.cardBg,
                bottomColor = palette.cardBg,
                rimBright = palette.glassRimBright,
                rimDim = palette.cardBorder,
                shadowElevation = 8.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    SettingsToggleRow(
                        icon = Icons.Rounded.Visibility,
                        iconBg = palette.catPhotos,
                        title = "Show Hidden Files",
                        subtitle = "Include dotfiles and hidden directories in scans",
                        checked = state.settings.showHiddenFiles,
                        enabled = true,
                        onCheckedChange = onToggleShowHidden
                    )
                    HorizontalDivider(
                        thickness = 0.5.dp,
                        color = palette.divider,
                        modifier = Modifier.padding(start = 70.dp, end = 18.dp)
                    )
                    SettingsToggleRow(
                        icon = Icons.Rounded.BlurOn,
                        iconBg = palette.catVideos,
                        title = "Enhanced Glass Blur",
                        subtitle = if (supportsRenderEffect) {
                            "Hardware RenderEffect blur on static glass (API 31+)"
                        } else {
                            "Uses crisp translucent fallback on Android < 12"
                        },
                        checked = state.settings.enhancedGlassBlur && supportsRenderEffect,
                        enabled = supportsRenderEffect,
                        onCheckedChange = onToggleEnhancedBlur
                    )
                }
            }
        }

        // Compact App Info Card
        item(key = "info_card", contentType = "card") {
            GlassSurfaceBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .staggeredGlassReveal(index = 3),
                shape = cardShape,
                topColor = palette.cardBg,
                bottomColor = palette.cardBg,
                rimBright = palette.glassRimBright,
                rimDim = palette.cardBorder,
                shadowElevation = 8.dp
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.catPhotos),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = contrastTintFor(palette.catPhotos),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "GlassVault v1.0",
                                color = palette.textPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "100% Local-Only • Zero Telemetry or Cloud Sync",
                                color = palette.textMuted,
                                fontSize = 12.sp
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    HorizontalDivider(thickness = 0.5.dp, color = palette.divider)
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                uriHandler.openUri("https://github.com/Tarunbuilds0151")
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Developed by Tarun Kumar",
                                color = palette.textPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "https://github.com/Tarunbuilds0151",
                                color = palette.accentPrimary,
                                fontSize = 12.sp
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = "Open GitHub",
                            tint = palette.iconMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemeSegmentedSelector(
    current: ThemeMode,
    onSelect: (ThemeMode) -> Unit
) {
    val palette = GlassColors
    val reducedMotion = LocalReducedMotion.current
    val modes = ThemeMode.entries
    val selectedIdx = modes.indexOf(current).coerceAtLeast(0)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp)
            .clip(CircleShape)
            .background(palette.segmentedTrack, CircleShape)
            .border(1.dp, palette.cardBorder, CircleShape)
            .padding(3.dp)
    ) {
        val segW = maxWidth / modes.size
        val thumbOffset by animateDpAsState(
            targetValue = segW * selectedIdx,
            animationSpec = if (reducedMotion) snap() else MotionTokens.dropletSpec(),
            label = "themeThumbOffset"
        )

        Box(
            modifier = Modifier
                .offset { IntOffset(thumbOffset.roundToPx(), 0) }
                .width(segW)
                .fillMaxHeight()
                .shadow(
                    elevation = 4.dp,
                    shape = CircleShape,
                    ambientColor = palette.ambientShadow,
                    spotColor = palette.ambientShadow
                )
                .clip(CircleShape)
                .background(if (palette.isDark) Color(0xFF2B2B2B) else Color(0xFFF8F9FA), CircleShape)
                .border(
                    1.dp,
                    if (palette.isDark) Color(0x38FFFFFF) else Color(0xE6FFFFFF),
                    CircleShape
                )
        )

        Row(modifier = Modifier.fillMaxSize()) {
            modes.forEach { mode ->
                val selected = mode == current
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onSelect(mode) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = mode.label,
                        color = if (selected) palette.textPrimary else palette.textMuted,
                        fontSize = 13.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun AccentStyleSegmentedSelector(
    useColorfulAccents: Boolean,
    onSelect: (Boolean) -> Unit
) {
    val palette = GlassColors
    val reducedMotion = LocalReducedMotion.current
    val options = remember { listOf(true to "With Colors", false to "Without Colors") }
    val selectedIdx = if (useColorfulAccents) 0 else 1

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp)
            .clip(CircleShape)
            .background(palette.segmentedTrack, CircleShape)
            .border(1.dp, palette.cardBorder, CircleShape)
            .padding(3.dp)
    ) {
        val segW = maxWidth / options.size
        val thumbOffset by animateDpAsState(
            targetValue = segW * selectedIdx,
            animationSpec = if (reducedMotion) snap() else MotionTokens.dropletSpec(),
            label = "accentThumbOffset"
        )

        Box(
            modifier = Modifier
                .offset { IntOffset(thumbOffset.roundToPx(), 0) }
                .width(segW)
                .fillMaxHeight()
                .shadow(
                    elevation = 4.dp,
                    shape = CircleShape,
                    ambientColor = palette.ambientShadow,
                    spotColor = palette.ambientShadow
                )
                .clip(CircleShape)
                .background(if (palette.isDark) Color(0xFF2B2B2B) else Color(0xFFF8F9FA), CircleShape)
                .border(
                    1.dp,
                    if (palette.isDark) Color(0x38FFFFFF) else Color(0xE6FFFFFF),
                    CircleShape
                )
        )

        Row(modifier = Modifier.fillMaxSize()) {
            options.forEach { (colorful, label) ->
                val selected = colorful == useColorfulAccents
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onSelect(colorful) },
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (colorful) {
                            Row(horizontalArrangement = Arrangement.spacedBy((-3).dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(VaultColors.ColorPhotos)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(VaultColors.ColorVideos)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(VaultColors.ColorDocuments)
                                )
                            }
                        } else {
                            Row(horizontalArrangement = Arrangement.spacedBy((-3).dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(if (palette.isDark) Color(0xFFE5E5E5) else Color(0xFF2B2F36))
                                )
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(if (palette.isDark) Color(0xFF969696) else Color(0xFF6E7684))
                                )
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(if (palette.isDark) Color(0xFF525252) else Color(0xFFB2B8C2))
                                )
                            }
                        }
                        Text(
                            text = label,
                            color = if (selected) palette.textPrimary else palette.textMuted,
                            fontSize = 12.5.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AppFontPickerSheet(
    currentFont: AppFont,
    onSelectFont: (AppFont) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = GlassColors
    val reducedMotion = LocalReducedMotion.current
    val scope = rememberCoroutineScope()
    val enterScale = remember { Animatable(if (reducedMotion) 1f else 0.94f) }
    val backdropAlpha = remember { Animatable(0f) }
    val sheetOffsetY = remember { Animatable(if (reducedMotion) 0f else 420f) }
    var rawDragY by remember { mutableFloatStateOf(0f) }
    var isClosing by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        launch { backdropAlpha.animateTo(1f, tween(200)) }
        launch {
            if (reducedMotion) {
                enterScale.snapTo(1f)
                sheetOffsetY.snapTo(0f)
            } else {
                launch { enterScale.animateTo(1f, MotionTokens.SpringFluid) }
                launch { sheetOffsetY.animateTo(0f, MotionTokens.SpringFluid) }
            }
        }
    }

    fun dismissFast() {
        if (isClosing) return
        isClosing = true
        scope.launch {
            launch { backdropAlpha.animateTo(0f, tween(160)) }
            launch {
                if (reducedMotion) {
                    sheetOffsetY.snapTo(0f)
                } else {
                    launch { enterScale.animateTo(0.95f, tween(160)) }
                    launch { sheetOffsetY.animateTo(480f, tween(160)) }
                }
            }
        }.invokeOnCompletion { onDismiss() }
    }

    val nestedConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (source == NestedScrollSource.UserInput && rawDragY != 0f) {
                    val nextRaw = rawDragY + available.y
                    if ((rawDragY > 0f && available.y < 0f) || (rawDragY < 0f && available.y > 0f)) {
                        val consumedY = if (rawDragY > 0f) maxOf(available.y, -rawDragY) else minOf(available.y, -rawDragY)
                        rawDragY = nextRaw.let { if ((rawDragY > 0f && it < 0f) || (rawDragY < 0f && it > 0f)) 0f else it }
                        val displayY = if (rawDragY < 0f) rubberBandOffset(rawDragY) else rawDragY
                        scope.launch { sheetOffsetY.snapTo(displayY) }
                        return Offset(0f, consumedY)
                    }
                }
                return Offset.Zero
            }

            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (source == NestedScrollSource.UserInput && available.y != 0f) {
                    rawDragY += available.y
                    val displayY = if (rawDragY < 0f) rubberBandOffset(rawDragY) else rawDragY
                    scope.launch { sheetOffsetY.snapTo(displayY) }
                    return Offset(0f, available.y)
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (rawDragY != 0f) {
                    val projected = rawDragY + (available.y / 1000f) * 0.992f / (1f - 0.992f)
                    if (rawDragY > 0f && (projected > 220f || available.y > 850f || rawDragY > 170f)) {
                        dismissFast()
                    } else {
                        rawDragY = 0f
                        sheetOffsetY.animateTo(0f, if (reducedMotion) snap() else MotionTokens.DropletSpring, available.y)
                    }
                    return available
                }
                return Velocity.Zero
            }
        }
    }

    val sheetShape = remember { RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp) }
    val rowGroupShape = remember { RoundedCornerShape(20.dp) }

    Dialog(
        onDismissRequest = ::dismissFast,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        BackHandler { dismissFast() }

        val dragProgress = (sheetOffsetY.value.coerceAtLeast(0f) / 500f).coerceIn(0f, 1f)
        val dimAlpha = (palette.sheetScrim.alpha * backdropAlpha.value * (1f - dragProgress * 0.7f)).coerceIn(0f, 0.7f)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = dimAlpha))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { dismissFast() },
            contentAlignment = Alignment.BottomCenter
        ) {
            GlassSurfaceBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        translationY = sheetOffsetY.value
                        scaleX = enterScale.value
                        scaleY = enterScale.value
                    }
                    .nestedScroll(nestedConnection)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {},
                shape = sheetShape,
                topColor = palette.sheetTopFill,
                bottomColor = palette.sheetBottomFill,
                rimBright = palette.glassRimBright,
                rimDim = palette.cardBorder,
                shadowElevation = 22.dp,
                enableBlur = true
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .width(38.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(palette.sheetHandle)
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "App Font",
                        color = palette.textPrimary,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Applies instantly across all screens",
                        color = palette.textMuted,
                        fontSize = 12.5.sp
                    )
                    Spacer(Modifier.height(14.dp))

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .clip(rowGroupShape)
                            .background(
                                if (palette.isDark) Color(0xFF181818).copy(alpha = 0.85f) else Color(0xFFF4F5F7).copy(alpha = 0.86f),
                                rowGroupShape
                            )
                            .border(1.dp, palette.cardBorder, rowGroupShape)
                    ) {
                        val fonts = AppFont.entries
                        fonts.forEachIndexed { idx, font ->
                            val selected = font == currentFont
                            val previewFamily = remember(font) { font.toFontFamily() }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        if (selected) {
                                            palette.accentPrimary.copy(alpha = if (palette.isDark) 0.14f else 0.08f)
                                        } else {
                                            Color.Transparent
                                        }
                                    )
                                    .liquidDropletPress(haptic = true, shape = RoundedCornerShape(0.dp))
                                    .clickable {
                                        onSelectFont(font)
                                        dismissFast()
                                    }
                                    .padding(horizontal = 16.dp, vertical = 13.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = font.displayName,
                                            fontFamily = previewFamily,
                                            color = palette.textPrimary,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = font.subtitle,
                                            fontFamily = previewFamily,
                                            color = palette.textMuted,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 1
                                        )
                                    }
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = "34.8 GB of 52 GB Used • Files",
                                        fontFamily = previewFamily,
                                        color = palette.textSecondary,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Normal,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (selected) palette.accentPrimary else Color.Transparent,
                                            CircleShape
                                        )
                                        .border(
                                            width = if (selected) 0.dp else 1.5.dp,
                                            color = if (selected) Color.Transparent else palette.cardBorder,
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = "Selected",
                                            tint = contrastTintFor(palette.accentPrimary),
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                            }

                            if (idx < fonts.lastIndex) {
                                HorizontalDivider(
                                    thickness = 0.5.dp,
                                    color = palette.divider,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    iconBg: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = GlassColors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contrastTintFor(iconBg),
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = palette.textPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = palette.textMuted,
                fontSize = 12.sp
            )
        }
        Spacer(Modifier.width(10.dp))
        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = contrastTintFor(palette.accentPrimary),
                checkedTrackColor = palette.accentPrimary,
                uncheckedThumbColor = if (palette.isDark) Color(0xFFB5B5B5) else Color.White,
                uncheckedTrackColor = if (palette.isDark) Color(0xFF282828) else Color(0xFFC3C9D2),
                uncheckedBorderColor = Color.Transparent
            )
        )
    }
}
