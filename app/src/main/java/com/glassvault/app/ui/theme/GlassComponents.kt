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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.unit.IntOffset
import kotlin.math.abs
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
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

@Composable
fun AmbientCanvasBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val enhancedBlur = LocalEnhancedBlur.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(VaultColors.ObsidianCanvas)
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
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        VaultColors.SapphireGlow.copy(alpha = 0.65f),
                        VaultColors.SapphireGlow.copy(alpha = 0.18f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.72f, size.height * 0.14f),
                    radius = size.width * 0.9f
                ),
                radius = size.width * 0.9f,
                center = Offset(size.width * 0.72f, size.height * 0.14f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF1A2447).copy(alpha = 0.35f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.15f, size.height * 0.52f),
                    radius = size.width * 0.75f
                ),
                radius = size.width * 0.75f,
                center = Offset(size.width * 0.15f, size.height * 0.52f)
            )
        }
        content()
    }
}

fun Modifier.glassSurface(
    shape: Shape = RoundedCornerShape(20.dp),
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
        // Top inner sheen
        drawLine(
            brush = Brush.horizontalGradient(
                listOf(
                    Color.Transparent,
                    VaultColors.GlassSheen,
                    Color.Transparent
                )
            ),
            start = Offset(size.width * 0.12f, 1.5f),
            end = Offset(size.width * 0.88f, 1.5f),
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
    shape: Shape = RoundedCornerShape(20.dp),
    topColor: Color = VaultColors.GlassTopFill,
    bottomColor: Color = VaultColors.GlassBottomFill,
    rimBright: Color = VaultColors.GlassRimBright,
    rimDim: Color = VaultColors.GlassRimDim,
    content: @Composable BoxScope.() -> Unit
) {
    val enhancedBlur = LocalEnhancedBlur.current
    Box(
        modifier = modifier.glassSurface(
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
                            22f,
                            22f,
                            Shader.TileMode.CLAMP
                        ).asComposeRenderEffect()
                    }
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.045f),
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
        // Second subtle deeper strip peeking below
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(0.84f)
                .height(22.dp)
                .padding(top = 8.dp)
                .glassSurface(
                    shape = RoundedCornerShape(bottomStart = cornerRadius, bottomEnd = cornerRadius),
                    topColor = Color(0x45121830),
                    bottomColor = Color(0x660B0E1A),
                    rimBright = Color.White.copy(alpha = 0.12f),
                    rimDim = Color.White.copy(alpha = 0.02f)
                )
        )
        // First translucent stacked lip peeking 5.dp below card
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 4.dp)
                .fillMaxWidth(0.92f)
                .height(24.dp)
                .glassSurface(
                    shape = RoundedCornerShape(bottomStart = cornerRadius, bottomEnd = cornerRadius),
                    topColor = Color(0x66192348),
                    bottomColor = Color(0x8810152B),
                    rimBright = Color.White.copy(alpha = 0.18f),
                    rimDim = Color.White.copy(alpha = 0.03f)
                )
        )
        // Main hero container raised 9.dp above bottom of stacked strips
        Box(
            modifier = Modifier
                .padding(bottom = 9.dp)
                .fillMaxWidth()
                .shadow(
                    elevation = 20.dp,
                    shape = shape,
                    ambientColor = VaultColors.HeroBlueMid.copy(alpha = 0.35f),
                    spotColor = VaultColors.HeroBlueMid.copy(alpha = 0.45f)
                )
                .glassSurface(
                    shape = shape,
                    topColor = Color(0xEA1B2754),
                    bottomColor = Color(0xF212172C),
                    rimBright = Color.White.copy(alpha = 0.28f),
                    rimDim = Color.White.copy(alpha = 0.06f)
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
    iconTint: Color = VaultColors.TextPrimary
) {
    GlassSurfaceBox(
        modifier = modifier
            .size(size)
            .liquidGlassPress(scaleDown = 0.92f, shape = CircleShape)
            .clickable(onClick = onClick),
        shape = CircleShape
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
        targetValue = if (isFocused) 0.50f else 0f,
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
                                VaultColors.AccentBlue.copy(alpha = glowAlpha),
                                Color.White.copy(alpha = glowAlpha * 0.8f),
                                VaultColors.AccentCyan.copy(alpha = glowAlpha * 0.7f)
                            )
                        ),
                        shape = RoundedCornerShape(16.dp)
                    )
                } else {
                    Modifier
                }
            ),
        shape = RoundedCornerShape(16.dp)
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
                        listOf(VaultColors.TextPrimary, VaultColors.AccentBlue)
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
                    tint = if (isFocused) VaultColors.TextIce else VaultColors.TextMuted,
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
        targetValue = if (isCompacted) 0.80f else 1f,
        animationSpec = tween(durationMillis = 220),
        label = "dockScrollAlpha"
    )
    val addRotation by animateFloatAsState(
        targetValue = if (isCreateFolderOpen && !reducedMotion) 45f else 0f,
        animationSpec = if (reducedMotion) snap() else MotionTokens.SpringBouncy,
        label = "addFabRotation"
    )

    val selectedIndex = tabs.indexOfFirst { it.first == currentTab }.coerceAtLeast(0)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 20.dp, end = 20.dp, bottom = 16.dp)
            .height(68.dp)
            .graphicsLayer {
                scaleX = dockScale
                scaleY = dockScale
                alpha = dockAlpha
            },
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left Main Pill with Sliding Liquid Loupe Indicator
        GlassSurfaceBox(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .shadow(
                    elevation = 22.dp,
                    shape = CircleShape,
                    ambientColor = Color.Black.copy(alpha = 0.7f),
                    spotColor = Color.Black.copy(alpha = 0.8f)
                ),
            shape = CircleShape,
            topColor = Color(0xCC1B2034),
            bottomColor = Color(0xE60C0F19),
            rimBright = Color.White.copy(alpha = 0.25f),
            rimDim = Color.White.copy(alpha = 0.05f)
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp, vertical = 6.dp)
            ) {
                val tabWidth = maxWidth / tabs.size
                val targetOffset = tabWidth * selectedIndex
                val indicatorOffset by animateDpAsState(
                    targetValue = targetOffset,
                    animationSpec = if (reducedMotion) snap() else MotionTokens.snappySpec(),
                    label = "liquidLoupeOffset"
                )

                val travelFraction = if (tabWidth.value > 0f && !reducedMotion) {
                    (abs(indicatorOffset.value - targetOffset.value) / tabWidth.value).coerceIn(0f, 1f)
                } else {
                    0f
                }

                // Sliding translucent glass loupe with gel stretch deformation during travel
                Box(
                    modifier = Modifier
                        .offset { IntOffset(indicatorOffset.roundToPx(), 0) }
                        .width(tabWidth)
                        .fillMaxHeight()
                        .graphicsLayer {
                            scaleX = 1f + 0.09f * travelFraction
                            scaleY = 1f - 0.07f * travelFraction
                        }
                        .clip(CircleShape)
                        .background(
                            brush = Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.18f),
                                    Color.White.copy(alpha = 0.09f)
                                )
                            ),
                            shape = CircleShape
                        )
                        .border(
                            width = 1.dp,
                            brush = Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.36f),
                                    Color.White.copy(alpha = 0.05f)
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
                            targetValue = if (selected) VaultColors.TextPrimary else VaultColors.TextMuted,
                            animationSpec = tween(180),
                            label = "dockTint"
                        )
                        val iconLift by animateFloatAsState(
                            targetValue = if (selected && !reducedMotion) 1.06f else 0.96f,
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
                                Icon(
                                    imageVector = icon,
                                    contentDescription = tab.label,
                                    tint = tint,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.height(2.dp))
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

        // Right Detached 68.dp Floating Circle '+' Button
        GlassSurfaceBox(
            modifier = Modifier
                .size(68.dp)
                .shadow(
                    elevation = 20.dp,
                    shape = CircleShape,
                    ambientColor = Color.Black.copy(alpha = 0.7f),
                    spotColor = Color.Black.copy(alpha = 0.8f)
                )
                .liquidGlassPress(scaleDown = 0.90f, haptic = true, shape = CircleShape)
                .clickable(onClick = onAddClick),
            shape = CircleShape,
            topColor = Color(0xCC212840),
            bottomColor = Color(0xE60D101B),
            rimBright = Color.White.copy(alpha = 0.28f),
            rimDim = Color.White.copy(alpha = 0.06f)
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "Create folder",
                tint = VaultColors.TextPrimary,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(28.dp)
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
        QuickFolderKey.DOWNLOADS -> VaultColors.AccentCyan to Icons.Rounded.Folder
        QuickFolderKey.DOCUMENTS -> VaultColors.AccentBlue to Icons.Rounded.Description
        QuickFolderKey.PICTURES -> VaultColors.AccentViolet to Icons.Rounded.Image
        QuickFolderKey.VIDEOS -> VaultColors.AccentCoral to Icons.Rounded.Movie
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

            // Back folder silhouette with top-left raised tab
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
                    colors = listOf(Color(0x9E202A46), Color(0xB8111626))
                )
            )
            drawPath(
                path = backPath,
                color = Color.White.copy(alpha = 0.16f),
                style = Stroke(width = 1.dp.toPx())
            )

            // Sheet 1 peeking out from pocket on top-right (lifts upward on touch)
            val sheet1Top = (12.dp.toPx() + liftPx * 1.15f).coerceAtLeast(4.dp.toPx())
            drawRoundRect(
                brush = Brush.linearGradient(
                    listOf(Color(0x528EA6E8), Color(0x1E3D4D7A))
                ),
                topLeft = Offset(w * 0.24f, sheet1Top),
                size = Size(w * 0.68f, h * 0.40f),
                cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
            )
            // Sheet 2 peeking slightly lower (lifts upward on touch)
            val sheet2Top = (21.dp.toPx() + liftPx).coerceAtLeast(9.dp.toPx())
            drawRoundRect(
                brush = Brush.linearGradient(
                    listOf(Color(0x66B4C8FF), Color(0x284C5F96))
                ),
                topLeft = Offset(w * 0.12f, sheet2Top),
                size = Size(w * 0.80f, h * 0.42f),
                cornerRadius = CornerRadius(15.dp.toPx(), 15.dp.toPx())
            )

            // Front translucent frosted pocket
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
                    colors = listOf(Color(0xCC1E263D), Color(0xEB0E121E))
                )
            )
            drawPath(
                path = pocketPath,
                brush = Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = 0.24f),
                        Color.White.copy(alpha = 0.05f)
                    )
                ),
                style = Stroke(width = 1.dp.toPx())
            )
            // Bright specular highlight along front pocket lip
            drawLine(
                brush = Brush.horizontalGradient(
                    listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = 0.42f),
                        Color.Transparent
                    )
                ),
                start = Offset(18.dp.toPx(), pocketTop + 1.dp.toPx()),
                end = Offset(w - 18.dp.toPx(), pocketTop + 1.dp.toPx()),
                strokeWidth = 1.5.dp.toPx(),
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
                    .size(36.dp)
                    .background(accentColor.copy(alpha = 0.16f), RoundedCornerShape(10.dp))
                    .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = iconVector,
                    contentDescription = folder.name,
                    tint = accentColor,
                    modifier = Modifier.size(22.dp)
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
                .background(Color(0xFF1A2033))
                .border(1.dp, Color.White.copy(alpha = 0.16f), shape)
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
                Icons.Rounded.Folder to VaultColors.AccentCyan
            } else {
                when {
                    file.extension == "pdf" -> Icons.Rounded.PictureAsPdf to VaultColors.AccentCoral
                    file.extension in setOf("xls", "xlsx", "csv", "ods") -> Icons.Rounded.TableChart to VaultColors.AccentEmerald
                    file.extension in setOf("ppt", "pptx", "odp") -> Icons.Rounded.Slideshow to VaultColors.AccentAmber
                    file.extension == "apk" -> Icons.Rounded.Android to VaultColors.AccentEmerald
                    file.extension in setOf("zip", "rar", "7z", "tar", "gz") -> Icons.Rounded.FolderZip to VaultColors.AccentAmber
                    file.category == FileCategory.DOCUMENTS -> Icons.Rounded.Description to VaultColors.AccentBlue
                    file.category == FileCategory.VIDEOS -> Icons.Rounded.Movie to VaultColors.AccentViolet
                    file.category == FileCategory.AUDIO -> Icons.Rounded.MusicNote to VaultColors.AccentCyan
                    else -> Icons.AutoMirrored.Rounded.InsertDriveFile to VaultColors.TextIce
                }
            }
        }
        Box(
            modifier = modifier
                .size(size)
                .glassSurface(
                    shape = shape,
                    topColor = tint.copy(alpha = 0.22f),
                    bottomColor = Color(0xCC121625),
                    rimBright = tint.copy(alpha = 0.35f),
                    rimDim = Color.White.copy(alpha = 0.05f)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = file.name,
                tint = tint,
                modifier = Modifier.size(24.dp)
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
            .glassSurface(shape = shape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = 0.06f),
                        Color.Transparent
                    ),
                    start = Offset(offset, 0f),
                    end = Offset(offset + 260f, 180f)
                ),
                shape = shape
            )
    )
}
