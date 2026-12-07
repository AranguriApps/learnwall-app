package com.aranguriapps.learnwall

import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import org.jetbrains.skia.Image

private val appIcon: BitmapPainter? =
    object {}.javaClass.getResourceAsStream("/icon.png")?.use { stream ->
        BitmapPainter(Image.makeFromEncoded(stream.readBytes()).toComposeImageBitmap())
    }

fun main() =
    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "LearnWall",
            icon = appIcon,
            state = rememberWindowState(width = 1180.dp, height = 820.dp),
        ) {
            App()
        }
    }
