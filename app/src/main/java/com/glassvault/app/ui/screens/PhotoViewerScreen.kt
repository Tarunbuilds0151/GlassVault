package com.glassvault.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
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
import com.glassvault.app.ui.theme.VaultColors
import kotlinx.coroutines.delay
import java.io.File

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

    val safeInitial = initialIndex.coerceIn(0, images.lastIndex)
    val pagerState = rememberPagerState(initialPage = safeInitial, pageCount = { images.size })
    var showChrome by remember { mutableStateOf(true) }
    var showInfoDialog by remember { mutableStateOf(false) }
    var imageDimensions by remember { mutableStateOf<Pair<Int, Int>?>(null) }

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
            .background(VaultColors.ObsidianCanvas)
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
                onSingleTap = { showChrome = !showChrome }
            )
        }

        AnimatedVisibility(
            visible = showChrome,
            enter = fadeIn(),
            exit = fadeOut(),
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
                topColor = Color(0xCC161B2E),
                bottomColor = Color(0xDD0B0E18)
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
                        onClick = onBack,
                        size = 40.dp
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = currentImage.name,
                            color = VaultColors.TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${pagerState.currentPage + 1} of ${images.size}",
                            color = VaultColors.TextMuted,
                            fontSize = 11.sp
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GlassCircleButton(
                            icon = Icons.Rounded.Share,
                            contentDescription = "Share image",
                            onClick = { onShare(currentImage) },
                            size = 40.dp
                        )
                        GlassCircleButton(
                            icon = Icons.Rounded.Info,
                            contentDescription = "Image details",
                            onClick = { showInfoDialog = true },
                            size = 40.dp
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
    onSingleTap: () -> Unit
) {
    val context = LocalContext.current
    var scale by remember(photo.path) { mutableFloatStateOf(1f) }
    var offset by remember(photo.path) { mutableStateOf(Offset.Zero) }

    LaunchedEffect(isCurrentPage) {
        if (!isCurrentPage) {
            scale = 1f
            offset = Offset.Zero
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(photo.path) {
                detectTapGestures(
                    onTap = { onSingleTap() },
                    onDoubleTap = {
                        if (scale > 1.2f) {
                            scale = 1f
                            offset = Offset.Zero
                        } else {
                            scale = 2.5f
                        }
                    }
                )
            }
            .pointerInput(photo.path) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    do {
                        val event = awaitPointerEvent()
                        val pointerCount = event.changes.count { it.pressed }
                        if (pointerCount >= 2 || scale > 1.02f) {
                            val zoomChange = event.calculateZoom()
                            val panChange = event.calculatePan()
                            val newScale = (scale * zoomChange).coerceIn(1f, 4.5f)
                            scale = newScale
                            if (newScale <= 1.02f) {
                                offset = Offset.Zero
                            } else {
                                val maxX = (size.width * (newScale - 1f)) / 2f
                                val maxY = (size.height * (newScale - 1f)) / 2f
                                offset = Offset(
                                    x = (offset.x + panChange.x).coerceIn(-maxX, maxX),
                                    y = (offset.y + panChange.y).coerceIn(-maxY, maxY)
                                )
                            }
                            if (pointerCount >= 2 || scale > 1.02f) {
                                event.changes.forEach { it.consume() }
                            }
                        }
                    } while (event.changes.any { it.pressed })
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
                    scaleX = scale
                    scaleY = scale
                    translationX = offset.x
                    translationY = offset.y
                }
        )
    }
}
