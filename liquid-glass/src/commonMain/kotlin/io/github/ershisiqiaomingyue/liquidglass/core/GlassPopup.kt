// Optics ported from bilalgursen/liquid-glass (64e81488), MIT.
// Copyright (c) 2026 Bilal Abdullah Gürşen. See META-INF/LICENSE-liquid-glass-web.txt.
package io.github.ershisiqiaomingyue.liquidglass.core

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.kyant.backdrop.backdrops.rememberCanvasBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.runtimeShaderEffect
import kotlin.math.abs
import kotlin.math.roundToInt

internal class PopupReveal(
    val progress: State<Float>,
    val placement: State<PopupPlacement?>,
    val closing: State<Boolean>,
) {
    fun Modifier.arrive(index: Int): Modifier = graphicsLayer {
        val t = popupItemAlpha(progress.value, index)
        alpha = if (closing.value) 0f else t
        translationY = (1f - t) * (if (placement.value?.above == true) 7.dp else (-7).dp).toPx()
    }
}

@Composable
internal fun GlassPopup(
    expanded: Boolean,
    dismiss: () -> Unit,
    width: Dp,
    modifier: Modifier = Modifier,
    gap: Dp = 12.dp,
    xOffset: Int = 0,
    align: Float = 0f,
    preferAbove: Boolean = false,
    radius: Dp = 24.dp,
    maxHeight: Dp = 300.dp,
    grow: Boolean = false,
    properties: PopupProperties = PopupProperties(focusable = true),
    content: @Composable PopupReveal.() -> Unit,
) {
    val time = remember { Animatable(0f) }
    var mounted by remember { mutableStateOf(false) }
    val motion = LocalGlassMotionScale.current.coerceIn(0f, 4f)
    val tempo = LocalGlassTempo.current
    LaunchedEffect(expanded, motion, tempo) {
        if (expanded) mounted = true
        val target = if (expanded) PopupDuration else 0f
        val ms = if (expanded) tempo.enterMs else tempo.exitMs
        val fraction = abs(target - time.value) / PopupDuration
        if (motion == 0f) time.snapTo(target)
        else time.animateTo(target, tween((ms * fraction / motion).roundToInt(), easing = LinearEasing))
        if (!expanded) mounted = false
    }
    if (!expanded && !mounted) return
    val density = LocalDensity.current
    val margin = 8.dp
    val marginPx = with(density) { margin.roundToPx() }
    val placement = remember { mutableStateOf<PopupPlacement?>(null) }
    val position = remember(marginPx, xOffset, align, preferAbove, grow) {
        object : PopupPositionProvider {
            override fun calculatePosition(
                anchorBounds: IntRect, windowSize: IntSize, layoutDirection: LayoutDirection,
                popupContentSize: IntSize,
            ): IntOffset {
                val rtl = layoutDirection == LayoutDirection.Rtl
                val result = placePopup(
                    anchorBounds, windowSize, popupContentSize, marginPx, if (rtl) -xOffset else xOffset,
                    if (rtl) 1f - align else align, preferAbove, grow,
                )
                placement.value = result
                return result.offset
            }
        }
    }
    val parentLayer = LocalGlassBackdrop.current
    val origin = LocalGlassOrigin.current
    val dark = GlassTheme.colors.isDark
    val page = LocalGlassPage.current ?: GlassTheme.colors.pageBg
    val closing = rememberUpdatedState(!expanded)
    val reveal = remember(time, placement) { PopupReveal(time.asState(), placement, closing) }
    val safeWidth = width.coerceAtLeast(1.dp)
    val tint = if (dark) Color(0xFF28282C) else Color(0xFFFAFAFC)
    Popup(
        popupPositionProvider = position, onDismissRequest = { if (expanded) dismiss() },
        properties = properties,
    ) {
        val at = placement.value
        val up = at?.above ?: preferAbove
        val available = with(density) { (at?.available ?: Int.MAX_VALUE).toDp() }
        val limit = minOf(maxHeight, available - gap - margin).coerceAtLeast(1.dp)
        val accelerated = GlassTheme.rendering == GlassRendering.Refraction
        val background = if (accelerated) {
            val source = rememberCanvasBackdrop {
                drawRect(page)
                val offset = placement.value?.offset
                if (parentLayer != null && offset != null) {
                    val topLeft = origin?.value ?: Offset.Zero
                    translate(topLeft.x - offset.x, topLeft.y - offset.y) {
                        drawLayer(parentLayer.graphicsLayer)
                    }
                }
            }
            Modifier.drawWithContent {
                // Invalidate the window's own display list through the last frame.
                // Updating RuntimeShader uniforms alone may leave the old layer cached.
                if (time.value > 0f) drawContent()
            }.drawBackdrop(
                backdrop = source, shape = { RectangleShape },
                highlight = null, shadow = null, innerShadow = null,
                effects = popup@ {
                    val seconds = time.value
                    val anchor = placement.value
                    if (!size.width.isFinite() || !size.height.isFinite() || size.isEmpty()) return@popup
                    val dp = this.density
                    val w = (size.width / dp - margin.value * 2f).coerceAtLeast(1f)
                    val h = (size.height / dp - gap.value - margin.value).coerceAtLeast(1f)
                    val aw = anchor?.anchor?.width?.div(dp) ?: w
                    val ah = anchor?.anchor?.height?.div(dp) ?: 40f
                    val ax = if (anchor == null) w / 2f + margin.value
                        else (anchor.anchor.center.x - anchor.offset.x) / dp
                    val frame = popupShape(seconds, w, h, aw, ah, radius.value, gap.value, grow)
                    val sign = if (up) -1f else 1f
                    val edge = if (up) size.height / dp else 0f
                    val cx = ax + (size.width * .5f / dp - ax) * frame.open
                    val cy = edge + sign * (frame.near + frame.far) * .5f
                    val face = glassFace(GlassSurface.Frosted, minOf(w, h), dark, floating = true)
                    blur(17.3f * dp)
                    runtimeShaderEffect("liquidglass.popup", PopupShader, "scene") {
                        setFloatUniform("offset", padding, padding)
                        setFloatUniform("viewport", size.width / dp, size.height / dp)
                        setFloatUniform("uCenter", cx, cy)
                        setFloatUniform("uHalf", frame.width * .5f, maxOf(.5f, (frame.far - frame.near) * .5f))
                        setFloatUniform("uCssPx", dp)
                        setFloatUniform("anchor", ax, edge - sign * ah * .5f, aw * .5f, ah * .5f)
                        setFloatUniform("joint", frame.radius, frame.softness, frame.neck, smoothRange(0f, .12f, frame.open))
                        setFloatUniform("uFace", face.lift, face.gain, face.curve, face.saturation)
                        setFloatUniform("uFaceLight", face.shine, face.sheen)
                        setFloatUniform("uLightDir", 0f, -1f)
                        setFloatUniform("uFaceAim", 0f)
                        setFloatUniform("tone", page.red, page.green, page.blue)
                        setFloatUniform("tint", tint.red, tint.green, tint.blue, if (dark) .54f else .46f)
                    }
                },
            )
        } else Modifier
        // Match the content transform to the live body, including the inset
        // below the last row. Without this the actions reach the rim first.
        val panel = Modifier.graphicsLayer {
            val anchor = placement.value
            val w = size.width.toDp().value.coerceAtLeast(1f)
            val h = size.height.toDp().value.coerceAtLeast(1f)
            val aw = anchor?.anchor?.width?.toDp()?.value ?: w
            val ah = anchor?.anchor?.height?.toDp()?.value ?: 40f
            val shape = popupShape(time.value, w, h, aw, ah, radius.value, gap.value, grow)
            val x = if (anchor == null) 0f else
                (anchor.anchor.center.x - anchor.offset.x) - margin.toPx() - size.width * .5f
            transformOrigin = TransformOrigin(.5f, if (up) 1f else 0f)
            translationX = x * (1f - shape.open)
            translationY = (shape.near - gap.value) * this.density * if (up) -1f else 1f
            scaleX = shape.width / w
            scaleY = ((shape.far - shape.near) / h).coerceAtLeast(.001f)
            alpha = smoothRange(.22f, .72f, shape.open)
        }.then(if (accelerated) Modifier else Modifier.background(tint, RoundedCornerShape(radius)))
        Box(
            Modifier.width(safeWidth + margin * 2)
                .then(background)
                .padding(start = margin, end = margin, top = if (up) margin else gap, bottom = if (up) gap else margin),
        ) {
            // A Popup has its own coordinate root. Nested controls must not index the
            // activity capture with popup-local coordinates.
            CompositionLocalProvider(LocalGlassBackdrop provides null, LocalUniformGlass provides false) {
                Box(modifier.fillMaxWidth().heightIn(max = limit).then(panel).clip(RoundedCornerShape(radius))) {
                    reveal.content()
                }
            }
        }
    }
}
