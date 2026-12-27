package com.glassvault.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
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
import com.glassvault.app.model.FileCategory
import com.glassvault.app.model.VaultFile
import com.glassvault.app.ui.VaultUiState
import com.glassvault.app.ui.theme.GlassCircleButton
import com.glassvault.app.ui.theme.GlassColors
import com.glassvault.app.ui.theme.GlassShimmerBox
import com.glassvault.app.ui.theme.LocalReducedMotion
import com.glassvault.app.ui.theme.MotionTokens
import com.glassvault.app.ui.theme.VaultColors
import com.glassvault.app.ui.theme.contrastTintFor
import com.glassvault.app.ui.theme.liquidDropletPress
import com.glassvault.app.ui.theme.rubberBandOffset
import com.glassvault.app.ui.theme.staggeredGlassReveal
import com.glassvault.app.util.formatBytes
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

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

private val SloshSpring = spring<Float>(
    dampingRatio = 0.56f,
    stiffness = 220f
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
    val palette = GlassColors
    val reducedMotion = LocalReducedMotion.current
    val scope = rememberCoroutineScope()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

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

    val morphAnim = remember { Animatable(0f) }
    val fillAnim = remember { Animatable(state.storageStats.usedFraction.coerceIn(0.04f, 0.96f)) }
    var sloshBoostTarget by remember { mutableFloatStateOf(0f) }
    var sloshTiltTarget by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(state.storageStats.usedFraction, reducedMotion) {
        val target = state.storageStats.usedFraction.coerceIn(0.04f, 0.96f)
        if (reducedMotion) {
            fillAnim.snapTo(target)
        } else {
            fillAnim.animateTo(target, animationSpec = MotionTokens.SpringFluid)
        }
    }

    // Decay slosh energy smoothly back to calm breathing ripple
    LaunchedEffect(sloshBoostTarget) {
        if (sloshBoostTarget > 0.05f) {
            delay(180L)
            sloshBoostTarget = 0f
            sloshTiltTarget = 0f
        }
    }

    // Read precomputed category byte map from shared ViewModel StateFlow (zero disk scan on entry)
    val cachedBytes = state.cleanCategoryBytes
    val binLayers = remember(
        cachedBytes,
        palette.catPhotos,
        palette.catAudio,
        palette.catVideos,
        palette.catDocuments,
        palette.catCache
    ) {
        listOf(
            StorageLayerSpec(FileCategory.PHOTOS, "Photos", palette.catPhotos, Icons.Rounded.PhotoLibrary, cachedBytes[FileCategory.PHOTOS] ?: 0L),
            StorageLayerSpec(FileCategory.AUDIO, "Audio / Other", palette.catAudio, Icons.Rounded.MusicNote, cachedBytes[FileCategory.AUDIO] ?: 0L),
            StorageLayerSpec(FileCategory.VIDEOS, "Videos", palette.catVideos, Icons.Rounded.Movie, cachedBytes[FileCategory.VIDEOS] ?: 0L),
            StorageLayerSpec(FileCategory.DOCUMENTS, "Documents", palette.catDocuments, Icons.Rounded.Description, cachedBytes[FileCategory.DOCUMENTS] ?: 0L),
            StorageLayerSpec(FileCategory.APKS_OTHER, "Cache", palette.catCache, Icons.Rounded.Cached, cachedBytes[FileCategory.APKS_OTHER] ?: 0L)
        )
    }

    val cardRows = remember(binLayers) {
        listOf(binLayers[0], binLayers[2], binLayers[3], binLayers[1], binLayers[4])
    }

    val usedPercent = state.usedPercent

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
                bottom = 172.dp + navBottom
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Header
            item(key = "storage_header", contentType = "header") {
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
                                color = palette.textPrimary,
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
                                color = palette.textMuted,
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

            // 2. Interactive 3D Fluid Water Storage Bin <-> Ring Chart Morph
            item(key = "hero_bin_chart", contentType = "hero") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    StorageBinChartHero(
                        usedPct = usedPercent,
                        layers = binLayers,
                        fillFraction = fillAnim.value,
                        morphProgress = morphAnim.value,
                        sloshBoostTarget = sloshBoostTarget,
                        sloshTiltTarget = sloshTiltTarget,
                        onDragProgress = { rawTarget, deltaY ->
                            sloshBoostTarget = 1f
                            sloshTiltTarget = (-deltaY * 0.45f).coerceIn(-10f, 10f)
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
                            sloshBoostTarget = 0.85f
                            sloshTiltTarget = (velocityY / 260f).coerceIn(-9f, 9f)
                            scope.launch {
                                val cur = morphAnim.value
                                val snapToChart = cur > 0.45f || velocityY < -550f
                                val target = if (snapToChart && velocityY <= 550f) 1f else 0f
                                if (reducedMotion) {
                                    morphAnim.snapTo(target)
                                } else {
                                    morphAnim.animateTo(target, MotionTokens.SpringFluid)
                                }
                            }
                        }
                    )

                    Spacer(Modifier.height(14.dp))

                    BinChartSegmentedToggle(
                        morphProgress = morphAnim.value,
                        onSelectChart = { toChart ->
                            sloshBoostTarget = 1f
                            sloshTiltTarget = if (toChart) -6f else 6f
                            scope.launch {
                                val target = if (toChart) 1f else 0f
                                if (reducedMotion) morphAnim.snapTo(target)
                                else morphAnim.animateTo(target, MotionTokens.dropletSpec())
                            }
                        }
                    )
                }
            }

            // 3. Grouped Category Breakdown Card
            item(key = "category_card", contentType = "categories") {
                if (state.isScanning && state.categories.isEmpty()) {
                    GlassShimmerBox(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(270.dp),
                        shape = RoundedCornerShape(24.dp)
                    )
                } else {
                    val cardShape = remember { RoundedCornerShape(24.dp) }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .staggeredGlassReveal(index = 1)
                            .shadow(
                                elevation = 10.dp,
                                shape = cardShape,
                                ambientColor = palette.ambientShadow,
                                spotColor = palette.ambientShadow
                            )
                            .clip(cardShape)
                            .background(palette.cardBg)
                            .border(1.dp, palette.cardBorder, cardShape)
                    ) {
                        cardRows.forEachIndexed { idx, spec ->
                            CategoryRowItem(
                                spec = spec,
                                onClick = { onCategoryClick(spec.category) }
                            )
                            if (idx < cardRows.lastIndex) {
                                HorizontalDivider(
                                    thickness = 0.5.dp,
                                    color = palette.divider,
                                    modifier = Modifier.padding(start = 60.dp, end = 16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Bottom Clear Cache Primary Action Pill
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 20.dp, end = 20.dp, bottom = 92.dp)
        ) {
            ClearCachePrimaryCta(
                pillState = pillState,
                onClick = onScanJunkClick
            )
        }
    }
}

@Composable
private fun StorageBinChartHero(
    usedPct: Int,
    layers: List<StorageLayerSpec>,
    fillFraction: Float,
    morphProgress: Float,
    sloshBoostTarget: Float,
    sloshTiltTarget: Float,
    onDragProgress: (Float, Float) -> Unit,
    onDragRelease: (Float) -> Unit
) {
    val palette = GlassColors
    val reducedMotion = LocalReducedMotion.current
    val density = LocalDensity.current

    val binAlpha = (1f - morphProgress * 1.45f).coerceIn(0f, 1f)
    val binScale = 1f - 0.14f * morphProgress.coerceIn(0f, 1f)
    val chartAlpha = ((morphProgress - 0.22f) / 0.78f).coerceIn(0f, 1f)
    val chartScale = 0.84f + 0.16f * morphProgress.coerceIn(0f, 1f)

    // Smooth wave physics (zero allocations inside draw loop)
    val wavePhase = if (reducedMotion) {
        0f
    } else {
        val infinite = rememberInfiniteTransition(label = "waterWavePhase")
        val phase by infinite.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2800, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "phaseRad"
        )
        phase
    }

    val sloshAmpBoost by animateFloatAsState(
        targetValue = if (reducedMotion) 0f else sloshBoostTarget,
        animationSpec = if (reducedMotion) snap() else SloshSpring,
        label = "waveSloshAmp"
    )
    val sloshTilt by animateFloatAsState(
        targetValue = if (reducedMotion) 0f else sloshTiltTarget,
        animationSpec = if (reducedMotion) snap() else SloshSpring,
        label = "waveSloshTilt"
    )

    // Pre-allocated Path & Stroke objects (zero allocations per frame)
    val cupPath = remember { Path() }
    val frontWavePath = remember { Path() }
    val backWavePath = remember { Path() }
    val cupStroke = remember(density) { Stroke(width = with(density) { 1.6.dp.toPx() }) }
    val ringStroke = remember(density) { Stroke(width = with(density) { 22.dp.toPx() }, cap = StrokeCap.Round) }

    val activeLayers = remember(layers) {
        layers.filter { it.bytes > 0L }.ifEmpty { layers }
    }
    val layerRatios = remember(activeLayers) {
        val activeTotal = activeLayers.sumOf { it.bytes }.coerceAtLeast(1L)
        val raw = activeLayers.map { spec ->
            if (spec.bytes > 0L) (spec.bytes.toFloat() / activeTotal.toFloat()).coerceAtLeast(0.08f)
            else 1f / activeLayers.size
        }
        val norm = raw.sum().coerceAtLeast(0.001f)
        raw.map { it / norm }
    }
    val topWaveColor = activeLayers.firstOrNull()?.color ?: palette.catPhotos

    var dragAccumulatedProgress by remember { mutableFloatStateOf(morphProgress) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(228.dp)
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
                        dragAccumulatedProgress -= dragAmount / 240f
                        onDragProgress(dragAccumulatedProgress, dragAmount)
                    },
                    onDragCancel = { onDragRelease(0f) },
                    onDragEnd = { onDragRelease(tracker.calculateVelocity().y) }
                )
            }
    ) {
        val boxWidthPx = with(density) { maxWidth.toPx() }
        val boxHeightPx = with(density) { maxHeight.toPx() }

        val cupTopY = boxHeightPx * 0.10f
        val cupHeight = boxHeightPx * 0.80f
        val cupBottomY = cupTopY + cupHeight
        val cupCenterX = boxWidthPx * 0.42f
        val topHalfW = with(density) { 74.dp.toPx() }
        val botHalfW = with(density) { 56.dp.toPx() }
        val rimRy = with(density) { 13.dp.toPx() }

        val usableFillHeight = (cupHeight - rimRy * 1.4f) * fillFraction.coerceIn(0.05f, 0.94f)
        val surfaceY = (cupBottomY - usableFillHeight).coerceIn(cupTopY + rimRy, cupBottomY)

        // Pre-remembered brushes keyed only on geometry & theme polarity (never recreated at 60fps!)
        val baseShadowColor = if (palette.isDark) Color.Black.copy(alpha = 0.65f) else Color(0xFF14171D).copy(alpha = 0.18f)
        val interiorTop = if (palette.isDark) Color(0x40262626) else Color(0xCCF3F4F6)
        val interiorBottom = if (palette.isDark) Color(0x66121212) else Color(0xB8CDD2DB)
        val rimStrokeColor = if (palette.isDark) Color.White.copy(alpha = 0.42f) else Color.White.copy(alpha = 0.90f)
        val tickColor = palette.textPrimary.copy(alpha = 0.28f)
        val dotColor = palette.textPrimary.copy(alpha = 0.50f)

        val shadowBrush = remember(cupCenterX, cupBottomY, botHalfW, baseShadowColor) {
            Brush.radialGradient(
                colors = listOf(baseShadowColor, Color.Transparent),
                center = Offset(cupCenterX, cupBottomY + 20f),
                radius = botHalfW * 1.25f
            )
        }
        val interiorBrush = remember(cupTopY, cupBottomY, interiorTop, interiorBottom) {
            Brush.verticalGradient(
                colors = listOf(interiorTop, interiorBottom),
                startY = cupTopY,
                endY = cupBottomY
            )
        }
        val leftGlassHighlight = remember(cupCenterX, topHalfW) {
            Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    Color.White.copy(alpha = 0.34f),
                    Color.White.copy(alpha = 0.08f),
                    Color.Transparent
                ),
                startX = cupCenterX - topHalfW * 0.76f,
                endX = cupCenterX - topHalfW * 0.36f
            )
        }
        val rightGlassHighlight = remember(cupCenterX, topHalfW) {
            Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    Color.White.copy(alpha = 0.24f),
                    Color.Transparent
                ),
                startX = cupCenterX + topHalfW * 0.36f,
                endX = cupCenterX + topHalfW * 0.60f
            )
        }
        val topRimBrush = remember(cupTopY, rimRy, interiorTop, palette.isDark) {
            Brush.verticalGradient(
                colors = listOf(interiorTop, if (palette.isDark) Color(0x33FFFFFF) else Color(0x44CFD4DC)),
                startY = cupTopY,
                endY = cupTopY + rimRy * 2f
            )
        }

        val leftX = cupCenterX - topHalfW - 6f
        val rightX = cupCenterX + topHalfW + 6f
        val spanW = rightX - leftX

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
                cupPath.reset()
                cupPath.moveTo(cupCenterX - topHalfW, cupTopY + rimRy)
                cupPath.lineTo(cupCenterX - botHalfW, cupBottomY - rimRy * 0.8f)
                cupPath.quadraticTo(
                    cupCenterX, cupBottomY + rimRy * 0.9f,
                    cupCenterX + botHalfW, cupBottomY - rimRy * 0.8f
                )
                cupPath.lineTo(cupCenterX + topHalfW, cupTopY + rimRy)
                cupPath.close()

                // Ambient base shadow
                drawOval(
                    brush = shadowBrush,
                    topLeft = Offset(cupCenterX - botHalfW * 1.15f, cupBottomY - 4f),
                    size = Size(botHalfW * 2.3f, 20.dp.toPx())
                )

                // Frosted interior glass back
                drawPath(path = cupPath, brush = interiorBrush)

                // Build living dual phase-shifted sine-wave crests inside reused Path objects
                val baseAmp = if (reducedMotion) 0f else (3.6.dp.toPx() + sloshAmpBoost * 6.5.dp.toPx())
                val steps = 20
                val stepW = spanW / steps
                val tiltPx = sloshTilt

                // Back wave (phase-shifted, slightly deeper/darker crest)
                backWavePath.reset()
                for (i in 0..steps) {
                    val t = i.toFloat() / steps
                    val x = leftX + i * stepW
                    val tiltOffset = (t - 0.5f) * -tiltPx * 1.1f
                    val waveY = surfaceY - 1.5.dp.toPx() + tiltOffset +
                        sin((t * 2.0 * PI) + wavePhase + 1.85).toFloat() * (baseAmp * 0.85f)
                    if (i == 0) backWavePath.moveTo(x, waveY) else backWavePath.lineTo(x, waveY)
                }
                backWavePath.lineTo(rightX, cupBottomY + rimRy * 2f)
                backWavePath.lineTo(leftX, cupBottomY + rimRy * 2f)
                backWavePath.close()

                // Front wave (bright translucent crest)
                frontWavePath.reset()
                for (i in 0..steps) {
                    val t = i.toFloat() / steps
                    val x = leftX + i * stepW
                    val tiltOffset = (t - 0.5f) * tiltPx
                    val waveY = surfaceY + tiltOffset +
                        sin((t * 2.0 * PI) + wavePhase).toFloat() * baseAmp
                    if (i == 0) frontWavePath.moveTo(x, waveY) else frontWavePath.lineTo(x, waveY)
                }
                frontWavePath.lineTo(rightX, cupBottomY + rimRy * 2f)
                frontWavePath.lineTo(leftX, cupBottomY + rimRy * 2f)
                frontWavePath.close()

                clipPath(cupPath) {
                    // Darker back wave peeking behind main water crest
                    drawPath(
                        path = backWavePath,
                        color = topWaveColor.copy(alpha = 0.52f)
                    )

                    // Stacked colored liquid layers clipped cleanly inside the animated front wave!
                    clipPath(frontWavePath) {
                        var curTop = surfaceY - baseAmp - absTiltBuffer(tiltPx)
                        val fillTotalHeight = (cupBottomY + rimRy) - curTop

                        activeLayers.forEachIndexed { idx, spec ->
                            val layerH = fillTotalHeight * layerRatios[idx]
                            val nextBottom = if (idx == activeLayers.lastIndex) cupBottomY + rimRy * 2f else curTop + layerH
                            drawRect(
                                color = spec.color.copy(alpha = if (idx == 0) 0.88f else 0.94f),
                                topLeft = Offset(leftX, curTop),
                                size = Size(spanW, (nextBottom - curTop) + 2f)
                            )
                            curTop = nextBottom
                        }
                    }

                    // Bright translucent front crest highlight stroke
                    drawPath(
                        path = frontWavePath,
                        color = Color.White.copy(alpha = 0.62f),
                        style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
                    )

                    // Static specular wall reflections
                    drawRect(
                        brush = leftGlassHighlight,
                        topLeft = Offset(cupCenterX - topHalfW * 0.76f, cupTopY),
                        size = Size(topHalfW * 0.40f, cupHeight)
                    )
                    drawRect(
                        brush = rightGlassHighlight,
                        topLeft = Offset(cupCenterX + topHalfW * 0.36f, cupTopY),
                        size = Size(topHalfW * 0.24f, cupHeight)
                    )
                }

                // Glass cup outer rim & top elliptical opening
                drawPath(path = cupPath, color = rimStrokeColor, style = cupStroke)
                drawOval(
                    brush = topRimBrush,
                    topLeft = Offset(cupCenterX - topHalfW, cupTopY),
                    size = Size(topHalfW * 2f, rimRy * 2f)
                )
                drawOval(
                    color = rimStrokeColor,
                    topLeft = Offset(cupCenterX - topHalfW, cupTopY),
                    size = Size(topHalfW * 2f, rimRy * 2f),
                    style = cupStroke
                )

                val fillRatioY = ((surfaceY - cupTopY) / cupHeight).coerceIn(0f, 1f)
                val wallRightX = cupCenterX + (topHalfW - (topHalfW - botHalfW) * fillRatioY)
                drawLine(
                    color = tickColor,
                    start = Offset(wallRightX + 4.dp.toPx(), surfaceY),
                    end = Offset(wallRightX + 26.dp.toPx(), surfaceY),
                    strokeWidth = 1.4.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawCircle(
                    color = dotColor,
                    radius = 2.8.dp.toPx(),
                    center = Offset(wallRightX + 3.dp.toPx(), surfaceY)
                )
            }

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
                            (slideInVertically(initialOffsetY = { it / 2 }, animationSpec = MotionTokens.dropletSpec()) + fadeIn(tween(180)))
                                .togetherWith(slideOutVertically(targetOffsetY = { -it / 2 }, animationSpec = tween(140)) + fadeOut(tween(140)))
                                .using(SizeTransform(clip = false))
                        }
                    },
                    label = "binPercentRoll"
                ) { pct ->
                    Text(
                        text = "$pct%",
                        color = palette.textPrimary,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.8).sp
                    )
                }
                Text(
                    text = "used",
                    color = palette.textMuted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        if (chartAlpha > 0.01f) {
            val trackColor = palette.progressTrack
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
                Canvas(modifier = Modifier.size(184.dp)) {
                    val strokePx = ringStroke.width
                    val inset = strokePx / 2f + 4.dp.toPx()
                    val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
                    val topLeft = Offset(inset, inset)

                    drawArc(
                        color = trackColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = ringStroke
                    )

                    val totalSweep = 360f * fillFraction.coerceIn(0.05f, 0.96f)
                    val gapDegrees = if (activeLayers.size > 1) 4f else 0f
                    val usableSweep = (totalSweep - gapDegrees * activeLayers.size).coerceAtLeast(10f)
                    var curAngle = -90f

                    activeLayers.forEachIndexed { idx, spec ->
                        val segSweep = usableSweep * layerRatios[idx]
                        drawArc(
                            color = spec.color,
                            startAngle = curAngle,
                            sweepAngle = segSweep,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = ringStroke
                        )
                        curAngle += segSweep + gapDegrees
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$usedPct%",
                        color = palette.textPrimary,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.8).sp
                    )
                    Text(
                        text = "used",
                        color = palette.textMuted,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

private fun absTiltBuffer(tiltPx: Float): Float = if (tiltPx < 0f) -tiltPx else tiltPx

@Composable
private fun BinChartSegmentedToggle(
    morphProgress: Float,
    onSelectChart: (Boolean) -> Unit
) {
    val palette = GlassColors
    val thumbProgress = morphProgress.coerceIn(0f, 1f)
    BoxWithConstraints(
        modifier = Modifier
            .width(176.dp)
            .height(38.dp)
            .clip(CircleShape)
            .background(palette.segmentedTrack, CircleShape)
            .border(1.dp, palette.cardBorder, CircleShape)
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
                    color = if (!isChart) palette.textPrimary else palette.textMuted,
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
                    color = if (isChart) palette.textPrimary else palette.textMuted,
                    fontSize = 13.sp,
                    fontWeight = if (isChart) FontWeight.SemiBold else FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun CategoryRowItem(
    spec: StorageLayerSpec,
    onClick: () -> Unit
) {
    val palette = GlassColors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .liquidDropletPress(haptic = true, shape = RoundedCornerShape(16.dp))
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
                tint = contrastTintFor(spec.color),
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = spec.label,
            color = palette.textPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = formatBytes(spec.bytes),
            color = palette.textMuted,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(Modifier.width(4.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = palette.iconMuted,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun ClearCachePrimaryCta(
    pillState: CleanPillState,
    onClick: () -> Unit
) {
    val palette = GlassColors
    val reducedMotion = LocalReducedMotion.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .shadow(
                elevation = if (palette.isDark) 12.dp else 14.dp,
                shape = CircleShape,
                ambientColor = palette.dockShadow,
                spotColor = palette.dockShadow
            )
            .liquidDropletPress(haptic = true, shape = CircleShape)
            .clip(CircleShape)
            .background(
                Brush.verticalGradient(listOf(palette.ctaBgTop, palette.ctaBgBottom))
            )
            .border(1.dp, palette.ctaBorder, CircleShape)
            .clickable(enabled = pillState !is CleanPillState.Scanning, onClick = onClick)
            .animateContentSize(animationSpec = if (reducedMotion) snap() else MotionTokens.dropletSpec()),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = pillState,
            contentKey = { it::class },
            transitionSpec = {
                if (reducedMotion) {
                    fadeIn(tween(140)).togetherWith(fadeOut(tween(120)))
                } else {
                    (slideInVertically(initialOffsetY = { it / 3 }, animationSpec = MotionTokens.dropletSpec()) + fadeIn(tween(180)))
                        .togetherWith(slideOutVertically(targetOffsetY = { -it / 3 }, animationSpec = tween(140)) + fadeOut(tween(140)))
                }
            },
            label = "clearCacheMorph"
        ) { current ->
            when (current) {
                is CleanPillState.Idle -> {
                    Text(
                        text = "Clear Cache",
                        color = palette.ctaText,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                is CleanPillState.Scanning -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            color = palette.ctaText,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Scanning...",
                            color = palette.ctaText,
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
                            tint = palette.ctaText,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Freed ${current.amountLabel} ✓",
                            color = palette.ctaText,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}
