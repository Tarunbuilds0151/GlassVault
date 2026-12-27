package com.glassvault.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Share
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.glassvault.app.data.StorageRepository
import com.glassvault.app.model.VaultFile
import com.glassvault.app.ui.components.FileDetailsDialog
import com.glassvault.app.ui.theme.GlassCircleButton
import com.glassvault.app.ui.theme.GlassSurfaceBox
import com.glassvault.app.ui.theme.LocalReducedMotion
import com.glassvault.app.ui.theme.MotionTokens
import com.glassvault.app.ui.theme.VaultColors
import com.glassvault.app.ui.theme.rubberBandOffset
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.abs

@Composable
fun PhotoViewerScreen(
    images: List<VaultFile>,
    initialIndex: Int,
    onBack: () -> Unit,
    onShare: (VaultFile) -> Unit
) {
    if (images.isEmpty()) {
        LaunchedEffect(Unit) { onBack() }
        return
    }

    val reducedMotion = LocalReducedMotion.current
    val scope = rememberCoroutineScope()
    val safeInitial = initialIndex.coerceIn(0, images.lastIndex)
    val pagerState = rememberPagerState(initialPage = safeInitial, pageCount = { images.size })
    var showChrome by remember { mutableStateOf(true) }
    var showInfoDialog by remember { mutableStateOf(false) }
    var imageDimensions by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var backdropAlphaFactor by remember { mutableFloatStateOf(1f) }
    var isClosing by remember { mutableStateOf(false) }

    val enterScale = remember { Animatable(if (reducedMotion) 1f else 0.90f) }
    val enterAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch { enterAlpha.animateTo(1f, tween(200)) }
        launch {
            if (reducedMotion) enterScale.snapTo(1f)
            else enterScale.animateTo(1f, MotionTokens.SpringFluid)
        }
    }

    fun dismissSmooth() {
        if (isClosing) return
        isClosing = true
        scope.launch {
            launch { enterAlpha.animateTo(0f, tween(160)) }
            if (!reducedMotion) {
                launch { enterScale.animateTo(0.88f, tween(160)) }
            }
        }.invokeOnCompletion { onBack() }
    }

    BackHandler { dismissSmooth() }

    val currentImage = images[pagerState.currentPage]

    LaunchedEffect(showChrome, pagerState.currentPage) {
        if (showChrome && !showInfoDialog) {
            delay(3500L)
            showChrome = false
        }
    }

    LaunchedEffect(currentImage.path, showInfoDialog) {
        if (showInfoDialog) {
            imageDimensions = StorageRepository.getImageDimensions(currentImage.path)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VaultColors.PhotoBackdrop.copy(alpha = (enterAlpha.value * backdropAlphaFactor).coerceIn(0f, 1f)))
            .graphicsLayer {
                val s = enterScale.value
                scaleX = s
                scaleY = s
                alpha = enterAlpha.value
            }
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            beyondViewportPageCount = 1
        ) { page ->
            val photo = images[page]
            ZoomablePhotoPage(
                photo = photo,
                isCurrentPage = page == pagerState.currentPage,
                onSingleTap = { showChrome = !showChrome },
                onDragBackdropAlpha = { factor -> backdropAlphaFactor = factor },
                onDragDismiss = { dismissSmooth() }
            )
        }

        AnimatedVisibility(
            visible = showChrome && backdropAlphaFactor > 0.85f,
            enter = if (reducedMotion) fadeIn(tween(150)) else {
                slideInVertically(
                    initialOffsetY = { -it / 2 },
                    animationSpec = MotionTokens.snappySpec()
                ) + fadeIn(tween(200))
            },
            exit = if (reducedMotion) fadeOut(tween(140)) else {
                slideOutVertically(
                    targetOffsetY = { -it / 2 },
                    animationSpec = tween(150)
                ) + fadeOut(tween(150))
            },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
        ) {
            GlassSurfaceBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                shape = RoundedCornerShape(22.dp),
                topColor = Color(0xCC1E2028),
                bottomColor = Color(0xDD111318),
                rimBright = Color.White.copy(alpha = 0.24f),
                rimDim = Color.White.copy(alpha = 0.06f),
                enableBlur = true
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassCircleButton(
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        onClick = ::dismissSmooth,
                        size = 40.dp,
                        iconTint = Color.White,
                        topColor = Color(0xCC2C2F3A),
                        bottomColor = Color(0xD91A1C24),
                        rimBright = Color.White.copy(alpha = 0.28f),
                        rimDim = Color.White.copy(alpha = 0.06f)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = currentImage.name,
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${pagerState.currentPage + 1} of ${images.size}",
                            color = Color(0xFFA8ACB8),
                            fontSize = 11.sp
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GlassCircleButton(
                            icon = Icons.Rounded.Share,
                            contentDescription = "Share image",
                            onClick = { onShare(currentImage) },
                            size = 40.dp,
                            iconTint = Color.White,
                            topColor = Color(0xCC2C2F3A),
                            bottomColor = Color(0xD91A1C24),
                            rimBright = Color.White.copy(alpha = 0.28f),
                            rimDim = Color.White.copy(alpha = 0.06f)
                        )
                        GlassCircleButton(
                            icon = Icons.Rounded.Info,
                            contentDescription = "Image details",
                            onClick = { showInfoDialog = true },
                            size = 40.dp,
                            iconTint = Color.White,
                            topColor = Color(0xCC2C2F3A),
                            bottomColor = Color(0xD91A1C24),
                            rimBright = Color.White.copy(alpha = 0.28f),
                            rimDim = Color.White.copy(alpha = 0.06f)
                        )
                    }
                }
            }
        }
    }

    if (showInfoDialog) {
        FileDetailsDialog(
            file = currentImage,
            dimensions = imageDimensions,
            onDismiss = { showInfoDialog = false }
        )
    }
}

@Composable
private fun ZoomablePhotoPage(
    photo: VaultFile,
    isCurrentPage: Boolean,
    onSingleTap: () -> Unit,
    onDragBackdropAlpha: (Float) -> Unit,
    onDragDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val reducedMotion = LocalReducedMotion.current

    val scaleAnim = remember(photo.path) { Animatable(1f) }
    val panXAnim = remember(photo.path) { Animatable(0f) }
    val panYAnim = remember(photo.path) { Animatable(0f) }
    val dismissYAnim = remember(photo.path) { Animatable(0f) }

    LaunchedEffect(isCurrentPage) {
        if (!isCurrentPage) {
            scaleAnim.snapTo(1f)
            panXAnim.snapTo(0f)
            panYAnim.snapTo(0f)
            dismissYAnim.snapTo(0f)
            onDragBackdropAlpha(1f)
        }
    }

    val dragRatio = (abs(dismissYAnim.value) / 480f).coerceIn(0f, 1f)
    val dragScale = 1f - 0.24f * dragRatio

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(photo.path) {
                detectTapGestures(
                    onTap = { onSingleTap() },
                    onDoubleTap = { tapOffset ->
                        scope.launch {
                            if (scaleAnim.value > 1.2f) {
                                val spec = if (reducedMotion) snap() else MotionTokens.SpringFluid
                                launch { scaleAnim.animateTo(1f, spec) }
                                launch { panXAnim.animateTo(0f, spec) }
                                launch { panYAnim.animateTo(0f, spec) }
                            } else {
                                val targetScale = 2.5f
                                val centerX = size.width / 2f
                                val centerY = size.height / 2f
                                val maxX = (size.width * (targetScale - 1f)) / 2f
                                val maxY = (size.height * (targetScale - 1f)) / 2f
                                val targetX = ((centerX - tapOffset.x) * (targetScale - 1f)).coerceIn(-maxX, maxX)
                                val targetY = ((centerY - tapOffset.y) * (targetScale - 1f)).coerceIn(-maxY, maxY)
                                val spec = if (reducedMotion) snap() else MotionTokens.SpringFluid
                                launch { scaleAnim.animateTo(targetScale, spec) }
                                launch { panXAnim.animateTo(targetX, spec) }
                                launch { panYAnim.animateTo(targetY, spec) }
                            }
                        }
                    }
                )
            }
            .pointerInput(photo.path) {
                val tracker = VelocityTracker()
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    tracker.resetTracking()
                    tracker.addPosition(down.uptimeMillis, down.position)

                    var cumX = 0f
                    var cumY = 0f
                    var verticalDismissLocked = false
                    var rawDismissY = dismissYAnim.value
                    val slop = viewConfiguration.touchSlop

                    do {
                        val event = awaitPointerEvent()
                        val pressed = event.changes.filter { it.pressed }
                        val pointerCount = pressed.size

                        if (pointerCount >= 2 || scaleAnim.value > 1.02f) {
                            verticalDismissLocked = false
                            val zoomChange = event.calculateZoom()
                            val panChange = event.calculatePan()
                            val newScale = (scaleAnim.value * zoomChange).coerceIn(1f, 4.5f)

                            scope.launch {
                                scaleAnim.snapTo(newScale)
                                if (newScale <= 1.02f) {
                                    panXAnim.snapTo(0f)
                                    panYAnim.snapTo(0f)
                                } else {
                                    val maxX = (size.width * (newScale - 1f)) / 2f
                                    val maxY = (size.height * (newScale - 1f)) / 2f
                                    panXAnim.snapTo((panXAnim.value + panChange.x).coerceIn(-maxX, maxX))
                                    panYAnim.snapTo((panYAnim.value + panChange.y).coerceIn(-maxY, maxY))
                                }
                            }
                            event.changes.forEach { it.consume() }
                        } else if (pointerCount == 1) {
                            val change = pressed.first()
                            val delta = change.position - change.previousPosition
                            cumX += delta.x
                            cumY += delta.y

                            if (!verticalDismissLocked && abs(cumY) > slop && abs(cumY) > abs(cumX) * 1.15f) {
                                verticalDismissLocked = true
                            }

                            if (verticalDismissLocked) {
                                tracker.addPosition(change.uptimeMillis, change.position)
                                rawDismissY += delta.y
                                val mappedY = if (rawDismissY < 0f) {
                                    rubberBandOffset(rawDismissY, dimension = 180f)
                                } else {
                                    rawDismissY
                                }
                                val alphaFactor = (1f - (abs(mappedY) / 480f) * 0.85f).coerceIn(0.15f, 1f)
                                onDragBackdropAlpha(alphaFactor)
                                scope.launch { dismissYAnim.snapTo(mappedY) }
                                change.consume()
                            }
                        }
                    } while (event.changes.any { it.pressed })

                    if (verticalDismissLocked) {
                        val velY = tracker.calculateVelocity().y
                        val projected = rawDismissY + (velY / 1000f) * 0.992f / (1f - 0.992f)
                        if (rawDismissY > 180f || velY > 950f || (rawDismissY > 40f && projected > 260f)) {
                            scope.launch {
                                onDragBackdropAlpha(0f)
                                dismissYAnim.animateTo(
                                    targetValue = size.height.toFloat() * 0.65f,
                                    animationSpec = tween(160)
                                )
                                onDragDismiss()
                            }
                        } else {
                            scope.launch {
                                onDragBackdropAlpha(1f)
                                dismissYAnim.animateTo(
                                    targetValue = 0f,
                                    animationSpec = if (reducedMotion) snap() else MotionTokens.SpringBouncy,
                                    initialVelocity = velY
                                )
                            }
                        }
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(File(photo.path))
                .crossfade(true)
                .build(),
            contentDescription = photo.name,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val effectiveScale = scaleAnim.value * dragScale
                    scaleX = effectiveScale
                    scaleY = effectiveScale
                    translationX = panXAnim.value
                    translationY = panYAnim.value + dismissYAnim.value
                }
        )
    }
}
