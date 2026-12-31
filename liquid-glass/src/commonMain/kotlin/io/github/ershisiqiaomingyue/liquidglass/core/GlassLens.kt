// Optics ported from bilalgursen/liquid-glass (64e81488), MIT.
// Copyright (c) 2026 Bilal Abdullah Gürşen. See META-INF/LICENSE-liquid-glass-web.txt.
package io.github.ershisiqiaomingyue.liquidglass.core

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.backdrops.rememberCanvasBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.runtimeShaderEffect
import kotlin.math.abs
import kotlinx.coroutines.delay

/**
 * A single travelling lens shared by segmented controls and icon navigation. The two
 * graphics layers and shader only exist during travel. Hit targets never move or scale.
 */
@Composable
internal fun GlassLensTrack(
    count: Int,
    selectedIndex: Int,
    select: (Int) -> Unit,
    modifier: Modifier,
    height: Dp,
    inset: Dp,
    surface: GlassSurface,
    floating: Boolean = false,
    highlight: Color = GlassTheme.colors.tabHighlight,
    weights: List<Float>? = null,
    onReselect: ((Int) -> Unit)? = null,
    isAction: (Int) -> Boolean = { false },
    label: @Composable (index: Int, selected: Boolean, iconPulse: Int?) -> Unit,
) {
    if (count < 1) return
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val selected = selectedIndex.coerceIn(0, count - 1)
    val current by rememberUpdatedState(selected)
    val callback by rememberUpdatedState(select)
    var clicked by remember(count) { mutableIntStateOf(-1) }
    var clickId by remember(count) { mutableIntStateOf(0) }
    val stops = remember(count, weights) { LensStops(weights ?: List(count) { 1f }) }
    val gap = if (floating) 0.dp else 4.dp
    val side = (inset - gap / 2).coerceAtLeast(0.dp)
    var start by remember(stops) { mutableStateOf<Float?>(null) }
    var drag by remember(stops) { mutableStateOf<Float?>(null) }
    var hover by remember(stops) { mutableStateOf<Float?>(null) }
    var held by remember(stops) { mutableStateOf<Float?>(null) }
    val pressing = start?.let { stops.nearest(it) == selected } == true
    LaunchedEffect(start) {
        held = null
        val down = start
        if (down != null && stops.nearest(down) != current) {
            delay(LensHoldMillis)
            if (drag == null && start == down) held = down
        }
    }
    val pointer = drag ?: held ?: hover
    val target = pointer ?: stops.center(selected)
    val width = stops.width(if (pointer == null) selected else stops.nearest(target))
    val speed = LocalGlassMotionScale.current.coerceIn(0f, 4f)
    val following = pointer != null
    val position = animateFloatAsState(
        target,
        when {
            speed <= 0f || (held != null && drag == null) -> snap()
            following -> GlassSprings.lensDrag()
            else -> spring(.78f, 441f * speed * speed, .0003f)
        },
        label = "glassLensCenter",
    )
    val span = animateFloatAsState(
        width,
        if (speed <= 0f) snap() else spring(.82f, if (following) 1250f else 441f * speed * speed, .0002f),
        label = "glassLensWidth",
    )
    val moving by remember(target, width, position) {
        derivedStateOf { abs(position.value - target) > width * LensThreshold }
    }
    val open = pressing || following || moving
    val lift = animateFloatAsState(
        if (open && speed > 0f) 1f else 0f,
        if (speed <= 0f) snap() else spring(.7f, 625f * speed * speed, .001f),
        label = "glassLensLift",
    )
    val lifted by remember(lift) { derivedStateOf { lift.value > .004f } }
    val refracting = lifted && GlassTheme.rendering == GlassRendering.Refraction
    // The hybrid material samples the labels and glass together. Frosted glass needs
    // independent layers so the text can bend differently from the background.
    val separate = surface == GlassSurface.Frosted
    val ground = if (refracting) rememberGraphicsLayer() else null
    val front = if (refracting && separate) rememberGraphicsLayer() else null
    val page = LocalGlassPage.current ?: GlassTheme.colors.pageBg
    val dark = GlassTheme.colors.isDark
    Box(modifier.fillMaxWidth().height(height)) {
        val frame = if (surface == GlassSurface.Hybrid) {
            Modifier.glassTrackFinish(dark)
        } else Modifier.glassFrame(CircleShape, dark)
        val base = if (LocalGlassBackdrop.current != null || LocalUniformGlass.current) {
            frame
                .liquidGlass(CircleShape, surface, isFloating = floating, borderAlphaMultiplier = 0f)
        } else {
            frame
                .background(if (dark) Color(0xFF26272B) else Color(0xFFF0F0F2), CircleShape)
        }
        Box(Modifier.matchParentSize().capture(if (separate) null else ground)) {
            Box(Modifier.matchParentSize().capture(if (separate) ground else null).drawWithContent {
                drawContent()
                val pad = side.toPx()
                val usable = (size.width - 2f * pad).coerceAtLeast(1f)
                val x = if (rtl) 1f - position.value else position.value
                val openness = lift.value.coerceIn(0f, 1f)
                val scale = if (refracting) 0f else openness
                val w = (usable * span.value - gap.toPx()).coerceAtLeast(1f) * (1f + LensWidthGrowth * scale)
                val h = (size.height - 2f * inset.toPx()).coerceAtLeast(1f) * (1f + LensHeightGrowth * scale)
                drawRoundRect(
                    highlight.copy(alpha = highlight.alpha * if (refracting) 1f - openness else 1f),
                    Offset(pad + x * usable - w * .5f, (size.height - h) * .5f),
                    Size(w, h), CornerRadius(h * .5f),
                )
            }.then(base))
            Row(
                Modifier.fillMaxSize().capture(front).padding(horizontal = side, vertical = inset).selectableGroup()
                    .pointerInput(stops, rtl) {
                        // Mouse and hovering pen preview the lens without changing selection.
                        try {
                            awaitPointerEventScope {
                                while (true) {
                                    val e = awaitPointerEvent(PointerEventPass.Initial)
                                    val p = e.changes.firstOrNull() ?: continue
                                    val pointing = p.type == PointerType.Mouse || p.type == PointerType.Stylus
                                    hover = if (pointing && !p.pressed && !p.previousPressed &&
                                        (e.type == PointerEventType.Move || e.type == PointerEventType.Enter)
                                    ) stops.at(p.position.x, size.width.toFloat(), rtl) else null
                                }
                            }
                        } finally {
                            hover = null
                        }
                    }
                    .pointerInput(stops, rtl) {
                        val threshold = 4.dp.toPx()
                        try {
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                                fun at(x: Float) = stops.at(x, size.width.toFloat(), rtl)
                                start = at(down.position.x)
                                var dropped: Int? = null
                                while (true) {
                                    val e = awaitPointerEvent(PointerEventPass.Initial)
                                    val finger = e.changes.firstOrNull { it.id == down.id } ?: break
                                    if (finger.isConsumed || e.changes.size != 1) break
                                    if (!finger.pressed) {
                                        if (drag != null) {
                                            dropped = stops.nearest(at(finger.position.x))
                                            finger.consume()
                                        }
                                        break
                                    }
                                    val delta = finger.position - down.position
                                    if (drag == null && abs(delta.y) > maxOf(threshold, abs(delta.x))) break
                                    if (drag != null || abs(delta.x) >= threshold) {
                                        finger.consume()
                                        drag = at(finger.position.x)
                                    }
                                }
                                start = null
                                held = null
                                drag = null
                                if (dropped != null && dropped != current) callback(dropped)
                            }
                        } finally {
                            start = null
                            held = null
                            drag = null
                        }
                    },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                repeat(count) { index ->
                    val source = remember { MutableInteractionSource() }
                    val activate: () -> Unit = {
                        clicked = index
                        clickId++
                        if (index != current) callback(index) else onReselect?.invoke(index)
                    }
                    // Android suppresses accessibility clicks on an already selected tab.
                    val target = if (isAction(index)) {
                        Modifier.clickable(source, null, role = Role.Button, onClick = activate)
                    } else {
                        Modifier.selectable(index == selected, source, null, role = Role.Tab, onClick = activate)
                    }
                    Box(
                        Modifier.weight(stops.width(index)).fillMaxHeight()
                            .pointerHoverIcon(PointerIcon.Hand)
                            .then(target),
                        contentAlignment = Alignment.Center,
                    ) { label(index, index == selected, if (index == clicked) clickId else null) }
                }
            }
        }
        if (ground != null) {
            TravellingLens(
                ground, front, position, span, lift, target, rtl, inset, gap, height, surface,
                page, dark, Modifier.matchParentSize(),
            )
        }
    }
}

private fun Modifier.capture(layer: GraphicsLayer?): Modifier =
    if (layer == null) this else drawWithContent {
        layer.record { this@drawWithContent.drawContent() }
        drawLayer(layer)
    }

@Composable
private fun TravellingLens(
    ground: GraphicsLayer,
    front: GraphicsLayer?,
    position: State<Float>,
    span: State<Float>,
    lift: State<Float>,
    target: Float,
    rtl: Boolean,
    inset: Dp,
    gap: Dp,
    height: Dp,
    surface: GlassSurface,
    page: Color,
    dark: Boolean,
    modifier: Modifier,
) {
    // Neither the pressure swell nor the penumbra participates in measuring the row.
    val extra = height * .25f
    val scene = rememberCanvasBackdrop {
        val bleed = extra.roundToPx().toFloat()
        translate(bleed, bleed) { drawLayer(ground) }
        if (front != null) translate(bleed, bleed + height.roundToPx() + 2f * bleed + 2f) { drawLayer(front) }
    }
    Box(modifier.layout { measurable, constraints ->
        val outset = extra.roundToPx()
        val child = measurable.measure(Constraints.fixed(
            constraints.maxWidth + 2 * outset, constraints.maxHeight + 2 * outset,
        ))
        layout(constraints.maxWidth, constraints.maxHeight) { child.place(-outset, -outset) }
    }.drawBackdrop(
        backdrop = scene,
        shape = { RectangleShape },
        highlight = null, shadow = null, innerShadow = null,
        effects = lens@ {
            // On attach Kyant observes this block before measurement. Subscribe to the
            // spring values now, or holding still never updates the first optical frame.
            val p = lift.value.coerceIn(0f, 1.15f)
            val location = position.value
            val widthFraction = span.value
            if (!size.width.isFinite() || !size.height.isFinite() || size.isEmpty()) return@lens
            val bleed = extra.roundToPx().toFloat()
            val stride = if (front != null) height.roundToPx() + 2f * bleed + 2f else 0f
            padding = stride
            val pad = bleed + (inset - gap / 2).coerceAtLeast(0.dp).toPx()
            val usable = (size.width - 2f * pad).coerceAtLeast(1f)
            val x = if (rtl) 1f - location else location
            val width = (usable * widthFraction - gap.toPx()).coerceAtLeast(1f) * (1f + LensWidthGrowth * p)
            val rest = (size.height - 2f * (bleed + inset.toPx())).coerceAtLeast(1f)
            val h = rest * (1f + LensHeightGrowth * p)
            val cx = pad + usable * x
            val cy = size.height * .5f
            val tone = glassFace(surface, h / density, dark)
            val split = front != null
            val key = if (split) "liquidglass.tab.frosted" else "liquidglass.tab.clear"
            runtimeShaderEffect(key, if (split) LensShader else ClearLensShader, "scene") {
                setFloatUniform("uCenter", cx + padding, cy + padding)
                setFloatUniform("uHalf", width * .5f, h * .5f)
                setFloatUniform("uCssPx", density)
                if (split) {
                    setFloatUniform("uFaceLight", tone.shine, tone.sheen)
                    setFloatUniform("uFaceAim", 0f)
                    setFloatUniform("uLightDir", 0f, -1f)
                    setFloatUniform("uUnit", h / 78f)
                    setFloatUniform("uStride", stride)
                    setFloatUniform("uTab", p.coerceAtMost(1f), p, 1f + LensMagnification * p, if (dark) 1f else 0f)
                } else {
                    val pull = (target - location) * usable * if (rtl) -1f else 1f
                    setFloatUniform("uUnit", rest / 80f)
                    setFloatUniform("uPointer", pull.coerceIn(-width * .5f, width * .5f), 0f)
                    setFloatUniform("uInteraction", p.coerceAtMost(1f), if (dark) 1f else 0f)
                }
                setFloatUniform("uPage", page.red, page.green, page.blue)
            }
        },
    ))
}
