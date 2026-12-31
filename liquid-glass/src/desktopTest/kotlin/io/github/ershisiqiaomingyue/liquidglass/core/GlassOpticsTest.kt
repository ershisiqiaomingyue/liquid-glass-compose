package io.github.ershisiqiaomingyue.liquidglass.core

import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.IntSize
import io.github.ershisiqiaomingyue.liquidglass.components.GlassSelectOption
import io.github.ershisiqiaomingyue.liquidglass.components.GlassToastState
import io.github.ershisiqiaomingyue.liquidglass.components.filterGlassOptions
import org.jetbrains.skia.RuntimeEffect
import org.junit.Assert.*
import org.junit.Test

class GlassOpticsTest {
    @Test fun uniformBackgroundKeepsTheHybridFaceAndTint() {
        assertEquals(0xfff5f5f7.toInt(),
            uniformGlassColor(Color(0xffececee), false, Color.Transparent, false).toArgb())
        assertEquals(0xff28292c.toInt(),
            uniformGlassColor(Color(0xff121315), true, Color.Transparent, false).toArgb())
        for (dark in listOf(false, true)) {
            val accent = Color(0xff2196f3)
            assertEquals(accent, uniformGlassColor(Color.Magenta, dark, accent, true))
        }
    }

    @Test fun allRuntimeProgramsCompile() {
        // Kotlin compilation alone does not catch SkSL reserved identifiers or type errors.
        for (source in listOf(SurfaceShader, PopupShader, LensShader, ClearLensShader, ClearButtonShader, ControlShader)) {
            RuntimeEffect.makeForShader(source).close()
        }
    }

    @Test fun lensFollowsMeasuredLabelsAndOnlyChoosesOnRelease() {
        val tabs = LensStops(listOf(61.7f, 74.3f, 78.9f, 65.7f))
        for (i in 0..3) {
            val center = tabs.center(i)
            assertEquals(i, tabs.nearest(tabs.at(center * 400f, 400f, false)))
            assertEquals(i, tabs.nearest(tabs.at((1f - center) * 400f, 400f, true)))
        }
        assertTrue(tabs.width(0) < tabs.width(2))
        assertEquals(tabs.center(0), tabs.at(-1f, 400f, false), 0f)
        assertEquals(tabs.center(3), tabs.at(420f, 400f, false), 0f)
        assertEquals(tabs.center(0), tabs.at(0f, 0f, false), 0f)
        assertEquals(.5f, LensStops(emptyList()).center(0), .001f)
    }

    @Test fun pressTransformsFrostToGlassAndKeepsShortSlidersFinite() {
        val rest = pressedLens(ControlKind.Slider, 0f, .5f, 800f)
        val hold = pressedLens(ControlKind.Slider, 1f, .5f, 800f)
        assertEquals(1f, rest.frost, 0f)
        assertEquals(0f, hold.frost, 0f)
        assertEquals(28.5f, rest.width * 12f / 32f, .001f)
        assertEquals(46.5f, hold.width * 12f / 32f, .001f)
        assertEquals(rest.centerX, hold.centerX, .001f)
        assertTrue(rest.width < rest.height * 1.2f)
        for (v in listOf(0f, .05f, .66f, .98f, 1f)) {
            val atRest = pressedLens(ControlKind.Slider, 0f, v, 800f)
            val pressed = pressedLens(ControlKind.Slider, 1f, v, 800f)
            assertEquals(atRest.centerX, pressed.centerX, .001f)
            assertEquals(800f, pressed.centerX + pressedLens(ControlKind.Slider, 1f, 1f - v, 800f).centerX, .001f)
        }
        assertTrue(hold.refraction > rest.refraction)
        for (kind in ControlKind.entries) for (press in listOf(-.1f, 0f, .5f, 1f, 1.15f)) {
            for (value in listOf(0f, .5f, 1f)) {
                val p = pressedLens(kind, press, value, 24f, .5f)
                assertTrue(p.centerX in 0f..24f)
                assertTrue(p.frost in 0f..1f)
                assertTrue(p.bevel > 0f && p.radius > 0f)
                assertTrue(p.stretch in 0f..0.04f)
                if (kind != ControlKind.Slider) assertEquals(0f, p.frost, 0f)
            }
        }
    }

    @Test fun popupIsAlignedAndFlipsWhenTheKeyboardReducesHeight() {
        val anchor = IntRect(42, 256, 318, 300)
        val menu = IntSize(292, 236)
        val open = placePopup(anchor, IntSize(360, 800), menu, 8, 0, 0f, false)
        assertFalse(open.above)
        assertEquals(anchor.left, open.offset.x + 8)
        assertEquals(anchor.bottom, open.offset.y)
        val ime = placePopup(anchor, IntSize(360, 352), menu, 8, 0, 0f, false)
        assertTrue(ime.above)
        assertEquals(anchor.top, ime.offset.y + menu.height)
        val end = placePopup(anchor, IntSize(360, 800), IntSize(200, 120), 8, 0, 1f, false)
        assertEquals(anchor.right, end.offset.x + 200 - 8)
        val narrow = placePopup(anchor, IntSize(320, 300), IntSize(420, 550), 8, 30, .5f, false)
        assertEquals(0, narrow.offset.x)
        assertEquals(0, narrow.offset.y)
    }

    @Test fun openingNeverWaitsForLongLists() {
        assertTrue(GlassTempo.Default.enterMs <= 200)
        assertTrue(GlassTempo.Default.exitMs <= 120)
        assertTrue(popupItemAlpha(.16f * PopupDuration, 0) > 0f)
        assertEquals(1f, popupItemAlpha(.65f * PopupDuration, 2000), .001f)
        for (grow in listOf(true, false)) {
            val final = popupShape(PopupDuration, 240f, 192f, 48f, 40f, 24f, 12f, grow)
            assertEquals(1f, final.open, .001f)
            assertEquals(240f, final.width, .01f)
            assertEquals(192f, final.far - final.near, .01f)
            assertEquals(0f, final.softness, .001f)
            assertEquals(24f, final.radius, .001f)
        }
    }

    @Test fun optionSearchKeepsSourceOrderAndDisabledFlags() {
        val data = listOf(
            GlassSelectOption("ldn", "London", "Europe", subtitle = "United Kingdom"),
            GlassSelectOption("fr", "Paris", "Europe", enabled = false),
            GlassSelectOption("jp", "东京", "Asia"),
        )
        assertSame(data, filterGlassOptions(data, "  "))
        assertEquals(data.take(2), filterGlassOptions(data, " EURo "))
        assertEquals(data.take(1), filterGlassOptions(data, "kingdom"))
        assertEquals(data.takeLast(1), filterGlassOptions(data, "京"))
        assertTrue(filterGlassOptions(data, "nowhere").isEmpty())
    }

    @Test fun notificationActionsCannotDismissLaterMessages() {
        val state = GlassToastState()
        state.show("Deleted", actionLabel = "Undo", onActionClick = { state.show("Restored") })
        val first = state.messages.first()
        first.onActionClick?.invoke()
        state.dismiss(first.id)
        assertEquals("Restored", state.messages.single().title)
        repeat(10) { state.show("Item $it") }
        assertEquals(listOf("Item 9", "Item 8", "Item 7"), state.messages.map { it.title })
        state.dismiss(state.messages.first().id)
        assertEquals(listOf("Item 8", "Item 7"), state.messages.map { it.title })
        state.clear()
        assertTrue(state.messages.isEmpty())
    }
}
