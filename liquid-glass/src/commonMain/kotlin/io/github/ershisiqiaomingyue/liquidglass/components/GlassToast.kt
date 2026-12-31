package io.github.ershisiqiaomingyue.liquidglass.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSize
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSprings
import io.github.ershisiqiaomingyue.liquidglass.core.GlassTheme
import io.github.ershisiqiaomingyue.liquidglass.core.LocalGlassMotionScale
import kotlin.math.abs
import kotlin.math.roundToInt

/** Align this host at the bottom of a Box, above system bars, IME and any navigation. */
@Composable
fun GlassToastHost(
    state: GlassToastState,
    modifier: Modifier = Modifier,
    maxWidth: Dp = 380.dp,
    size: GlassSize = GlassSize.Md,
    dismissLabel: String = "Dismiss",
    content: (@Composable (message: GlassToastMessage, dismiss: () -> Unit) -> Unit)? = null,
) {
    MessageStack(state, modifier, maxWidth, fromTop = false, content = content) { message, dismiss ->
        GlassToast(
            title = message.title, description = message.description, kind = message.kind, size = size,
            leadingIcon = message.icon, onDismiss = dismiss, dismissLabel = dismissLabel,
            action = { MessageAction(message, state) },
        )
    }
}

/** Align at the top of a Box. For a custom shape or slots provide [content]. */
@Composable
fun GlassNotifyHost(
    state: GlassNotifyState,
    modifier: Modifier = Modifier,
    maxWidth: Dp = 380.dp,
    size: GlassSize = GlassSize.Md,
    dismissLabel: String = "Dismiss",
    content: (@Composable (message: GlassToastMessage, dismiss: () -> Unit) -> Unit)? = null,
) {
    MessageStack(state, modifier, maxWidth, fromTop = true, content = content) { message, dismiss ->
        GlassNotify(
            title = message.title, description = message.description, kind = message.kind, size = size,
            progress = message.progress, leadingIcon = message.icon, onDismiss = dismiss, dismissLabel = dismissLabel,
            action = { MessageAction(message, state) },
        )
    }
}

@Composable
private fun MessageStack(
    state: GlassMessageState,
    modifier: Modifier,
    maxWidth: Dp,
    fromTop: Boolean,
    content: (@Composable (GlassToastMessage, () -> Unit) -> Unit)?,
    defaultContent: @Composable (GlassToastMessage, () -> Unit) -> Unit,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val messages = if (fromTop) state.messages else state.messages.asReversed()
        messages.forEach { message ->
            val id = message.id
            key(state, id) {
                val dismiss = remember(state, id) { { state.dismiss(id) } }
                val interaction = remember { MutableInteractionSource() }
                val hovered by interaction.collectIsHoveredAsState()
                var swipeX by remember { mutableFloatStateOf(0f) }
                var touched by remember { mutableStateOf(false) }
                val paused = hovered || touched || swipeX != 0f
                // No timer, ticker or drawing work for persistent prompts and active downloads.
                val timer = remember(message.durationMs) {
                    message.durationMs.takeIf { it > 0L }?.let { GlassMessageTimer(it) }
                }
                val showTimer = !fromTop && timer != null
                LaunchedEffect(timer, paused) {
                    if (timer != null && !paused) {
                        timer.awaitTimeout(drawRing = showTimer)
                        dismiss()
                    }
                }
                Box(
                    modifier = Modifier.widthIn(max = maxWidth)
                        .messageArrival(fromTop)
                        .offset { IntOffset(swipeX.roundToInt(), 0) }
                        .hoverable(interaction)
                        .pointerInput(timer) {
                            if (timer == null) return@pointerInput
                            try {
                                awaitPointerEventScope {
                                    while (true) {
                                        val event = awaitPointerEvent(PointerEventPass.Initial)
                                        touched = event.changes.any { it.pressed }
                                    }
                                }
                            } finally {
                                touched = false
                            }
                        }
                        .semantics {
                            if (message.progress?.completed != false) liveRegion = LiveRegionMode.Polite
                        }
                        .pointerInput(id) {
                            detectHorizontalDragGestures(
                                onDragEnd = {
                                    if (abs(swipeX) > 48.dp.toPx()) dismiss() else swipeX = 0f
                                },
                                onDragCancel = { swipeX = 0f },
                                onHorizontalDrag = { _, amount -> swipeX += amount },
                            )
                        },
                ) {
                    CompositionLocalProvider(LocalToastTimer provides if (showTimer) timer else null) {
                        if (content == null) defaultContent(message, dismiss) else content(message, dismiss)
                    }
                }
            }
        }
    }
}

// Translate the complete rounded layer, including its shadow. Fading a fixed outer
// AnimatedVisibility layer clips the moving edge to the final rectangular bounds.
@Composable
private fun Modifier.messageArrival(fromTop: Boolean): Modifier {
    val speed = LocalGlassMotionScale.current.coerceIn(0f, 4f)
    val arrival = remember { Animatable(if (speed == 0f) 1f else 0f) }
    LaunchedEffect(speed) {
        if (speed == 0f) arrival.snapTo(1f)
        else arrival.animateTo(1f, tween((140f / speed).roundToInt(), easing = LinearEasing))
    }
    return graphicsLayer {
        val time = arrival.value
        val travel = 1f - FastOutSlowInEasing.transform(time)
        translationY = (if (fromTop) -1f else 1f) * minOf(size.height / 5f, 10.dp.toPx()) * travel
        alpha = FastOutSlowInEasing.transform((time * 140f / 90f).coerceIn(0f, 1f))
        compositingStrategy = CompositingStrategy.ModulateAlpha
        clip = false
    }
}

@Composable
private fun MessageAction(message: GlassToastMessage, state: GlassMessageState) {
    val label = message.actionLabel ?: return
    if (message.onActionClick == null) return
    val colors = GlassTheme.colors
    val ink = if (message.kind == GlassToastKind.Danger) {
        if (colors.isDark) Color(0xffffb2a5) else Color(0xffad231d)
    } else colors.accent
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val pressed by interaction.collectIsPressedAsState()
    val bg by animateColorAsState(
        ink.copy(alpha = if (pressed) .24f else if (hovered) .16f else .10f),
        animationSpec = GlassSprings.press(),
        label = "toastActionBg",
    )
    Box(
        modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
            .hoverable(interaction)
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable(interactionSource = interaction, indication = null, role = Role.Button) {
                state.performAction(message.id)
            },
        contentAlignment = Alignment.Center,
    ) {
        BasicText(
            text = label, maxLines = 1, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.widthIn(max = 112.dp).background(bg, CircleShape)
                .padding(horizontal = 12.dp, vertical = 7.dp),
            style = GlassTheme.typography.caption.copy(
                color = ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
            ),
        )
    }
}
