package io.github.ershisiqiaomingyue.liquidglass.components

import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.ershisiqiaomingyue.liquidglass.core.ControlKind
import io.github.ershisiqiaomingyue.liquidglass.core.GlassControl
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSize
import io.github.ershisiqiaomingyue.liquidglass.core.GlassTheme
import io.github.ershisiqiaomingyue.liquidglass.core.pressedLens
import kotlin.math.abs

/** A frosted slider. Press the thumb to drag it or tap outside it to seek. */
@Composable
fun GlassSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    size: GlassSize = GlassSize.Md,
    label: String? = null,
    valueLabel: String? = null,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    accentColor: Color = GlassTheme.colors.accent,
    enabled: Boolean = true,
) {
    val colors = GlassTheme.colors
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val min = valueRange.start.takeIf { it.isFinite() } ?: 0f
    val max = valueRange.endInclusive.takeIf { it.isFinite() && it >= min } ?: min
    val span = max - min
    val interactive = enabled && span > 0f && span.isFinite()
    val current = value.takeIf { it.isFinite() }?.coerceIn(min, max) ?: min
    val fraction = if (span > 0f && span.isFinite()) (current - min) / span else 0f
    val latestFraction by rememberUpdatedState(fraction)
    val change by rememberUpdatedState(onValueChange)
    var holding by remember(interactive, rtl, min, max) { mutableStateOf(false) }
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val height = when (size) {
        GlassSize.Sm -> 8.dp
        GlassSize.Md -> 12.dp
        GlassSize.Lg -> 18.dp
        GlassSize.Xl -> 26.dp
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.45f),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (label != null || valueLabel != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BasicText(
                    text = label.orEmpty(),
                    style = GlassTheme.typography.label.copy(
                        color = colors.text,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                )
                if (valueLabel != null) {
                    BasicText(
                        text = valueLabel,
                        style = GlassTheme.typography.caption.copy(
                            color = colors.textMuted,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (leadingContent != null) {
                leadingContent()
            } else if (leadingIcon != null) {
                GlassIconImage(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    modifier = Modifier.size(size.iconSize),
                )
            }

            GlassControl(
                modifier = Modifier.weight(1f).height(maxOf(48.dp, height * 2.125f + 8.dp))
                    .hoverable(interaction, enabled = interactive)
                    .pointerHoverIcon(if (interactive) PointerIcon.Hand else PointerIcon.Default)
                    .semantics {
                        label?.let { contentDescription = it }
                        progressBarRangeInfo = ProgressBarRangeInfo(current, min..max)
                        if (!interactive) disabled() else setProgress { next ->
                            if (!next.isFinite()) return@setProgress false
                            val adjusted = next.coerceIn(min, max)
                            if (adjusted == current) return@setProgress false
                            change(adjusted)
                            true
                        }
                    }
                    .onKeyEvent { event ->
                        if (!interactive || event.type != KeyEventType.KeyDown) return@onKeyEvent false
                        val horizontal = if (rtl) -.01f else .01f
                        val next = when (event.key) {
                            Key.DirectionLeft -> fraction - horizontal
                            Key.DirectionRight -> fraction + horizontal
                            Key.DirectionUp -> fraction + .01f
                            Key.DirectionDown -> fraction - .01f
                            Key.MoveHome -> 0f
                            Key.MoveEnd -> 1f
                            else -> return@onKeyEvent false
                        }
                        change((min + next * span).coerceIn(min, max))
                        true
                    }
                    .focusable(enabled = interactive, interactionSource = interaction)
                    .pointerInput(interactive, rtl, min, max, height) {
                        if (!interactive) return@pointerInput
                        awaitEachGesture {
                            val down = awaitFirstDown()
                            val width = this.size.width.toFloat().coerceAtLeast(1f)
                            val unit = height.toPx() / 32f
                            val before = latestFraction
                            val thumb = pressedLens(ControlKind.Slider, 0f, before, width / unit)
                            val start = if (rtl) width - down.position.x else down.position.x
                            // The touch target stays generous even with a compact thumb.
                            val hitRadius = maxOf(28.dp.toPx(), thumb.width * .5f * unit + 4.dp.toPx())
                            val seek = abs(start - thumb.centerX * unit) > hitRadius
                            val origin = if (seek) (start / width).coerceIn(0f, 1f) else before
                            fun update(next: Float) = change((min + next * span).coerceIn(min, max))
                            holding = true
                            var dragging = false
                            try {
                                if (seek) update(origin)
                                while (true) {
                                    val event = awaitPointerEvent()
                                    val pointer = event.changes.firstOrNull { it.id == down.id } ?: break
                                    val delta = pointer.position - down.position
                                    val slop = viewConfiguration.touchSlop
                                    if (pointer.isConsumed || (!dragging && abs(delta.y) > slop && abs(delta.y) > abs(delta.x))) {
                                        if (seek && !dragging) update(before)
                                        break
                                    }
                                    if (abs(delta.x) > slop) dragging = true
                                    if (dragging) {
                                        pointer.consume()
                                        update(origin + delta.x / width * if (rtl) -1f else 1f)
                                    }
                                    if (!pointer.pressed) {
                                        pointer.consume()
                                        break
                                    }
                                }
                            } finally {
                                holding = false
                            }
                        }
                    },
                kind = ControlKind.Slider,
                trackHeight = height,
                target = fraction,
                pressed = holding,
                dragging = holding,
                accent = accentColor,
                hovered = interactive && hovered,
            )

            if (trailingContent != null) {
                trailingContent()
            } else if (trailingIcon != null) {
                GlassIconImage(
                    imageVector = trailingIcon,
                    contentDescription = null,
                    modifier = Modifier.size(size.iconSize),
                )
            }
        }
    }
}
