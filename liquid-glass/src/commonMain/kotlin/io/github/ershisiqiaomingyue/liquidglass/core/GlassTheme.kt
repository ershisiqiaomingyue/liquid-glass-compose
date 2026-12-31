package io.github.ershisiqiaomingyue.liquidglass.core

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.isRenderEffectSupported
import com.kyant.backdrop.isRuntimeShaderSupported

/** Upper bound imposed by the platform. Reduced motion and reduced rendering are independent. */
enum class GlassRendering { Basic, Blur, Refraction }

internal fun glassRendering(hasEffects: Boolean, hasShaders: Boolean): GlassRendering = when {
    !hasEffects -> GlassRendering.Basic
    !hasShaders -> GlassRendering.Blur
    else -> GlassRendering.Refraction
}

private val platformRendering = glassRendering(isRenderEffectSupported(), isRuntimeShaderSupported())

/** Request lightweight controls for a screen or subtree, even on shader-capable devices. */
val LocalReducedGlass = staticCompositionLocalOf { false }

val LocalGlassColors = staticCompositionLocalOf { GlassColors.Light }
val LocalGlassTypography = staticCompositionLocalOf { GlassTypography() }
val LocalGlassSurface = compositionLocalOf { GlassSurface.Hybrid }
val LocalGlassBackdrop = compositionLocalOf<LayerBackdrop?> { null }
val LocalGlassLighting = compositionLocalOf { GlassLighting.Reference }
internal val LocalUniformGlass = staticCompositionLocalOf { false }
internal val LocalGlassPage = compositionLocalOf<Color?> { null }
internal val LocalGlassOrigin = compositionLocalOf<State<Offset>?> { null }

/**
 * Convenience accessor mirroring MaterialTheme ergonomics.
 */
object GlassTheme {
    val icons: GlassIconDefaults
        @Composable @ReadOnlyComposable get() = LocalGlassIconDefaults.current

    val iconStyle: GlassIconStyle
        @Composable @ReadOnlyComposable get() = LocalGlassIconStyle.current

    val rendering: GlassRendering
        @Composable @ReadOnlyComposable get() =
            if (LocalReducedGlass.current) GlassRendering.Basic else platformRendering

    val colors: GlassColors
        @Composable @ReadOnlyComposable get() = LocalGlassColors.current

    val typography: GlassTypography
        @Composable @ReadOnlyComposable get() = LocalGlassTypography.current

    val surface: GlassSurface
        @Composable @ReadOnlyComposable get() = LocalGlassSurface.current
}

/**
 * Root theme providing light/dark palette, typography and default glass surface.
 */
@Composable
fun LiquidGlassTheme(
    darkTheme: Boolean = false,
    defaultSurface: GlassSurface = GlassSurface.Hybrid,
    typography: GlassTypography = GlassTypography(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) GlassColors.Dark else GlassColors.Light
    CompositionLocalProvider(
        LocalGlassColors provides colors,
        LocalGlassTypography provides typography,
        LocalGlassSurface provides defaultSurface,
        content = content,
    )
}

/**
 * Mirrors `<GlassSurfaceProvider surface="liquid">` from liquid-glass.
 */
@Composable
fun GlassSurfaceProvider(
    surface: GlassSurface,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalGlassSurface provides surface, content = content)
}

/**
 * Captures [background] into a shared GPU [LayerBackdrop] and provides it via
 * [LocalGlassBackdrop] so every glass control inside [content] physically refracts
 * what sits behind it.
 */
@Composable
fun GlassBackdropHost(
    modifier: Modifier = Modifier,
    backgroundColor: Color = GlassTheme.colors.pageBg,
    background: @Composable BoxScope.() -> Unit,
    content: @Composable BoxScope.() -> Unit,
) = GlassBackdropHost(modifier, backgroundColor, reflection = {}, background, content)

/**
 * Uniform background. A blur or displacement of a solid colour is the same
 * colour, so controls can share the colour without recording a page-sized layer.
 * Use the overload with a background for photos, shapes or moving content.
 */
@Composable
fun GlassBackdropHost(
    modifier: Modifier = Modifier,
    backgroundColor: Color = GlassTheme.colors.pageBg,
    content: @Composable BoxScope.() -> Unit,
) {
    CompositionLocalProvider(
        LocalGlassPage provides backgroundColor,
        LocalGlassBackdrop provides null,
        LocalGlassOrigin provides null,
        LocalUniformGlass provides true,
    ) {
        Box(modifier.fillMaxSize().background(backgroundColor), content = content)
    }
}

/**
 * [reflection] is recorded in the shared optical layer only. The background displayed by
 * the host is unchanged. Use this for studio lights on a plain page, never for UI content.
 * Reading animated state inside the draw lambda avoids recomposing the control tree.
 */
@Composable
fun GlassBackdropHost(
    modifier: Modifier = Modifier,
    backgroundColor: Color = GlassTheme.colors.pageBg,
    reflection: DrawScope.() -> Unit,
    background: @Composable BoxScope.() -> Unit,
    content: @Composable BoxScope.() -> Unit,
) {
    if (GlassTheme.rendering == GlassRendering.Basic) {
        // No recording, readback, or CPU blur. Keep background and foreground in separate
        // boxes so alignment and draw order are identical to the sampled path.
        CompositionLocalProvider(
            LocalGlassPage provides backgroundColor,
            LocalGlassBackdrop provides null,
            LocalGlassOrigin provides null,
            LocalUniformGlass provides false,
        ) {
            Box(modifier.fillMaxSize().background(backgroundColor)) {
                Box(Modifier.fillMaxSize(), content = background)
                Box(Modifier.fillMaxSize(), content = content)
            }
        }
        return
    }
    val reflectionNow = rememberUpdatedState(reflection)
    val origin = remember { mutableStateOf(Offset.Zero) }
    val backdrop = rememberLayerBackdrop {
        drawContent()
        reflectionNow.value(this)
    }
    Box(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .onGloballyPositioned { origin.value = it.positionInWindow() }
                .layerBackdrop(backdrop)
                .background(backgroundColor),
            content = background,
        )
        CompositionLocalProvider(
            LocalUniformGlass provides false,
            LocalGlassBackdrop provides backdrop,
            LocalGlassPage provides backgroundColor,
            LocalGlassOrigin provides origin,
        ) {
            Box(modifier = Modifier.fillMaxSize(), content = content)
        }
    }
}
