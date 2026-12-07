package com.aranguriapps.learnwall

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
            AppNavHost(modifier = modifier)
        }
    }
}
