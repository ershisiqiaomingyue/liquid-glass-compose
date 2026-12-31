package io.github.ershisiqiaomingyue.liquidglass.core

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.colorControls
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.highlight.HighlightStyle
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow
import kotlin.math.abs

/**
 * Core GPU-refracting Liquid Glass modifier powered by `io.github.kyant0:backdrop`.
 * Uses uniform 360° `HighlightStyle.Plain` rim highlights (avoiding the asymmetric dark
 * lower-left corner produced by directional/ambient shaders on light backgrounds) and
 * lush creamy Gaussian frosting for `GlassSurface.Frosted`.
 */
@Composable
fun Modifier.liquidGlass(
    shape: Shape,
    surface: GlassSurface = GlassTheme.surface,
    material: GlassMaterial = GlassMaterial.Clear,
    tintColor: Color? = null,
    frostAmount: Float = 0.5f,
    isFloating: Boolean = false,
    isPressed: Boolean = false,
    isHovered: Boolean = false,
    backdrop: LayerBackdrop? = LocalGlassBackdrop.current,
    customBlur: Dp? = null,
    borderAlphaMultiplier: Float = 1f,
): Modifier {
    val colors = GlassTheme.colors
    val isDark = colors.isDark
    if (backdrop == null && LocalUniformGlass.current && surface == GlassSurface.Hybrid && shape !is PanelShape) {
        return uniformGlass(shape, material, tintColor, isFloating, isPressed, isHovered, borderAlphaMultiplier)
    }
    val rendering = GlassTheme.rendering
    if (rendering == GlassRendering.Refraction && backdrop != null) {
        return glassRenderer(
            shape, surface, material, tintColor, frostAmount, isFloating, isPressed,
            isHovered, backdrop, customBlur, borderAlphaMultiplier.coerceAtLeast(0f),
        )
    }
    val density = LocalDensity.current

    val hoverAmount by animateFloatAsState(
        targetValue = if (isHovered && !isPressed) 1f else 0f,
        animationSpec = GlassSprings.press(),
        label = "glassHoverAmount",
    )

    if (backdrop == null || rendering == GlassRendering.Basic) {
        return this.liquidGlassFallback(
            shape = shape,
            colors = colors,
            surface = surface,
            material = material,
            tintColor = tintColor,
            isFloating = isFloating,
            isPressed = isPressed,
            hoverAmount = hoverAmount,
            borderAlphaMultiplier = borderAlphaMultiplier,
        )
    }

    val clampedFrost = frostAmount.coerceIn(0f, 1f)
    val delta = clampedFrost - 0.5f

    val blurDp = customBlur ?: when (surface) {
        GlassSurface.Hybrid -> if (isFloating) 14.dp else 12.dp
        GlassSurface.Liquid -> GlassOpticsSpec.liquidBlur
        // Creamy soft frost matching the reference weather card (10dp..36dp, default ~24dp)
        GlassSurface.Frosted -> (24f + 26f * delta).coerceIn(10f, 38f).dp
        GlassSurface.Clear -> 0.dp
    }

    val refractionHeightDp = when (surface) {
        GlassSurface.Hybrid -> if (isPressed) 12.dp else 7.dp + 1.5.dp * hoverAmount
        GlassSurface.Liquid -> if (isPressed) 18.dp else 14.dp + 2.dp * hoverAmount
        GlassSurface.Frosted -> 10.dp + 1.5.dp * hoverAmount
        GlassSurface.Clear -> 16.dp + 2.dp * hoverAmount
    }

    val refractionAmountDp = when (surface) {
        GlassSurface.Hybrid -> if (isPressed) 22.dp else 12.dp + 3.dp * hoverAmount
        GlassSurface.Liquid -> if (isPressed) 36.dp else 26.dp + 5.dp * hoverAmount
        GlassSurface.Frosted -> 16.dp + 2.dp * hoverAmount
        GlassSurface.Clear -> 30.dp + 4.dp * hoverAmount
    }

    val chromatic = surface == GlassSurface.Liquid || surface == GlassSurface.Clear || isPressed
    val depthEffect = surface == GlassSurface.Liquid || surface == GlassSurface.Clear

    val saturation = when {
        material == GlassMaterial.Tinted -> 1.15f + 0.08f * hoverAmount
        surface == GlassSurface.Clear -> 1.12f
        surface == GlassSurface.Liquid -> 1.32f + 0.06f * hoverAmount
        surface == GlassSurface.Frosted -> if (isDark) 1.28f else 1.25f
        isDark -> GlassOpticsSpec.frostedDarkSat * (1f - 0.25f * delta)
        else -> GlassOpticsSpec.frostedLightSat * (1f - 0.25f * delta)
    }

    val brightness = when {
        material == GlassMaterial.Tinted -> 0f
        surface == GlassSurface.Clear -> 0f
        surface == GlassSurface.Frosted -> if (isDark) 0.02f else 0.05f
        isDark -> (if (surface == GlassSurface.Hybrid) -0.02f else 0f) + 0.03f * hoverAmount
        else -> 0.04f + 0.02f * hoverAmount
    }

    val overlayColor = when {
        material == GlassMaterial.Tinted && tintColor != null ->
            tintColor.copy(alpha = (tintColor.alpha * 0.86f).coerceIn(0.68f, 0.90f))
        tintColor != null -> tintColor
        surface == GlassSurface.Clear -> if (isDark) Color.White.copy(alpha = 0.04f) else Color.White.copy(alpha = 0.08f)
        surface == GlassSurface.Liquid -> if (isDark) Color(0xFF1A1B20).copy(alpha = 0.22f) else Color.White.copy(alpha = 0.34f)
        surface == GlassSurface.Frosted -> {
            // Luminous creamy frost letting blurred colour glow softly through
            val alpha = (if (isDark) 0.50f else 0.54f) + 0.36f * delta
            if (isDark) Color(0xFF1F2126).copy(alpha = alpha.coerceIn(0.24f, 0.90f))
            else Color.White.copy(alpha = alpha.coerceIn(0.24f, 0.90f))
        }
        else -> { // Hybrid
            if (isDark) Color(0xFF282A30).copy(alpha = 0.56f)
            else Color(0xFFFDFDFE).copy(alpha = 0.68f)
        }
    }

    val hoverTintOverlay = when {
        hoverAmount <= 0.01f && !isPressed -> Color.Transparent
        material == GlassMaterial.Tinted -> {
            if (isPressed) Color.Black.copy(alpha = 0.08f)
            else Color.White.copy(alpha = 0.16f * hoverAmount)
        }
        isDark -> Color.White.copy(alpha = if (isPressed) 0.15f else 0.11f * hoverAmount)
        else -> Color(0xFFEBF4FF).copy(alpha = if (isPressed) 0.48f else 0.38f * hoverAmount)
    }

    val shadowRadius = when {
        isFloating -> (if (isDark) 26.dp else 22.dp) + 3.dp * hoverAmount
        isPressed -> 14.dp
        surface == GlassSurface.Frosted -> 18.dp + 3.dp * hoverAmount
        else -> 9.dp + 4.dp * hoverAmount
    }
    val shadowY = (if (isFloating) 8.dp else if (surface == GlassSurface.Frosted) 6.dp else 3.dp) + 1.5.dp * hoverAmount
    val shadowAlpha = when {
        material == GlassMaterial.Tinted -> (if (isDark) 0.34f else 0.20f) + 0.08f * hoverAmount
        isFloating -> (if (isDark) 0.36f else 0.12f) + 0.04f * hoverAmount
        surface == GlassSurface.Frosted -> (if (isDark) 0.26f else 0.07f) + 0.03f * hoverAmount
        else -> (if (isDark) 0.22f else 0.055f) + 0.04f * hoverAmount
    }

    // Uniform 360° crystalline rim highlight — eliminates any dark/broken lower-left corner
    val highlightAlpha = (when {
        material == GlassMaterial.Tinted -> 0.48f + 0.22f * hoverAmount
        surface == GlassSurface.Frosted -> if (isDark) 0.28f else 0.62f
        surface == GlassSurface.Liquid -> if (isDark) 0.42f else 0.85f
        else -> (if (isDark) 0.30f else 0.78f) + 0.12f * hoverAmount
    } * borderAlphaMultiplier).coerceAtMost(1f)

    val highlightStyle = HighlightStyle.Plain(
        color = Color.White.copy(alpha = if (isDark) 0.34f else 0.82f),
        blendMode = BlendMode.Plus,
    )

    val hairlineColor = when {
        material == GlassMaterial.Tinted -> Color.White.copy(alpha = (0.18f + 0.16f * hoverAmount) * borderAlphaMultiplier)
        surface == GlassSurface.Frosted -> if (isDark) {
            Color.White.copy(alpha = (0.10f + 0.12f * hoverAmount) * borderAlphaMultiplier)
        } else {
            Color.Black.copy(alpha = (0.03f + 0.035f * hoverAmount) * borderAlphaMultiplier)
        }
        isDark -> Color.White.copy(alpha = (0.12f + 0.14f * hoverAmount) * borderAlphaMultiplier)
        else -> Color.Black.copy(alpha = (0.05f + 0.05f * hoverAmount) * borderAlphaMultiplier)
    }

    val innerShadow = if (material == GlassMaterial.Tinted) {
        InnerShadow(
            radius = 8.dp,
            offset = DpOffset(0.dp, 2.dp),
            color = Color.White.copy(alpha = 0.20f + 0.10f * hoverAmount),
            alpha = 0.85f,
        )
    } else if (surface == GlassSurface.Liquid || surface == GlassSurface.Clear) {
        InnerShadow(
            radius = 6.dp,
            offset = DpOffset(0.dp, 1.dp),
            color = Color.White.copy(alpha = if (isDark) 0.14f + 0.08f * hoverAmount else 0.36f + 0.14f * hoverAmount),
            alpha = 1f,
        )
    } else {
        null
    }

    val blurPx = with(density) { blurDp.toPx() }
    val refractHPx = with(density) { refractionHeightDp.toPx() }
    val refractAPx = with(density) { refractionAmountDp.toPx() }

    return this
        .drawBackdrop(
            backdrop = backdrop,
            shape = { shape },
            effects = {
                if (blurPx > 0f) {
                    blur(blurPx)
                }
                colorControls(brightness = brightness, contrast = 1f, saturation = saturation)
                lens(
                    refractionHeight = refractHPx,
                    refractionAmount = refractAPx,
                    depthEffect = depthEffect,
                    chromaticAberration = chromatic,
                )
            },
            highlight = {
                Highlight(
                    width = 0.75.dp,
                    blurRadius = 0.5.dp,
                    alpha = highlightAlpha,
                    style = highlightStyle,
                )
            },
            shadow = {
                Shadow(
                    radius = shadowRadius,
                    offset = DpOffset(0.dp, shadowY),
                    color = tintColor?.copy(alpha = shadowAlpha * 1.4f) ?: Color.Black.copy(alpha = shadowAlpha),
                )
            },
            innerShadow = innerShadow?.let { { it } },
            onDrawSurface = {
                drawRect(overlayColor)
                if (hoverTintOverlay.alpha > 0.005f) {
                    drawRect(hoverTintOverlay)
                }
                if (material == GlassMaterial.Tinted) {
                    // Luminous iOS 26 liquid-glass pill gloss: crisp top specular + soft bottom rim light
                    drawRect(
                        brush = Brush.verticalGradient(
                            0.0f to Color.White.copy(alpha = 0.34f + 0.08f * hoverAmount),
                            0.46f to Color.White.copy(alpha = 0.04f),
                            0.80f to Color.Transparent,
                            1.0f to Color.White.copy(alpha = 0.10f),
                        ),
                    )
                } else {
                    // Clean top specular sheen without any dark bottom band
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = if (isDark) 0.08f + 0.05f * hoverAmount else 0.22f + 0.12f * hoverAmount),
                                Color.Transparent,
                            ),
                            startY = 0f,
                            endY = size.height * 0.6f,
                        ),
                    )
                }
            },
        )
        .border(width = 0.75.dp, color = hairlineColor, shape = shape)
}

/**
 * Fallback frosted + specular border styling when rendered outside a [GlassBackdropHost].
 */
private fun Modifier.liquidGlassFallback(
    shape: Shape,
    colors: GlassColors,
    surface: GlassSurface,
    material: GlassMaterial,
    tintColor: Color?,
    isFloating: Boolean,
    isPressed: Boolean,
    hoverAmount: Float,
    borderAlphaMultiplier: Float,
): Modifier {
    val bg = when {
        material == GlassMaterial.Tinted && tintColor != null -> tintColor
        tintColor != null -> tintColor
        colors.isDark -> Color(0xFF23252A).copy(alpha = if (surface == GlassSurface.Clear) 0.35f else 0.84f)
        else -> Color.White.copy(alpha = if (surface == GlassSurface.Clear) 0.52f else 0.88f)
    }
    val hoverTint = when {
        hoverAmount <= 0.01f && !isPressed -> Color.Transparent
        material == GlassMaterial.Tinted -> if (isPressed) Color.Black.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.16f * hoverAmount)
        colors.isDark -> Color.White.copy(alpha = 0.11f * hoverAmount)
        else -> Color(0xFFEBF4FF).copy(alpha = 0.38f * hoverAmount)
    }
    val elev = (if (isFloating) 16.dp else if (isPressed) 6.dp else 4.dp) + 3.dp * hoverAmount
    val borderColor = if (colors.isDark) {
        Color.White.copy(alpha = (0.14f + 0.14f * hoverAmount) * borderAlphaMultiplier)
    } else {
        Color.Black.copy(alpha = (0.055f + 0.045f * hoverAmount) * borderAlphaMultiplier)
    }
    return this
        .shadow(
            elevation = elev,
            shape = shape,
            ambientColor = colors.shadowColor,
            spotColor = colors.shadowColor,
        )
        .clip(shape)
        .background(bg, shape)
        .background(hoverTint, shape)
        .border(width = 0.75.dp, color = borderColor, shape = shape)
}

/**
 * Subtle architectural grid background matching the official Liquid Glass documentation shots.
 */
fun Modifier.glassGridBackground(
    cellSize: Dp = 28.dp,
    lineColor: Color? = null,
): Modifier = composed {
    val stroke = lineColor ?: GlassTheme.colors.gridLine
    drawBehind {
        val step = cellSize.toPx()
        if (step <= 0f) return@drawBehind
        var x = 0f
        while (x <= size.width) {
            drawLine(stroke, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
            x += step
        }
        var y = 0f
        while (y <= size.height) {
            drawLine(stroke, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
            y += step
        }
    }
}

/**
 * Anisotropic jelly wobble on hover & press + optional gel pull along pointer drag.
 * Uses the exact WobbleX (omega=17, zeta=0.42) and WobbleY (omega=12, zeta=0.34) springs.
 */
fun Modifier.glassPressPhysics(
    isPressed: Boolean,
    isHovered: Boolean = false,
    enabled: Boolean = true,
    pullEnabled: Boolean = false,
    hoverScaleX: Float = 1.026f,
    hoverScaleY: Float = 1.020f,
    pressScaleX: Float = 1.045f,
    pressScaleY: Float = 1.032f,
    maxPullPx: Float = 18f,
): Modifier = composed {
    var dragX by remember { mutableFloatStateOf(0f) }
    var dragY by remember { mutableFloatStateOf(0f) }

    val targetX = when {
        !enabled -> 1f
        isPressed -> pressScaleX
        isHovered -> hoverScaleX
        else -> 1f
    }
    val targetY = when {
        !enabled -> 1f
        isPressed -> pressScaleY
        isHovered -> hoverScaleY
        else -> 1f
    }

    val scaleX by animateFloatAsState(
        targetValue = targetX,
        animationSpec = GlassSprings.wobbleX(),
        label = "glassScaleX",
    )
    val scaleY by animateFloatAsState(
        targetValue = targetY,
        animationSpec = GlassSprings.wobbleY(),
        label = "glassScaleY",
    )
    val animTx by animateFloatAsState(
        targetValue = dragX,
        animationSpec = GlassSprings.wobbleX(),
        label = "glassTx",
    )
    val animTy by animateFloatAsState(
        targetValue = dragY,
        animationSpec = GlassSprings.wobbleY(),
        label = "glassTy",
    )

    val pullStretchX = 1f + (abs(animTx) / (maxPullPx * 10f)).coerceAtMost(0.06f)
    val pullStretchY = 1f + (abs(animTy) / (maxPullPx * 10f)).coerceAtMost(0.06f)

    val dragMod = if (pullEnabled && enabled) {
        Modifier.pointerInput(Unit) {
            detectDragGestures(
                onDragEnd = {
                    dragX = 0f
                    dragY = 0f
                },
                onDragCancel = {
                    dragX = 0f
                    dragY = 0f
                },
                onDrag = { _, dragAmount ->
                    dragX = (dragX + dragAmount.x * 0.25f).coerceIn(-maxPullPx, maxPullPx)
                    dragY = (dragY + dragAmount.y * 0.25f).coerceIn(-maxPullPx, maxPullPx)
                },
            )
        }
    } else {
        Modifier
    }

    this
        .then(dragMod)
        .graphicsLayer {
            this.scaleX = scaleX * pullStretchX
            this.scaleY = scaleY * pullStretchY
            translationX = animTx
            translationY = animTy
        }
}
