// Optics ported from bilalgursen/liquid-glass (64e81488), MIT.
// Copyright (c) 2026 Bilal Abdullah Gürşen. See META-INF/LICENSE-liquid-glass-web.txt.
package io.github.ershisiqiaomingyue.liquidglass.core

import androidx.compose.runtime.compositionLocalOf
import kotlin.math.abs

/** 1 is the normal speed. 0 opts out of lens travel. System scale still applies. */
val LocalGlassMotionScale = compositionLocalOf { 1f }

/** Identical geometry for layout, dragging, hit testing and the GPU, in logical order. */
internal class LensStops(weights: List<Float>) {
    private val widths: FloatArray
    private val centers: FloatArray

    init {
        val valid = weights.ifEmpty { listOf(1f) }.map { if (it.isFinite() && it > 0f) it else 1f }
        val total = valid.sum()
        widths = FloatArray(valid.size) { valid[it] / total }
        var left = 0f
        centers = FloatArray(valid.size) { i ->
            val center = left + widths[i] / 2f
            left += widths[i]
            center
        }
    }

    fun width(index: Int) = widths[index]
    fun center(index: Int) = centers[index]
    fun nearest(x: Float) = centers.indices.minBy { abs(centers[it] - x) }
    fun at(x: Float, length: Float, rtl: Boolean): Float {
        if (length <= 0f || !x.isFinite()) return centers.first()
        val fraction = x / length
        return (if (rtl) 1f - fraction else fraction).coerceIn(centers.first(), centers.last())
    }
}

internal const val LensThreshold = .06f
internal const val LensHoldMillis = 100L
internal const val LensWidthGrowth = .12f
internal const val LensHeightGrowth = .35f
internal const val LensMagnification = .16f
