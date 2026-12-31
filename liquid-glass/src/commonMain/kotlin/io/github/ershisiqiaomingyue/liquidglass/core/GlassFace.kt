// Optics ported from bilalgursen/liquid-glass (64e81488), MIT.
// Copyright (c) 2026 Bilal Abdullah Gürşen. See META-INF/LICENSE-liquid-glass-web.txt.
package io.github.ershisiqiaomingyue.liquidglass.core

import androidx.compose.ui.graphics.Color
import kotlin.math.min

/** Reference preserves the source finish. The other modes need no picture beneath the glass. */
enum class GlassLighting {
    Reference,
    /** A fixed neutral reflection for flat pages. */
    Studio,
    /** Two lights visible only inside the glass, leaving the page itself unmodified. */
    EdgeLight,
}

internal data class GlassFace(
    val blur: Float, val bezel: Float, val pull: Float, val split: Float,
    val lift: Float, val gain: Float, val curve: Float, val saturation: Float,
    val shine: Float, val sheen: Float, val hairline: Float, val cap: Float,
    val shadowY: Float, val shadowSigma: Float, val shadowAlpha: Float,
)

/** glass-surface.tsx / faceOf. The reference's CSS pixel is a Compose dp, never a device pixel. */
internal fun glassFace(
    surface: GlassSurface,
    shortSide: Float,
    dark: Boolean,
    floating: Boolean = false,
    frostAmount: Float = .5f,
): GlassFace {
    val side = shortSide.coerceAtLeast(1f)
    val panel = ((side - 64f) / 96f).coerceIn(0f, 1f)
    val clear = surface == GlassSurface.Clear
    val liquid = surface == GlassSurface.Liquid
    val hybrid = surface == GlassSurface.Hybrid
    val more = if (surface == GlassSurface.Frosted) frostAmount.coerceIn(0f, 1f) - .5f else 0f
    val range = 1f - (if (dark) .3f else .5f) * more
    val gain = when {
        clear -> 1f
        dark && hybrid -> .62f
        dark -> .83f
        else -> .55f
    }
    val shine = when {
        clear -> if (dark) .22f else .165f
        else -> (if (dark) .275f else .198f) * (if (hybrid) 1.5f else 1f)
    }
    return GlassFace(
        blur = when {
            clear -> 0f
            liquid -> 1.5f
            else -> 10f * (1f + .8f * more)
        },
        bezel = min(20f, side * (if (clear) .36f else .25f)),
        pull = min(if (clear) 1.3f else 1f, 120f / side),
        split = if (clear) GlassOpticsSpec.clearSplit else if (liquid) .12f else 0f,
        lift = when {
            clear -> 0f
            dark -> 30f / 255f
            else -> 128f / 255f * (1f + .5f * more)
        },
        gain = gain * range,
        curve = when {
            clear -> 0f
            dark && hybrid -> .34f
            dark -> .405f * range
            else -> .06f * range
        },
        saturation = if (clear) 1f else (if (dark) 1.3f else 1.2f) * (1f - .4f * more),
        shine = shine,
        sheen = if (dark) .0825f else .099f,
        hairline = when {
            clear -> .34f
            dark && hybrid -> 0f
            dark -> .46f
            else -> .38f
        },
        cap = if (dark) 0f else .3f,
        shadowY = if (floating) 8f else 7f + panel,
        shadowSigma = if (floating) 24f else 2.2f + 9.8f * panel,
        shadowAlpha = when {
            !floating -> .012f + .048f * panel
            dark -> .18f
            else -> .12f
        },
    )
}

internal fun glassTint(tint: Color?, material: GlassMaterial): Color {
    if (tint == null) return Color.Transparent
    return if (material == GlassMaterial.Tinted) tint.copy(alpha = .94f * tint.alpha) else tint
}
