package io.github.ershisiqiaomingyue.liquidglass.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import io.github.ershisiqiaomingyue.liquidglass.core.GlassBackdropHost
import io.github.ershisiqiaomingyue.liquidglass.core.GlassIcons
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSize
import io.github.ershisiqiaomingyue.liquidglass.core.LiquidGlassTheme
import org.jetbrains.skia.Bitmap
import org.junit.Assert.*
import org.junit.Test

@Suppress("DEPRECATION")
class GlassFeedbackLayoutTest {
    @Test fun entranceMovesTheWholeCapsuleWithoutCuttingOffTheLeadingEdge() {
        val top = GlassNotifyState().apply { show("Top", durationMs = 0) }
        val bottom = GlassToastState().apply { show("Bottom", durationMs = 0) }
        val pill = Modifier.size(100.dp, 48.dp).background(Color.Black, CircleShape)
        val scene = ImageComposeScene(200, 200, Density(1f)) {
            Box(Modifier.fillMaxSize().background(Color.White).padding(vertical = 20.dp)) {
                GlassNotifyHost(top, Modifier.align(Alignment.TopCenter)) { _, _ -> Box(pill) }
                GlassToastHost(bottom, Modifier.align(Alignment.BottomCenter)) { _, _ -> Box(pill) }
            }
        }
        try {
            scene.render(0L).close()
            scene.render(1_000_000L).close()
            for (ms in listOf(45L, 75L, 180L)) {
                scene.render(ms * 1_000_000L).use { image ->
                    Bitmap.makeFromImage(image).use { bitmap ->
                        for (offset in listOf(0, 100)) {
                            val span = (offset until offset + 100).filter { bitmap.getColor(100, it) and 255 < 240 }
                            assertTrue("Clipped at $ms ms, y=$offset, height=${span.size}", span.size in 47..49)
                            if (ms == 45L) {
                                if (offset == 0) assertTrue(span.first() < 20) else assertTrue(span.last() > 179)
                            } else if (ms == 180L) {
                                assertEquals(if (offset == 0) 20 else 132, span.first())
                            }
                        }
                    }
                }
            }
        } finally {
            scene.close()
        }
    }

    @Test fun shortMessageLeavesTheTrailingSlotAndCloseButtonAtTheEnd() {
        for (size in GlassSize.entries) {
            for (wide in listOf(false, true)) {
                val width = if (wide) 350 else 238
                var right = -1f
                var slotRight = -1f
                val scene = ImageComposeScene(width, 120, Density(1f)) {
                    LiquidGlassTheme(darkTheme = wide) {
                        GlassBackdropHost {
                            GlassNotify(
                                "Hi", description = "OK", size = size, onDismiss = {},
                                modifier = Modifier.onGloballyPositioned { right = it.positionInRoot().x + it.size.width },
                                trailingContent = {
                                    Spacer(Modifier.size(8.dp).onGloballyPositioned {
                                        slotRight = it.positionInRoot().x + it.size.width
                                    })
                                },
                            )
                        }
                    }
                }
                try {
                    scene.render().close()
                    assertEquals(minOf(width, 276).toFloat(), right, .5f)
                    assertEquals(4f + 48f + size.contentGap.value, right - slotRight, .5f)
                } finally {
                    scene.close()
                }
            }
        }
    }

    @Test fun progressKeepsTitleInPlaceWhenNumberOfDigitsChanges() {
        val progress = mutableStateOf(GlassProgress(1, 100))
        var labelX = -1f
        val scene = ImageComposeScene(320, 96, Density(1f)) {
            LiquidGlassTheme(darkTheme = true) {
                GlassBackdropHost {
                    GlassNotify("", progress = progress.value, onDismiss = {}) {
                        Spacer(Modifier.size(20.dp).onGloballyPositioned { labelX = it.positionInRoot().x })
                    }
                }
            }
        }
        try {
            scene.render(0L).close()
            val start = labelX
            assertTrue(start > 0)
            for (value in listOf(9L, 10L, 99L, 100L)) {
                progress.value = GlassProgress(value, 100, completed = value == 100L)
                scene.render(value * 20_000_000L).close()
                assertEquals(start, labelX, .5f)
            }
        } finally {
            scene.close()
        }
    }

    @Test fun messageAndInputSlotsRenderOnTheRequestedSide() {
        val x = mutableMapOf<String, Float>()
        fun marker(name: String) = Modifier.size(14.dp).onGloballyPositioned { x[name] = it.positionInRoot().x }
        val scene = ImageComposeScene(320, 350, Density(1f)) {
            LiquidGlassTheme(darkTheme = false) {
                GlassBackdropHost {
                    Column {
                        GlassToast("Custom",
                            leadingContent = { Spacer(marker("leading")) },
                            trailingContent = { Spacer(marker("trailing")) },
                            action = { Spacer(marker("action")) },
                        ) { Box(marker("body")) }
                        GlassInput("", {}, leadingIcon = GlassIcons.Mail, trailingIcon = GlassIcons.Plus,
                            leadingContent = { Spacer(marker("inputStart")) },
                            trailingContent = { Spacer(marker("inputEnd")) },
                        )
                    }
                }
            }
        }
        try {
            scene.render().close()
            assertTrue(x.getValue("leading") < x.getValue("body"))
            assertTrue(x.getValue("body") < x.getValue("trailing"))
            assertTrue(x.getValue("trailing") < x.getValue("action"))
            assertTrue(x.getValue("inputStart") < x.getValue("inputEnd"))
        } finally {
            scene.close()
        }
    }
}
