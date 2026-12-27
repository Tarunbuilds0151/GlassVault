package com.glassvault.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Cached
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glassvault.app.model.CategorySummary
import com.glassvault.app.model.FileCategory
import com.glassvault.app.model.StorageStats
import com.glassvault.app.model.VaultFile
import com.glassvault.app.ui.VaultUiState
import com.glassvault.app.ui.theme.GlassCircleButton
import com.glassvault.app.ui.theme.GlassShimmerBox
import com.glassvault.app.ui.theme.LocalReducedMotion
import com.glassvault.app.ui.theme.MotionTokens
import com.glassvault.app.ui.theme.VaultColors
import com.glassvault.app.ui.theme.liquidGlassPress
import com.glassvault.app.ui.theme.rubberBandOffset
import com.glassvault.app.ui.theme.staggeredGlassReveal
import com.glassvault.app.util.formatBytes
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private sealed interface CleanPillState {
    data object Idle : CleanPillState
    data object Scanning : CleanPillState
    data class Freed(val amountLabel: String) : CleanPillState
}

private data class StorageLayerSpec(
    val category: FileCategory,
    val label: String,
    val color: Color,
    val icon: ImageVector,
    val bytes: Long
)

@Composable
fun CleanScreen(
    state: VaultUiState,
    showBackButton: Boolean,
    onBackClick: () -> Unit,
    onSearchChange: (String) -> Unit,
    onCycleSort: () -> Unit,
    onRescanStorage: () -> Unit,
    onScanJunkClick: () -> Unit,
    onCategoryClick: (FileCategory) -> Unit,
    onFileClick: (VaultFile, List<VaultFile>) -> Unit,
    onFileMenuClick: (VaultFile) -> Unit
) {
    val reducedMotion = LocalReducedMotion.current
    val scope = rememberCoroutineScope()

    var freedLabel by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage ?: return@LaunchedEffect
        if (msg.startsWith("Cleaned ") && msg.contains(" freed)")) {
            freedLabel = msg.substringAfter("(").substringBefore(" freed)")
            delay(2400L)
            freedLabel = null
        }
    }

    val pillState: CleanPillState = when {
        state.isScanningJunk -> CleanPillState.Scanning
        freedLabel != null -> CleanPillState.Freed(freedLabel!!)
        else -> CleanPillState.Idle
    }

    // Hero Morph state: 0f = 3D Glass Storage Bin, 1f = Vibrant Ring Chart
    val morphAnim = remember { Animatable(0f) }
    val fillAnim = remember { Animatable(0f) }

    LaunchedEffect(state.storageStats.usedFraction, reducedMotion) {
        val target = state.storageStats.usedFraction.coerceIn(0.04f, 0.96f)
        if (reducedMotion) {
            fillAnim.snapTo(target)
        } else {
            fillAnim.animateTo(target, animationSpec = MotionTokens.SpringFluid)
        }
    }

    val byCat = remember(state.categories) { state.categories.associateBy { it.category } }

    // Top-to-bottom liquid order inside the 3D glass bin
    val binLayers = remember(byCat) {
        listOf(
            StorageLayerSpec(
                category = FileCategory.PHOTOS,
                label = "Photos",
                color = VaultColors.CatPhotos,
                icon = Icons.Rounded.PhotoLibrary,
                bytes = byCat[FileCategory.PHOTOS]?.totalBytes ?: 0L
            ),
            StorageLayerSpec(
                category = FileCategory.AUDIO,
                label = "Audio / Other",
                color = VaultColors.CatAudio,
                icon = Icons.Rounded.MusicNote,
                bytes = byCat[FileCategory.AUDIO]?.totalBytes ?: 0L
            ),
            StorageLayerSpec(
                category = FileCategory.VIDEOS,
                label = "Videos",
                color = VaultColors.CatVideos,
                icon = Icons.Rounded.Movie,
                bytes = byCat[FileCategory.VIDEOS]?.totalBytes ?: 0L
            ),
            StorageLayerSpec(
                category = FileCategory.DOCUMENTS,
                label = "Documents",
                color = VaultColors.CatDocuments,
                icon = Icons.Rounded.Description,
                bytes = byCat[FileCategory.DOCUMENTS]?.totalBytes ?: 0L
            ),
            StorageLayerSpec(
                category = FileCategory.APKS_OTHER,
                label = "Cache",
                color = VaultColors.CatCache,
                icon = Icons.Rounded.Cached,
                bytes = byCat[FileCategory.APKS_OTHER]?.totalBytes ?: 0L
            )
        )
    }

    // Breakdown list order: Photos, Videos, Documents, Audio / Other, Cache
    val cardRows = remember(binLayers) {
        listOf(
            binLayers[0], // Photos
            binLayers[2], // Videos
            binLayers[3], // Documents
            binLayers[1], // Audio / Other
            binLayers[4]  // Cache
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 12.dp,
                bottom = 176.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Header: Bold "Storage" + muted "XX.X GB of YYY GB used"
            item(key = "storage_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (showBackButton) {
                            GlassCircleButton(
                                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                onClick = onBackClick,
                                size = 40.dp
                            )
                            Spacer(Modifier.width(12.dp))
                        }
                        Column {
                            Text(
                                text = "Storage",
                                color = VaultColors.TextPrimary,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-0.6).sp
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = if (state.storageStats.totalBytes > 0L) {
                                    "${formatBytes(state.storageStats.usedBytes)} of ${formatBytes(state.storageStats.totalBytes, decimals = 0)} used"
                                } else {
                                    "Scanning device storage..."
                                },
                                color = VaultColors.TextMuted,
                                fontSize = 13.sp
                            )
                        }
                    }

                    GlassCircleButton(
                        icon = Icons.Rounded.Refresh,
                        contentDescription = "Rescan storage",
                        onClick = onRescanStorage,
                        size = 42.dp
                    )
                }
            }

            // 2. Interactive Hero: 3D Glass Storage Bin <-> Ring Chart Morph + Segmented Pill
            item(key = "hero_bin_chart") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    StorageBinChartHero(
                        stats = state.storageStats,
                        layers = binLayers,
                        fillFraction = fillAnim.value,
                        morphProgress = morphAnim.value,
                        onDragProgress = { rawTarget ->
                            scope.launch {
                                val mapped = when {
                                    rawTarget < 0f -> rubberBandOffset(rawTarget, dimension = 0.35f)
                                    rawTarget > 1f -> 1f + rubberBandOffset(rawTarget - 1f, dimension = 0.35f)
                                    else -> rawTarget
                                }
                                morphAnim.snapTo(mapped)
                            }
                        },
                        onDragRelease = { velocityY ->
                            scope.launch {
                                val cur = morphAnim.value
                                val snapToChart = cur > 0.45f || velocityY < -550f
                                val target = if (snapToChart && velocityY <= 550f) 1f else 0f
                                if (reducedMotion) {
                                    morphAnim.snapTo(target)
                                } else {
                                    morphAnim.animateTo(
                                        targetValue = target,
                                        animationSpec = MotionTokens.SpringFluid
                                    )
                                }
                            }
                        }
                    )

                    Spacer(Modifier.height(14.dp))

                    BinChartSegmentedToggle(
                        morphProgress = morphAnim.value,
                        onSelectChart = { toChart ->
                            scope.launch {
                                val target = if (toChart) 1f else 0f
                                if (reducedMotion) morphAnim.snapTo(target)
                                else morphAnim.animateTo(target, MotionTokens.SpringSnappy)
                            }
                        }
                    )
                }
            }

            // 3. Single Crisp White Category Breakdown Card (24.dp radius, 0.5.dp #EFEFF4 dividers)
            item(key = "category_card") {
                if (state.isScanning && state.categories.isEmpty()) {
                    GlassShimmerBox(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(270.dp),
                        shape = RoundedCornerShape(24.dp)
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .staggeredGlassReveal(index = 1)
                            .shadow(
                                elevation = 8.dp,
                                shape = RoundedCornerShape(24.dp),
                                ambientColor = VaultColors.AmbientShadow,
                                spotColor = VaultColors.AmbientShadow
                            )
                            .clip(RoundedCornerShape(24.dp))
                            .background(VaultColors.CardWhite)
                            .border(1.dp, VaultColors.CardHairline, RoundedCornerShape(24.dp))
                    ) {
                        cardRows.forEachIndexed { idx, spec ->
                            CategoryWhiteRow(
                                spec = spec,
                                onClick = { onCategoryClick(spec.category) }
                            )
                            if (idx < cardRows.lastIndex) {
                                HorizontalDivider(
                                    thickness = 0.5.dp,
                                    color = VaultColors.DividerHairline,
                                    modifier = Modifier.padding(start = 60.dp, end = 16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Bottom Matte Obsidian "Clear Cache" CTA Button (52.dp height)
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 20.dp, end = 20.dp, bottom = 96.dp)
        ) {
            ClearCacheObsidianCta(
                pillState = pillState,
                onClick = onScanJunkClick
            )
        }
    }
}

@Composable
private fun StorageBinChartHero(
    stats: StorageStats,
    layers: List<StorageLayerSpec>,
    fillFraction: Float,
    morphProgress: Float,
    onDragProgress: (Float) -> Unit,
    onDragRelease: (Float) -> Unit
) {
    val reducedMotion = LocalReducedMotion.current
    val density = LocalDensity.current
    val usedPct = (stats.usedFraction * 100f).roundToInt().coerceIn(0, 100)

    val binAlpha = (1f - morphProgress * 1.45f).coerceIn(0f, 1f)
    val binScale = 1f - 0.14f * morphProgress.coerceIn(0f, 1f)
    val chartAlpha = ((morphProgress - 0.22f) / 0.78f).coerceIn(0f, 1f)
    val chartScale = 0.84f + 0.16f * morphProgress.coerceIn(0f, 1f)

    var dragAccumulatedProgress by remember { mutableFloatStateOf(morphProgress) }

    val totalLayerBytes = remember(layers) {
        layers.sumOf { it.bytes }.coerceAtLeast(1L)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(234.dp)
            .pointerInput(Unit) {
                val tracker = VelocityTracker()
                detectVerticalDragGestures(
                    onDragStart = {
                        dragAccumulatedProgress = morphProgress
                        tracker.resetTracking()
                    },
                    onVerticalDrag = { change, dragAmount ->
                        change.consume()
                        tracker.addPosition(change.uptimeMillis, change.position)
                        // Dragging upward (-dragAmount) transitions Bin (0f) -> Chart (1f)
                        dragAccumulatedProgress -= dragAmount / 240f
                        onDragProgress(dragAccumulatedProgress)
                    },
                    onDragCancel = { onDragRelease(0f) },
                    onDragEnd = { onDragRelease(tracker.calculateVelocity().y) }
                )
            }
    ) {
        val boxWidthPx = with(density) { maxWidth.toPx() }
        val boxHeightPx = with(density) { maxHeight.toPx() }

        // Geometry matching the 3D Glass Bin for exact tick-line + digit alignment
        val cupTopY = boxHeightPx * 0.10f
        val cupHeight = boxHeightPx * 0.80f
        val cupBottomY = cupTopY + cupHeight
        val cupCenterX = boxWidthPx * 0.42f
        val topHalfW = with(density) { 74.dp.toPx() }
        val botHalfW = with(density) { 56.dp.toPx() }
        val rimRy = with(density) { 13.dp.toPx() }

        val usableFillHeight = (cupHeight - rimRy * 1.4f) * fillFraction.coerceIn(0.04f, 0.96f)
        val surfaceY = (cupBottomY - usableFillHeight).coerceIn(cupTopY + rimRy, cupBottomY)

        // 1. 3D Glass Bin Layer
        if (binAlpha > 0.01f) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        alpha = binAlpha
                        scaleX = binScale
                        scaleY = binScale
                    }
            ) {
                val cupPath = Path().apply {
                    moveTo(cupCenterX - topHalfW, cupTopY + rimRy)
                    lineTo(cupCenterX - botHalfW, cupBottomY - rimRy * 0.8f)
                    quadraticTo(
                        cupCenterX, cupBottomY + rimRy * 0.9f,
                        cupCenterX + botHalfW, cupBottomY - rimRy * 0.8f
                    )
                    lineTo(cupCenterX + topHalfW, cupTopY + rimRy)
                    close()
                }

                // Soft ambient base shadow beneath bin
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.10f),
                            Color.Transparent
                        ),
                        center = Offset(cupCenterX, cupBottomY + 8.dp.toPx()),
                        radius = botHalfW * 1.25f
                    ),
                    topLeft = Offset(cupCenterX - botHalfW * 1.15f, cupBottomY - 2.dp.toPx()),
                    size = Size(botHalfW * 2.3f, 20.dp.toPx())
                )

                // Subtle frosted interior glass back-fill
                drawPath(
                    path = cupPath,
                    brush = Brush.verticalGradient(
                        listOf(Color(0x99FFFFFF), Color(0x66E4E8F2))
                    )
                )

                // Stacked glowing translucent liquid layers inside the clipped cup
                clipPath(cupPath) {
                    val activeLayers = layers.filter { it.bytes > 0L }.ifEmpty { layers }
                    val activeTotal = activeLayers.sumOf { it.bytes }.coerceAtLeast(1L)
                    var curTop = surfaceY

                    activeLayers.forEachIndexed { idx, spec ->
                        val ratio = if (spec.bytes > 0L) {
                            (spec.bytes.toFloat() / activeTotal.toFloat()).coerceAtLeast(0.08f)
                        } else {
                            1f / activeLayers.size
                        }
                        val totalNorm = activeLayers.sumOf {
                            if (it.bytes > 0L) (it.bytes.toDouble() / activeTotal.toDouble()).coerceAtLeast(0.08)
                            else (1.0 / activeLayers.size)
                        }.toFloat()
                        val layerH = usableFillHeight * (ratio / totalNorm)
                        val nextBottom = if (idx == activeLayers.lastIndex) cupBottomY + rimRy else curTop + layerH

                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    spec.color.copy(alpha = 0.78f),
                                    spec.color.copy(alpha = 0.94f)
                                ),
                                startY = curTop,
                                endY = nextBottom
                            ),
                            topLeft = Offset(cupCenterX - topHalfW - 8f, curTop),
                            size = Size(topHalfW * 2f + 16f, (nextBottom - curTop) + 2f)
                        )

                        // Curved 3D elliptical meniscus on top of each liquid layer
                        val progressFromTop = ((curTop - cupTopY) / cupHeight).coerceIn(0f, 1f)
                        val halfWidthAtY = topHalfW - (topHalfW - botHalfW) * progressFromTop
                        val meniscusRy = rimRy * 0.55f
                        drawOval(
                            brush = Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = if (idx == 0) 0.52f else 0.24f),
                                    spec.color.copy(alpha = 0.65f)
                                )
                            ),
                            topLeft = Offset(cupCenterX - halfWidthAtY, curTop - meniscusRy),
                            size = Size(halfWidthAtY * 2f, meniscusRy * 2f)
                        )

                        curTop = nextBottom
                    }

                    // Vertical specular glass highlight strips over liquid
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.36f),
                                Color.White.copy(alpha = 0.08f),
                                Color.Transparent
                            )
                        ),
                        topLeft = Offset(cupCenterX - topHalfW * 0.74f, cupTopY),
                        size = Size(topHalfW * 0.38f, cupHeight)
                    )
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.24f),
                                Color.Transparent
                            )
                        ),
                        topLeft = Offset(cupCenterX + topHalfW * 0.38f, cupTopY),
                        size = Size(topHalfW * 0.22f, cupHeight)
                    )
                }

                // Crisp outer frosted glass cup outline & top elliptical rim
                drawPath(
                    path = cupPath,
                    color = Color.White.copy(alpha = 0.88f),
                    style = Stroke(width = 1.6.dp.toPx())
                )
                drawOval(
                    brush = Brush.verticalGradient(
                        listOf(Color(0xCCFFFFFF), Color(0x66E4E8F0))
                    ),
                    topLeft = Offset(cupCenterX - topHalfW, cupTopY),
                    size = Size(topHalfW * 2f, rimRy * 2f)
                )
                drawOval(
                    color = Color.White,
                    topLeft = Offset(cupCenterX - topHalfW, cupTopY),
                    size = Size(topHalfW * 2f, rimRy * 2f),
                    style = Stroke(width = 1.6.dp.toPx())
                )

                // Horizontal tick line from right bin wall at exact fill height
                val fillRatioY = ((surfaceY - cupTopY) / cupHeight).coerceIn(0f, 1f)
                val wallRightX = cupCenterX + (topHalfW - (topHalfW - botHalfW) * fillRatioY)
                val tickEndX = wallRightX + 26.dp.toPx()
                drawLine(
                    color = VaultColors.TextPrimary.copy(alpha = 0.25f),
                    start = Offset(wallRightX + 4.dp.toPx(), surfaceY),
                    end = Offset(tickEndX, surfaceY),
                    strokeWidth = 1.4.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawCircle(
                    color = VaultColors.TextPrimary.copy(alpha = 0.45f),
                    radius = 2.8.dp.toPx(),
                    center = Offset(wallRightX + 3.dp.toPx(), surfaceY)
                )
            }

            // Right-side "XX% used" callout aligned to exact tick height
            val fillRatioY = ((surfaceY - cupTopY) / cupHeight).coerceIn(0f, 1f)
            val wallRightX = cupCenterX + (topHalfW - (topHalfW - botHalfW) * fillRatioY)
            val labelStartX = with(density) { (wallRightX + 34.dp.toPx()).roundToInt() }
            val labelCenterY = with(density) { (surfaceY - 22.dp.toPx()).roundToInt() }

            Column(
                modifier = Modifier
                    .offset { IntOffset(labelStartX, labelCenterY) }
                    .graphicsLayer {
                        alpha = binAlpha
                        scaleX = binScale
                        scaleY = binScale
                    }
            ) {
                AnimatedContent(
                    targetState = usedPct,
                    contentKey = { it },
                    transitionSpec = {
                        if (reducedMotion) {
                            fadeIn(tween(150)).togetherWith(fadeOut(tween(120)))
                        } else {
                            (slideInVertically(
                                initialOffsetY = { it / 2 },
                                animationSpec = MotionTokens.snappySpec()
                            ) + fadeIn(tween(180)))
                                .togetherWith(
                                    slideOutVertically(
                                        targetOffsetY = { -it / 2 },
                                        animationSpec = tween(140)
                                    ) + fadeOut(tween(140))
                                )
                                .using(SizeTransform(clip = false))
                        }
                    },
                    label = "binPercentRoll"
                ) { pct ->
                    Text(
                        text = "$pct%",
                        color = VaultColors.TextPrimary,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.8).sp
                    )
                }
                Text(
                    text = "used",
                    color = VaultColors.TextMuted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // 2. Vibrant Color-Coded Ring Chart Layer (morphed smoothly via drag or segmented toggle)
        if (chartAlpha > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        alpha = chartAlpha
                        scaleX = chartScale
                        scaleY = chartScale
                    },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(188.dp)) {
                    val stroke = 22.dp.toPx()
                    val inset = stroke / 2f + 4.dp.toPx()
                    val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
                    val topLeft = Offset(inset, inset)

                    // Light neutral ring track for available space
                    drawArc(
                        color = Color(0xFFE7E9F0),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )

                    val totalSweep = 360f * fillFraction.coerceIn(0.05f, 0.96f)
                    val activeLayers = layers.filter { it.bytes > 0L }.ifEmpty { layers }
                    val gapDegrees = if (activeLayers.size > 1) 4f else 0f
                    val usableSweep = (totalSweep - gapDegrees * activeLayers.size).coerceAtLeast(10f)
                    var curAngle = -90f

                    activeLayers.forEach { spec ->
                        val ratio = (spec.bytes.toFloat() / totalLayerBytes.toFloat()).coerceAtLeast(0.04f)
                        val normSum = activeLayers.sumOf {
                            (it.bytes.toDouble() / totalLayerBytes.toDouble()).coerceAtLeast(0.04)
                        }.toFloat()
                        val segSweep = usableSweep * (ratio / normSum)

                        drawArc(
                            color = spec.color,
                            startAngle = curAngle,
                            sweepAngle = segSweep,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                        curAngle += segSweep + gapDegrees
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$usedPct%",
                        color = VaultColors.TextPrimary,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.8).sp
                    )
                    Text(
                        text = "used",
                        color = VaultColors.TextMuted,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun BinChartSegmentedToggle(
    morphProgress: Float,
    onSelectChart: (Boolean) -> Unit
) {
    val thumbProgress = morphProgress.coerceIn(0f, 1f)
    BoxWithConstraints(
        modifier = Modifier
            .width(176.dp)
            .height(38.dp)
            .clip(CircleShape)
            .background(VaultColors.SegmentedTrack, CircleShape)
            .padding(3.dp)
    ) {
        val segmentWidth = maxWidth / 2f
        val thumbOffset = segmentWidth * thumbProgress

        Box(
            modifier = Modifier
                .offset { IntOffset(thumbOffset.roundToPx(), 0) }
                .width(segmentWidth)
                .fillMaxHeight()
                .shadow(
                    elevation = 4.dp,
                    shape = CircleShape,
                    ambientColor = Color.Black.copy(alpha = 0.08f),
                    spotColor = Color.Black.copy(alpha = 0.08f)
                )
                .clip(CircleShape)
                .background(VaultColors.CardWhite, CircleShape)
        )

        Row(modifier = Modifier.fillMaxSize()) {
            val isChart = morphProgress >= 0.5f
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onSelectChart(false) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Bin",
                    color = if (!isChart) VaultColors.TextPrimary else VaultColors.TextMuted,
                    fontSize = 13.sp,
                    fontWeight = if (!isChart) FontWeight.SemiBold else FontWeight.Medium
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onSelectChart(true) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Chart",
                    color = if (isChart) VaultColors.TextPrimary else VaultColors.TextMuted,
                    fontSize = 13.sp,
                    fontWeight = if (isChart) FontWeight.SemiBold else FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun CategoryWhiteRow(
    spec: StorageLayerSpec,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlassPress(scaleDown = 0.97f, haptic = true, shape = RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(spec.color),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = spec.icon,
                contentDescription = spec.label,
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = spec.label,
            color = VaultColors.TextPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = formatBytes(spec.bytes),
            color = VaultColors.TextMuted,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(Modifier.width(4.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = VaultColors.IconSilver,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun ClearCacheObsidianCta(
    pillState: CleanPillState,
    onClick: () -> Unit
) {
    val reducedMotion = LocalReducedMotion.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .shadow(
                elevation = 14.dp,
                shape = CircleShape,
                ambientColor = Color.Black.copy(alpha = 0.16f),
                spotColor = Color.Black.copy(alpha = 0.22f)
            )
            .liquidGlassPress(scaleDown = 0.96f, haptic = true, shape = CircleShape)
            .clip(CircleShape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        VaultColors.ObsidianCtaTop,
                        VaultColors.ObsidianCtaBottom
                    )
                )
            )
            .clickable(enabled = pillState !is CleanPillState.Scanning, onClick = onClick)
            .animateContentSize(animationSpec = if (reducedMotion) snap() else MotionTokens.snappySpec()),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = pillState,
            contentKey = { it::class },
            transitionSpec = {
                if (reducedMotion) {
                    fadeIn(tween(140)).togetherWith(fadeOut(tween(120)))
                } else {
                    (slideInVertically(
                        initialOffsetY = { it / 3 },
                        animationSpec = MotionTokens.snappySpec()
                    ) + fadeIn(tween(180)))
                        .togetherWith(
                            slideOutVertically(
                                targetOffsetY = { -it / 3 },
                                animationSpec = tween(140)
                            ) + fadeOut(tween(140))
                        )
                }
            },
            label = "clearCacheMorph"
        ) { current ->
            when (current) {
                is CleanPillState.Idle -> {
                    Text(
                        text = "Clear Cache",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                is CleanPillState.Scanning -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Scanning...",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                is CleanPillState.Freed -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = VaultColors.AccentEmerald,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Freed ${current.amountLabel} ✓",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}
