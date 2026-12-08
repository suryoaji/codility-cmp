package dev.suryo.codility

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Codility lessons",
        state = rememberWindowState(width = 560.dp, height = 720.dp),
    ) { App() }
}
