package io.github.ershisiqiaomingyue.liquidglass.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.remember
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import io.github.ershisiqiaomingyue.liquidglass.core.GlassColors
import io.github.ershisiqiaomingyue.liquidglass.core.GlassIcons
import io.github.ershisiqiaomingyue.liquidglass.core.LiquidGlassTheme
import org.jetbrains.skia.Bitmap
import org.junit.Assert.*
import org.junit.Test

@Suppress("DEPRECATION")
class GlassMenuInteractionTest {
    @Test fun navigationBasedFeedbackStaysBelowTheLensAndIgnoresCustomAccents() {
        for (palette in listOf(GlassColors.Light, GlassColors.Dark)) {
            val highlight = palette.tabHighlight
            val pink = palette.copy(accent = Color.Magenta, accentVibrant = Color.Magenta)
            val idle = pink.menuFill(true, false, false, false, false, highlight = highlight)
            val hot = pink.menuFill(true, false, true, false, false, highlight = highlight)
            val down = pink.menuFill(true, true, false, false, false, highlight = highlight)
            assertEquals(Color.Transparent, idle)
            assertTrue(hot.alpha > 0f && hot.alpha < down.alpha && down.alpha < highlight.alpha)
            assertEquals(hot, palette.menuFill(true, false, true, false, false, highlight = highlight))
            assertEquals(down.red, down.blue, .001f)
            assertNotEquals(down, pink.menuFill(true, true, false, false, true, highlight = highlight))
        }
    }

    @Test fun tagsKeepReadableInkWithLightDarkAndCustomAccents() {
        for (scheme in listOf(GlassColors.Light, GlassColors.Dark)) {
            for (accent in listOf(Color.White, Color.Yellow, Color.Black, scheme.accentVibrant)) {
                val palette = scheme.copy(accentVibrant = accent)
                for (tone in GlassTagTone.entries) {
                    val paint = palette.tagPaint(tone)
                    val ink = paint.ink.luminance() + .05f
                    val bg = paint.fill.compositeOver(palette.panelBg).luminance() + .05f
                    assertTrue("$tone, $accent", maxOf(bg, ink) / minOf(bg, ink) >= 4.5f)
                }
            }
        }
    }

    @Test fun tagFitsItsTextAndReservesSpaceForItsSlotsAtLargeFontScale() {
        var small = IntSize.Zero
        var wide = IntSize.Zero
        var end = IntSize.Zero
        var slotCalls = 0
        val scene = ImageComposeScene(200, 180, Density(1f, 1.8f)) {
            Column {
                GlassTag("使用中", Modifier.onSizeChanged { small = it }, GlassTagTone.Success, showDot = true)
                GlassTag("An unusually long status that will need ellipsis",
                    Modifier.widthIn(max = 144.dp).onSizeChanged { wide = it },
                    leadingIcon = GlassIcons.Plus, showDot = true,
                    leadingContent = { slotCalls++; Spacer(Modifier.size(12.dp)) },
                    trailingContent = { Spacer(Modifier.size(14.dp).onSizeChanged { end = it }) })
            }
        }
        try {
            scene.render(0L).close()
            assertTrue(small.width in 32..130)
            assertTrue(small.height > 22)
            assertEquals(144, wide.width)
            assertEquals(14, end.width)
            assertTrue(slotCalls > 0)
        } finally { scene.close() }
    }

    @Test fun touchBeatsHoverAndSelectionAndDisabledNeverLightsUp() {
        for (scheme in listOf(GlassColors.Light, GlassColors.Dark)) {
            val weak = scheme.menuFill(true, false, false, true, false)
            val hover = scheme.menuFill(true, false, true, true, false)
            val pressed = scheme.menuFill(true, true, true, true, false)
            assertTrue(weak.alpha > 0 && weak.alpha < hover.alpha && hover.alpha < pressed.alpha)
            assertEquals(Color.Transparent, scheme.menuFill(false, true, true, true, true))
            assertEquals(scheme.danger.copy(alpha = pressed.alpha), scheme.menuFill(true, true, true, false, true))
        }
    }

    @Test fun pressIsVisibleBeforeTapTimeoutAndScrollCancelsTheClick() {
        val sceneWidth = 160
        var clicks = 0
        val scene = ImageComposeScene(sceneWidth, 120, Density(1f)) {
            LiquidGlassTheme(darkTheme = false) {
                Column(Modifier.fillMaxSize().background(Color.White).verticalScroll(rememberScrollState())) {
                    val source = remember { MutableInteractionSource() }
                    Box(Modifier.fillMaxWidth().height(96.dp).glassMenuFeedback(source)
                        .clickable(source, indication = null) { clicks++ })
                    Spacer(Modifier.height(300.dp))
                }
            }
        }
        fun color(at: Long) = scene.render(at * 1_000_000L).use { frame ->
            Bitmap.makeFromImage(frame).use { it.getColor(40, 20) }
        }
        fun pointer(type: PointerEventType, y: Float, ms: Long) =
            scene.sendPointerEvent(type, Offset(50f, y), timeMillis = ms, type = PointerType.Touch)
        try {
            val idle = color(0)
            pointer(PointerEventType.Press, 72f, 2)
            color(8)
            val pressed = color(24)
            assertNotEquals(idle, pressed)
            assertTrue(Color(pressed).blue > Color(pressed).red)
            pointer(PointerEventType.Move, 39f, 30)
            pointer(PointerEventType.Move, 24f, 44)
            pointer(PointerEventType.Release, 24f, 54)
            color(70)
            assertEquals(Color.White.toArgb(), color(210))
            assertEquals(0, clicks)
        } finally { scene.close() }
    }

    @Test fun pressedRowReleasesOnceAndACancelledRowReturnsToItsOwnSelection() {
        for (dark in listOf(false, true)) {
            var clicks = 0
            val background = if (dark) Color(0xff232428) else Color.White
            val scene = ImageComposeScene(220, 160, Density(1f)) {
                LiquidGlassTheme(darkTheme = dark) {
                    Column(Modifier.fillMaxSize().background(background)) {
                        repeat(3) { index ->
                            val source = remember { MutableInteractionSource() }
                            Box(Modifier.fillMaxWidth().height(48.dp)
                                .glassMenuFeedback(source, enabled = index != 2,
                                    selected = index == 0, destructive = index == 1)
                                .clickable(source, indication = null, enabled = index != 2) { clicks++ })
                        }
                    }
                }
            }
            fun color(at: Long, y: Int) = scene.render((at + 200L) * 1_000_000L).use { frame ->
                Bitmap.makeFromImage(frame).use { Color(it.getColor(40, y)) }
            }
            fun event(type: PointerEventType, y: Int, ms: Long) =
                scene.sendPointerEvent(type, Offset(40f, y.toFloat()), timeMillis = ms + 200L, type = PointerType.Touch)
            try {
                // Desktop assigns keyboard focus to the first action after layout.
                for (ms in -200L..-1L step 16) color(ms, 24)
                val selected = color(0, 24)
                assertNotEquals(background, selected)
                event(PointerEventType.Press, 24, 1)
                color(8, 24)
                assertNotEquals(selected, color(24, 24))
                event(PointerEventType.Move, 90, 25)
                event(PointerEventType.Release, 90, 36)
                for (ms in 44L..180L step 16) color(ms, 24)
                assertEquals(selected, color(200, 24))
                assertEquals(0, clicks)
                event(PointerEventType.Press, 72, 210)
                color(220, 72)
                val danger = color(235, 72)
                assertTrue(danger.red > danger.blue)
                event(PointerEventType.Release, 72, 242)
                assertEquals(1, clicks)
                event(PointerEventType.Press, 120, 250)
                assertEquals(background, color(275, 120))
                event(PointerEventType.Release, 120, 285)
                assertEquals(1, clicks)
            } finally { scene.close() }
        }
    }

    @Test fun unframedIconLeavesThePageUntouchedAndKeepsTheFullTarget() {
        val page = Color(0xffe2e3e7)
        var clicks = 0
        val scene = ImageComposeScene(120, 64, Density(1f)) {
            Box(Modifier.fillMaxSize().background(page)) {
                GlassIconButton(onClick = { clicks++ }, framed = false,
                    size = io.github.ershisiqiaomingyue.liquidglass.core.GlassSize.Lg,
                    iconContent = { Box(Modifier.size(12.dp).background(Color.Black)) })
            }
        }
        try {
            scene.render(0L).use { frame ->
                Bitmap.makeFromImage(frame).use { bitmap ->
                    for (x in listOf(2, 5, 12, 38, 45)) assertEquals(page.toArgb(), bitmap.getColor(x, 24))
                    assertEquals(Color.Black.toArgb(), bitmap.getColor(24, 24))
                }
            }
            for (type in listOf(PointerEventType.Press, PointerEventType.Release)) {
                scene.sendPointerEvent(type, Offset(43f, 24f), type = PointerType.Touch)
            }
            assertEquals(1, clicks)
        } finally { scene.close() }
    }

    @Test fun feedbackShapeDoesNotShrinkTheTouchArea() {
        var clicks = 0
        val scene = ImageComposeScene(120, 54, Density(1f)) {
            LiquidGlassTheme(darkTheme = false) {
                val source = remember { MutableInteractionSource() }
                Box(Modifier.fillMaxSize().background(Color.White)
                    .glassMenuFeedback(source, shape = RoundedCornerShape(16.dp))
                    .clickable(source, null) { clicks++ })
            }
        }
        try {
            scene.render(0L).close()
            scene.sendPointerEvent(PointerEventType.Press, Offset(2f, 2f), type = PointerType.Touch)
            scene.render(8_000_000L).close()
            scene.render(24_000_000L).use { frame ->
                Bitmap.makeFromImage(frame).use {
                    assertEquals(Color.White.toArgb(), it.getColor(2, 2))
                    assertNotEquals(Color.White.toArgb(), it.getColor(50, 25))
                }
            }
            scene.sendPointerEvent(PointerEventType.Release, Offset(2f, 2f), type = PointerType.Touch)
            assertEquals(1, clicks)
        } finally { scene.close() }
    }

    @Test fun compactSelectRemovesEmptySpaceButNeverClipsTallContent() {
        val sizes = mutableListOf<IntSize>()
        val scene = ImageComposeScene(180, 200, Density(1f)) {
            Column {
                for ((compact, height) in listOf(true to 16, false to 16, true to 56)) {
                    Box(Modifier.onSizeChanged { sizes.add(it) }.selectOptionSpacing(compact)) {
                        Spacer(Modifier.size(40.dp, height.dp))
                    }
                }
            }
        }
        try {
            scene.render(0L).close()
            assertEquals(listOf(IntSize(58, 40), IntSize(64, 48), IntSize(58, 66)), sizes)
        } finally { scene.close() }
    }

    @Test fun selectedTabReceivesReselectWithoutASecondSelectionChange() {
        for (isAction in listOf(false, true)) verifyReactivation(isAction)
    }

    private fun verifyReactivation(isAction: Boolean) {
        val taps = mutableListOf<Int>()
        val changes = mutableListOf<Int>()
        val scene = ImageComposeScene(200, 66, Density(1f)) {
            GlassTabBar(
                listOf(GlassTabBarItem("home", "Home", GlassIcons.Home),
                    GlassTabBarItem("more", "More", GlassIcons.MoreHorizontal, isAction = isAction)),
                1, { changes.add(it) }, onReselect = { taps.add(it) },
            )
        }
        try {
            scene.render(0L).close()
            for (x in listOf(145f, 55f)) {
                scene.sendPointerEvent(PointerEventType.Press, Offset(x, 30f), type = PointerType.Touch)
                scene.sendPointerEvent(PointerEventType.Release, Offset(x, 30f), type = PointerType.Touch)
            }
            assertEquals(listOf(1), taps)
            assertEquals(listOf(0), changes)
        } finally { scene.close() }
    }
}
