// Optics ported from bilalgursen/liquid-glass (64e81488), MIT.
// Copyright (c) 2026 Bilal Abdullah Gürşen. See META-INF/LICENSE-liquid-glass-web.txt.
package io.github.ershisiqiaomingyue.liquidglass.core

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.BackdropEffectScope
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.runtimeShaderEffect
import com.kyant.backdrop.shadow.Shadow
import kotlin.math.min

/** Treat cards as panels without changing the public liquidGlass modifier signature. */
internal class PanelShape(private val delegate: Shape) : Shape by delegate

@Composable
internal fun Modifier.glassRenderer(
    shape: Shape, surface: GlassSurface, material: GlassMaterial, tintColor: Color?,
    frostAmount: Float, floating: Boolean, pressed: Boolean, hovered: Boolean,
    backdrop: LayerBackdrop, customBlur: Dp?, rim: Float,
): Modifier {
    val colors = GlassTheme.colors
    val dark = colors.isDark
    val page = LocalGlassPage.current ?: colors.pageBg
    val lighting = LocalGlassLighting.current
    val panel = shape is PanelShape
    val tint = glassTint(tintColor, material)
    val clearButton = shape == CircleShape && material == GlassMaterial.Clear &&
        tint.alpha == 0f && customBlur == null && rim == 1f &&
        (surface == GlassSurface.Clear || (surface == GlassSurface.Liquid && tintColor != null))
    val pointer = remember { mutableStateOf<Offset?>(null) }
    val light = animateFloatAsState(
        targetValue = if (pressed) 1f else if (hovered) .5f else 0f,
        animationSpec = if (pressed || hovered) GlassSprings.press() else tween(420),
        label = "glassPointerLight",
    )
    val shadow = glassFace(surface, if (panel) 160f else 48f, dark, floating, frostAmount)
    val control = !panel && (surface == GlassSurface.Hybrid || material == GlassMaterial.Tinted)
    val frame = if (control) Modifier.glassFrame(shape, dark, material == GlassMaterial.Tinted, rim) else Modifier
    return this.then(frame).then(
        if (panel) Modifier else Modifier.pointerInput(Unit) {
            // Observe on the initial pass. The parent scroll container and click handler own input.
            awaitPointerEventScope {
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    val finger = event.changes.firstOrNull() ?: continue
                    if (finger.pressed || event.type == PointerEventType.Move) pointer.value = finger.position
                }
            }
        },
    ).drawBackdrop(
        backdrop = backdrop,
        shape = { shape },
        effects = {
            val point = if (light.value > .001f) pointer.value else null
            val pressure = light.value.coerceIn(0f, 1f)
            if (clearButton) {
                refractButton(page, dark, point, pressure)
            } else {
                refractSurface(surface, tint, dark, panel, customBlur, frostAmount, if (control) 0f else rim, page, lighting,
                    point, pressure, material == GlassMaterial.Tinted)
            }
        },
        highlight = null,
        innerShadow = null,
        shadow = {
            if (clearButton) Shadow(
                radius = 10.dp, offset = DpOffset(0.dp, 6.dp), color = Color.Black.copy(alpha = .075f),
            ) else Shadow(
                radius = shadow.shadowSigma.dp, offset = DpOffset(0.dp, shadow.shadowY.dp),
                color = Color.Black.copy(alpha = shadow.shadowAlpha + if (lighting != GlassLighting.Reference) .07f else 0f),
            )
        },
    )
}

/** A 120-unit bevel bends actual content behind the button, including fine lines.
 * Keep the scene sharp until the shader applies its depth-dependent blur. */
private fun BackdropEffectScope.refractButton(page: Color, dark: Boolean, point: Offset?, pressure: Float) {
    if (!size.width.isFinite() || !size.height.isFinite() || size.isEmpty()) return
    val c = Offset(size.width * .5f, size.height * .5f)
    val pointer = point?.minus(c) ?: Offset.Zero
    padding = 4f * density
    runtimeShaderEffect("liquidglass.button.clear", ClearButtonShader, "scene") {
        setFloatUniform("uCenter", c.x + padding, c.y + padding)
        setFloatUniform("uHalf", c.x, c.y)
        setFloatUniform("uUnit", min(size.width, size.height) / 120f)
        setFloatUniform("uCssPx", density)
        setFloatUniform("uPointer", pointer.x, pointer.y)
        setFloatUniform("uInteraction", pressure, if (dark) 1f else 0f)
        setFloatUniform("uPage", page.red, page.green, page.blue)
    }
}

private fun BackdropEffectScope.refractSurface(
    surface: GlassSurface, tint: Color, dark: Boolean, panel: Boolean, customBlur: Dp?,
    frostAmount: Float, rim: Float, page: Color, lighting: GlassLighting, point: Offset?, light: Float, tinted: Boolean,
) {
    val w = size.width
    val h = size.height
    // A newly attached backdrop may receive Size.Unspecified before its first layout.
    if (!w.isFinite() || !h.isFinite() || w < 1f || h < 1f || !density.isFinite() || density <= 0f) return
    val shorter = min(w, h) / density
    val face = glassFace(surface, shorter, dark, frostAmount = frostAmount)
    val liquid = surface == GlassSurface.Liquid
    val sigma = customBlur?.value?.coerceIn(0f, 64f) ?: if (liquid && panel) 3f else face.blur
    // Pre-blur the one local capture. All refraction taps then share this gaussian pass.
    if (sigma > 0f) blur(sigma * density * 1.73f)
    padding = maxOf(padding, min(if (panel) 60f else 16f, shorter * .5f) * density)
    val outline = shape.createOutline(size, layoutDirection, this)
    val radii = (outline as? Outline.Rounded)?.roundRect
    val c = Offset(w * .5f, h * .5f)
    val p = point?.minus(c) ?: Offset.Zero
    val glow = light * if (dark) .16f else .30f
    val glowSize = (.9f * shorter).coerceIn(36f, 180f) * density
    // Hybrid controls paint their rim in Compose. A second, optical rim would
    // sample outside the control's blur padding when a list scrolls under it.
    val aim = when {
        rim <= 0f -> -1f
        surface == GlassSurface.Hybrid || liquid || lighting != GlassLighting.Reference -> light
        else -> 0f
    }
    runtimeShaderEffect("liquidglass.surface", SurfaceShader, "scene") {
        setFloatUniform("uCenter", c.x + padding, c.y + padding)
        setFloatUniform("uHalf", c.x, c.y)
        setFloatUniform("uRoom", w + 2f * padding, h + 2f * padding)
        setFloatUniform("uCorners", radii?.topLeftCornerRadius?.x ?: 0f, radii?.topRightCornerRadius?.x ?: 0f,
            radii?.bottomRightCornerRadius?.x ?: 0f, radii?.bottomLeftCornerRadius?.x ?: 0f)
        setFloatUniform("uCssPx", density)
        setFloatUniform("uFace", face.lift, face.gain, face.curve, face.saturation)
        setFloatUniform("uFaceLight", face.shine * rim, face.sheen * rim)
        setFloatUniform("uFaceBend", face.bezel, face.pull, 0f, if (liquid) .03f * light else 0f)
        setFloatUniform("uProfile", if (panel) 1f else 0f, face.split,
            if (!liquid) 0f else if (panel) 2f else 1f, sigma)
        setFloatUniform("uFaceTint", tint.red, tint.green, tint.blue, tint.alpha)
        setFloatUniform("uTinted", if (tinted) 1f else 0f)
        setFloatUniform("uPage", page.red, page.green, page.blue)
        setFloatUniform("uRim", if (lighting == GlassLighting.Reference) 0f else rim)
        setFloatUniform("uEdgeLight", if (lighting == GlassLighting.EdgeLight) (if (dark) 1f else -1f) else 0f)
        setFloatUniform("uLightDir", p.x / c.x, p.y / c.y)
        setFloatUniform("uFaceAim", aim)
        setFloatUniform("uGlow", glow, glowSize)
        setFloatUniform("uPointer", p.x, p.y)
    }
}
