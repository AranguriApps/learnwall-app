package com.aranguriapps.learnwall

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.aranguriapps.learnwall.di.appModules
import com.aranguriapps.learnwall.ui.theme.LearnWallTheme
import com.aranguriapps.learnwall.ui.theme.Spacing
import learnwall.shared.generated.resources.Res
import learnwall.shared.generated.resources.ic_psychiatry
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.KoinMultiplatformApplication
import org.koin.dsl.koinConfiguration

@Composable
fun App(modifier: Modifier = Modifier) {
    KoinMultiplatformApplication(config = koinConfiguration { modules(appModules) }) {
        LearnWallTheme {
            Column(
                modifier =
                    modifier
                        .background(MaterialTheme.colorScheme.background)
                        .safeContentPadding()
                        .fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(Spacing.md, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_psychiatry),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(72.dp),
                )
                Text(text = "LearnWall", style = MaterialTheme.typography.displaySmall)
            }
        }
    }
}
