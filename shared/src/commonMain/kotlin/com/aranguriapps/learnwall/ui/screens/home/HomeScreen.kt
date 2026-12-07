package com.aranguriapps.learnwall.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.aranguriapps.learnwall.ui.components.AppLogo
import com.aranguriapps.learnwall.ui.theme.LearnWallTheme
import com.aranguriapps.learnwall.ui.theme.Spacing
import learnwall.shared.generated.resources.Res
import learnwall.shared.generated.resources.action_sign_out
import learnwall.shared.generated.resources.home_signed_in
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HomeScreen(
    onSignedOut: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = koinViewModel(),
) {
    val currentOnSignedOut by rememberUpdatedState(onSignedOut)
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                HomeEffect.SignedOut -> currentOnSignedOut()
            }
        }
    }
    HomeContent(onEvent = viewModel::onEvent, modifier = modifier)
}

@Composable
private fun HomeContent(
    onEvent: (HomeUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        verticalArrangement = Arrangement.spacedBy(Spacing.lg, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AppLogo()
        Text(text = stringResource(Res.string.home_signed_in), style = MaterialTheme.typography.titleLarge)
        TextButton(onClick = { onEvent(HomeUiEvent.SignOut) }) {
            Text(stringResource(Res.string.action_sign_out))
        }
    }
}

@Preview
@Composable
private fun HomeContentPreview() {
    LearnWallTheme { HomeContent(onEvent = {}) }
}
