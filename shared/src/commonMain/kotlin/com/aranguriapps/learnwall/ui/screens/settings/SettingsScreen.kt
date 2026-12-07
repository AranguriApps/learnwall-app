package com.aranguriapps.learnwall.ui.screens.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.aranguriapps.learnwall.core.currentPlatform
import com.aranguriapps.learnwall.ui.theme.LearnWallTheme
import com.aranguriapps.learnwall.ui.theme.Spacing
import learnwall.shared.generated.resources.Res
import learnwall.shared.generated.resources.action_back
import learnwall.shared.generated.resources.action_ok
import learnwall.shared.generated.resources.action_sign_out
import learnwall.shared.generated.resources.ic_arrow_back
import learnwall.shared.generated.resources.ic_help
import learnwall.shared.generated.resources.ic_logout
import learnwall.shared.generated.resources.ic_school
import learnwall.shared.generated.resources.settings_about
import learnwall.shared.generated.resources.settings_about_body
import learnwall.shared.generated.resources.settings_how_points
import learnwall.shared.generated.resources.settings_how_points_body
import learnwall.shared.generated.resources.settings_title
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SettingsScreen(
    onSignedOut: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = koinViewModel(),
) {
    val currentOnSignedOut by rememberUpdatedState(onSignedOut)
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                SettingsEffect.SignedOut -> currentOnSignedOut()
            }
        }
    }
    SettingsContent(onEvent = viewModel::onEvent, onBack = onBack, modifier = modifier)
}

/** Points rules dialog, shared with the ranking screen. */
@Composable
fun HowPointsWorkDialog(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    InfoDialog(Res.string.settings_how_points, stringResource(Res.string.settings_how_points_body), onDismiss, modifier)
}

@Composable
private fun InfoDialog(
    title: StringResource,
    body: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(title)) },
        text = { Text(body) },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(Res.string.action_ok)) } },
        modifier = modifier,
    )
}

@Composable
private fun SettingsContent(
    onEvent: (SettingsUiEvent) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showPoints by remember { mutableStateOf(false) }
    var showAbout by remember { mutableStateOf(false) }
    Column(
        modifier = modifier.fillMaxSize().safeDrawingPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(Modifier.widthIn(max = Spacing.maxContentWidth).fillMaxWidth().padding(Spacing.lg)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(
                        painterResource(Res.drawable.ic_arrow_back),
                        contentDescription = stringResource(Res.string.action_back),
                    )
                }
                Text(stringResource(Res.string.settings_title), style = MaterialTheme.typography.headlineSmall)
            }
            SettingsRow(Res.drawable.ic_help, Res.string.settings_how_points, onClick = { showPoints = true })
            SettingsRow(Res.drawable.ic_school, Res.string.settings_about, onClick = { showAbout = true })
            SettingsRow(
                Res.drawable.ic_logout,
                Res.string.action_sign_out,
                onClick = { onEvent(SettingsUiEvent.SignOut) },
            )
        }
    }
    if (showPoints) HowPointsWorkDialog(onDismiss = { showPoints = false })
    if (showAbout) {
        InfoDialog(
            Res.string.settings_about,
            stringResource(Res.string.settings_about_body, currentPlatform.name),
            onDismiss = { showAbout = false },
        )
    }
}

@Composable
private fun SettingsRow(
    icon: DrawableResource,
    label: StringResource,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TextButton(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        ListItem(
            headlineContent = { Text(stringResource(label)) },
            leadingContent = { Icon(painterResource(icon), contentDescription = null) },
        )
    }
}

@Preview
@Composable
private fun SettingsContentPreview() {
    LearnWallTheme { SettingsContent(onEvent = {}, onBack = {}) }
}
