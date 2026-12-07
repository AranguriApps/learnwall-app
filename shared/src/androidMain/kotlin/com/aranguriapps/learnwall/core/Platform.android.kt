package com.aranguriapps.learnwall.core

import android.os.Build

actual val currentPlatform: Platform =
    Platform(name = "Android ${Build.VERSION.RELEASE}", supportsFlagEmoji = true)
