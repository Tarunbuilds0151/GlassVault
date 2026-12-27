package com.glassvault.app.ui.theme

import android.content.Context
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.abs

object MotionTokens {
    val SpringSnappy: SpringSpec<Float> = spring(
        dampingRatio = 0.78f,
        stiffness = 560f
    )
    val SpringFluid: SpringSpec<Float> = spring(
        dampingRatio = 0.85f,
        stiffness = 320f
    )
    val SpringBouncy: SpringSpec<Float> = spring(
        dampingRatio = 0.65f,
        stiffness = 380f
    )
    // Minimalistic iOS water-drop surface-tension spring
    val DropletSpring: SpringSpec<Float> = spring(
        dampingRatio = 0.72f,
        stiffness = 520f
    )

    fun <T> snappySpec(): SpringSpec<T> = spring(
        dampingRatio = 0.78f,
        stiffness = 560f
    )

    fun <T> fluidSpec(): SpringSpec<T> = spring(
        dampingRatio = 0.85f,
        stiffness = 320f
    )

    fun <T> dropletSpec(): SpringSpec<T> = spring(
        dampingRatio = 0.72f,
        stiffness = 520f
    )

    val EffectsEnter: TweenSpec<Float> = tween(durationMillis = 220)
    val EffectsDismiss: TweenSpec<Float> = tween(durationMillis = 160)
}

val LocalReducedMotion = staticCompositionLocalOf { false }

@Composable
fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        val animScale = try {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            )
        } catch (_: Exception) {
            1f
        }
        val am = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager
        val touchExplore = am?.isEnabled == true && am.isTouchExplorationEnabled
        animScale == 0f || touchExplore
    }
}

/**
 * Asymptotic rubber-banding resistance at boundaries (`offset * 0.35f` elastic curve).
 */
fun rubberBandOffset(overshoot: Float, dimension: Float = 320f): Float {
    if (overshoot == 0f) return 0f
    val sign = if (overshoot >= 0f) 1f else -1f
    val magnitude = abs(overshoot)
    return sign * (magnitude * 0.35f * dimension) / (dimension + magnitude * 0.35f)
}

/**
 * Minimalistic iOS water-drop surface-tension press: subtle squish (`scaleX = 1.03f, scaleY = 0.95f`)
 * rebounding elastically to `1f` via [MotionTokens.DropletSpring], paired with a faint glossy
 * radial specular highlight at the touch point and a light haptic tick.
 */
fun Modifier.liquidDropletPress(
    haptic: Boolean = true,
    shape: Shape? = null,
    pressScaleX: Float = 1.03f,
    pressScaleY: Float = 0.95f,
    onPressChange: ((Boolean) -> Unit)? = null
): Modifier = composed {
    val reducedMotion = LocalReducedMotion.current
    val hapticFeedback = LocalHapticFeedback.current
    var isPressed by remember { mutableStateOf(false) }
    var touchOffset by remember { mutableStateOf(Offset.Zero) }
    val reusablePath = remember { Path() }

    val animScaleX by animateFloatAsState(
        targetValue = if (isPressed && !reducedMotion) pressScaleX else 1f,
        animationSpec = if (reducedMotion) snap() else MotionTokens.DropletSpring,
        label = "dropletScaleX"
    )
    val animScaleY by animateFloatAsState(
        targetValue = if (isPressed && !reducedMotion) pressScaleY else 1f,
        animationSpec = if (reducedMotion) snap() else MotionTokens.DropletSpring,
        label = "dropletScaleY"
    )
    val glowAlpha by animateFloatAsState(
        targetValue = if (isPressed) 0.22f else 0f,
        animationSpec = tween(durationMillis = if (isPressed) 80 else 200),
        label = "dropletGlow"
    )

    LaunchedEffect(isPressed) {
        onPressChange?.invoke(isPressed)
    }

    this
        .pointerInput(haptic) {
            awaitEachGesture {
                val down = awaitFirstDown(
                    requireUnconsumed = false,
                    pass = PointerEventPass.Initial
                )
                touchOffset = down.position
                isPressed = true
                if (haptic) {
                    hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
                val startPos = down.position
                val slop = viewConfiguration.touchSlop
                try {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val pointer = event.changes.firstOrNull { it.id == down.id }
                        if (pointer == null || !pointer.pressed) {
                            break
                        }
                        if ((pointer.position - startPos).getDistance() > slop * 1.4f) {
                            break
                        }
                    }
                } finally {
                    isPressed = false
                }
            }
        }
        .graphicsLayer {
            scaleX = animScaleX
            scaleY = animScaleY
        }
        .drawWithContent {
            drawContent()
            if (glowAlpha > 0.005f) {
                val radius = maxOf(size.width, size.height) * 0.65f
                val highlightBrush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = glowAlpha),
                        Color.White.copy(alpha = glowAlpha * 0.25f),
                        Color.Transparent
                    ),
                    center = touchOffset,
                    radius = radius.coerceAtLeast(48f)
                )
                if (shape != null) {
                    val outline = shape.createOutline(size, layoutDirection, this)
                    when (outline) {
                        is Outline.Rounded -> {
                            reusablePath.reset()
                            reusablePath.addRoundRect(outline.roundRect)
                            clipPath(reusablePath) {
                                drawRect(brush = highlightBrush)
                            }
                            drawPath(
                                path = reusablePath,
                                color = Color.White.copy(alpha = glowAlpha * 0.55f),
                                style = Stroke(width = 1.2.dp.toPx())
                            )
                        }
                        else -> drawOutline(
                            outline = outline,
                            brush = highlightBrush
                        )
                    }
                } else {
                    drawRect(brush = highlightBrush)
                }
            }
        }
}

/**
 * Tactile glass press helper delegating to [liquidDropletPress] for uniform surface-tension feel.
 */
fun Modifier.liquidGlassPress(
    scaleDown: Float = 0.96f,
    haptic: Boolean = true,
    shape: Shape? = null,
    onPressChange: ((Boolean) -> Unit)? = null
): Modifier = liquidDropletPress(
    haptic = haptic,
    shape = shape,
    pressScaleX = (1f + (1f - scaleDown) * 0.45f).coerceAtMost(1.035f),
    pressScaleY = scaleDown.coerceIn(0.90f, 0.98f),
    onPressChange = onPressChange
)

/**
 * Staggered iOS reveal: gentle 14.dp upward glide + 0.97f -> 1f scale + opacity fade staggered by
 * 30ms per index (capped at index 6 so long lists remain instant). Animates strictly inside
 * [graphicsLayer] to avoid layout recomposition.
 */
fun Modifier.staggeredGlassReveal(
    index: Int,
    key: Any? = Unit
): Modifier = composed {
    val reducedMotion = LocalReducedMotion.current
    var visible by remember(key) { mutableStateOf(reducedMotion) }

    LaunchedEffect(key, reducedMotion) {
        if (reducedMotion) {
            visible = true
        } else if (!visible) {
            val staggerMs = index.coerceIn(0, 6) * 30L
            if (staggerMs > 0L) delay(staggerMs)
            visible = true
        }
    }

    val progress by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = if (reducedMotion) snap() else MotionTokens.SpringFluid,
        label = "staggerProgress"
    )
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = if (reducedMotion) snap() else tween(durationMillis = 220),
        label = "staggerAlpha"
    )

    graphicsLayer {
        if (!reducedMotion) {
            val scale = 0.97f + 0.03f * progress
            scaleX = scale
            scaleY = scale
            translationY = (1f - progress) * 14.dp.toPx()
        }
        this.alpha = alpha
    }
}
