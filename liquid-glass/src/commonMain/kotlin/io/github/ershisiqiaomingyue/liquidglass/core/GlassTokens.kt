package io.github.ershisiqiaomingyue.liquidglass.core

import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 1:1 mirrored from bilalgursen/liquid-glass `glass-surface.tsx`.
 * Controls default to [Hybrid]; cards default to [Frosted].
 */
enum class GlassSurface {
    Hybrid,
    Liquid,
    Frosted,
    Clear,
}

/**
 * Clear bends and frosts what sits behind it; Tinted takes your own background colour.
 */
enum class GlassMaterial {
    Clear,
    Tinted,
}

/**
 * Row height scale from liquid-glass `layout.md`:
 * Sm = 32dp (Tabs = 36dp), Md = 40dp, Lg = 48dp (Select/Search/Input), Xl = 64dp.
 */
enum class GlassSize(
    val height: Dp,
    val horizontalPadding: Dp,
    val fontSize: TextUnit,
    val iconSize: Dp,
    val contentGap: Dp,
) {
    Sm(height = 32.dp, horizontalPadding = 14.dp, fontSize = 13.sp, iconSize = 14.dp, contentGap = 6.dp),
    Md(height = 40.dp, horizontalPadding = 20.dp, fontSize = 14.sp, iconSize = 16.dp, contentGap = 8.dp),
    Lg(height = 48.dp, horizontalPadding = 24.dp, fontSize = 15.sp, iconSize = 18.dp, contentGap = 8.dp),
    Xl(height = 64.dp, horizontalPadding = 32.dp, fontSize = 18.sp, iconSize = 20.dp, contentGap = 10.dp),
}

/**
 * Exact light / dark palettes from `controls/glass/tokens.ts` and `glass-surface.tsx`.
 */
@Immutable
data class GlassColors(
    val isDark: Boolean,
    val pageBg: Color,
    val surface: Color,
    val panelBg: Color,
    val panelBorder: Color,
    val track: Color,
    val accent: Color,
    val accentVibrant: Color,
    val accentOrange: Color,
    val accentDeep: Color,
    val danger: Color,
    val success: Color,
    val frostCenter: Color,
    val frostEdge: Color,
    val panelDarkTint: Color,
    val text: Color,
    val textMuted: Color,
    val textSubtle: Color,
    val well: Color,
    val hairline: Color,
    val gridLine: Color,
    val tabHighlight: Color,
    val highlightTop: Color,
    val highlightBottom: Color,
    val shadowColor: Color,
    val thumbFill: Color,
) {
    companion object {
        val Light = GlassColors(
            isDark = false,
            pageBg = Color(0xFFF2F2F5),
            surface = Color(0xFFDEDFE2),
            panelBg = Color(0xFFF5F5F7),
            panelBorder = Color(0x14000000),
            track = Color(0xFFC6C5C9),
            accent = Color(0xFF3291FF),
            accentVibrant = Color(0xFF007AFF),
            accentOrange = Color(0xFFFF6A00),
            accentDeep = Color(0xFF02458F),
            danger = Color(0xFFFF3B30),
            success = Color(0xFF34C759),
            frostCenter = Color(0xFFF9FAFC),
            frostEdge = Color(0xFFE2E4E9),
            panelDarkTint = Color(0xB3333333),
            text = Color(0xFF1D1D1F),
            textMuted = Color(0xFF6E6E75),
            textSubtle = Color(0xFF8E8E93),
            well = Color(0x0E000000),
            hairline = Color(0x1F000000),
            gridLine = Color(0x16000000),
            tabHighlight = Color(0x13000000),
            highlightTop = Color.White.copy(alpha = 0.85f),
            highlightBottom = Color.White.copy(alpha = 0.25f),
            shadowColor = Color.Black.copy(alpha = 0.12f),
            thumbFill = Color(0xFFFFFFFF),
        )

        val Dark = GlassColors(
            isDark = true,
            pageBg = Color(0xFF121315),
            surface = Color(0xFF17181C),
            panelBg = Color(0xFF141518),
            panelBorder = Color(0x18FFFFFF),
            track = Color(0xFF34353B),
            accent = Color(0xFF3291FF),
            accentVibrant = Color(0xFF0A84FF),
            accentOrange = Color(0xFFFF7A1A),
            accentDeep = Color(0xFF02458F),
            danger = Color(0xFFFF453A),
            success = Color(0xFF30D158),
            frostCenter = Color(0xFF2A2C31),
            frostEdge = Color(0xFF1C1D21),
            panelDarkTint = Color(0xB3333333),
            text = Color(0xFFF5F5F7),
            textMuted = Color(0xFF8D8D95),
            textSubtle = Color(0xFF6C6C74),
            well = Color(0x10FFFFFF),
            hairline = Color(0x28FFFFFF),
            gridLine = Color(0x14FFFFFF),
            tabHighlight = Color(0x5C000000),
            highlightTop = Color.White.copy(alpha = 0.42f),
            highlightBottom = Color.White.copy(alpha = 0.08f),
            shadowColor = Color.Black.copy(alpha = 0.42f),
            thumbFill = Color(0xFFFFFFFF),
        )
    }
}

/**
 * Optical constants mirrored from `glass-surface.tsx` (FROSTED / CLEAR / HYBRID).
 */
object GlassOpticsSpec {
    val frostedBlur: Dp = 10.dp
    val cardFrostedBlur: Dp = 14.dp
    val liquidBlur: Dp = 1.5.dp
    val cardRadius: Dp = 28.dp
    val minButtonGap: Dp = 8.dp
    val panelPadding: Dp = 16.dp
    val rowGap: Dp = 12.dp
    val panelGap: Dp = 12.dp

    const val frostedLightGamma = 1.4f
    const val frostedLightLift = 128f / 255f
    const val frostedLightGain = 0.55f
    const val frostedLightSat = 1.2f

    const val frostedDarkGamma = 0.8f
    const val frostedDarkLift = 30f / 255f
    const val frostedDarkGain = 0.62f
    const val frostedDarkSat = 1.3f

    const val clearSplit = 0.22f
}

/**
 * Springs ported from `controls/glass/physics.ts`:
 * omega^2 = stiffness, zeta = dampingRatio.
 */
object GlassSprings {
    /** PRESS: omega = 16, zeta = 0.6 */
    fun <T> press(): SpringSpec<T> = spring(dampingRatio = 0.6f, stiffness = 256f)

    /** HOVER_X / WobbleX: omega = 17, zeta = 0.42 */
    fun <T> wobbleX(): SpringSpec<T> = spring(dampingRatio = 0.42f, stiffness = 289f)

    /** HOVER_Y / WobbleY: omega = 12, zeta = 0.34 */
    fun <T> wobbleY(): SpringSpec<T> = spring(dampingRatio = 0.34f, stiffness = 144f)

    /** Travelling lens across Tabs / TabBar. */
    fun <T> lensTravel(): SpringSpec<T> = spring(dampingRatio = 0.68f, stiffness = 320f)
    fun <T> lensDrag(): SpringSpec<T> = spring(dampingRatio = 0.999f, stiffness = 1600f)

    /** Menu / Popover / Dialog elastic reveal. */
    fun <T> popup(): SpringSpec<T> = spring(dampingRatio = 0.82f, stiffness = 960f)

    /** Smooth gentle settle for slide-to-confirm track and droplets. */
    fun <T> droplet(): SpringSpec<T> = spring(dampingRatio = 0.72f, stiffness = 25f)
    fun <T> dropletIn(): SpringSpec<T> = spring(dampingRatio = 0.7f, stiffness = 169f)
}

@Immutable
data class GlassTypography(
    val display: TextStyle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 36.sp,
        lineHeight = 42.sp,
        letterSpacing = (-0.8).sp,
    ),
    val title: TextStyle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.3).sp,
    ),
    val cardTitle: TextStyle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        letterSpacing = (-0.2).sp,
    ),
    val body: TextStyle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    val label: TextStyle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 18.sp,
        letterSpacing = (-0.1).sp,
    ),
    val caption: TextStyle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
    val micro: TextStyle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
    ),
)

object GlassSpacing {
    val xs: Dp = 4.dp
    val sm: Dp = 8.dp
    val md: Dp = 12.dp
    val lg: Dp = 16.dp
    val xl: Dp = 24.dp
    val xxl: Dp = 32.dp
}
