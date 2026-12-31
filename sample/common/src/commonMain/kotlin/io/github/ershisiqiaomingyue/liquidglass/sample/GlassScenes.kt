package io.github.ershisiqiaomingyue.liquidglass.sample

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import io.github.ershisiqiaomingyue.liquidglass.components.GlassButton
import io.github.ershisiqiaomingyue.liquidglass.components.GlassCard
import io.github.ershisiqiaomingyue.liquidglass.components.GlassIcon
import io.github.ershisiqiaomingyue.liquidglass.components.GlassSelect
import io.github.ershisiqiaomingyue.liquidglass.components.GlassSelectOption
import io.github.ershisiqiaomingyue.liquidglass.components.GlassTabs
import io.github.ershisiqiaomingyue.liquidglass.core.*

private val bands = listOf(0xff0a84ff, 0xffff6b3d, 0xff30d158, 0xffff375f, 0xffffd60a, 0xffbf5af2).map(::Color)

private fun DrawScope.drawScene(side: Float, seconds: Float) {
    val unit = side / 176f
    fun row(y: Float, phase: Float, shift: Int) {
        val stride = unit * 108f
        val sliding = phase % bands.size
        val first = kotlin.math.floor((-center.x + side * .5f) / stride - sliding).toInt() - 1
        for (i in first..first + (size.width / stride).toInt() + 3) {
            val x = center.x - side * .5f + (i + sliding) * stride
            drawRoundRect(bands[(i + shift).mod(bands.size)], Offset(x, center.y + y * unit),
                Size(96 * unit, 48 * unit), CornerRadius(24 * unit))
        }
    }
    row(-54f, -.62f - 12f * seconds / 40f, 4)
    row(6f, .08f + 12f * seconds / 48f, 4 + 3)
}

@Composable
internal fun StudyScene(side: Dp, page: Color, scene: Int, motif: Int, visible: Boolean, next: () -> Unit) {
    val lightweight = GlassTheme.rendering == GlassRendering.Basic
    val phase = remember { mutableFloatStateOf(0f) }
    var dragging by remember { mutableStateOf(false) }
    LaunchedEffect(dragging, scene, visible, lightweight) {
        if (scene != 2 || dragging || !visible || lightweight) return@LaunchedEffect
        var last = withFrameNanos { it }
        while (true) {
            withFrameNanos { now ->
                if (now - last < 30_000_000L) return@withFrameNanos
                val dt = (now - last).coerceAtMost(64_000_000L) / 1e9f
                phase.floatValue = (phase.floatValue + dt) % 120f
                last = now
            }
        }
    }
    var shift by remember { mutableFloatStateOf(0f) }
    val touch = if (scene == 4 && !lightweight) Modifier.pointerInput(side) {
        detectHorizontalDragGestures { change, amount ->
            change.consume()
            shift = (shift + amount / side.toPx()).coerceIn(-.38f, .38f)
        }
    } else if (scene != 2) Modifier else Modifier.pointerInput(side) {
        detectHorizontalDragGestures(
            onDragStart = { dragging = true },
            onDragEnd = { dragging = false }, onDragCancel = { dragging = false },
        ) { change, amount ->
            change.consume()
            phase.floatValue = (phase.floatValue - amount / (side.toPx() * .18f)).mod(120f)
        }
    }
    val lighting = when (scene) {
        2 -> GlassLighting.Reference
        3 -> GlassLighting.EdgeLight
        else -> GlassLighting.Studio
    }
    CompositionLocalProvider(LocalGlassLighting provides lighting) {
        Box(Modifier.fillMaxWidth().height(side + 12.dp).then(touch)) {
            GlassBackdropHost(backgroundColor = page, reflection = {
                if (scene == 4) drawGlassLights(shift)
            }, background = {
                when (scene) {
                    1 -> Box(Modifier.fillMaxSize().glassAmbient())
                    2 -> Canvas(Modifier.fillMaxSize()) { drawScene(side.toPx(), phase.floatValue) }
                }
            }) {
                GlassCard(Modifier.align(Alignment.Center).size(side)
                    .clickable(interactionSource = null, indication = null, onClickLabel = "切换卡片背景", onClick = next),
                    cornerRadius = side * (28f / 176f),
                    contentPadding = PaddingValues(0.dp)) { LightStudy(side, scene, motif) }
            }
        }
    }
}

private val shapes = listOf("Orbit", "Bloom", "Wave", "Halo")
private val lightingNames = listOf("Clear", "Soft light", "Spectrum", "Edge light", "Studio light")

@Composable
private fun LightStudy(side: Dp, scene: Int, motif: Int) {
    val ink = GlassTheme.colors.text
    val dark = GlassTheme.colors.isDark
    val inset = side * .094f
    val light = when {
        GlassTheme.rendering != GlassRendering.Basic -> Modifier
        scene == 4 -> Modifier.glassAmbient(key = Color(0xFF549BFF), fill = Color(0xFFB759FA), strength = .8f)
        scene == 3 -> Modifier.drawWithCache {
            val rim = Brush.verticalGradient(
                0f to ink.copy(alpha = .11f), .22f to Color.Transparent,
                .8f to Color.Transparent, 1f to ink.copy(alpha = .06f),
            )
            onDrawBehind { drawRect(rim) }
        }
        else -> Modifier
    }
    Box(Modifier.size(side).then(light)) {
        Crossfade(motif, animationSpec = tween(165), label = "lightStudy") { selected ->
            // Cache a single vector line study. Switching tabs is the only animation on this layer.
            Box(Modifier.size(side).drawWithCache {
                val span = size.minDimension
                val c = Offset(size.width * .5f, size.height * .405f)
                val r = span * .294f
                val lines = Path()
                val line = Stroke(width = span * .0057f, cap = StrokeCap.Round)
                val pen = Brush.linearGradient(
                    listOf(ink, ink.copy(alpha = if (dark) .55f else .43f)),
                    c - Offset(r, r), c + Offset(r, r),
                )
                when (selected) {
                    0 -> repeat(7) { i ->
                        val ring = Path().apply { addOval(Rect(-r, -.38f * r, r, .38f * r)) }
                        ring.transform(Matrix().apply { rotateZ(i * (180f / 7)) })
                        lines.addPath(ring, c)
                    }
                    1 -> repeat(12) { i ->
                        val petal = Path().apply {
                            moveTo(-r * .07f, -r * .20f)
                            cubicTo(-.55f * r, -.82f * r, .17f * r, -1.29f * r, .32f * r, -.80f * r)
                            cubicTo(.39f * r, -.51f * r, .06f * r, -.35f * r, -.07f * r, -.2f * r)
                        }
                        petal.transform(Matrix().apply { rotateZ(30f * i) })
                        lines.addPath(petal, c)
                    }
                    2 -> repeat(13) { i ->
                        val d = (i - 6) / 6f
                        val y = c.y + r * .2f * d
                        lines.moveTo(c.x - r, y - .17f * r)
                        lines.cubicTo(c.x - .38f * r, y - (1.18f - .8f * d) * r,
                            c.x + .38f * r, y + (1.18f + .8f * d) * r, c.x + r, y + .17f * r)
                    }
                    else -> repeat(11) { i ->
                        val t = i / 10f
                        val center = c + Offset(t * .35f * r, -t * .38f * r)
                        lines.addOval(Rect(center, r * (1f - .78f * t)))
                    }
                }
                onDrawBehind { drawPath(lines, pen, style = line) }
            })
        }
        Row(
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                .padding(start = inset, end = inset, bottom = inset),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            BasicText(lightingNames[scene], Modifier.weight(1f), maxLines = 1,
                style = GlassTheme.typography.title.copy(
                    color = ink, fontSize = (side.value * .085f).sp,
                    fontWeight = FontWeight.SemiBold, letterSpacing = (-.5).sp,
                ))
            GlassIcon(GlassIcons.Refresh, size = GlassSize.Lg, tint = ink.copy(alpha = .82f))
        }
    }
}

@Composable
internal fun StudyTabs(selected: Int, select: (Int) -> Unit) {
    GlassTabs(
        options = shapes, selectedIndex = selected, onSelectedIndexChange = select,
        modifier = Modifier.widthIn(max = 304.dp).fillMaxWidth(),
        size = GlassSize.Lg,
    )
}

/** A real backdrop so fine lines are displaced by the glass at the rim. */
@Composable
private fun GridStage(page: Color, height: Dp, content: @Composable BoxScope.() -> Unit) {
    val line = (if (GlassTheme.colors.isDark) Color.White else Color.Black).copy(alpha = .1f)
    Box(Modifier.fillMaxWidth().height(height)) {
        GlassBackdropHost(
            backgroundColor = page,
            background = {
                Canvas(Modifier.fillMaxSize()) {
                    val pitch = 40.dp.toPx()
                    val stroke = 1.dp.toPx()
                    val vertical = Brush.verticalGradient(
                        0f to Color.Transparent, .33f to line, .67f to line, 1f to Color.Transparent,
                    )
                    val horizontal = Brush.horizontalGradient(
                        0f to Color.Transparent, .23f to line, .77f to line, 1f to Color.Transparent,
                    )
                    for (i in -7..6) {
                        val x = (i + .5f) * pitch
                        val at = center.x + x
                        val alpha = ((1f - kotlin.math.abs(x) / center.x) / .48f).coerceIn(0f, 1f)
                        drawLine(vertical, Offset(at, 0f), Offset(at, size.height), stroke, alpha = alpha)
                    }
                    for (i in -2..1) {
                        val y = (i + .5f) * pitch
                        val at = center.y + y
                        val alpha = ((1f - kotlin.math.abs(y) / center.y) / .48f).coerceIn(0f, 1f)
                        drawLine(horizontal, Offset(0f, at), Offset(size.width, at), stroke, alpha = alpha)
                    }
                }
            },
            content = content,
        )
    }
}

@Composable
internal fun ClearButtonScene(page: Color) {
    var playing by rememberSaveable { mutableStateOf(false) }
    GridStage(page, 132.dp) {
        GlassButton(
            onClick = { playing = !playing },
            modifier = Modifier.align(Alignment.Center).widthIn(min = 133.dp),
            text = if (playing) "Pause" else "Play",
            icon = if (playing) GlassIcons.Pause else GlassIcons.Play,
            size = GlassSize.Xl,
            surface = GlassSurface.Clear,
        )
    }
}

@Composable
internal fun SelectScene(page: Color) {
    var selected by rememberSaveable { mutableStateOf<String?>(null) }
    val speeds = remember { listOf(
        GlassSelectOption("standard", "Standard"),
        GlassSelectOption("express", "Express"),
        GlassSelectOption("same-day", "Same day"),
        GlassSelectOption("pickup", "Pickup (closed today)", enabled = false),
    ) }
    GridStage(page, 112.dp) {
        GlassSelect(speeds, selected, { selected = it },
            modifier = Modifier.align(Alignment.Center).widthIn(max = 256.dp), placeholder = "Choose a speed")
    }
}
