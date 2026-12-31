// Optics ported from bilalgursen/liquid-glass (64e81488), MIT.
// Copyright (c) 2026 Bilal Abdullah Gürşen. See META-INF/LICENSE-liquid-glass-web.txt.
package io.github.ershisiqiaomingyue.liquidglass.core

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min

/** Content, face and rim share one clock, including when a gesture reverses mid-flight. */
enum class GlassTempo(internal val enterMs: Int, internal val exitMs: Int) {
    Default(184, 105),
    Quick(136, 86),
}

val LocalGlassTempo = compositionLocalOf { GlassTempo.Default }

internal data class PopupPlacement(
    val offset: IntOffset,
    val above: Boolean,
    val available: Int,
    val anchor: IntRect,
)

/** Positions the entire visual surface, including its transparent attachment strip. */
internal fun placePopup(
    anchor: IntRect,
    viewport: IntSize,
    popup: IntSize,
    margin: Int,
    xOffset: Int,
    align: Float,
    preferAbove: Boolean,
    grow: Boolean = false,
): PopupPlacement {
    val overlap = if (grow) anchor.height else 0
    val below = (viewport.height - margin - anchor.bottom + overlap).coerceAtLeast(0)
    val above = (anchor.top - margin + overlap).coerceAtLeast(0)
    val up = when {
        above >= popup.height && below >= popup.height -> preferAbove
        else -> below < popup.height && above > below
    }
    // The transparent antialiasing margin belongs to the window, not the visible panel.
    val x = anchor.left - margin +
        ((anchor.width - popup.width + 2 * margin) * align.coerceIn(0f, 1f)).toInt() + xOffset
    val y = if (up) anchor.top - popup.height + overlap else anchor.bottom - overlap
    val px = x.coerceIn(0, max(0, viewport.width - popup.width))
    val py = y.coerceIn(0, max(0, viewport.height - popup.height))
    return PopupPlacement(IntOffset(px, py), up, max(above, below), anchor)
}

internal fun smoothRange(a: Float, b: Float, x: Float): Float {
    val t = ((x - a) / (b - a).coerceAtLeast(.0001f)).coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

/** Closed-form critically damped solution. Seeking backwards retraces the same neck. */
internal fun stepCritical(omega: Float, seconds: Float): Float {
    val t = omega * seconds.coerceAtLeast(0f)
    return (1f - (1f + t) * exp(-t)).coerceIn(0f, 1f)
}

internal data class PopupShape(
    val open: Float, val near: Float, val far: Float, val width: Float,
    val softness: Float, val neck: Float, val radius: Float, val bridge: Float,
)

internal const val PopupDuration = .96f

internal fun popupShape(
    time: Float, w: Float, h: Float, anchorW: Float, anchorH: Float,
    radius: Float, gap: Float,
    grow: Boolean = false,
): PopupShape {
    val done = time >= PopupDuration
    val t = if (done) 1f else stepCritical(11f, time)
    if (grow) {
        val width = if (done) w else anchorW + (w - anchorW) * stepCritical(18f, time)
        val height = anchorH + (h - anchorH) * t
        val round = min(width, height) * .5f
        return PopupShape(t, 0f, height, width, 0f, 0f,
            round + (min(radius, round) - round) * smoothRange(.55f, .85f, t), 0f)
    }
    // handoff at x = .1 for omega = 11. Carry the attachment spring's velocity into release.
    val detach = .0483465f
    val elapsed = max(time - detach, 0f)
    val attached = stepCritical(28f, min(time, detach))
    val velocity = 28f * 28f * detach * exp(-28f * detach)
    val release = (attached + (velocity + 5.6f * attached) * elapsed) * exp(-5.6f * elapsed)
    val small = 1f - smoothRange(2f, 2.4f, anchorW / max(1f, anchorH))
    val detached = 1f - smoothRange(.28f, .59f, time)
    val b = release.coerceIn(0f, 1.1f) * detached
    val near = -6f + (gap - 11f * b + 6f) * smoothRange(0f, .3f, t)
    val far = -1f + (h + gap + 1f) * t
    val width = .6f * anchorW + (w - .6f * anchorW) * t
    val k = (50f - 36f * small) * b * smoothRange(0f, 90f, far)
    val neck = max(anchorW * (.2f + .4f * b), small * anchorH * (.6f + .6f * b))
    val round = min(radius * (1f + .8f * b), min(width, max(far - near, 1f)) * .5f)
    return PopupShape(t, near, far, width, k, neck, round, b)
}

internal fun popupItemAlpha(time: Float, index: Int): Float {
    // Keep the first paint legible and cap the delay for long lists.
    val start = .045f + index.coerceIn(0, 5) * .032f
    return smoothRange(start, start + .32f, time)
}
