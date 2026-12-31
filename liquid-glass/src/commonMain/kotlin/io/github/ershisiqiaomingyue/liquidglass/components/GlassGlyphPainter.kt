package io.github.ershisiqiaomingyue.liquidglass.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.VectorPath
import androidx.compose.ui.graphics.vector.toPath
import io.github.ershisiqiaomingyue.liquidglass.core.*
import kotlin.math.roundToInt

private val push = CubicBezierEasing(.21f, .64f, .41f, 1f)
private val rebound = CubicBezierEasing(.28f, 0f, .43f, 1f)
private val settle = CubicBezierEasing(.34f, 0f, .48f, 1f)
private val finish = CubicBezierEasing(.35f, 0f, .62f, 1f)

internal class IconPulse {
    private val clicks = mutableIntStateOf(0)
    val key get() = clicks.intValue.takeIf { it != 0 }
    fun play() { clicks.intValue++ }
}

@Composable
internal fun rememberGlassIconPulse(icon: ImageVector?): IconPulse? {
    if (icon == null || !icon.isGlassGlyph || !LocalAnimateGlassIcons.current ||
        LocalGlassMotionScale.current <= 0f || icon.name == "Loader") return null
    return remember(icon) { IconPulse() }
}

/** Same four segments as the exported SVG. Only the dots have a stagger. */
internal fun iconDisplacement(fraction: Float, dot: Int = 0): Float {
    val delay = .135f * dot.coerceIn(0, 2)
    val t = (fraction - delay) / (1f - delay)
    return when {
        t <= 0f || t >= 1f -> 0f
        t < .32f -> push.transform(t / .32f)
        t < .63f -> 1f - 1.29f * rebound.transform((t - .32f) / .31f)
        t < .84f -> -.29f + .373f * settle.transform((t - .63f) / .21f)
        else -> .083f * (1f - finish.transform((t - .84f) / .16f))
    }
}

private data class InkPath(
    val path: Path,
    val color: Color,
    val width: Stroke,
    val fill: Color = Color.Transparent,
)

private fun VectorPath.toInk(duo: Boolean, inks: IconInks): InkPath? {
    val role = name.removePrefix(GlassLayer)
    val ink = inks.outline
    val tint = inks.detail
    fun line(color: Color, weight: Float, fill: Color = Color.Transparent) =
        InkPath(pathData.toPath(), color, Stroke(weight, cap = StrokeCap.Round, join = StrokeJoin.Round), fill)
    if (!duo) {
        if (strokeAlpha == 0f) return null
        return line(ink.copy(alpha = strokeAlpha), strokeLineWidth, if (fill == null) Color.Transparent else ink)
    }
    return when (role) {
        "outline" -> null
        "track" -> line(ink.copy(alpha = .17f), 2.15f)
        "arc" -> line(tint, 2.15f)
        "ring" -> line(ink, 2.25f)
        "body" -> line(ink, 1.7f, tint.copy(alpha = .24f))
        "strong" -> line(tint, 1.7f, tint.copy(alpha = .84f))
        "dot" -> line(tint, 1.1f, tint.copy(alpha = .84f))
        "line" -> line(ink, 2.4f)
        "accentLine" -> line(tint, 2.4f)
        "accentStem" -> line(tint, 2.06f)
        "stem" -> line(ink, 2.06f)
        else -> line(tint, 1.95f)
    }
}

/** Compile the paths once per visible icon. Animation updates only invalidate drawing. */
private class GlassGlyphPainter(
    icon: ImageVector,
    style: GlassIconStyle,
    inks: IconInks,
    private val timeline: State<Float>?,
) : Painter() {
    override val intrinsicSize = Size(24f, 24f)
    private val strokes = icon.root.mapNotNull { (it as? VectorPath)?.toInk(style == GlassIconStyle.Duo, inks) }
    private val motion = glassMotionFor(icon.name)
    private val isBell = icon.name.startsWith("Bell")

    private fun DrawScope.paint(layer: InkPath) {
        if (layer.fill.alpha > 0) drawPath(layer.path, layer.fill)
        drawPath(layer.path, layer.color, style = layer.width)
    }

    override fun DrawScope.onDraw() {
        val p = timeline?.value ?: 1f
        val displacement = iconDisplacement(p)
        val factor = size.minDimension / 24f
        withTransform({
            translate((size.width - size.minDimension) / 2, (size.height - size.minDimension) / 2)
            scale(factor, factor, Offset.Zero)
            if (displacement != 0f) when (motion) {
                GlassIconMotion.Lift -> translate(0f, -1.68f * displacement)
                GlassIconMotion.Dip -> translate(0f, 1.45f * displacement)
                GlassIconMotion.Glide -> translate(1.55f * displacement, 0f)
                GlassIconMotion.Left -> translate(-1.55f * displacement, 0f)
                GlassIconMotion.Tilt -> rotate(-10f * displacement, Offset(12f, if (isBell) 5f else 17f))
                GlassIconMotion.Turn -> rotate(12f * displacement, Offset(12f, 12f))
                GlassIconMotion.Rotate -> rotate(18f * displacement, Offset(12f, 12f))
                GlassIconMotion.Wave, GlassIconMotion.Spin -> Unit
            }
        }) {
            for (i in strokes.indices) {
                if (motion == GlassIconMotion.Wave && p < 1f) {
                    translate(top = -1.8f * iconDisplacement(p, i)) { paint(strokes[i]) }
                } else paint(strokes[i])
            }
        }
    }
}

@Composable
internal fun GlassIconImage(
    imageVector: ImageVector,
    contentDescription: String?,
    modifier: Modifier,
    style: GlassIconStyle = GlassTheme.iconStyle,
    animationKey: Any? = null,
    onSolid: Boolean = false,
    externalTint: Color = Color.Unspecified,
    darkBackground: Boolean = GlassTheme.colors.isDark,
) {
    if (!imageVector.isGlassGlyph) {
        Image(
            imageVector, contentDescription, modifier,
            colorFilter = if (externalTint == Color.Unspecified) null else ColorFilter.tint(externalTint),
        )
        return
    }
    val scale = LocalGlassMotionScale.current.coerceIn(0f, 4f)
    val run = animationKey != null && scale > 0f && LocalAnimateGlassIcons.current && imageVector.name != "Loader"
    val timeline = if (run) {
        val anim = remember(imageVector) { Animatable(0f) }
        LaunchedEffect(anim, animationKey, scale) {
            anim.snapTo(0f)
            anim.animateTo(1f, tween((GlassIconMotionMillis / scale).roundToInt(), easing = LinearEasing))
        }
        anim.asState()
    } else null
    val inks = iconInks(darkBackground, onSolid)
    val painter = remember(imageVector, style, inks, timeline) {
        GlassGlyphPainter(imageVector, style, inks, timeline)
    }
    Image(painter, contentDescription, modifier)
}
