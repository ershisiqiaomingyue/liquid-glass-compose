package io.github.ershisiqiaomingyue.liquidglass.components

import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp
import io.github.ershisiqiaomingyue.liquidglass.core.LocalGlassMotionScale
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sign

// Measure in physical pixels. Right swipes must still exit to the right in RTL.
internal fun messageSwipeTarget(
    offset: Float, velocity: Float, density: Float, window: Int, width: Int,
): Float {
    val distance = abs(offset)
    val fling = distance >= 12f * density && velocity * offset > 0f && abs(velocity) >= 850f * density
    if (!fling && distance < 48f * density) return 0f
    val beyondEdge = (maxOf(window, width) + width) / 2f + 24f * density
    return sign(offset) * maxOf(distance, beyondEdge)
}

@Composable
internal fun Modifier.messageSwipe(onMoving: (Boolean) -> Unit, dismiss: () -> Unit): Modifier {
    val scope = rememberCoroutineScope()
    val scale by rememberUpdatedState(LocalGlassMotionScale.current.coerceIn(0f, 4f))
    val window by rememberUpdatedState(LocalWindowInfo.current.containerSize.width)
    val moving by rememberUpdatedState(onMoving)
    val close by rememberUpdatedState(dismiss)
    var x by remember { mutableFloatStateOf(0f) }
    // Move the entire rounded layer, including its shadow. Don't measure on every drag frame.
    return graphicsLayer { translationX = x }.pointerInput(Unit) {
        val velocity = VelocityTracker()
        var settle: Job? = null
        var exiting = false
        fun finish(target: Float) {
            if (exiting) return
            exiting = target != 0f
            settle?.cancel()
            settle = scope.launch {
                val speed = scale
                if (speed > 0f && x != target) {
                    val duration = ((if (exiting) 195f else 155f) / speed).roundToInt().coerceAtLeast(1)
                    animate(x, target, animationSpec = tween(duration, easing = LinearOutSlowInEasing)) { value, _ ->
                        x = value
                    }
                }
                x = target
                if (exiting) {
                    // Commit the off-screen frame before a wrapping popup can shrink to zero.
                    withFrameNanos { }
                    close()
                } else moving(false)
            }
        }
        detectHorizontalDragGestures(
            onDragStart = {
                if (!exiting) {
                    settle?.cancel()
                    velocity.resetTracking()
                    moving(true)
                }
            },
            onHorizontalDrag = { change, amount ->
                if (!exiting) {
                    x += amount
                    velocity.addPosition(change.uptimeMillis, Offset(x, 0f))
                }
            },
            onDragEnd = { finish(messageSwipeTarget(x, velocity.calculateVelocity().x, density, window, size.width)) },
            onDragCancel = { finish(0f) },
        )
    }
}
