package com.aranguriapps.learnwall.core

private val osName: String = System.getProperty("os.name").orEmpty()

actual val currentPlatform: Platform =
    Platform(
        name = "Desktop · $osName",
        supportsFlagEmoji = osName.startsWith("Mac", ignoreCase = true),
    )
