package io.github.ershisiqiaomingyue.liquidglass.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import org.jetbrains.skia.Bitmap
import org.junit.Assert.*
import org.junit.Test

@Suppress("DEPRECATION")
class GlassMessageSwipeTest {
    @Test fun verifiedTaskShrinksContinuouslyAndKeepsItsHeight() {
        val completed = mutableStateOf(false)
        var width = 0
        var height = 0
        val scene = ImageComposeScene(400, 120, Density(1f)) {
            GlassNotify(if (completed.value) "Updated" else "Downloading profile",
                modifier = Modifier.onSizeChanged { width = it.width; height = it.height },
                progress = GlassProgress(50L, 100L, completed = completed.value, showCompletedPercent = false))
        }
        fun measure(ms: Long): Int {
            scene.render(ms * 1_000_000L).close()
            return width
        }
        try {
            measure(0)
            val initial = measure(250)
            val h = height
            completed.value = true
            measure(260)
            measure(276)
            val during = measure(345)
            val final = measure(570)
            assertTrue("expected a smooth fit, got $initial, $during, $final",
                initial > during && during > final && final > 40)
            assertEquals(h, height)
        } finally { scene.close() }
    }

    @Test fun fieldStyleSeparatesCursorAndFocusRimInBothThemes() {
        for (base in listOf(GlassFieldStyle.Light, GlassFieldStyle.Dark)) {
            assertNotEquals(base.cursor, base.focusBorder)
            assertTrue(base.focusBorder.alpha < .25f)
            assertEquals(base.focusBorder, base.copy(cursor = Color.Red).focusBorder)
        }
    }

    @Test fun motionRespectsDensityFlingDirectionAndWindowEdges() {
        for (side in listOf(1f, -1f)) {
            fun target(dx: Float, speed: Float) = messageSwipeTarget(dx * side, speed * side, 3f, 1120, 630)
            assertEquals(0f, target(30f, 4200f))
            assertEquals(0f, target(120f, 120f))
            assertEquals(0f, target(90f, -4000f))
            assertTrue(target(60f, 3000f) * side > 875f)
            assertTrue(target(150f, 0f) * side > 875f)
            assertEquals(1200f * side, target(1200f, 0f))
        }
    }

    @Test fun shortPullSettlesAndCommittedPullSlidesOutBeforeRemoval() {
        for (direction in LayoutDirection.entries) for (side in listOf(-1, 1)) {
            val state = GlassToastState().apply { show("Sample", durationMs = 0) }
            val scene = ImageComposeScene(400, 120, Density(1f)) {
                CompositionLocalProvider(LocalLayoutDirection provides direction) {
                    GlassToastHost(state) { _, _ ->
                        Box(Modifier.size(150.dp, 64.dp).background(Color.Red))
                    }
                }
            }
            fun boundsAt(ms: Long) = scene.render(ms * 1_000_000L).use { image ->
                Bitmap.makeFromImage(image).use { pixels ->
                    (0 until 400).filter { Color(pixels.getColor(it, 30)).alpha > .5f }
                }
            }
            fun drag(start: Long, amount: Int) {
                fun send(type: PointerEventType, dx: Int, dt: Long) =
                    scene.sendPointerEvent(type, Offset(200f + dx * side, 30f),
                        timeMillis = start + dt, type = PointerType.Touch)
                send(PointerEventType.Press, 0, 0)
                send(PointerEventType.Move, amount / 2, 55)
                send(PointerEventType.Move, amount, 112)
                send(PointerEventType.Release, amount, 120)
            }
            try {
                boundsAt(0)
                val idle = boundsAt(200)
                assertTrue(idle.isNotEmpty())
                drag(210, 36)
                boundsAt(340)
                assertEquals(idle, boundsAt(550))
                assertEquals(1, state.messages.size)
                drag(600, 86)
                val released = boundsAt(725)
                assertTrue((released.first() - idle.first()) * side > 45)
                assertEquals(1, state.messages.size)
                val moving = boundsAt(765)
                assertTrue(moving.isEmpty() || (moving.average() - released.average()) * side > 1)
                assertTrue(boundsAt(990).isEmpty())
                boundsAt(1020)
                assertTrue(state.messages.isEmpty())
            } finally { scene.close() }
        }
    }
}
