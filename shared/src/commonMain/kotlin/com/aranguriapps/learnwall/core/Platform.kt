package com.aranguriapps.learnwall.core

/**
 * Information about the platform the app is running on.
 *
 * @property name human readable name shown in "About".
 * @property supportsFlagEmoji whether the system font can draw flag emoji (Windows and Linux cannot).
 */
data class Platform(
    val name: String,
    val supportsFlagEmoji: Boolean,
)

expect val currentPlatform: Platform
