package com.aranguriapps.learnwall

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.aranguriapps.learnwall.di.appModules
import com.aranguriapps.learnwall.ui.navigation.AppNavHost
import com.aranguriapps.learnwall.ui.theme.LearnWallTheme
import org.koin.compose.KoinMultiplatformApplication
import org.koin.dsl.koinConfiguration

@Composable
fun App(modifier: Modifier = Modifier) {
    KoinMultiplatformApplication(config = koinConfiguration { modules(appModules) }) {
        LearnWallTheme {
            // The surface gives every screen the theme background and content color, also in dark mode.
            Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                AppNavHost()
            }
        }
    }
}
