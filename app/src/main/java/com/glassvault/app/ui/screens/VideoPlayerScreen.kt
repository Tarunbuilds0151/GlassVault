package com.glassvault.app.ui.screens

import android.net.Uri
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.glassvault.app.model.VaultFile
import com.glassvault.app.ui.theme.GlassCircleButton
import com.glassvault.app.ui.theme.GlassSurfaceBox
import com.glassvault.app.ui.theme.LocalReducedMotion
import com.glassvault.app.ui.theme.MotionTokens
import com.glassvault.app.ui.theme.VaultColors
import com.glassvault.app.ui.theme.liquidDropletPress
import com.glassvault.app.ui.theme.rubberBandOffset
import com.glassvault.app.util.formatDurationMs
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.abs

@OptIn(UnstableApi::class)
@Composable
fun VideoPlayerScreen(
    video: VaultFile,
    onBack: () -> Unit,
    onOpenExternally: (VaultFile) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val reducedMotion = LocalReducedMotion.current
    val scope = rememberCoroutineScope()

    val enterScale = remember { Animatable(if (reducedMotion) 1f else 0.92f) }
    val enterAlpha = remember { Animatable(0f) }
    val dismissYAnim = remember(video.path) { Animatable(0f) }
    var isClosing by remember { mutableStateOf(false) }

    var showControls by remember { mutableStateOf(true) }
    var isPlaying by remember { mutableStateOf(true) }
    var isBuffering by remember { mutableStateOf(true) }
    var isMuted by remember { mutableStateOf(false) }
    var currentPosMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(0L) }
    var isScrubbing by remember { mutableStateOf(false) }
    var scrubFraction by remember { mutableFloatStateOf(0f) }
    var playbackError by remember { mutableStateOf<String?>(null) }

    val exoPlayer = remember(video.path) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(Uri.fromFile(File(video.path))))
            prepare()
            playWhenReady = true
        }
    }

    DisposableEffect(exoPlayer, lifecycleOwner) {
        val playerListener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                if (playbackState == Player.STATE_READY) {
                    durationMs = exoPlayer.duration.coerceAtLeast(0L)
                    playbackError = null
                } else if (playbackState == Player.STATE_ENDED) {
                    showControls = true
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                playbackError = "Unable to decode this video format."
                isBuffering = false
                showControls = true
            }
        }
        val lifecycleObserver = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                exoPlayer.pause()
            }
        }
        exoPlayer.addListener(playerListener)
        lifecycleOwner.lifecycle.addObserver(lifecycleObserver)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(lifecycleObserver)
            exoPlayer.removeListener(playerListener)
            exoPlayer.release()
        }
    }

    LaunchedEffect(Unit) {
        launch { enterAlpha.animateTo(1f, tween(200)) }
        launch {
            if (reducedMotion) enterScale.snapTo(1f)
            else enterScale.animateTo(1f, MotionTokens.SpringFluid)
        }
    }

    // Auto-hide controls after 3s when actively playing
    LaunchedEffect(showControls, isPlaying, isScrubbing, playbackError) {
        if (showControls && isPlaying && !isScrubbing && playbackError == null) {
            delay(3000L)
            showControls = false
        }
    }

    // Poll playback position cleanly without unnecessary recompositions
    LaunchedEffect(exoPlayer, isPlaying, showControls) {
        while (true) {
            if (!isScrubbing) {
                currentPosMs = exoPlayer.currentPosition.coerceAtLeast(0L)
                val dur = exoPlayer.duration
                if (dur > 0L) durationMs = dur
            }
            delay(if (isPlaying && showControls) 250L else 600L)
        }
    }

    fun dismissSmooth() {
        if (isClosing) return
        isClosing = true
        exoPlayer.pause()
        scope.launch {
            launch { enterAlpha.animateTo(0f, tween(160)) }
            if (!reducedMotion) {
                launch { enterScale.animateTo(0.88f, tween(160)) }
            }
        }.invokeOnCompletion { onBack() }
    }

    BackHandler { dismissSmooth() }

    val dragRatio = (abs(dismissYAnim.value) / 480f).coerceIn(0f, 1f)
    val dragScale = 1f - 0.22f * dragRatio
    val backdropAlpha = (enterAlpha.value * (1f - dragRatio * 0.85f)).coerceIn(0f, 1f)

    val darkGlassTop = Color(0xCC1E2028)
    val darkGlassBottom = Color(0xDD111318)
    val darkRimBright = Color.White.copy(alpha = 0.24f)
    val darkRimDim = Color.White.copy(alpha = 0.06f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF070709).copy(alpha = backdropAlpha))
            .graphicsLayer {
                alpha = enterAlpha.value
            }
            .pointerInput(video.path) {
                detectTapGestures(onTap = { showControls = !showControls })
            }
            .pointerInput(video.path) {
                val tracker = VelocityTracker()
                detectVerticalDragGestures(
                    onDragStart = { tracker.resetTracking() },
                    onVerticalDrag = { change, dragAmount ->
                        change.consume()
                        tracker.addPosition(change.uptimeMillis, change.position)
                        val next = dismissYAnim.value + dragAmount
                        val mapped = if (next < 0f) rubberBandOffset(next, 180f) else next
                        scope.launch { dismissYAnim.snapTo(mapped) }
                    },
                    onDragCancel = {
                        scope.launch {
                            dismissYAnim.animateTo(
                                0f,
                                if (reducedMotion) snap() else MotionTokens.DropletSpring
                            )
                        }
                    },
                    onDragEnd = {
                        val velY = tracker.calculateVelocity().y
                        val cur = dismissYAnim.value
                        val projected = cur + (velY / 1000f) * 0.992f / (1f - 0.992f)
                        if (cur > 170f || velY > 950f || (cur > 40f && projected > 250f)) {
                            scope.launch {
                                dismissYAnim.animateTo(
                                    targetValue = size.height.toFloat() * 0.65f,
                                    animationSpec = tween(160)
                                )
                                dismissSmooth()
                            }
                        } else {
                            scope.launch {
                                dismissYAnim.animateTo(
                                    targetValue = 0f,
                                    animationSpec = if (reducedMotion) snap() else MotionTokens.DropletSpring,
                                    initialVelocity = velY
                                )
                            }
                        }
                    }
                )
            }
    ) {
        // Video Surface
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    layoutParams = FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    useController = false
                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                    player = exoPlayer
                }
            },
            update = { view ->
                if (view.player !== exoPlayer) {
                    view.player = exoPlayer
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val s = enterScale.value * dragScale
                    scaleX = s
                    scaleY = s
                    translationY = dismissYAnim.value
                }
        )

        if (isBuffering && playbackError == null) {
            CircularProgressIndicator(
                color = Color.White,
                strokeWidth = 2.5.dp,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(40.dp)
            )
        }

        playbackError?.let { msg ->
            GlassSurfaceBox(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 28.dp),
                shape = RoundedCornerShape(24.dp),
                topColor = darkGlassTop,
                bottomColor = darkGlassBottom,
                rimBright = darkRimBright,
                rimDim = darkRimDim,
                enableBlur = true
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = msg,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.height(14.dp))
                    Box(
                        modifier = Modifier
                            .liquidDropletPress(shape = CircleShape)
                            .clip(CircleShape)
                            .background(Color.White)
                            .clickable {
                                dismissSmooth()
                                onOpenExternally(video)
                            }
                            .padding(horizontal = 20.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = "Open With External App",
                            color = Color(0xFF111318),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Top Frosted Glass Control Bar
        AnimatedVisibility(
            visible = showControls && dragRatio < 0.2f,
            enter = if (reducedMotion) fadeIn(tween(150)) else {
                slideInVertically(initialOffsetY = { -it / 2 }, animationSpec = MotionTokens.snappySpec()) + fadeIn(tween(200))
            },
            exit = if (reducedMotion) fadeOut(tween(140)) else {
                slideOutVertically(targetOffsetY = { -it / 2 }, animationSpec = tween(150)) + fadeOut(tween(150))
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
                topColor = darkGlassTop,
                bottomColor = darkGlassBottom,
                rimBright = darkRimBright,
                rimDim = darkRimDim,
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
                        rimBright = darkRimBright,
                        rimDim = darkRimDim
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = video.name,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    GlassCircleButton(
                        icon = if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = if (isMuted) "Unmute" else "Mute",
                        onClick = {
                            isMuted = !isMuted
                            exoPlayer.volume = if (isMuted) 0f else 1f
                        },
                        size = 40.dp,
                        iconTint = Color.White,
                        topColor = Color(0xCC2C2F3A),
                        bottomColor = Color(0xD91A1C24),
                        rimBright = darkRimBright,
                        rimDim = darkRimDim
                    )
                }
            }
        }

        // Center Play/Pause + -10s / +10s Glass Controls
        AnimatedVisibility(
            visible = showControls && playbackError == null && dragRatio < 0.2f,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(150)),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassCircleButton(
                    icon = Icons.Rounded.Replay10,
                    contentDescription = "Back 10 seconds",
                    onClick = {
                        val next = (exoPlayer.currentPosition - 10_000L).coerceAtLeast(0L)
                        exoPlayer.seekTo(next)
                        currentPosMs = next
                    },
                    size = 50.dp,
                    iconTint = Color.White,
                    topColor = Color(0xCC262934),
                    bottomColor = Color(0xD914161D),
                    rimBright = darkRimBright,
                    rimDim = darkRimDim,
                    enableBlur = true
                )
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .liquidDropletPress(shape = CircleShape, pressScaleX = 1.05f, pressScaleY = 0.92f)
                        .clip(CircleShape)
                        .background(Color(0xD92B2F3D))
                        .border(1.dp, Color.White.copy(alpha = 0.36f), CircleShape)
                        .clickable {
                            if (exoPlayer.playbackState == Player.STATE_ENDED) {
                                exoPlayer.seekTo(0L)
                                exoPlayer.play()
                            } else if (exoPlayer.isPlaying) {
                                exoPlayer.pause()
                            } else {
                                exoPlayer.play()
                            }
                            showControls = true
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = Color.White,
                        modifier = Modifier.size(34.dp)
                    )
                }
                GlassCircleButton(
                    icon = Icons.Rounded.Forward10,
                    contentDescription = "Forward 10 seconds",
                    onClick = {
                        val target = exoPlayer.currentPosition + 10_000L
                        val clamped = if (durationMs > 0L) target.coerceAtMost(durationMs) else target
                        exoPlayer.seekTo(clamped)
                        currentPosMs = clamped
                    },
                    size = 50.dp,
                    iconTint = Color.White,
                    topColor = Color(0xCC262934),
                    bottomColor = Color(0xD914161D),
                    rimBright = darkRimBright,
                    rimDim = darkRimDim,
                    enableBlur = true
                )
            }
        }

        // Bottom Frosted Seek Bar
        AnimatedVisibility(
            visible = showControls && playbackError == null && dragRatio < 0.2f,
            enter = if (reducedMotion) fadeIn(tween(150)) else {
                slideInVertically(initialOffsetY = { it / 2 }, animationSpec = MotionTokens.snappySpec()) + fadeIn(tween(200))
            },
            exit = if (reducedMotion) fadeOut(tween(140)) else {
                slideOutVertically(targetOffsetY = { it / 2 }, animationSpec = tween(150)) + fadeOut(tween(150))
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
        ) {
            val safeDuration = durationMs.coerceAtLeast(1L)
            val displayedFraction = if (isScrubbing) {
                scrubFraction
            } else {
                (currentPosMs.toFloat() / safeDuration.toFloat()).coerceIn(0f, 1f)
            }
            val displayedTimeMs = if (isScrubbing) (scrubFraction * safeDuration).toLong() else currentPosMs

            GlassSurfaceBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                shape = RoundedCornerShape(22.dp),
                topColor = darkGlassTop,
                bottomColor = darkGlassBottom,
                rimBright = darkRimBright,
                rimDim = darkRimDim,
                enableBlur = true
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Slider(
                        value = displayedFraction,
                        onValueChange = { frac ->
                            isScrubbing = true
                            scrubFraction = frac
                        },
                        onValueChangeFinished = {
                            val targetMs = (scrubFraction * safeDuration).toLong()
                            exoPlayer.seekTo(targetMs)
                            currentPosMs = targetMs
                            isScrubbing = false
                        },
                        colors = SliderDefaults.colors(
                            thumbColor = Color.White,
                            activeTrackColor = VaultColors.CatPhotos,
                            inactiveTrackColor = Color.White.copy(alpha = 0.24f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = formatDurationMs(displayedTimeMs),
                            color = Color.White.copy(alpha = 0.90f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = formatDurationMs(durationMs),
                            color = Color(0xFFA8ACB8),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}
