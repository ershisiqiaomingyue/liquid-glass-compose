package io.github.ershisiqiaomingyue.liquidglass.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.progressSemantics
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import io.github.ershisiqiaomingyue.liquidglass.core.GlassIconStyle
import io.github.ershisiqiaomingyue.liquidglass.core.GlassLoaderPeriodMillis
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSize
import io.github.ershisiqiaomingyue.liquidglass.core.GlassTheme
import io.github.ershisiqiaomingyue.liquidglass.core.LocalGlassMotionScale
import kotlin.math.roundToInt

/**
 * Built-in vectors use fixed theme inks. A caller's own vector keeps its native
 * colors unless [tint] is provided. Change a non-null [animationKey] to replay.
 * Leave it null for static images, including a static snapshot of the loader.
 */
@Composable
fun GlassIcon(
    icon: ImageVector,
    contentDescription: String? = null,
    modifier: Modifier = Modifier,
    size: GlassSize = GlassSize.Md,
    tint: Color = Color.Unspecified,
    style: GlassIconStyle = GlassTheme.iconStyle,
    animationKey: Any? = null,
) {
    GlassIconImage(icon, contentDescription, modifier.size(size.iconSize), style, animationKey,
        externalTint = tint)
}

/** Indeterminate task indicator. Remove it on completion or set running to false to stop its clock. */
@Composable
fun GlassLoader(
    modifier: Modifier = Modifier,
    running: Boolean = true,
    size: GlassSize = GlassSize.Md,
    icon: ImageVector = GlassTheme.icons.loader,
    style: GlassIconStyle = GlassTheme.iconStyle,
    contentDescription: String? = null,
) {
    val speed = LocalGlassMotionScale.current.coerceIn(0f, 4f)
    val rotation = if (running && speed > 0f) {
        rememberInfiniteTransition(label = "glassLoader").animateFloat(
            initialValue = 0f, targetValue = 360f,
            animationSpec = infiniteRepeatable(tween((GlassLoaderPeriodMillis / speed).roundToInt(), easing = LinearEasing)),
            label = "rotation",
        )
    } else null
    val semantics = if (running) Modifier.progressSemantics() else Modifier
    val spin = if (rotation == null) Modifier else Modifier.graphicsLayer { rotationZ = rotation.value }
    GlassIconImage(icon, contentDescription, modifier.size(size.iconSize).then(semantics).then(spin), style)
}

/** A caller-supplied slot replaces the icon without inheriting a color filter. */
@Composable
internal fun GlassIconSlot(
    icon: ImageVector?,
    size: GlassSize,
    content: (@Composable () -> Unit)?,
) {
    if (content != null) Box(contentAlignment = Alignment.Center) { content() }
    else if (icon != null) GlassIcon(icon, size = size)
}
