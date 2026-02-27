package com.esgrima.app.com.esgrima.app

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import androidx.compose.ui.unit.dp
import com.esgrima.app.App

fun main() = application {
    val state = rememberWindowState(width = 1024.dp, height = 768.dp)
    Window(
        onCloseRequest = ::exitApplication,
        title = "🤺 Esgrima App",
        state = state
    ) {
        App()
    }
}