package io.github.ershisiqiaomingyue.liquidglass.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import io.github.ershisiqiaomingyue.liquidglass.core.GlassColors
import io.github.ershisiqiaomingyue.liquidglass.core.GlassTheme
import io.github.ershisiqiaomingyue.liquidglass.core.LocalGlassMotionScale

/** Optional neutral highlight shared by settings, selects, popovers and menus. */
val LocalGlassMenuHighlight = staticCompositionLocalOf { Color.Unspecified }

internal fun GlassColors.menuFill(
    enabled: Boolean, pressed: Boolean, hot: Boolean, selected: Boolean, destructive: Boolean,
    idle: Color = Color.Transparent,
    highlight: Color = Color.Unspecified,
): Color {
    if (!enabled) return Color.Transparent
    if (highlight != Color.Unspecified && !destructive) {
        val strength = when {
            pressed -> .80f
            hot -> .60f
            selected -> .45f
            else -> return idle
        }
        return highlight.copy(alpha = highlight.alpha * strength)
    }
    val tint = if (destructive) danger else if (isDark) accent else accentVibrant
    return when {
        pressed -> tint.copy(alpha = if (isDark) .30f else .18f)
        hot -> tint.copy(alpha = if (isDark) .21f else .11f)
        selected -> tint.copy(alpha = if (isDark) .14f else .075f)
        else -> idle
    }
}

/**
 * Apply after clipping a menu row, before its clickable/selectable modifier.
 * Share [interactionSource] with that modifier for keyboard and focus feedback.
 * [shape] affects the highlight only, keeping the entire row interactive.
 * This modifier never consumes a pointer or invokes an action.
 */
@Composable
fun Modifier.glassMenuFeedback(
    interactionSource: MutableInteractionSource,
    enabled: Boolean = true,
    selected: Boolean = false,
    destructive: Boolean = false,
    idle: Color = Color.Transparent,
    shape: Shape = RectangleShape,
): Modifier {
    if (!enabled) return this
    val hovering by interactionSource.collectIsHoveredAsState()
    val focused by interactionSource.collectIsFocusedAsState()
    val pressed by interactionSource.collectIsPressedAsState()
    var touching by remember(interactionSource) { mutableStateOf(false) }
    // Desktop can focus a row on touch-down. A cancelled drag must not leave a keyboard highlight.
    var touchFocus by remember(interactionSource) { mutableStateOf(false) }
    val down = touching || pressed
    val fill by animateColorAsState(
        GlassTheme.colors.menuFill(enabled, down, hovering || (focused && !touchFocus), selected, destructive,
            idle, LocalGlassMenuHighlight.current),
        animationSpec = if (down || LocalGlassMotionScale.current <= 0f) snap() else tween(90),
        label = "menuFeedback",
    )
    return background(fill, shape).hoverable(interactionSource).pointerHoverIcon(PointerIcon.Hand)
        .onFocusChanged { if (!it.isFocused) touchFocus = false }
        .onPreviewKeyEvent { touchFocus = false; false }
        .pointerInput(interactionSource) {
            // In a scroll container clickable defers Press until it knows this is a tap.
            // Paint on first contact and cancel as soon as the scroll takes the gesture.
            awaitEachGesture {
                touchFocus = awaitFirstDown(requireUnconsumed = false).type == PointerType.Touch
                touching = true
                try {
                    waitForUpOrCancellation()
                } finally {
                    touching = false
                }
            }
        }
}
