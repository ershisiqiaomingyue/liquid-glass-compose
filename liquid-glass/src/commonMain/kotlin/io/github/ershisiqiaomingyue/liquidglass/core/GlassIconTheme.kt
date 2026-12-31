package io.github.ershisiqiaomingyue.liquidglass.core

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.graphics.vector.VectorPath
import androidx.compose.ui.unit.dp

enum class GlassIconStyle { Round, Duo }

internal enum class GlassIconMotion { Lift, Glide, Left, Dip, Turn, Tilt, Rotate, Wave, Spin }

const val GlassIconMotionMillis = 500
internal const val GlassLoaderPeriodMillis = 950

/**
 * Semantic defaults for built-in controls. A component's explicit icon or custom
 * content always wins. Only these few shared defaults are read on first use.
 */
@Immutable
data class GlassIconDefaults(
    val search: ImageVector = GlassIcons.Search,
    val clear: ImageVector = GlassIcons.Close,
    val close: ImageVector = GlassIcons.Close,
    val expand: ImageVector = GlassIcons.ChevronDown,
    val check: ImageVector = GlassIcons.Check,
    val pending: ImageVector = GlassIcons.Clock,
    val stop: ImageVector = GlassIcons.StopSquare,
    val action: ImageVector = GlassIcons.ArrowRight,
    val loader: ImageVector = GlassIcons.Loader,
    val info: ImageVector = GlassIcons.InfoMark,
    val warning: ImageVector = GlassIcons.Exclamation,
    val error: ImageVector = GlassIcons.Close,
    val danger: ImageVector = GlassIcons.Exclamation,
    val confirm: ImageVector = GlassIcons.QuestionMark,
)

internal val LocalGlassIconDefaults = staticCompositionLocalOf { GlassIconDefaults() }
internal val LocalGlassIconStyle = staticCompositionLocalOf { GlassIconStyle.Round }
internal val LocalAnimateGlassIcons = staticCompositionLocalOf { true }

/** Override the icon family or the default artwork for just this subtree. */
@Composable
fun GlassIconTheme(
    style: GlassIconStyle = GlassTheme.iconStyle,
    defaults: GlassIconDefaults = GlassTheme.icons,
    animateClicks: Boolean = LocalAnimateGlassIcons.current,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalGlassIconStyle provides style,
        LocalGlassIconDefaults provides defaults,
        LocalAnimateGlassIcons provides animateClicks,
        content = content,
    )
}

@Immutable
internal data class IconInks(val outline: Color, val detail: Color)

// Keep these in sync with the approved swatches in docs/icons.html.
// The lower layer of a solid button needs contrast against its own background.
private val lightInks = IconInks(Color(0xff272933), Color(0xff166ac6))
private val darkInks = IconInks(Color(0xffebedf3), Color(0xff76b8ff))
private val solidInks = IconInks(Color.White, Color(0xffe4f3ff))

internal fun iconInks(dark: Boolean, onSolid: Boolean): IconInks = when {
    onSolid -> solidInks
    dark -> darkInks
    else -> lightInks
}

// The prefix belongs to the layer, never the user-facing vector name.
// An unrelated vector also named "Home" must retain its original paints.
internal const val GlassLayer = "glass-icon/"
internal val ImageVector.isGlassGlyph: Boolean
    get() = (root.firstOrNull() as? VectorPath)?.name?.startsWith(GlassLayer) == true

/**
 * The original ImageVector remains usable in plain Compose Image. It contains
 * the round outline and the roles the duo painter needs, sharing all path data.
 * Only the requested glyph is parsed; the XML/HTML catalog is never loaded.
 */
internal fun glassVector(
    name: String,
    body: String = "",
    detail: String = "",
    stem: String = "",
    accent: String = "",
    kind: String = "",
    outline: String = "",
): ImageVector {
    val builder = ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f)
    val brush = SolidColor(Color.Black)
    fun layer(role: String, data: String, width: Float = 1.66f, alpha: Float = 1f, fill: Boolean = false) {
        if (data.isEmpty()) return
        builder.addPath(
            pathData = PathParser().parsePathString(data).toNodes(),
            name = GlassLayer + role,
            stroke = brush,
            strokeAlpha = alpha,
            strokeLineWidth = width,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            fill = if (fill) brush else null,
            fillAlpha = alpha,
        )
    }
    if (kind == "loader") {
        layer("track", body, 2.15f, .17f)
        layer("arc", detail, 2.15f)
    } else if (name == "MoreHorizontal" || name == "MoreVertical") {
        // Independent paths let the three dots move in sequence.
        body.split('M').filter { it.isNotBlank() }.forEach { layer("dot", "M$it", .68f, fill = true) }
    } else {
        val alpha = if (outline.isEmpty()) 1f else 0f
        layer("outline", outline)
        val wire = when {
            kind == "tray" || kind == "bell" || kind == "ring" -> "accentStem"
            body.isEmpty() -> "line"
            else -> "stem"
        }
        layer(wire, stem, alpha = alpha)
        if (kind == "dot") layer("dot", body, .65f, alpha, fill = true)
        else layer(when (kind) {
            "ring" -> "ring"
            "strong" -> "strong"
            else -> "body"
        }, body, alpha = alpha)
        layer("detail", detail, alpha = alpha)
        layer(if (body.isEmpty()) "accentLine" else "detail", accent, alpha = 0f)
    }
    return builder.build()
}
