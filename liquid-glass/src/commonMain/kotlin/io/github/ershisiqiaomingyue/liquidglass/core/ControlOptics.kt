// Optics ported from bilalgursen/liquid-glass (64e81488), MIT.
// Copyright (c) 2026 Bilal Abdullah Gürşen. See META-INF/LICENSE-liquid-glass-web.txt.
package io.github.ershisiqiaomingyue.liquidglass.core

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

internal enum class ControlKind { Slider, Square, Circle }

internal data class LensProfile(
    val centerX: Float, val width: Float, val height: Float, val radius: Float,
    val bevel: Float, val refraction: Float, val dispersion: Float,
    val centerBlur: Float, val edgeBlur: Float, val frost: Float,
    val rim: Float, val caustic: Float, val inner: Float, val topReflection: Float,
    val shadowOpacity: Float, val shadowSoftness: Float, val shadowOffset: Float,
    val stretch: Float, val shift: Float,
)

/** controls/glass/physics.ts pressedLens, evaluated in the reference's design units.
 * Track height is 32 units for sliders, 100 for checkboxes.
 */
internal fun pressedLens(
    kind: ControlKind, press: Float, position: Float, length: Float, motion: Float = 0f,
): LensProfile {
    val p = press.coerceIn(-.12f, 1.15f)
    val pc = p.coerceIn(0f, 1f)
    val slider = kind == ControlKind.Slider
    val cap = !slider
    val frost = if (cap) 0f else 1f - pc
    val clear = 1f - frost
    // At 12 dp the thumb is 28.5 × 25.5 dp. Keep the glass centred on the
    // actual value when lifting it, including on right-to-left tracks.
    val restW = if (cap) 120f else 76f
    val restH = if (cap) 120f else 68f
    val finalH = if (cap) 120f * 1.18f else 96f
    val finalW = if (cap) finalH else 124f
    val scale = finalH / 120f
    val w = restW + (finalW - restW) * p
    val h = restH + (finalH - restH) * p
    val bevel = max(2f, restH * .42f * (1f - pc) + 62f * scale * pc)
    val refract = 37f * scale
    val start = if (cap) refract * .55f else 6f * scale
    val inset = min(restW * .5f, length * .5f)
    val x = when (kind) {
        ControlKind.Slider -> (position * length).coerceIn(inset, length - inset)
        else -> length * .5f
    }
    val stretch = if (slider) motion.coerceIn(-.04f, .04f) else 0f
    return LensProfile(
        centerX = x, width = w, height = h,
        radius = when (kind) {
            ControlKind.Square -> .3f * h
            ControlKind.Circle -> .5f * h
            else -> min(w, h) * .5f - 1f
        },
        bevel = bevel, refraction = (start + (refract - start) * pc) * (.06f + .94f * clear),
        dispersion = .12f * clear, centerBlur = .35f + 3.65f * frost, edgeBlur = 2.2f + 1.8f * frost,
        frost = frost, rim = .55f * (.04f + .96f * clear), caustic = .08f * clear,
        inner = .1f * clear, topReflection = .3f * clear,
        shadowOpacity = .12f * (.55f + .45f * pc) * clear,
        shadowSoftness = 34f * scale * (.6f + .4f * pc),
        shadowOffset = 22f * scale * (.5f + .5f * pc),
        stretch = abs(stretch), shift = -60f * stretch,
    )
}
