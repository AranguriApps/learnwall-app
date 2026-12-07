package com.aranguriapps.learnwall.core

import platform.UIKit.UIDevice

actual val currentPlatform: Platform =
    Platform(
        name = "${UIDevice.currentDevice.systemName} ${UIDevice.currentDevice.systemVersion}",
        supportsFlagEmoji = true,
    )
