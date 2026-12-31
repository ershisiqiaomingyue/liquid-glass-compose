package io.github.ershisiqiaomingyue.liquidglass.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import io.github.ershisiqiaomingyue.liquidglass.core.*
import org.jetbrains.skia.Bitmap
import org.junit.Assert.*
import org.junit.Test

@Suppress("DEPRECATION")
class GlassIconTest {
    private val properties get() = GlassIcons::class.java.declaredMethods.filter {
        it.returnType == ImageVector::class.java && it.name.startsWith("get") && it.parameterCount == 0
    }.sortedBy { it.name }

    @Test fun catalogIsUniqueLazyAndUsesTheSameViewport() {
        val getters = properties
        assertEquals(205, getters.size)
        val labels = mutableSetOf<String>()
        for (getter in getters) {
            val icon = getter.invoke(GlassIcons) as ImageVector
            assertSame(icon, getter.invoke(GlassIcons))
            assertTrue(icon.name, labels.add(icon.name))
            assertEquals(icon.name, getter.name.removePrefix("get"))
            assertTrue(icon.name, icon.isGlassGlyph)
            assertEquals(24.dp, icon.defaultWidth)
            assertEquals(24.dp, icon.defaultHeight)
            assertEquals(24f, icon.viewportWidth)
            assertEquals(24f, icon.viewportHeight)
        }
    }

    private fun snapshot(w: Int, h: Int, content: @Composable () -> Unit): IntArray {
        val scene = ImageComposeScene(w, h, Density(1f)) { content() }
        try {
            scene.render(0L).close()
            return scene.pixels(w, h, 1_000)
        } finally {
            scene.close()
        }
    }

    private fun ImageComposeScene.pixels(w: Int, h: Int, ms: Long): IntArray =
        render(ms * 1_000_000).use { image ->
            Bitmap.makeFromImage(image).use { bitmap ->
                IntArray(w * h) { bitmap.getColor(it % w, it / w) }
            }
        }

    @Test fun bothStylesRenderEveryGlyphInLightAndDark() {
        val rows = properties.map { it.invoke(GlassIcons) as ImageVector }.chunked(20)
        for (dark in listOf(false, true)) for (style in GlassIconStyle.entries) {
            val pixels = snapshot(480, 24 * rows.size) {
                LiquidGlassTheme(darkTheme = dark) {
                    GlassIconTheme(style) {
                        Column {
                            for (row in rows) Row {
                                row.forEach { GlassIcon(it, modifier = Modifier.size(24.dp)) }
                            }
                        }
                    }
                }
            }
            rows.forEachIndexed { y, row ->
                row.forEachIndexed { x, vector ->
                    val count = (0 until 24 * 24).count { i ->
                        pixels[(y * 24 + i / 24) * 480 + x * 24 + i % 24] ushr 24 > 64
                    }
                    assertTrue("${vector.name} $style dark=$dark ($count px)", count in 16..511)
                }
            }
        }
    }

    @Test fun accentAndCallerTintCannotRecolorBuiltIns() {
        fun render(accent: Color, style: GlassIconStyle, dark: Boolean = false) = snapshot(72, 72) {
            val palette = if (dark) GlassColors.Dark else GlassColors.Light
            CompositionLocalProvider(LocalGlassColors provides palette.copy(accent = accent, accentVibrant = accent)) {
                GlassIconTheme(style) {
                    GlassIcon(GlassIcons.Home, modifier = Modifier.fillMaxSize(), tint = accent)
                }
            }
        }
        for (style in GlassIconStyle.entries) {
            assertArrayEquals(render(Color.Red, style), render(Color.Green, style))
            assertFalse(render(Color.Red, style).contentEquals(render(Color.Red, style, dark = true)))
        }
        assertFalse(render(Color.Red, GlassIconStyle.Round).contentEquals(render(Color.Red, GlassIconStyle.Duo)))
    }

    // Deliberately reuse a built-in name to test the identity check.
    private val custom = ImageVector.Builder("Home", 24.dp, 24.dp, 24f, 24f)
        .path(fill = SolidColor(Color.Magenta)) {
            moveTo(2f, 2f)
            lineTo(22f, 2f)
            lineTo(22f, 22f)
            lineTo(2f, 22f)
            close()
        }.build()

    @Test fun customSlotsBeatExplicitArtWhichBeatsDefaults() {
        fun draw(mode: Int) = snapshot(320, 64) {
            LiquidGlassTheme {
                GlassIconTheme(GlassIconStyle.Duo, GlassIconDefaults(search = custom)) {
                    GlassBackdropHost(backgroundColor = Color.White) {
                        when (mode) {
                            0 -> GlassSearch("", {})
                            1 -> GlassSearch("", {}, leadingIcon = GlassIcons.Mail)
                            2 -> GlassSearch("", {}, leadingIcon = custom, leadingContent = {
                                Box(Modifier.size(16.dp).background(Color.Green))
                            })
                            3 -> GlassIconButton(custom, {}, iconContent = {
                                Box(Modifier.size(16.dp).background(Color.Green))
                            })
                            4 -> GlassSearch("", {}, leadingIcon = null)
                        }
                    }
                }
            }
        }
        assertFalse(custom.isGlassGlyph)
        // Frosted edges composite a small amount of shading over the two saturated markers.
        fun magenta(it: Int) = (it ushr 16 and 255) > 220 && (it and 255) > 220 && (it ushr 8 and 255) < 32
        fun green(it: Int) = (it ushr 8 and 255) > 220 && (it and 255) < 32 && (it ushr 16 and 255) < 32
        assertTrue(draw(0).any(::magenta))
        assertFalse(draw(1).any(::magenta))
        for (i in 2..3) {
            val image = draw(i)
            assertFalse(image.any(::magenta))
            assertTrue("Missing custom art in mode $i", image.count(::green) >= 180)
        }
        assertFalse(draw(4).any(::magenta))
    }

    @Test fun bothSlotsOverrideCustomImagesOnBothSidesOfEveryControl() {
        val left: @Composable () -> Unit = { Box(Modifier.size(12.dp).background(Color.Green)) }
        val right: @Composable () -> Unit = { Box(Modifier.size(12.dp).background(Color.Red)) }
        val options = listOf(GlassSelectOption("a", "A", icon = custom))
        for (i in 0..5) {
            val image = snapshot(360, 80) {
                LiquidGlassTheme {
                    GlassBackdropHost(backgroundColor = Color.White) {
                        when (i) {
                            0 -> GlassButton({}, text = "Go", icon = custom, leadingContent = left, trailingContent = right)
                            1 -> GlassSearch("", {}, leadingIcon = custom, trailingIcon = custom,
                                leadingContent = left, trailingContent = right)
                            2 -> GlassInput("", {}, leadingIcon = custom, trailingIcon = custom,
                                leadingContent = left, trailingContent = right)
                            3 -> GlassSelect(options, "a", {}, leadingIcon = custom, trailingIcon = custom,
                                leadingContent = left, trailingContent = right)
                            4 -> GlassNotify("OK", kind = GlassToastKind.Danger, leadingIcon = custom,
                                trailingIcon = custom, leadingContent = left, trailingContent = right)
                            5 -> GlassToast("OK", kind = GlassToastKind.Warning, leadingIcon = custom,
                                trailingIcon = custom, leadingContent = left, trailingContent = right)
                        }
                    }
                }
            }
            fun red(it: Int) = it ushr 16 and 255
            fun green(it: Int) = it ushr 8 and 255
            fun blue(it: Int) = it and 255
            val start = image.indices.filter { green(image[it]) > 200 && red(image[it]) < 32 && blue(image[it]) < 32 }
            val end = image.indices.filter { red(image[it]) > 200 && green(image[it]) < 32 && blue(image[it]) < 32 }
            assertTrue("Left slot $i", start.size >= 96)
            assertTrue("Right slot $i", end.size >= 96)
            assertTrue("Order $i", start.maxOf { it % 360 } < end.minOf { it % 360 })
            assertFalse("Unexpected fallback $i", image.any { red(it) > 200 && blue(it) > 200 && green(it) < 32 })
        }
    }

    @Test fun oneShotCanReplayAndObeysTheAnimationSettings() {
        val key = mutableStateOf<Int?>(null)
        val speed = mutableStateOf(1f)
        val enabled = mutableStateOf(true)
        val scene = ImageComposeScene(72, 72, Density(1f)) {
            GlassIconTheme(animateClicks = enabled.value) {
                CompositionLocalProvider(LocalGlassMotionScale provides speed.value) {
                    GlassIcon(GlassIcons.Home, modifier = Modifier.fillMaxSize(), animationKey = key.value)
                }
            }
        }
        try {
            val resting = scene.pixels(72, 72, 0)
            fun at(ms: Long) = scene.pixels(72, 72, ms)
            key.value = 1
            at(5)
            at(10)
            assertFalse(resting.contentEquals(at(170)))
            assertArrayEquals(resting, at(530))
            speed.value = 2f
            key.value = 2
            at(540)
            at(545)
            assertFalse(resting.contentEquals(at(625)))
            assertArrayEquals(resting, at(805))
            enabled.value = false
            key.value = 3
            at(810)
            at(815)
            assertArrayEquals(resting, at(895))
        } finally {
            scene.close()
        }
    }

    @Test fun clicksUseOneHalfSecondAndSettleExactly() {
        assertEquals(500, GlassIconMotionMillis)
        assertEquals(0f, iconDisplacement(0f))
        assertEquals(1f, iconDisplacement(.32f), .0001f)
        assertEquals(-.29f, iconDisplacement(.63f), .0001f)
        assertEquals(.083f, iconDisplacement(.84f), .0001f)
        assertEquals(0f, iconDisplacement(.18f, dot = 2))
        for (i in 0..2) assertEquals(0f, iconDisplacement(1f, i))
        assertEquals(GlassIconMotion.Wave, glassMotionFor("MoreHorizontal"))
        assertEquals(GlassIconMotion.Spin, glassMotionFor("Loader"))
        assertEquals(GlassIconMotion.Dip, glassMotionFor("Download"))
        val pulse = IconPulse()
        assertNull(pulse.key)
        pulse.play()
        assertEquals(1, pulse.key)
        pulse.play()
        assertEquals(2, pulse.key)
    }

    @Test fun taskRotationStopsAndReducedMotionRendersAStillImage() {
        val running = mutableStateOf(true)
        val speed = mutableStateOf(1f)
        val scene = ImageComposeScene(72, 72, Density(1f)) {
            CompositionLocalProvider(LocalGlassMotionScale provides speed.value) {
                GlassLoader(Modifier.fillMaxSize(), running.value)
            }
        }
        try {
            val initial = scene.pixels(72, 72, 0)
            scene.render(1_000_000L).close()
            assertFalse(initial.contentEquals(scene.pixels(72, 72, 320)))
            running.value = false
            assertArrayEquals(initial, scene.pixels(72, 72, 480))
            assertArrayEquals(initial, scene.pixels(72, 72, 925))
            speed.value = 0f
            running.value = true
            assertArrayEquals(initial, scene.pixels(72, 72, 1200))
            assertArrayEquals(initial, scene.pixels(72, 72, 1480))
        } finally {
            scene.close()
        }
    }
}
