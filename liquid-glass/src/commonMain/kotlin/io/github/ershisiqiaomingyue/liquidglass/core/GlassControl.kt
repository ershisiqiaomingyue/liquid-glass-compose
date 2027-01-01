// Optics ported from bilalgursen/liquid-glass (64e81488), MIT.
// Copyright (c) 2026 Bilal Abdullah Gürşen. See META-INF/LICENSE-liquid-glass-web.txt.
package io.github.ershisiqiaomingyue.liquidglass.core

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import com.kyant.backdrop.backdrops.rememberCanvasBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.runtimeShaderEffect

/** Small, isolated control texture. No screen or window capture; track and glyph are drawn once. */
@Composable
internal fun GlassControl(
    modifier: Modifier, kind: ControlKind, trackHeight: Dp, target: Float,
    pressed: Boolean, dragging: Boolean, accent: Color, hovered: Boolean,
) {
    val palette = GlassTheme.colors
    val surface = LocalGlassPage.current ?: palette.pageBg
    val slider = kind == ControlKind.Slider
    val check = !slider
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl && !check
    val speed = LocalGlassMotionScale.current.coerceIn(0f, 4f)
    val rate = if (dragging) 1f else speed
    val position = animateFloatAsState(
        target.coerceIn(0f, 1f),
        animationSpec = when {
            rate == 0f -> snap()
            slider -> spring(1f, 900f * rate * rate, .0001f)
            else -> spring(1f, 324f * rate * rate, .001f)
        },
        label = "glassControlPosition",
    )
    val press = animateFloatAsState(
        if (pressed || dragging) 1f else if (hovered) .1f else 0f,
        if (speed == 0f) snap() else spring(.6f, 256f * speed * speed, .001f),
        label = "glassControlPressure",
    )
    val unitHeight = if (slider) 32f else 100f
    val room = trackHeight * when {
        slider -> 1.6f
        else -> .46f
    }
    val track = if (check) palette.well else palette.track
    val content: DrawScope.() -> Unit = {
        val width = (size.width - 2 * room.roundToPx()).coerceAtLeast(1f)
        val height = trackHeight.toPx().coerceAtMost(width)
        val v = position.value.coerceIn(0f, 1f)
        scale(if (rtl) -1f else 1f, 1f) {
            if (check) {
                drawWell(kind, height, v, track, accent)
            } else {
                val start = Offset((size.width - width) * .5f, center.y - height * .5f)
                val corner = CornerRadius(height * .5f)
                drawRoundRect(track, start, Size(width, height), corner)
                if (v > 0f) drawRoundRect(
                    accent, start, Size(maxOf(height, v * width), height),
                    corner,
                )
            }
        }
    }
    val bounds = modifier.layout { measurable, constraints ->
        val margin = room.roundToPx()
        val width = constraints.maxWidth
        val height = constraints.maxHeight
        val child = measurable.measure(Constraints.fixed(width + 2 * margin, height + 2 * margin))
        layout(width, height) { child.place(-margin, -margin) }
    }
    if (GlassTheme.rendering != GlassRendering.Refraction) {
        Canvas(bounds) {
            content()
            val h = trackHeight.toPx()
            if (check) {
                val corner = if (kind == ControlKind.Circle) .5f else .3f
                drawRoundRect(palette.textMuted, center - Offset(h / 2, h / 2), Size(h, h),
                    CornerRadius(corner * h), style = Stroke(density))
                drawMark(h, position.value.coerceIn(0f, 1f))
            } else {
                val width = (size.width - 2 * room.roundToPx()).coerceAtLeast(1f)
                val unit = h / unitHeight
                val profile = pressedLens(kind, press.value * .3f, position.value, width / unit)
                val x = center.x + (profile.centerX * unit - width / 2) * if (rtl) -1f else 1f
                val lensSize = Size(profile.width * unit, profile.height * unit)
                val at = Offset(x - lensSize.width / 2, center.y - lensSize.height / 2)
                val corner = CornerRadius(lensSize.height / 2)
                drawRoundRect(Color.Black.copy(.15f), at + Offset(0f, density), lensSize, corner)
                drawRoundRect(Color.White, at, lensSize, corner)
            }
        }
        return
    }
    // Keep the freshly themed well when the same slider stays on screen.
    val drawTrack = rememberUpdatedState(content)
    val scene = rememberCanvasBackdrop { drawTrack.value(this) }
    Box(bounds.drawWithContent {
        // A stationary track must also redraw on lift and release, even when
        // the thumb position itself has not changed.
        if (press.value.isFinite() && position.value.isFinite()) drawContent()
        // The lens must never resample the white tip of the tick into the outer rim.
        if (check) drawMark(trackHeight.toPx(), position.value.coerceIn(0f, 1f))
    }.drawBackdrop(
        backdrop = scene, shape = { RectangleShape },
        highlight = null, shadow = null, innerShadow = null,
        effects = control@ {
            val pressure = press.value
            val fraction = position.value
            if (!size.width.isFinite() || !size.height.isFinite() || size.isEmpty()) return@control
            val margin = room.roundToPx()
            val scale = trackHeight.toPx() / unitHeight
            val length = (size.width - 2f * margin).coerceAtLeast(1f) / scale
            // A critically damped value follows the finger at omega=30. Its positional
            // lag estimates velocity in design units without introducing a second ticker.
            val motion = (target - fraction) * 30f * length * .00009f
            val profile = pressedLens(kind, pressure, fraction, length, motion)
            val x = margin + profile.centerX * scale
            val y = size.height * .5f
            val center = if (rtl) size.width - x else x
            val power = pressure.coerceIn(0f, 1f)
            runtimeShaderEffect("liquidglass.control", ControlShader, "scene") {
                setFloatUniform("pivot", center, y)
                setFloatUniform("bounds", profile.width * .5f, profile.height * .5f)
                setFloatUniform("scale", scale)
                setFloatUniform("warp", profile.stretch, if (rtl) -profile.shift else profile.shift)
                setFloatUniform("lens", profile.radius, profile.bevel, profile.refraction, profile.dispersion)
                setFloatUniform("frost", profile.frost, profile.centerBlur, profile.edgeBlur, profile.topReflection)
                setFloatUniform("finish", profile.inner, profile.rim, profile.caustic)
                setFloatUniform("dropShadow", profile.shadowOpacity, profile.shadowSoftness, profile.shadowOffset)
                setFloatUniform("page", surface.red, surface.green, surface.blue)
                setFloatUniform("light", -.6f, -.8f)
                setFloatUniform("lamp", power, power * if (palette.isDark) .16f else .3f)
            }
        },
    ))
}

private fun DrawScope.drawWell(kind: ControlKind, side: Float, value: Float, well: Color, accent: Color) {
    val radius = CornerRadius(side * if (kind == ControlKind.Circle) .5f else .3f)
    val corner = center - Offset(side * .5f, side * .5f)
    val bounds = Size(side, side)
    drawRoundRect(well, corner, bounds, radius)
    if (value <= .001f) return
    drawRoundRect(accent, corner, bounds, radius, alpha = value)
}

private fun DrawScope.drawMark(side: Float, value: Float) {
    if (value <= .02f) return
    val a = center + Offset(-.27f, .02f) * side
    val b = center + Offset(-.08f, .2f) * side
    val c = center + Offset(.29f, -.2f) * side
    val ab = (b - a).getDistance()
    val bc = (c - b).getDistance()
    val distance = (ab + bc) * value
    val ink = Color.White.copy(alpha = value)
    drawLine(ink, a, a + (b - a) * minOf(1f, distance / ab), side * .13f, StrokeCap.Round)
    if (distance > ab) drawLine(ink, b, b + (c - b) * ((distance - ab) / bc), side * .13f, StrokeCap.Round)
}
