package io.github.ershisiqiaomingyue.liquidglass.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.ershisiqiaomingyue.liquidglass.core.GlassIcons
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSprings
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSurface
import io.github.ershisiqiaomingyue.liquidglass.core.GlassTheme
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt

enum class GlassToastKind { Info, Success, Warning, Error }

@Immutable
data class GlassToastMessage(
    val id: Long,
    val title: String,
    val description: String? = null,
    val kind: GlassToastKind = GlassToastKind.Info,
    /** Auto-dismiss delay in ms. Pass `<= 0L` to keep the toast visible until dismissed. */
    val durationMs: Long = 3200L,
    val icon: ImageVector? = null,
    val actionLabel: String? = null,
    val onActionClick: (() -> Unit)? = null,
)

@Stable
class GlassToastState {
    private var nextId = 1L
    val messages = mutableStateListOf<GlassToastMessage>()

    fun show(
        title: String,
        description: String? = null,
        kind: GlassToastKind = GlassToastKind.Info,
        durationMs: Long = 3200L,
        icon: ImageVector? = null,
        actionLabel: String? = null,
        onActionClick: (() -> Unit)? = null,
    ) {
        messages.add(
            0,
            GlassToastMessage(
                id = nextId++,
                title = title,
                description = description,
                kind = kind,
                durationMs = durationMs,
                icon = icon,
                actionLabel = actionLabel,
                onActionClick = onActionClick,
            ),
        )
        if (messages.size > 4) {
            messages.removeAt(messages.lastIndex)
        }
    }

    fun dismiss(id: Long) {
        messages.removeAll { it.id == id }
    }

    fun clear() {
        messages.clear()
    }
}

@Composable
fun rememberGlassToastState(): GlassToastState = remember { GlassToastState() }

/**
 * Arrive — compact, swipeable floating glass notifications stacked from the top edge.
 * Automatically dismisses after [GlassToastMessage.durationMs] (pauses while hovered).
 */
@Composable
fun GlassToastHost(
    state: GlassToastState,
    modifier: Modifier = Modifier,
    maxWidth: Dp = 380.dp,
) {
    val colors = GlassTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        state.messages.take(3).forEach { msg ->
            key(msg.id) {
                var swipeX by remember { mutableFloatStateOf(0f) }
                val cardInteraction = remember { MutableInteractionSource() }
                val cardHovered by cardInteraction.collectIsHoveredAsState()

                // Auto-dismiss timer (pauses cleanly while pointer hovers to read)
                LaunchedEffect(msg.id, cardHovered) {
                    if (msg.durationMs > 0L && !cardHovered) {
                        delay(msg.durationMs)
                        state.dismiss(msg.id)
                    }
                }

                val dotColor = when (msg.kind) {
                    GlassToastKind.Info -> colors.accent
                    GlassToastKind.Success -> colors.success
                    GlassToastKind.Warning -> colors.accentOrange
                    GlassToastKind.Error -> colors.danger
                }

                val closeInteraction = remember { MutableInteractionSource() }
                val closeHovered by closeInteraction.collectIsHoveredAsState()
                val closePressed by closeInteraction.collectIsPressedAsState()
                val closeBg by animateColorAsState(
                    targetValue = when {
                        closePressed -> if (colors.isDark) Color.White.copy(alpha = 0.22f) else Color.Black.copy(alpha = 0.14f)
                        closeHovered -> if (colors.isDark) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.08f)
                        else -> Color.Transparent
                    },
                    animationSpec = GlassSprings.press(),
                    label = "toastCloseBg",
                )
                val closeScale by animateFloatAsState(
                    targetValue = when {
                        closePressed -> 0.90f
                        closeHovered -> 1.08f
                        else -> 1f
                    },
                    animationSpec = GlassSprings.wobbleX(),
                    label = "toastCloseScale",
                )
                val closeTint by animateColorAsState(
                    targetValue = if (closeHovered || closePressed) colors.text else colors.textMuted,
                    animationSpec = GlassSprings.press(),
                    label = "toastCloseTint",
                )

                AnimatedVisibility(
                    visible = true,
                    enter = slideInVertically(GlassSprings.popup()) { -it } + fadeIn(GlassSprings.popup()),
                    exit = slideOutVertically(GlassSprings.popup()) { -it } + fadeOut(GlassSprings.popup()),
                ) {
                    GlassCard(
                        modifier = Modifier
                            .widthIn(min = 260.dp, max = maxWidth)
                            .offset { IntOffset(swipeX.roundToInt(), 0) }
                            .hoverable(cardInteraction)
                            .pointerInput(msg.id) {
                                detectHorizontalDragGestures(
                                    onDragEnd = {
                                        if (abs(swipeX) > 120f) {
                                            state.dismiss(msg.id)
                                        } else {
                                            swipeX = 0f
                                        }
                                    },
                                    onDragCancel = { swipeX = 0f },
                                    onHorizontalDrag = { _, dragAmount -> swipeX += dragAmount },
                                )
                            },
                        surface = GlassSurface.Frosted,
                        frostAmount = 0.80f,
                        tintColor = if (colors.isDark) Color(0xFF1F2126).copy(alpha = 0.88f) else Color(0xFFFBFBFD).copy(alpha = 0.92f),
                        cornerRadius = 22.dp,
                        isFloating = true,
                        contentPadding = PaddingValues(start = 16.dp, end = 10.dp, top = 11.dp, bottom = 11.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                if (msg.icon != null) {
                                    Image(
                                        imageVector = msg.icon,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                        colorFilter = ColorFilter.tint(dotColor),
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(9.dp)
                                            .background(dotColor, CircleShape),
                                    )
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    BasicText(
                                        text = msg.title,
                                        style = GlassTheme.typography.label.copy(
                                            color = colors.text,
                                            fontWeight = FontWeight.SemiBold,
                                        ),
                                    )
                                    if (msg.description != null) {
                                        BasicText(
                                            text = msg.description,
                                            style = GlassTheme.typography.caption.copy(color = colors.textMuted),
                                        )
                                    }
                                }
                            }
                            if (msg.actionLabel != null && msg.onActionClick != null) {
                                val actionInteraction = remember(msg.id) { MutableInteractionSource() }
                                val actionHovered by actionInteraction.collectIsHoveredAsState()
                                val actionPressed by actionInteraction.collectIsPressedAsState()
                                val actionBg by animateColorAsState(
                                    targetValue = when {
                                        actionPressed -> colors.accent.copy(alpha = 0.24f)
                                        actionHovered -> colors.accent.copy(alpha = 0.16f)
                                        else -> colors.accent.copy(alpha = 0.10f)
                                    },
                                    animationSpec = GlassSprings.press(),
                                    label = "toastActionBg",
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(actionBg, CircleShape)
                                        .hoverable(actionInteraction)
                                        .pointerHoverIcon(PointerIcon.Hand)
                                        .clickable(
                                            interactionSource = actionInteraction,
                                            indication = null,
                                            role = Role.Button,
                                        ) {
                                            msg.onActionClick.invoke()
                                            state.dismiss(msg.id)
                                        }
                                        .padding(horizontal = 10.dp, vertical = 5.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    BasicText(
                                        text = msg.actionLabel,
                                        style = GlassTheme.typography.caption.copy(
                                            color = colors.accent,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                        ),
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .graphicsLayer {
                                        scaleX = closeScale
                                        scaleY = closeScale
                                    }
                                    .clip(CircleShape)
                                    .background(closeBg, CircleShape)
                                    .hoverable(closeInteraction)
                                    .pointerHoverIcon(PointerIcon.Hand)
                                    .clickable(
                                        interactionSource = closeInteraction,
                                        indication = null,
                                        role = Role.Button,
                                    ) { state.dismiss(msg.id) },
                                contentAlignment = Alignment.Center,
                            ) {
                                Image(
                                    imageVector = GlassIcons.Close,
                                    contentDescription = "Dismiss",
                                    modifier = Modifier.size(13.dp),
                                    colorFilter = ColorFilter.tint(closeTint),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
