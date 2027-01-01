package io.github.ershisiqiaomingyue.liquidglass.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.ershisiqiaomingyue.liquidglass.core.GlassTheme

/** Neutral editing colors shared by [GlassInput] and [GlassSearch]. */
@Immutable
data class GlassFieldStyle(
    val cursor: Color,
    val placeholder: Color,
    val focusFill: Color,
    val focusBorder: Color,
    val borderWidth: Dp = Dp.Hairline,
) {
    companion object {
        val Light = GlassFieldStyle(Color(0xff1d1d1f), Color(0xff898990), Color(0x45e4e5ed), Color(0x1c34343a))
        val Dark = GlassFieldStyle(Color(0xfff5f5f7), Color(0xffa4a4aa), Color(0x0cffffff), Color(0x32ffffff))
    }
}

/** Override per subtree, or leave null to follow the light/dark glass palette. */
val LocalGlassFieldStyle = staticCompositionLocalOf<GlassFieldStyle?> { null }

@Composable
fun glassFieldStyle(): GlassFieldStyle =
    LocalGlassFieldStyle.current ?: if (GlassTheme.colors.isDark) GlassFieldStyle.Dark else GlassFieldStyle.Light

/** Apply after the glass material for custom editors that use the same focus treatment. */
@Composable
fun Modifier.glassFieldFocus(
    focused: Boolean,
    error: Boolean = false,
    shape: Shape = CircleShape,
    style: GlassFieldStyle = glassFieldStyle(),
): Modifier {
    val edge by animateColorAsState(
        when {
            error -> GlassTheme.colors.danger.copy(alpha = 0.78f)
            focused -> style.focusBorder
            else -> Color.Transparent
        }, tween(130), label = "fieldEdge",
    )
    val fill by animateColorAsState(
        if (focused && !error) style.focusFill else Color.Transparent, tween(130), label = "fieldFocus",
    )
    return background(fill, shape).border(if (error) 1.35.dp else style.borderWidth, edge, shape)
}
