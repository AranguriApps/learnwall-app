package com.aranguriapps.learnwall

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
