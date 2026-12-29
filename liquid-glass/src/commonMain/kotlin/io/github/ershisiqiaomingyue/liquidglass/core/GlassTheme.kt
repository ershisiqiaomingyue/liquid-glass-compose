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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop

val LocalGlassColors = staticCompositionLocalOf { GlassColors.Light }
val LocalGlassTypography = staticCompositionLocalOf { GlassTypography() }
val LocalGlassSurface = compositionLocalOf { GlassSurface.Hybrid }
val LocalGlassBackdrop = compositionLocalOf<LayerBackdrop?> { null }

/**
 * Convenience accessor mirroring MaterialTheme ergonomics.
 */
object GlassTheme {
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
) {
    val backdrop = rememberLayerBackdrop {
        drawContent()
    }
    Box(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundColor)
                .layerBackdrop(backdrop),
            content = background,
        )
        CompositionLocalProvider(LocalGlassBackdrop provides backdrop) {
            Box(modifier = Modifier.fillMaxSize(), content = content)
        }
    }
}
