package io.github.ershisiqiaomingyue.liquidglass.core

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Density
import io.github.ershisiqiaomingyue.liquidglass.components.GlassButton
import io.github.ershisiqiaomingyue.liquidglass.components.GlassCard
import io.github.ershisiqiaomingyue.liquidglass.components.GlassCheckbox
import io.github.ershisiqiaomingyue.liquidglass.components.GlassSlider
import io.github.ershisiqiaomingyue.liquidglass.components.GlassSwitch
import io.github.ershisiqiaomingyue.liquidglass.components.GlassTabs
import org.junit.Assert.*
import org.junit.Test

@Suppress("DEPRECATION")
class GlassRenderingTest {
    @Test fun capabilitiesChooseTheBestSupportedRenderer() {
        assertEquals(GlassRendering.Basic, glassRendering(hasEffects = false, hasShaders = false))
        assertEquals(GlassRendering.Basic, glassRendering(hasEffects = false, hasShaders = true))
        assertEquals(GlassRendering.Blur, glassRendering(hasEffects = true, hasShaders = false))
        assertEquals(GlassRendering.Refraction, glassRendering(hasEffects = true, hasShaders = true))
    }

    @Test fun basicPathDrawsContentWithoutRecordingOrSamplingBackgrounds() {
        var backgroundDrawn = false
        var foregroundDrawn = false
        var reflected = false
        val scene = ImageComposeScene(360, 640, Density(1f)) {
            LiquidGlassTheme(darkTheme = true) {
                CompositionLocalProvider(LocalReducedGlass provides true) {
                    GlassBackdropHost(
                        reflection = { reflected = true },
                        background = {
                            Canvas(Modifier.fillMaxSize()) {
                                drawRect(Color.Blue)
                                backgroundDrawn = true
                            }
                        },
                    ) {
                        assertEquals(GlassRendering.Basic, GlassTheme.rendering)
                        assertNull(LocalGlassBackdrop.current)
                        assertNull(LocalGlassOrigin.current)
                        Column {
                            GlassCard {
                                GlassButton({}, text = "Play", surface = GlassSurface.Clear)
                                GlassSwitch(false, {})
                                GlassCheckbox(true, {})
                                GlassSlider(.4f, {})
                            }
                            GlassTabs(listOf("One", "Two"), 0, {})
                            Canvas(Modifier.fillMaxSize()) { foregroundDrawn = true }
                        }
                    }
                }
            }
        }
        try {
            scene.render(0L).close()
            scene.render(200_000_000L).close()
            assertTrue(backgroundDrawn)
            assertTrue(foregroundDrawn)
            assertFalse(reflected)
        } finally {
            scene.close()
        }
    }
}
