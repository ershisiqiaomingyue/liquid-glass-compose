package io.github.ershisiqiaomingyue.liquidglass.sample

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Liquid Glass Compose — Showcase",
        state = rememberWindowState(width = 1160.dp, height = 860.dp),
    ) {
        LiquidGlassGalleryScreen()
    }
}
