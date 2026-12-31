package io.github.ershisiqiaomingyue.liquidglass.core

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.CacheDrawScope
import androidx.compose.ui.draw.DrawResult
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

/** Paint the track below the travelling selection, preserving the backdrop. */
internal fun Modifier.glassTrackFinish(dark: Boolean): Modifier = drawWithCache {
    if (!dark) return@drawWithCache lightGlassFrame(size.minDimension * .5f, 1f, inset = true)
    val r = size.minDimension / 2f
    val frame = 1.dp.toPx().coerceAtMost(r)
    val radius = CornerRadius(r)
    val shoulder = (.47f * size.height / size.width.coerceAtLeast(1f)).coerceIn(.04f, .47f)
    val wash = Brush.verticalGradient(
        0f to Color(0xff27282c),
        .06f to Color(0xff26272b),
        .22f to Color(0xff222327),
        .50f to Color(0xff232428),
        .69f to Color(0xff25262a),
        .86f to Color(0xff27282b),
        .97f to Color(0xff28292c),
        1f to Color(0xff303135),
    )
    val end = Color(0x25000000)
    val ends = Brush.horizontalGradient(
        0f to end, shoulder to Color.Transparent, 1f - shoulder to Color.Transparent, 1f to end,
    )
    val reflection = Brush.verticalGradient(
        0f to Color(0xff393a3e), .28f to Color(0xff444548),
        .58f to Color(0xff56575a), 1f to Color(0xff595b5d),
    )
    val topLeft = Offset(frame / 2, frame / 2)
    val bounds = Size(size.width - frame, size.height - frame)
    val inner = CornerRadius(r - frame / 2)
    val hairline = Stroke(frame)
    val diffusion = Stroke(frame * 1.85f)
    onDrawWithContent {
        drawContent()
        drawRoundRect(wash, cornerRadius = radius, alpha = .82f)
        drawRoundRect(ends, cornerRadius = radius)
        drawRoundRect(reflection, topLeft, bounds, inner, alpha = .12f, style = diffusion)
        drawRoundRect(reflection, topLeft, bounds, inner, style = hairline)
    }
}

/**
 * Light capsules share one continuous contour. The rim fades from silver at
 * the sides to white on the two shelves. The soft bevel sits on the lower
 * edge of a button, and on the upper edge of a recessed segmented control.
 */
private fun CacheDrawScope.lightGlassFrame(radius: Float, strength: Float, inset: Boolean = false): DrawResult {
    if (size.minDimension < 2f) return onDrawWithContent { drawContent() }
    val unit = 1.dp.toPx().coerceAtMost(size.minDimension * .25f)
    val extent = CornerRadius(radius)
    val shoulder = (radius / size.width).coerceIn(.04f, .48f)
    val side = Brush.horizontalGradient(
        0f to Color(0x05000000), shoulder to Color.Transparent,
        1f - shoulder to Color.Transparent, 1f to Color(0x05000000),
    )
    val bevel = Brush.verticalGradient(
        0f to Color.Transparent, .63f to Color.Transparent, .86f to Color(0x05000000), 1f to Color.Transparent,
        startY = if (inset) size.height else 0f, endY = if (inset) 0f else size.height,
    )
    val reflection = Brush.verticalGradient(
        0f to Color.White, .20f to Color(0x30ffffff), .48f to Color.Transparent,
        .76f to Color(0x30ffffff), 1f to Color.White,
    )
    val outline = Brush.verticalGradient(
        0f to Color(0xffd9d9db), .24f to Color(0xffc5c5c8), .5f to Color(0xffbababd),
        .76f to Color(0xffc5c5c8), 1f to Color(0xffd9d9db),
    )
    val contour = Stroke((unit * .56f).coerceAtLeast(1f))
    val lip = Stroke(unit * 1.12f)
    val offset = unit * .61f
    val from = Offset(offset, offset)
    val area = Size(size.width - 2f * offset, size.height - 2f * offset)
    val corner = CornerRadius((radius - offset).coerceAtLeast(0f))
    val alpha = strength.coerceIn(0f, 1f)
    return onDrawWithContent {
        drawContent()
        drawRoundRect(side, cornerRadius = extent, alpha = alpha)
        drawRoundRect(bevel, cornerRadius = extent, alpha = alpha)
        drawRoundRect(reflection, from, area, corner, alpha = alpha, style = lip)
        drawRoundRect(outline, cornerRadius = extent, alpha = alpha, style = contour)
    }
}

/**
 * The grazing reflection is stronger at the two shoulders than on the long sides.
 * Three subpixel passes emulate the web rim's coverage on both Skia and Android.
 * The shape is inset by half the stroke, so the frame cannot bleed into a neighbour.
 */
internal fun Modifier.glassFrame(
    shape: Shape, dark: Boolean, tinted: Boolean = false, strength: Float = 1f,
): Modifier = drawWithCache {
    val round = (shape.createOutline(size, layoutDirection, this) as? Outline.Rounded)?.roundRect
    if (round == null || round.topLeftCornerRadius != round.bottomRightCornerRadius ||
        round.topRightCornerRadius != round.topLeftCornerRadius ||
        round.bottomLeftCornerRadius != round.topLeftCornerRadius ||
        strength <= 0f || size.minDimension < 2f
    ) {
        onDrawWithContent { drawContent() }
    } else {
        val radius = round.topLeftCornerRadius.x
        if (!dark && !tinted) return@drawWithCache lightGlassFrame(radius, strength)
        val ink = Color.White
        val gain = strength * if (tinted) 1.18f else 1f
        fun color(opacity: Float) = ink.copy(alpha = (opacity * gain).coerceIn(0f, 1f))
        val shoulder = (size.height / size.width * .86f).coerceIn(.08f, .46f)
        // Reflected light across a curved capsule. Its ends fall away from the viewer,
        // while the far, lower lip picks up a second, narrow band of light.
        val shade = if (tinted) .12f else .19f
        fun dim(f: Float) = Color.Black.copy(alpha = (shade * f * strength).coerceIn(0f, 1f))
        val recess = Brush.horizontalGradient(
            0f to dim(1f), shoulder * .35f to dim(.66f), shoulder to dim(.20f),
            .5f to Color.Transparent, 1f - shoulder to dim(.20f),
            1f - shoulder * .35f to dim(.66f), 1f to dim(1f),
        )
        val body = Brush.verticalGradient(
            0f to color(.027f), .32f to dim(.36f), .54f to dim(.16f),
            .82f to color(.009f), .96f to color(.015f), 1f to dim(.42f),
        )
        val rim = Brush.horizontalGradient(
            0f to color(.245f), shoulder * .32f to color(.064f), shoulder to color(.014f),
            .5f to color(.024f), 1f - shoulder to color(.014f), 1f - shoulder * .32f to color(.064f),
            1f to color(.245f),
        )
        val lip = Brush.verticalGradient(
            0f to color(.035f), .4f to color(.022f), .7f to color(.054f), 1f to color(.153f),
        )
        val step = 1.dp.toPx()
        val edgeWidth = (step * 1.03f).coerceAtLeast(1f)
        val fine = Stroke(edgeWidth)
        val glow = Stroke(edgeWidth * 2.05f)
        val light = Stroke(edgeWidth * .84f)
        fun bounds(width: Float) = Size((size.width - width).coerceAtLeast(0f), (size.height - width).coerceAtLeast(0f))
        fun corner(width: Float) = CornerRadius((radius - width / 2f).coerceAtLeast(0f))
        onDrawWithContent {
            drawContent()
            drawRoundRect(recess, cornerRadius = CornerRadius(radius))
            drawRoundRect(body, cornerRadius = CornerRadius(radius))
            val edge = edgeWidth * 1.55f
            val p = Offset(edge * .5f, edge * .5f)
            drawRoundRect(rim, p, bounds(edge), corner(edge), style = glow, alpha = .38f)
            drawRoundRect(rim, p, bounds(edge), corner(edge), style = fine, alpha = .75f)
            drawRoundRect(lip, p, bounds(edge), corner(edge), style = glow, alpha = .45f)
            val inner = 2.05f * edgeWidth
            drawRoundRect(lip, Offset(inner / 2, inner / 2), bounds(inner), corner(inner), style = light, alpha = .67f)
        }
    }
}
