package io.github.ershisiqiaomingyue.liquidglass.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.ershisiqiaomingyue.liquidglass.core.GlassIcons
import io.github.ershisiqiaomingyue.liquidglass.core.GlassMaterial
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSize
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSprings
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSurface
import io.github.ershisiqiaomingyue.liquidglass.core.GlassTheme
import io.github.ershisiqiaomingyue.liquidglass.core.liquidGlass
import kotlin.math.roundToInt

enum class GlassSlideState { Idle, Pending, Success }

/**
 * Drag — slide-to-confirm track matching screenshot 3 (`Slide to stop`).
 * Drag the glass thumb to the right edge to trigger [onConfirm]; releasing early
 * springs it back smoothly. Supports shimmer label, pending ring and success check.
 */
@Composable
fun GlassSlideToConfirm(
    text: String,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    state: GlassSlideState = GlassSlideState.Idle,
    pendingText: String = "Working…",
    successText: String = "Confirmed",
    thumbIcon: ImageVector = GlassIcons.StopSquare,
    thumbContent: (@Composable (GlassSlideState) -> Unit)? = null,
    size: GlassSize = GlassSize.Lg,
    surface: GlassSurface = GlassTheme.surface,
    fillColor: Color = GlassTheme.colors.accentVibrant,
    trackColor: Color? = null,
    enabled: Boolean = true,
) {
    val colors = GlassTheme.colors
    val density = LocalDensity.current

    val trackHeight = when (size) {
        GlassSize.Sm -> 40.dp
        GlassSize.Md -> 48.dp
        GlassSize.Lg -> 60.dp
        GlassSize.Xl -> 68.dp
    }
    val thumbInset = 4.dp
    val thumbSize = trackHeight - thumbInset * 2

    var rawProgress by remember(state) {
        mutableFloatStateOf(if (state == GlassSlideState.Idle) 0f else 1f)
    }
    var isDragging by remember { mutableStateOf(false) }
    val thumbInteraction = remember { MutableInteractionSource() }
    val thumbHovered by thumbInteraction.collectIsHoveredAsState()

    val progress by animateFloatAsState(
        targetValue = if (state != GlassSlideState.Idle) 1f else rawProgress,
        animationSpec = if (isDragging) tween(durationMillis = 16) else GlassSprings.droplet(),
        label = "slideProgress",
    )
    val thumbScale by animateFloatAsState(
        targetValue = when {
            isDragging -> 1.08f
            thumbHovered && state == GlassSlideState.Idle -> 1.045f
            else -> 1f
        },
        animationSpec = GlassSprings.wobbleX(),
        label = "slideThumbScale",
    )

    val shimmerTransition = rememberInfiniteTransition(label = "slideShimmer")
    val shimmerX by shimmerTransition.animateFloat(
        initialValue = -0.4f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "slideShimmerX",
    )

    val resolvedTrack = trackColor ?: if (colors.isDark) Color(0xFF26272C) else Color(0xFFDCDDDF)
    val thumbSurface = if (isDragging) GlassSurface.Liquid else surface

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(trackHeight)
            .alpha(if (enabled) 1f else 0.5f)
            .clip(CircleShape)
            .background(resolvedTrack, CircleShape)
            .border(0.75.dp, colors.hairline, CircleShape),
        contentAlignment = Alignment.CenterStart,
    ) {
        val trackWidthPx = with(density) { maxWidth.toPx() }
        val thumbSizePx = with(density) { thumbSize.toPx() }
        val insetPx = with(density) { thumbInset.toPx() }
        val maxDragPx = (trackWidthPx - thumbSizePx - insetPx * 2).coerceAtLeast(1f)

        // Trailing liquid fill behind the thumb
        if (progress > 0.01f || state == GlassSlideState.Success) {
            val fillWidth = with(density) { (insetPx * 2 + thumbSizePx + maxDragPx * progress).toDp() }
            Box(
                modifier = Modifier
                    .width(fillWidth)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(
                        color = if (state == GlassSlideState.Success) colors.success else fillColor.copy(alpha = 0.24f + 0.65f * progress),
                        shape = CircleShape,
                    ),
            )
        }

        // Centered shimmer label
        val displayLabel = when (state) {
            GlassSlideState.Idle -> text
            GlassSlideState.Pending -> pendingText
            GlassSlideState.Success -> successText
        }
        val labelColor = if (state != GlassSlideState.Idle) Color.White else colors.textMuted

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = thumbSize + 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            AnimatedContent(
                targetState = Pair(state, displayLabel),
                transitionSpec = { fadeIn(GlassSprings.press()) togetherWith fadeOut(GlassSprings.press()) },
                label = "slideLabel",
            ) { (st, lbl) ->
                val textStyle = GlassTheme.typography.label.copy(
                    color = labelColor,
                    fontSize = if (size >= GlassSize.Lg) 16.sp else size.fontSize,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = (-0.2).sp,
                )
                if (st == GlassSlideState.Idle) {
                    val brush = Brush.linearGradient(
                        colors = listOf(
                            colors.textMuted.copy(alpha = 0.65f),
                            colors.text,
                            colors.textMuted.copy(alpha = 0.65f),
                        ),
                        start = Offset(shimmerX * 360f - 80f, 0f),
                        end = Offset(shimmerX * 360f + 80f, 0f),
                    )
                    BasicText(
                        text = lbl,
                        style = textStyle.copy(brush = brush),
                        modifier = Modifier.alpha((1f - progress * 1.4f).coerceIn(0f, 1f)),
                    )
                } else {
                    BasicText(text = lbl, style = textStyle.copy(color = Color.White, fontWeight = FontWeight.SemiBold))
                }
            }
        }

        // Draggable Liquid Glass thumb
        val thumbOffsetX by animateDpAsState(
            targetValue = with(density) { (insetPx + maxDragPx * progress).toDp() },
            animationSpec = if (isDragging) tween(16) else GlassSprings.droplet(),
            label = "slideThumbX",
        )

        Box(
            modifier = Modifier
                .offset { IntOffset(thumbOffsetX.roundToPx(), 0) }
                .size(thumbSize)
                .graphicsLayer {
                    scaleX = thumbScale
                    scaleY = thumbScale
                }
                .hoverable(thumbInteraction, enabled = enabled && state == GlassSlideState.Idle)
                .pointerHoverIcon(if (enabled && state == GlassSlideState.Idle) PointerIcon.Hand else PointerIcon.Default)
                .liquidGlass(
                    shape = CircleShape,
                    surface = thumbSurface,
                    material = if (state == GlassSlideState.Success) GlassMaterial.Tinted else GlassMaterial.Clear,
                    tintColor = if (state == GlassSlideState.Success) colors.success else if (isDragging) Color.White.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.94f),
                    isPressed = isDragging,
                    isHovered = thumbHovered && state == GlassSlideState.Idle,
                    isFloating = true,
                )
                .pointerInput(enabled, state, maxDragPx) {
                    if (!enabled || state != GlassSlideState.Idle) return@pointerInput
                    detectHorizontalDragGestures(
                        onDragStart = { isDragging = true },
                        onDragEnd = {
                            isDragging = false
                            if (rawProgress >= 0.88f) {
                                rawProgress = 1f
                                onConfirm()
                            } else {
                                rawProgress = 0f
                            }
                        },
                        onDragCancel = {
                            isDragging = false
                            rawProgress = 0f
                        },
                        onHorizontalDrag = { _, dragAmount ->
                            rawProgress = (rawProgress + dragAmount / maxDragPx).coerceIn(0f, 1f)
                            if (rawProgress >= 0.985f) {
                                isDragging = false
                                rawProgress = 1f
                                onConfirm()
                            }
                        },
                    )
                },
            contentAlignment = Alignment.Center,
        ) {
            val iconTint = when (state) {
                GlassSlideState.Success -> Color.White
                GlassSlideState.Pending -> fillColor
                GlassSlideState.Idle -> Color(0xFF1D1D1F)
            }
            val icon = when (state) {
                GlassSlideState.Success -> GlassIcons.Check
                GlassSlideState.Pending -> GlassIcons.Clock
                GlassSlideState.Idle -> thumbIcon
            }
            if (thumbContent != null) {
                thumbContent(state)
            } else {
                Image(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(if (size >= GlassSize.Lg) 20.dp else 16.dp),
                    colorFilter = ColorFilter.tint(iconTint),
                )
            }
        }
    }
}
