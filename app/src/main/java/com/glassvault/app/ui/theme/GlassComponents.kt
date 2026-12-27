package com.glassvault.app.ui.theme

import android.content.ContentUris
import android.graphics.RenderEffect as AndroidRenderEffect
import android.graphics.Shader
import android.os.Build
import android.provider.MediaStore
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.InsertDriveFile
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Slideshow
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import coil.request.videoFrameMillis
import com.glassvault.app.model.FileCategory
import com.glassvault.app.model.FolderSummary
import com.glassvault.app.model.NavTab
import com.glassvault.app.model.QuickFolderKey
import com.glassvault.app.model.VaultFile
import com.glassvault.app.util.formatBytes
import com.glassvault.app.util.formatCount
import com.glassvault.app.util.isImageFile
import com.glassvault.app.util.isVideoFile
import java.io.File
import kotlin.math.abs

@Composable
fun AmbientCanvasBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = GlassColors
    val enhancedBlur = LocalEnhancedBlur.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.canvas)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (enhancedBlur && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        Modifier.graphicsLayer {
                            renderEffect = AndroidRenderEffect.createBlurEffect(
                                42f,
                                42f,
                                Shader.TileMode.CLAMP
                            ).asComposeRenderEffect()
                        }
                    } else {
                        Modifier
                    }
                )
        ) {
            val primaryRadius = size.width * 0.90f
            val primaryCenter = if (palette.isDark) {
                Offset(size.width * 0.72f, size.height * 0.14f)
            } else {
                Offset(size.width * 0.18f, size.height * 0.08f)
            }
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.canvasGlowPrimary.copy(alpha = if (palette.isDark) 0.72f else 0.92f),
                        palette.canvasGlowPrimary.copy(alpha = if (palette.isDark) 0.18f else 0.35f),
                        Color.Transparent
                    ),
                    center = primaryCenter,
                    radius = primaryRadius
                ),
                radius = primaryRadius,
                center = primaryCenter
            )
            val secondaryCenter = Offset(size.width * 0.85f, size.height * 0.54f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.canvasGlowSecondary.copy(alpha = if (palette.isDark) 0.35f else 0.55f),
                        Color.Transparent
                    ),
                    center = secondaryCenter,
                    radius = size.width * 0.70f
                ),
                radius = size.width * 0.70f,
                center = secondaryCenter
            )
        }
        content()
    }
}

fun Modifier.glassSurface(
    shape: Shape = RoundedCornerShape(24.dp),
    topColor: Color,
    bottomColor: Color,
    rimBright: Color,
    rimDim: Color,
    innerSheen: Color = Color.Transparent,
    refractionBottom: Color = Color.Transparent,
    borderWidth: Dp = 1.dp
): Modifier = this
    .clip(shape)
    .background(
        brush = Brush.verticalGradient(listOf(topColor, bottomColor)),
        shape = shape
    )
    .drawBehind {
        if (innerSheen.alpha > 0.01f) {
            drawLine(
                brush = Brush.horizontalGradient(
                    listOf(Color.Transparent, innerSheen, Color.Transparent)
                ),
                start = Offset(size.width * 0.08f, 1.5f),
                end = Offset(size.width * 0.92f, 1.5f),
                strokeWidth = 2.2f
            )
        }
        if (refractionBottom.alpha > 0.01f) {
            drawLine(
                brush = Brush.horizontalGradient(
                    listOf(Color.Transparent, refractionBottom, Color.Transparent)
                ),
                start = Offset(size.width * 0.14f, size.height - 1.5f),
                end = Offset(size.width * 0.86f, size.height - 1.5f),
                strokeWidth = 2f
            )
        }
    }
    .border(
        width = borderWidth,
        brush = Brush.linearGradient(
            colors = listOf(rimBright, rimDim),
            start = Offset.Zero,
            end = Offset(600f, 600f)
        ),
        shape = shape
    )

@Composable
fun GlassSurfaceBox(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    topColor: Color? = null,
    bottomColor: Color? = null,
    rimBright: Color? = null,
    rimDim: Color? = null,
    shadowElevation: Dp = 10.dp,
    enableBlur: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = GlassColors
    val enhancedBlur = LocalEnhancedBlur.current && enableBlur
    val resolvedTop = topColor ?: palette.glassTopFill
    val resolvedBottom = bottomColor ?: palette.glassBottomFill
    val resolvedRimBright = rimBright ?: palette.glassRimBright
    val resolvedRimDim = rimDim ?: palette.glassRimDim

    Box(
        modifier = modifier
            .shadow(
                elevation = shadowElevation,
                shape = shape,
                ambientColor = palette.ambientShadow,
                spotColor = palette.ambientShadow
            )
            .glassSurface(
                shape = shape,
                topColor = resolvedTop,
                bottomColor = resolvedBottom,
                rimBright = resolvedRimBright,
                rimDim = resolvedRimDim,
                innerSheen = palette.glassSheen,
                refractionBottom = if (enableBlur) palette.glassRefractionBottom else Color.Transparent
            )
    ) {
        if (enhancedBlur && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer {
                        renderEffect = AndroidRenderEffect.createBlurEffect(
                            18f,
                            18f,
                            Shader.TileMode.CLAMP
                        ).asComposeRenderEffect()
                    }
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = if (palette.isDark) 0.06f else 0.28f),
                                Color.Transparent
                            )
                        )
                    )
            )
        }
        content()
    }
}

@Composable
fun StackedGlassHeroCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = GlassColors
    val shape = RoundedCornerShape(cornerRadius)
    val stripShape = RoundedCornerShape(bottomStart = cornerRadius, bottomEnd = cornerRadius)

    Box(modifier = modifier.fillMaxWidth()) {
        // Subtle second deeper strip
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(0.86f)
                .height(18.dp)
                .padding(top = 6.dp)
                .glassSurface(
                    shape = stripShape,
                    topColor = if (palette.isDark) Color(0x66121212) else Color(0x99CFD4DC),
                    bottomColor = if (palette.isDark) Color(0x4D0A0A0A) else Color(0x80C1C7D0),
                    rimBright = if (palette.isDark) Color(0x22FFFFFF) else Color(0xCCFFFFFF),
                    rimDim = if (palette.isDark) Color(0x08FFFFFF) else Color(0x80BFC5CE)
                )
        )
        // First translucent lip peeking below hero
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 3.dp)
                .fillMaxWidth(0.93f)
                .height(20.dp)
                .glassSurface(
                    shape = stripShape,
                    topColor = if (palette.isDark) Color(0x991A1A1A) else Color(0xCCE5E8ED),
                    bottomColor = if (palette.isDark) Color(0x7A101010) else Color(0xB8D5DAE2),
                    rimBright = if (palette.isDark) Color(0x2EFFFFFF) else Color(0xE6FFFFFF),
                    rimDim = if (palette.isDark) Color(0x0BFFFFFF) else Color(0x99C3C9D2)
                )
        )
        // Main hero container
        Box(
            modifier = Modifier
                .padding(bottom = 7.dp)
                .fillMaxWidth()
                .shadow(
                    elevation = 14.dp,
                    shape = shape,
                    ambientColor = palette.ambientShadow,
                    spotColor = palette.ambientShadow
                )
                .glassSurface(
                    shape = shape,
                    topColor = if (palette.isDark) Color(0xEB181818) else Color(0xFFF3F4F6),
                    bottomColor = if (palette.isDark) Color(0xE80F0F0F) else Color(0xFFE7EAEE),
                    rimBright = if (palette.isDark) Color(0x3DFFFFFF) else Color(0xF0FFFFFF),
                    rimDim = palette.cardBorder,
                    innerSheen = palette.glassSheen,
                    refractionBottom = palette.glassRefractionBottom
                )
                .then(
                    if (onClick != null) {
                        Modifier
                            .liquidDropletPress(haptic = true, shape = shape)
                            .clickable(onClick = onClick)
                    } else {
                        Modifier
                    }
                ),
            content = content
        )
    }
}

@Composable
fun GlassCircleButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
    iconTint: Color? = null,
    topColor: Color? = null,
    bottomColor: Color? = null,
    rimBright: Color? = null,
    rimDim: Color? = null,
    enableBlur: Boolean = false
) {
    val palette = GlassColors
    GlassSurfaceBox(
        modifier = modifier
            .size(size)
            .liquidDropletPress(haptic = true, shape = CircleShape)
            .clickable(onClick = onClick),
        shape = CircleShape,
        topColor = topColor ?: palette.cardBg,
        bottomColor = bottomColor ?: palette.glassBottomFill,
        rimBright = rimBright ?: palette.glassRimBright,
        rimDim = rimDim ?: palette.cardBorder,
        shadowElevation = 8.dp,
        enableBlur = enableBlur
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconTint ?: palette.iconPrimary,
            modifier = Modifier
                .align(Alignment.Center)
                .size(20.dp)
        )
    }
}

@Composable
fun GlassSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String = "Search files...",
    modifier: Modifier = Modifier,
    onFocusChange: ((Boolean) -> Unit)? = null,
    trailingActions: (@Composable () -> Unit)? = null
) {
    val palette = GlassColors
    val reducedMotion = LocalReducedMotion.current
    var isFocused by remember { mutableStateOf(false) }

    val focusScale by animateFloatAsState(
        targetValue = if (isFocused && !reducedMotion) 1.015f else 1f,
        animationSpec = if (reducedMotion) snap() else MotionTokens.SpringSnappy,
        label = "searchFocusScale"
    )
    val glowAlpha by animateFloatAsState(
        targetValue = if (isFocused) 0.55f else 0f,
        animationSpec = tween(durationMillis = 200),
        label = "searchFocusGlow"
    )

    GlassSurfaceBox(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .graphicsLayer {
                scaleX = focusScale
                scaleY = focusScale
            }
            .then(
                if (glowAlpha > 0.01f) {
                    Modifier.border(
                        width = 1.25.dp,
                        brush = Brush.horizontalGradient(
                            listOf(
                                palette.accentPrimary.copy(alpha = glowAlpha),
                                palette.catVideos.copy(alpha = glowAlpha * 0.7f),
                                palette.accentPrimary.copy(alpha = glowAlpha * 0.55f)
                            )
                        ),
                        shape = RoundedCornerShape(16.dp)
                    )
                } else {
                    Modifier
                }
            ),
        shape = RoundedCornerShape(16.dp),
        topColor = palette.cardBg,
        bottomColor = if (palette.isDark) Color(0xCC0E0E0E) else Color(0xF5E8EAEE),
        rimBright = palette.glassRimBright,
        rimDim = palette.cardBorder,
        shadowElevation = 9.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        text = placeholder,
                        color = palette.textMuted,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        color = palette.textPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = LocalTextStyle.current.fontFamily
                    ),
                    cursorBrush = Brush.verticalGradient(
                        listOf(palette.accentPrimary, palette.textPrimary)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged {
                            isFocused = it.isFocused
                            onFocusChange?.invoke(it.isFocused)
                        }
                )
            }
            AnimatedVisibility(
                visible = query.isNotEmpty(),
                enter = if (reducedMotion) fadeIn(tween(120)) else {
                    scaleIn(initialScale = 0.65f, animationSpec = MotionTokens.snappySpec()) + fadeIn(tween(150))
                },
                exit = if (reducedMotion) fadeOut(tween(100)) else {
                    scaleOut(targetScale = 0.65f, animationSpec = tween(130)) + fadeOut(tween(130))
                }
            ) {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.size(30.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Clear search",
                        tint = palette.textMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            if (trailingActions != null) {
                trailingActions()
            } else {
                Spacer(Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Search",
                    tint = if (isFocused) palette.accentPrimary else palette.textMuted,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

/**
 * Subtle bottom edge fade scrim beneath the floating dock so scrolled list text dissolves cleanly.
 */
@Composable
fun BottomDockFadeScrim(modifier: Modifier = Modifier) {
    val palette = GlassColors
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .height(106.dp)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        palette.canvas.copy(alpha = 0.72f),
                        palette.canvas.copy(alpha = 0.94f)
                    )
                )
            )
    )
}

@Composable
fun FloatingLiquidDock(
    currentTab: NavTab,
    onSelectTab: (NavTab) -> Unit,
    onAddClick: () -> Unit,
    isCompacted: Boolean = false,
    isCreateFolderOpen: Boolean = false,
    modifier: Modifier = Modifier
) {
    val palette = GlassColors
    val reducedMotion = LocalReducedMotion.current
    val haptic = LocalHapticFeedback.current
    val tabs = remember {
        listOf(
            NavTab.HOME to Icons.Rounded.Home,
            NavTab.FOLDERS to Icons.Rounded.Folder,
            NavTab.CLEAN to Icons.Rounded.RocketLaunch,
            NavTab.SETTINGS to Icons.Rounded.Settings
        )
    }

    val dockScale by animateFloatAsState(
        targetValue = if (isCompacted && !reducedMotion) 0.94f else 1f,
        animationSpec = if (reducedMotion) snap() else MotionTokens.SpringFluid,
        label = "dockScrollScale"
    )
    val dockAlpha by animateFloatAsState(
        targetValue = if (isCompacted) 0.88f else 1f,
        animationSpec = tween(durationMillis = 200),
        label = "dockScrollAlpha"
    )
    val addRotation by animateFloatAsState(
        targetValue = if (isCreateFolderOpen && !reducedMotion) 45f else 0f,
        animationSpec = if (reducedMotion) snap() else MotionTokens.DropletSpring,
        label = "addFabRotation"
    )

    val selectedIndex = tabs.indexOfFirst { it.first == currentTab }.coerceAtLeast(0)
    var isDraggingTabs by remember { mutableStateOf(false) }

    val dockOuterShadow = if (palette.isDark) Color(0xCC000000) else Color(0x2814171D)
    val dockContactShadow = if (palette.isDark) Color(0xE6000000) else Color(0x3814171D)
    val dockRimBright = if (palette.isDark) Color(0x66FFFFFF) else Color(0xF5FFFFFF)
    val dockRimDim = if (palette.isDark) Color(0x1EFFFFFF) else Color(0xCCB9C0CC)
    val dockBottomBevel = if (palette.isDark) Color(0x80000000) else Color(0x331B1E24)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 20.dp, end = 20.dp, bottom = 14.dp)
            .height(64.dp)
            .graphicsLayer {
                scaleX = dockScale
                scaleY = dockScale
                alpha = dockAlpha
            },
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left Optical Liquid-Glass Capsule with layered outer ambient + contact shadow
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .shadow(
                    elevation = if (palette.isDark) 24.dp else 22.dp,
                    shape = CircleShape,
                    ambientColor = dockOuterShadow,
                    spotColor = dockOuterShadow
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .shadow(
                        elevation = if (palette.isDark) 8.dp else 6.dp,
                        shape = CircleShape,
                        ambientColor = dockContactShadow,
                        spotColor = dockContactShadow
                    )
                    .glassSurface(
                        shape = CircleShape,
                        topColor = palette.dockTopFill,
                        bottomColor = palette.dockBottomFill,
                        rimBright = dockRimBright,
                        rimDim = dockRimDim,
                        innerSheen = if (palette.isDark) Color(0x40FFFFFF) else Color(0xE6FFFFFF),
                        refractionBottom = dockBottomBevel
                    )
            ) {
                if (LocalEnhancedBlur.current && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .graphicsLayer {
                                renderEffect = AndroidRenderEffect.createBlurEffect(
                                    18f,
                                    18f,
                                    Shader.TileMode.CLAMP
                                ).asComposeRenderEffect()
                            }
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = if (palette.isDark) 0.06f else 0.24f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                }

                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 5.dp, vertical = 5.dp)
                        .pointerInput(tabs.size, currentTab) {
                            detectHorizontalDragGestures(
                                onDragStart = { isDraggingTabs = true },
                                onHorizontalDrag = { change, _ ->
                                    change.consume()
                                    val ratio = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 0.999f)
                                    val hoveredIdx = (ratio * tabs.size).toInt().coerceIn(0, tabs.lastIndex)
                                    val targetTab = tabs[hoveredIdx].first
                                    if (targetTab != currentTab) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSelectTab(targetTab)
                                    }
                                },
                                onDragEnd = { isDraggingTabs = false },
                                onDragCancel = { isDraggingTabs = false }
                            )
                        }
                ) {
                    val tabWidth = maxWidth / tabs.size
                    val targetOffset = tabWidth * selectedIndex
                    val indicatorOffset by animateDpAsState(
                        targetValue = targetOffset,
                        animationSpec = if (reducedMotion) snap() else MotionTokens.dropletSpec(),
                        label = "liquidDropletOffset"
                    )

                    val travelFraction = if (tabWidth.value > 0f && !reducedMotion) {
                        val distFrac = (abs(indicatorOffset.value - targetOffset.value) / tabWidth.value).coerceIn(0f, 1f)
                        if (isDraggingTabs) maxOf(distFrac, 0.85f) else distFrac
                    } else {
                        0f
                    }

                    // Minimalistic liquid droplet stretch-and-settle indicator (1.08x / 0.92y mid-flight)
                    Box(
                        modifier = Modifier
                            .offset { IntOffset(indicatorOffset.roundToPx(), 0) }
                            .width(tabWidth)
                            .fillMaxHeight()
                            .graphicsLayer {
                                scaleX = 1f + 0.08f * travelFraction
                                scaleY = 1f - 0.08f * travelFraction
                            }
                            .shadow(
                                elevation = if (palette.isDark) 4.dp else 7.dp,
                                shape = CircleShape,
                                ambientColor = palette.dockShadow,
                                spotColor = palette.dockShadow
                            )
                            .clip(CircleShape)
                            .background(palette.dockIndicatorBg, CircleShape)
                            .border(
                                width = 1.dp,
                                brush = Brush.verticalGradient(
                                    listOf(
                                        palette.dockIndicatorRimTop,
                                        palette.dockIndicatorRimBottom
                                    )
                                ),
                                shape = CircleShape
                            )
                    )

                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        tabs.forEach { (tab, icon) ->
                            val selected = currentTab == tab
                            val tint by animateColorAsState(
                                targetValue = if (selected) palette.iconPrimary else palette.iconMuted,
                                animationSpec = tween(180),
                                label = "dockTint"
                            )
                            val iconLift by animateFloatAsState(
                                targetValue = if (selected && !reducedMotion) 1.04f else 0.95f,
                                animationSpec = if (reducedMotion) snap() else MotionTokens.DropletSpring,
                                label = "dockIconScale"
                            )

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(CircleShape)
                                    .liquidDropletPress(haptic = true, shape = CircleShape)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) { onSelectTab(tab) },
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier.graphicsLayer {
                                        scaleX = iconLift
                                        scaleY = iconLift
                                    }
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = tab.label,
                                        tint = tint,
                                        modifier = Modifier.size(19.dp)
                                    )
                                    Spacer(Modifier.height(1.dp))
                                    Text(
                                        text = tab.label,
                                        color = tint,
                                        fontSize = 10.sp,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.width(12.dp))

        // Detached 64.dp Liquid Glass '+' Button with layered outer ambient + contact shadow
        Box(
            modifier = Modifier
                .size(64.dp)
                .shadow(
                    elevation = if (palette.isDark) 24.dp else 22.dp,
                    shape = CircleShape,
                    ambientColor = dockOuterShadow,
                    spotColor = dockOuterShadow
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .shadow(
                        elevation = if (palette.isDark) 8.dp else 6.dp,
                        shape = CircleShape,
                        ambientColor = dockContactShadow,
                        spotColor = dockContactShadow
                    )
                    .glassSurface(
                        shape = CircleShape,
                        topColor = palette.dockTopFill,
                        bottomColor = palette.dockBottomFill,
                        rimBright = dockRimBright,
                        rimDim = dockRimDim,
                        innerSheen = if (palette.isDark) Color(0x40FFFFFF) else Color(0xE6FFFFFF),
                        refractionBottom = dockBottomBevel
                    )
                    .liquidDropletPress(
                        haptic = true,
                        shape = CircleShape,
                        pressScaleX = 1.04f,
                        pressScaleY = 0.92f
                    )
                    .clickable(onClick = onAddClick),
                contentAlignment = Alignment.Center
            ) {
                if (LocalEnhancedBlur.current && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .graphicsLayer {
                                renderEffect = AndroidRenderEffect.createBlurEffect(
                                    18f,
                                    18f,
                                    Shader.TileMode.CLAMP
                                ).asComposeRenderEffect()
                            }
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = if (palette.isDark) 0.06f else 0.24f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Create folder",
                    tint = palette.iconPrimary,
                    modifier = Modifier
                        .size(26.dp)
                        .graphicsLayer { rotationZ = addRotation }
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MacOsGlassFolderCard(
    folder: FolderSummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    index: Int = 0,
    isSelected: Boolean = false,
    selectionMode: Boolean = false,
    onLongClick: (() -> Unit)? = null
) {
    val palette = GlassColors
    val reducedMotion = LocalReducedMotion.current
    val haptic = LocalHapticFeedback.current
    val (accentColor, iconVector) = when (folder.key) {
        QuickFolderKey.DOWNLOADS -> palette.catPhotos to Icons.Rounded.Folder
        QuickFolderKey.DOCUMENTS -> palette.catDocuments to Icons.Rounded.Description
        QuickFolderKey.PICTURES -> palette.catAudio to Icons.Rounded.Image
        QuickFolderKey.VIDEOS -> palette.catVideos to Icons.Rounded.Movie
    }

    var isPressed by remember { mutableStateOf(false) }
    val sheetLift by animateDpAsState(
        targetValue = if (isPressed && !reducedMotion) (-3).dp else 0.dp,
        animationSpec = if (reducedMotion) snap() else MotionTokens.dropletSpec(),
        label = "folderSheetLift"
    )

    val backPath = remember { Path() }
    val pocketPath = remember { Path() }
    val cardShape = remember { RoundedCornerShape(20.dp) }
    val strokeOneDp = remember { 1.dp }
    val backBorderColor = if (palette.isDark) Color.White.copy(alpha = 0.14f) else Color(0xFFB5BBC5)
    val sheet1TopColor = if (palette.isDark) Color(0x3DFFFFFF) else Color(0xFFDADEE5)
    val sheet1BottomColor = if (palette.isDark) Color(0x18FFFFFF) else Color(0xFFECEEF2)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(138.dp)
            .staggeredGlassReveal(index = index, key = folder.path)
            .shadow(
                elevation = if (palette.isDark) 12.dp else 10.dp,
                shape = cardShape,
                ambientColor = palette.ambientShadow,
                spotColor = palette.ambientShadow
            )
            .clip(cardShape)
            .then(
                if (isSelected) Modifier.border(2.dp, palette.accentPrimary, cardShape) else Modifier
            )
            .liquidDropletPress(
                haptic = true,
                shape = cardShape,
                onPressChange = { isPressed = it }
            )
            .combinedClickable(
                onClick = onClick,
                onLongClick = if (onLongClick != null) {
                    {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onLongClick()
                    }
                } else {
                    null
                }
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val r = 20.dp.toPx()
            val liftPx = sheetLift.toPx()

            // Back folder silhouette with distinct raised top-left tab (neutral frosted glass)
            val tabWidth = w * 0.44f
            val tabTop = 2.dp.toPx()
            val bodyTop = 16.dp.toPx()
            backPath.reset()
            backPath.moveTo(0f, r)
            backPath.quadraticTo(0f, tabTop, r * 0.78f, tabTop)
            backPath.lineTo(tabWidth - 13.dp.toPx(), tabTop)
            backPath.cubicTo(
                tabWidth - 2.dp.toPx(), tabTop,
                tabWidth + 4.dp.toPx(), bodyTop,
                tabWidth + 15.dp.toPx(), bodyTop
            )
            backPath.lineTo(w - r, bodyTop)
            backPath.quadraticTo(w, bodyTop, w, bodyTop + r)
            backPath.lineTo(w, h - r)
            backPath.quadraticTo(w, h, w - r, h)
            backPath.lineTo(r, h)
            backPath.quadraticTo(0f, h, 0f, h - r)
            backPath.close()

            drawPath(
                path = backPath,
                brush = Brush.verticalGradient(
                    colors = listOf(palette.folderBackTop, palette.folderBackBottom)
                )
            )
            drawPath(
                path = backPath,
                color = backBorderColor,
                style = Stroke(width = strokeOneDp.toPx())
            )

            // Sheet 1 (neutral frosted silver/charcoal inner sheet peeking out)
            val sheet1Top = (10.dp.toPx() + liftPx * 1.15f).coerceAtLeast(3.dp.toPx())
            drawRoundRect(
                brush = Brush.verticalGradient(
                    listOf(sheet1TopColor, sheet1BottomColor)
                ),
                topLeft = Offset(w * 0.24f, sheet1Top),
                size = Size(w * 0.67f, h * 0.38f),
                cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())
            )

            // Sheet 2 (frosted neutral inner sheet)
            val sheet2Top = (19.dp.toPx() + liftPx).coerceAtLeast(8.dp.toPx())
            drawRoundRect(
                color = palette.folderSheetNeutral,
                topLeft = Offset(w * 0.12f, sheet2Top),
                size = Size(w * 0.78f, h * 0.40f),
                cornerRadius = CornerRadius(13.dp.toPx(), 13.dp.toPx())
            )

            // Front frosted glass pocket with neutral tonal separation
            val pocketTop = 29.dp.toPx()
            pocketPath.reset()
            pocketPath.moveTo(0f, pocketTop + 14.dp.toPx())
            pocketPath.quadraticTo(0f, pocketTop, 14.dp.toPx(), pocketTop)
            pocketPath.lineTo(w - 14.dp.toPx(), pocketTop)
            pocketPath.quadraticTo(w, pocketTop, w, pocketTop + 14.dp.toPx())
            pocketPath.lineTo(w, h - r)
            pocketPath.quadraticTo(w, h, w - r, h)
            pocketPath.lineTo(r, h)
            pocketPath.quadraticTo(0f, h, 0f, h - r)
            pocketPath.close()

            drawPath(
                path = pocketPath,
                brush = Brush.verticalGradient(
                    colors = listOf(palette.folderPocketTop, palette.folderPocketBottom)
                )
            )
            drawPath(
                path = pocketPath,
                brush = Brush.linearGradient(
                    listOf(
                        palette.glassRimBright,
                        palette.cardBorder
                    )
                ),
                style = Stroke(width = strokeOneDp.toPx())
            )
            // Crisp specular rim along front pocket lip
            drawLine(
                brush = Brush.horizontalGradient(
                    listOf(
                        Color.Transparent,
                        palette.folderLipHighlight,
                        Color.Transparent
                    )
                ),
                start = Offset(16.dp.toPx(), pocketTop + 1.dp.toPx()),
                end = Offset(w - 16.dp.toPx(), pocketTop + 1.dp.toPx()),
                strokeWidth = 1.5.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        if (selectionMode) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 36.dp, end = 12.dp)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) palette.accentPrimary else palette.cardBg.copy(alpha = 0.85f), CircleShape)
                    .border(
                        width = if (isSelected) 0.dp else 1.5.dp,
                        color = if (isSelected) Color.Transparent else palette.textMuted.copy(alpha = 0.6f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Selected",
                        tint = contrastTintFor(palette.accentPrimary),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 14.dp, end = 14.dp, top = 40.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                imageVector = iconVector,
                contentDescription = folder.name,
                tint = accentColor,
                modifier = Modifier.size(26.dp)
            )

            Column {
                Text(
                    text = folder.name,
                    color = palette.textPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(1.dp))
                Text(
                    text = "${formatCount(folder.fileCount)} files • ${formatBytes(folder.totalBytes)}",
                    color = palette.textMuted,
                    fontSize = 11.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun FileIconTile(
    file: VaultFile,
    modifier: Modifier = Modifier,
    size: Dp = 46.dp
) {
    val palette = GlassColors
    val context = LocalContext.current
    val shape = remember { RoundedCornerShape(13.dp) }
    val isImg = !file.isDirectory && isImageFile(file.name)
    val isVid = !file.isDirectory && isVideoFile(file.name)

    if (isImg || isVid) {
        var useFileFallback by remember(file.path) { mutableStateOf(false) }
        var imageLoaded by remember(file.path) { mutableStateOf(false) }

        val request = remember(file.path, file.mediaStoreId, isVid, useFileFallback) {
            val mediaId = file.mediaStoreId
            val modelData: Any = if (mediaId != null && !useFileFallback) {
                val baseUri = if (isVid) {
                    MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                } else {
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI
                }
                ContentUris.withAppendedId(baseUri, mediaId)
            } else {
                File(file.path)
            }
            ImageRequest.Builder(context)
                .data(modelData)
                .size(256, 256)
                .memoryCachePolicy(CachePolicy.ENABLED)
                .diskCachePolicy(CachePolicy.ENABLED)
                .crossfade(150)
                .apply {
                    if (isVid) videoFrameMillis(1000L)
                }
                .build()
        }
        Box(
            modifier = modifier
                .size(size)
                .clip(shape)
                .background(if (palette.isDark) Color(0xFF1A1A1A) else Color(0xFFE3E6EC))
                .border(1.dp, palette.cardBorder, shape),
            contentAlignment = Alignment.Center
        ) {
            if (!imageLoaded) {
                Icon(
                    imageVector = if (isVid) Icons.Rounded.Movie else Icons.Rounded.Image,
                    contentDescription = null,
                    tint = palette.iconMuted.copy(alpha = 0.72f),
                    modifier = Modifier.size(20.dp)
                )
            }
            AsyncImage(
                model = request,
                contentDescription = file.name,
                contentScale = ContentScale.Crop,
                onSuccess = { imageLoaded = true },
                onError = {
                    if (file.mediaStoreId != null && !useFileFallback) {
                        useFileFallback = true
                    } else {
                        imageLoaded = false
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
            if (isVid) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.56f))
                        .border(1.dp, Color.White.copy(alpha = 0.65f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }
    } else {
        val (icon, tint) = remember(
            file.path,
            file.isDirectory,
            file.extension,
            palette.catPhotos,
            palette.catAudio,
            palette.catVideos,
            palette.catDocuments,
            palette.catCache,
            palette.accentSuccess
        ) {
            if (file.isDirectory) {
                Icons.Rounded.Folder to palette.catPhotos
            } else {
                when {
                    file.extension == "pdf" -> Icons.Rounded.PictureAsPdf to palette.catDocuments
                    file.extension in setOf("xls", "xlsx", "csv", "ods") -> Icons.Rounded.TableChart to palette.accentSuccess
                    file.extension in setOf("ppt", "pptx", "odp") -> Icons.Rounded.Slideshow to palette.catCache
                    file.extension == "apk" -> Icons.Rounded.Android to palette.accentSuccess
                    file.extension in setOf("zip", "rar", "7z", "tar", "gz") -> Icons.Rounded.FolderZip to palette.catCache
                    file.category == FileCategory.DOCUMENTS -> Icons.Rounded.Description to palette.catDocuments
                    file.category == FileCategory.VIDEOS -> Icons.Rounded.Movie to palette.catVideos
                    file.category == FileCategory.AUDIO -> Icons.Rounded.MusicNote to palette.catAudio
                    else -> Icons.AutoMirrored.Rounded.InsertDriveFile to palette.catAudio
                }
            }
        }
        val tileBg = if (file.isDirectory) {
            if (palette.isDark) Color(0xFF1A1A1A) else Color(0xFFE5E8ED)
        } else {
            tint.copy(alpha = if (palette.isDark) 0.16f else 0.14f)
        }
        val tileBorder = if (file.isDirectory) {
            palette.cardBorder
        } else {
            tint.copy(alpha = if (palette.isDark) 0.30f else 0.26f)
        }
        Box(
            modifier = modifier
                .size(size)
                .clip(shape)
                .background(tileBg, shape)
                .border(1.dp, tileBorder, shape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = file.name,
                tint = tint,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
fun GlassShimmerBox(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp)
) {
    val palette = GlassColors
    val transition = rememberInfiniteTransition(label = "shimmer")
    val offset by transition.animateFloat(
        initialValue = -300f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerOffset"
    )
    Box(
        modifier = modifier
            .clip(shape)
            .background(palette.shimmerBase, shape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        palette.shimmerHighlight.copy(alpha = 0.7f),
                        Color.Transparent
                    ),
                    start = Offset(offset, 0f),
                    end = Offset(offset + 260f, 180f)
                ),
                shape = shape
            )
    )
}
