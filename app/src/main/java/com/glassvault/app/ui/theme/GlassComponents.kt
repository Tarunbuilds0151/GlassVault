package com.glassvault.app.ui.theme

import android.graphics.RenderEffect as AndroidRenderEffect
import android.graphics.Shader
import android.os.Build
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
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Slideshow
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import coil.request.ImageRequest
import com.glassvault.app.model.FileCategory
import com.glassvault.app.model.FolderSummary
import com.glassvault.app.model.NavTab
import com.glassvault.app.model.QuickFolderKey
import com.glassvault.app.model.VaultFile
import com.glassvault.app.util.formatBytes
import com.glassvault.app.util.formatCount
import com.glassvault.app.util.isImageFile
import java.io.File
import kotlin.math.abs

@Composable
fun AmbientCanvasBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val enhancedBlur = LocalEnhancedBlur.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(VaultColors.PearlCanvas)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (enhancedBlur && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        Modifier.graphicsLayer {
                            renderEffect = AndroidRenderEffect.createBlurEffect(
                                48f,
                                48f,
                                Shader.TileMode.CLAMP
                            ).asComposeRenderEffect()
                        }
                    } else {
                        Modifier
                    }
                )
        ) {
            // Luminous pure white top-left ambient studio glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        VaultColors.PureWhiteGlow.copy(alpha = 0.95f),
                        VaultColors.PureWhiteGlow.copy(alpha = 0.45f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.16f, size.height * 0.10f),
                    radius = size.width * 0.92f
                ),
                radius = size.width * 0.92f,
                center = Offset(size.width * 0.16f, size.height * 0.10f)
            )
            // Subtle cool pearl reflection on lower right
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFFFFF).copy(alpha = 0.60f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.85f, size.height * 0.55f),
                    radius = size.width * 0.72f
                ),
                radius = size.width * 0.72f,
                center = Offset(size.width * 0.85f, size.height * 0.55f)
            )
        }
        content()
    }
}

fun Modifier.glassSurface(
    shape: Shape = RoundedCornerShape(24.dp),
    topColor: Color = VaultColors.GlassTopFill,
    bottomColor: Color = VaultColors.GlassBottomFill,
    rimBright: Color = VaultColors.GlassRimBright,
    rimDim: Color = VaultColors.GlassRimDim,
    borderWidth: Dp = 1.dp
): Modifier = this
    .clip(shape)
    .background(
        brush = Brush.verticalGradient(listOf(topColor, bottomColor)),
        shape = shape
    )
    .drawBehind {
        // Pure white top inner sheen
        drawLine(
            brush = Brush.horizontalGradient(
                listOf(
                    Color.Transparent,
                    VaultColors.GlassSheen,
                    Color.Transparent
                )
            ),
            start = Offset(size.width * 0.10f, 1.5f),
            end = Offset(size.width * 0.90f, 1.5f),
            strokeWidth = 2.5f
        )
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
    topColor: Color = VaultColors.GlassTopFill,
    bottomColor: Color = VaultColors.GlassBottomFill,
    rimBright: Color = VaultColors.GlassRimBright,
    rimDim: Color = VaultColors.GlassRimDim,
    shadowElevation: Dp = 10.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val enhancedBlur = LocalEnhancedBlur.current
    Box(
        modifier = modifier
            .shadow(
                elevation = shadowElevation,
                shape = shape,
                ambientColor = VaultColors.AmbientShadow,
                spotColor = VaultColors.AmbientShadow
            )
            .glassSurface(
                shape = shape,
                topColor = topColor,
                bottomColor = bottomColor,
                rimBright = rimBright,
                rimDim = rimDim
            )
    ) {
        if (enhancedBlur && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer {
                        renderEffect = AndroidRenderEffect.createBlurEffect(
                            20f,
                            20f,
                            Shader.TileMode.CLAMP
                        ).asComposeRenderEffect()
                    }
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.25f),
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
    val shape = RoundedCornerShape(cornerRadius)
    Box(modifier = modifier.fillMaxWidth()) {
        // Second subtle stacked translucent white lip peeking below
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(0.84f)
                .height(22.dp)
                .padding(top = 8.dp)
                .glassSurface(
                    shape = RoundedCornerShape(bottomStart = cornerRadius, bottomEnd = cornerRadius),
                    topColor = Color(0x8CFFFFFF),
                    bottomColor = Color(0x66ECEFF6),
                    rimBright = Color.White.copy(alpha = 0.85f),
                    rimDim = Color(0x66E2E5EC)
                )
        )
        // First stacked glass strip peeking 5.dp below card
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 4.dp)
                .fillMaxWidth(0.92f)
                .height(24.dp)
                .glassSurface(
                    shape = RoundedCornerShape(bottomStart = cornerRadius, bottomEnd = cornerRadius),
                    topColor = Color(0xB8FFFFFF),
                    bottomColor = Color(0x99F0F3F9),
                    rimBright = Color.White.copy(alpha = 0.90f),
                    rimDim = Color(0x80E2E5EC)
                )
        )
        // Main luminous white frosted hero card
        Box(
            modifier = Modifier
                .padding(bottom = 9.dp)
                .fillMaxWidth()
                .shadow(
                    elevation = 16.dp,
                    shape = shape,
                    ambientColor = Color.Black.copy(alpha = 0.07f),
                    spotColor = Color.Black.copy(alpha = 0.08f)
                )
                .glassSurface(
                    shape = shape,
                    topColor = Color(0xF5FFFFFF),
                    bottomColor = Color(0xE8F8F9FC),
                    rimBright = Color(0xF2FFFFFF),
                    rimDim = Color(0x99E2E5EC)
                )
                .then(
                    if (onClick != null) {
                        Modifier
                            .liquidGlassPress(scaleDown = 0.97f, haptic = true, shape = shape)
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
    size: Dp = 44.dp,
    iconTint: Color = VaultColors.IconCharcoal,
    topColor: Color = VaultColors.GlassTopFill,
    bottomColor: Color = VaultColors.GlassBottomFill,
    rimBright: Color = VaultColors.GlassRimBright,
    rimDim: Color = VaultColors.GlassRimDim
) {
    GlassSurfaceBox(
        modifier = modifier
            .size(size)
            .liquidGlassPress(scaleDown = 0.92f, shape = CircleShape)
            .clickable(onClick = onClick),
        shape = CircleShape,
        topColor = topColor,
        bottomColor = bottomColor,
        rimBright = rimBright,
        rimDim = rimDim,
        shadowElevation = 8.dp
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconTint,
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
    trailingActions: (@Composable () -> Unit)? = null
) {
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
            .height(50.dp)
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
                                VaultColors.CatPhotos.copy(alpha = glowAlpha),
                                VaultColors.CatAudio.copy(alpha = glowAlpha * 0.7f),
                                VaultColors.CatPhotos.copy(alpha = glowAlpha * 0.55f)
                            )
                        ),
                        shape = RoundedCornerShape(16.dp)
                    )
                } else {
                    Modifier
                }
            ),
        shape = RoundedCornerShape(16.dp),
        topColor = Color(0xCCFFFFFF),
        bottomColor = Color(0xBAFFFFFF),
        shadowElevation = 8.dp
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
                        color = VaultColors.TextMuted,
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
                        color = VaultColors.TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    cursorBrush = Brush.verticalGradient(
                        listOf(VaultColors.CatPhotos, VaultColors.TextPrimary)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { isFocused = it.isFocused }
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
                        tint = VaultColors.TextMuted,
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
                    tint = if (isFocused) VaultColors.CatPhotos else VaultColors.TextMuted,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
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
        targetValue = if (isCompacted) 0.86f else 1f,
        animationSpec = tween(durationMillis = 220),
        label = "dockScrollAlpha"
    )
    val addRotation by animateFloatAsState(
        targetValue = if (isCreateFolderOpen && !reducedMotion) 45f else 0f,
        animationSpec = if (reducedMotion) snap() else MotionTokens.SpringBouncy,
        label = "addFabRotation"
    )

    val selectedIndex = tabs.indexOfFirst { it.first == currentTab }.coerceAtLeast(0)
    var isDraggingTabs by remember { mutableStateOf(false) }
    var dragRatioX by remember { mutableFloatStateOf(0f) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 20.dp, end = 20.dp, bottom = 16.dp)
            .height(64.dp)
            .graphicsLayer {
                scaleX = dockScale
                scaleY = dockScale
                alpha = dockAlpha
            },
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left Frosted Milky-White Glass Capsule (64.dp height)
        GlassSurfaceBox(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            shape = CircleShape,
            topColor = Color(0xDBFFFFFF),
            bottomColor = Color(0xBDFFFFFF),
            rimBright = Color(0xEBFFFFFF),
            rimDim = Color(0x8CE2E5EC),
            shadowElevation = 14.dp
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 5.dp, vertical = 5.dp)
                    .pointerInput(tabs.size) {
                        detectHorizontalDragGestures(
                            onDragStart = { start ->
                                isDraggingTabs = true
                                dragRatioX = (start.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                            },
                            onHorizontalDrag = { change, _ ->
                                change.consume()
                                val ratio = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 0.999f)
                                dragRatioX = ratio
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
                    animationSpec = if (reducedMotion) snap() else MotionTokens.snappySpec(),
                    label = "liquidLoupeOffset"
                )

                val travelFraction = if (tabWidth.value > 0f && !reducedMotion) {
                    val distFrac = (abs(indicatorOffset.value - targetOffset.value) / tabWidth.value).coerceIn(0f, 1f)
                    if (isDraggingTabs) maxOf(distFrac, 0.9f) else distFrac
                } else {
                    0f
                }

                // Pinch + Spread + Spring elevated pure-white active pill
                Box(
                    modifier = Modifier
                        .offset { IntOffset(indicatorOffset.roundToPx(), 0) }
                        .width(tabWidth)
                        .fillMaxHeight()
                        .graphicsLayer {
                            scaleX = 1f + 0.12f * travelFraction
                            scaleY = 1f - 0.08f * travelFraction
                        }
                        .shadow(
                            elevation = 6.dp,
                            shape = CircleShape,
                            ambientColor = Color.Black.copy(alpha = 0.08f),
                            spotColor = Color.Black.copy(alpha = 0.08f)
                        )
                        .clip(CircleShape)
                        .background(VaultColors.CardWhite, CircleShape)
                        .border(
                            width = 1.dp,
                            brush = Brush.verticalGradient(
                                listOf(
                                    Color.White,
                                    Color(0x99E8EAF0)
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
                            targetValue = if (selected) VaultColors.IconCharcoal else VaultColors.IconSilver,
                            animationSpec = tween(180),
                            label = "dockTint"
                        )
                        val iconLift by animateFloatAsState(
                            targetValue = if (selected && !reducedMotion) 1.05f else 0.96f,
                            animationSpec = if (reducedMotion) snap() else MotionTokens.SpringSnappy,
                            label = "dockIconScale"
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .liquidGlassPress(scaleDown = 0.94f, haptic = true, shape = CircleShape)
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
                                // Layered duotone subtle halo behind active icon
                                Box(contentAlignment = Alignment.Center) {
                                    if (selected) {
                                        Box(
                                            modifier = Modifier
                                                .size(22.dp)
                                                .background(
                                                    VaultColors.IconCharcoal.copy(alpha = 0.07f),
                                                    CircleShape
                                                )
                                        )
                                    }
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = tab.label,
                                        tint = tint,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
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

        Spacer(Modifier.width(12.dp))

        // Right Detached 64.dp Frosted White Glass Circle '+' Button
        GlassSurfaceBox(
            modifier = Modifier
                .size(64.dp)
                .liquidGlassPress(scaleDown = 0.90f, haptic = true, shape = CircleShape)
                .clickable(onClick = onAddClick),
            shape = CircleShape,
            topColor = Color(0xE0FFFFFF),
            bottomColor = Color(0xC2FFFFFF),
            rimBright = Color(0xF0FFFFFF),
            rimDim = Color(0x8CE2E5EC),
            shadowElevation = 14.dp
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "Create folder",
                tint = VaultColors.IconCharcoal,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(27.dp)
                    .graphicsLayer { rotationZ = addRotation }
            )
        }
    }
}

@Composable
fun MacOsGlassFolderCard(
    folder: FolderSummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    index: Int = 0
) {
    val reducedMotion = LocalReducedMotion.current
    val (accentColor, iconVector) = when (folder.key) {
        QuickFolderKey.DOWNLOADS -> VaultColors.CatPhotos to Icons.Rounded.Folder
        QuickFolderKey.DOCUMENTS -> VaultColors.CatDocuments to Icons.Rounded.Description
        QuickFolderKey.PICTURES -> VaultColors.CatAudio to Icons.Rounded.Image
        QuickFolderKey.VIDEOS -> VaultColors.CatVideos to Icons.Rounded.Movie
    }

    var isPressed by remember { mutableStateOf(false) }
    val sheetLift by animateDpAsState(
        targetValue = if (isPressed && !reducedMotion) (-3).dp else 0.dp,
        animationSpec = if (reducedMotion) snap() else MotionTokens.snappySpec(),
        label = "folderSheetLift"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(150.dp)
            .staggeredGlassReveal(index = index, key = folder.path)
            .shadow(
                elevation = 10.dp,
                shape = RoundedCornerShape(22.dp),
                ambientColor = VaultColors.AmbientShadow,
                spotColor = VaultColors.AmbientShadow
            )
            .clip(RoundedCornerShape(22.dp))
            .liquidGlassPress(
                scaleDown = 0.95f,
                haptic = true,
                shape = RoundedCornerShape(22.dp),
                onPressChange = { isPressed = it }
            )
            .clickable(onClick = onClick)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val r = 22.dp.toPx()
            val liftPx = sheetLift.toPx()

            // Back frosted folder silhouette with raised top-left tab
            val tabWidth = w * 0.44f
            val tabTop = 2.dp.toPx()
            val bodyTop = 18.dp.toPx()
            val backPath = Path().apply {
                moveTo(0f, r)
                quadraticTo(0f, tabTop, r * 0.8f, tabTop)
                lineTo(tabWidth - 14.dp.toPx(), tabTop)
                cubicTo(
                    tabWidth - 2.dp.toPx(), tabTop,
                    tabWidth + 4.dp.toPx(), bodyTop,
                    tabWidth + 16.dp.toPx(), bodyTop
                )
                lineTo(w - r, bodyTop)
                quadraticTo(w, bodyTop, w, bodyTop + r)
                lineTo(w, h - r)
                quadraticTo(w, h, w - r, h)
                lineTo(r, h)
                quadraticTo(0f, h, 0f, h - r)
                close()
            }
            drawPath(
                path = backPath,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xE8E6EBF5), Color(0xD8DCE3F0))
                )
            )
            drawPath(
                path = backPath,
                color = Color.White.copy(alpha = 0.85f),
                style = Stroke(width = 1.dp.toPx())
            )

            // Sheet 1 peeking out from pocket on top-right (lifts upward on touch)
            val sheet1Top = (12.dp.toPx() + liftPx * 1.15f).coerceAtLeast(4.dp.toPx())
            drawRoundRect(
                brush = Brush.linearGradient(
                    listOf(accentColor.copy(alpha = 0.24f), Color(0xCCFFFFFF))
                ),
                topLeft = Offset(w * 0.24f, sheet1Top),
                size = Size(w * 0.68f, h * 0.40f),
                cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
            )
            // Sheet 2 peeking slightly lower (lifts upward on touch)
            val sheet2Top = (21.dp.toPx() + liftPx).coerceAtLeast(9.dp.toPx())
            drawRoundRect(
                brush = Brush.linearGradient(
                    listOf(Color(0xF5FFFFFF), Color(0xD9F2F5FB))
                ),
                topLeft = Offset(w * 0.12f, sheet2Top),
                size = Size(w * 0.80f, h * 0.42f),
                cornerRadius = CornerRadius(15.dp.toPx(), 15.dp.toPx())
            )

            // Front translucent milky-white frosted pocket
            val pocketTop = 32.dp.toPx()
            val pocketPath = Path().apply {
                moveTo(0f, pocketTop + 16.dp.toPx())
                quadraticTo(0f, pocketTop, 16.dp.toPx(), pocketTop)
                lineTo(w - 16.dp.toPx(), pocketTop)
                quadraticTo(w, pocketTop, w, pocketTop + 16.dp.toPx())
                lineTo(w, h - r)
                quadraticTo(w, h, w - r, h)
                lineTo(r, h)
                quadraticTo(0f, h, 0f, h - r)
                close()
            }
            drawPath(
                path = pocketPath,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xEBFFFFFF), Color(0xDDF9FAFD))
                )
            )
            drawPath(
                path = pocketPath,
                brush = Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = 0.95f),
                        Color(0x99E2E5EC)
                    )
                ),
                style = Stroke(width = 1.dp.toPx())
            )
            // Bright pure-white specular lip along front pocket edge
            drawLine(
                brush = Brush.horizontalGradient(
                    listOf(
                        Color.Transparent,
                        Color.White,
                        Color.Transparent
                    )
                ),
                start = Offset(18.dp.toPx(), pocketTop + 1.dp.toPx()),
                end = Offset(w - 18.dp.toPx(), pocketTop + 1.dp.toPx()),
                strokeWidth = 1.6.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 16.dp, end = 16.dp, top = 46.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(accentColor.copy(alpha = 0.14f), RoundedCornerShape(10.dp))
                    .border(1.dp, accentColor.copy(alpha = 0.28f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = iconVector,
                    contentDescription = folder.name,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column {
                Text(
                    text = folder.name,
                    color = VaultColors.TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${formatCount(folder.fileCount)} files, ${formatBytes(folder.totalBytes)}",
                    color = VaultColors.TextMuted,
                    fontSize = 12.sp,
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
    size: Dp = 48.dp
) {
    val context = LocalContext.current
    val shape = RoundedCornerShape(14.dp)

    if (!file.isDirectory && isImageFile(file.name)) {
        Box(
            modifier = modifier
                .size(size)
                .clip(shape)
                .background(Color(0xFFECEFF6))
                .border(1.dp, VaultColors.CardHairline, shape)
        ) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(File(file.path))
                    .size(160)
                    .crossfade(true)
                    .build(),
                contentDescription = file.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    } else {
        val (icon, tint) = remember(file.path, file.isDirectory, file.extension) {
            if (file.isDirectory) {
                Icons.Rounded.Folder to VaultColors.CatPhotos
            } else {
                when {
                    file.extension == "pdf" -> Icons.Rounded.PictureAsPdf to VaultColors.CatDocuments
                    file.extension in setOf("xls", "xlsx", "csv", "ods") -> Icons.Rounded.TableChart to VaultColors.AccentEmerald
                    file.extension in setOf("ppt", "pptx", "odp") -> Icons.Rounded.Slideshow to VaultColors.CatCache
                    file.extension == "apk" -> Icons.Rounded.Android to VaultColors.AccentEmerald
                    file.extension in setOf("zip", "rar", "7z", "tar", "gz") -> Icons.Rounded.FolderZip to VaultColors.CatCache
                    file.category == FileCategory.DOCUMENTS -> Icons.Rounded.Description to VaultColors.CatDocuments
                    file.category == FileCategory.VIDEOS -> Icons.Rounded.Movie to VaultColors.CatVideos
                    file.category == FileCategory.AUDIO -> Icons.Rounded.MusicNote to VaultColors.CatAudio
                    else -> Icons.AutoMirrored.Rounded.InsertDriveFile to VaultColors.CatAudio
                }
            }
        }
        Box(
            modifier = modifier
                .size(size)
                .clip(shape)
                .background(tint.copy(alpha = 0.14f), shape)
                .border(1.dp, tint.copy(alpha = 0.24f), shape),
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
            .glassSurface(
                shape = shape,
                topColor = Color(0xCCFFFFFF),
                bottomColor = Color(0xB8ECEFF6)
            )
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = 0.65f),
                        Color.Transparent
                    ),
                    start = Offset(offset, 0f),
                    end = Offset(offset + 260f, 180f)
                ),
                shape = shape
            )
    )
}
