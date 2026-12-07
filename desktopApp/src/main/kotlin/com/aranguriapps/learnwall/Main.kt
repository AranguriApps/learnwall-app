package com.aranguriapps.learnwall

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState

fun main() =
    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "LearnWall",
            state = rememberWindowState(width = 1180.dp, height = 820.dp),
        ) {
            App()
        }
    }
