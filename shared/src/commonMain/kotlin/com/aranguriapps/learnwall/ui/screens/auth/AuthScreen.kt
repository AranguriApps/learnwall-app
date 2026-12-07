package com.aranguriapps.learnwall.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aranguriapps.learnwall.domain.validation.PASSWORD_MIN_LENGTH
import com.aranguriapps.learnwall.ui.common.message
import com.aranguriapps.learnwall.ui.components.AppLogo
import com.aranguriapps.learnwall.ui.components.LearnWallButton
import com.aranguriapps.learnwall.ui.theme.LearnWallTheme
import com.aranguriapps.learnwall.ui.theme.Spacing
import learnwall.shared.generated.resources.Res
import learnwall.shared.generated.resources.action_back
import learnwall.shared.generated.resources.auth_email
import learnwall.shared.generated.resources.auth_email_invalid
import learnwall.shared.generated.resources.auth_hide_password
import learnwall.shared.generated.resources.auth_password
import learnwall.shared.generated.resources.auth_password_too_short
import learnwall.shared.generated.resources.auth_show_password
import learnwall.shared.generated.resources.auth_sign_in
import learnwall.shared.generated.resources.auth_sign_in_title
import learnwall.shared.generated.resources.auth_sign_up
import learnwall.shared.generated.resources.auth_sign_up_title
import learnwall.shared.generated.resources.auth_switch_to_sign_in
import learnwall.shared.generated.resources.auth_switch_to_sign_up
import learnwall.shared.generated.resources.auth_try_demo
import learnwall.shared.generated.resources.ic_arrow_back
import learnwall.shared.generated.resources.ic_visibility
import learnwall.shared.generated.resources.ic_visibility_off
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun AuthScreen(
    signUp: Boolean,
    onSignedIn: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AuthViewModel = koinViewModel { parametersOf(signUp) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val currentOnSignedIn by rememberUpdatedState(onSignedIn)
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                AuthEffect.SignedIn -> currentOnSignedIn()
            }
        }
    }
    AuthContent(state = state, onEvent = viewModel::onEvent, onBack = onBack, modifier = modifier)
}

@Composable
private fun AuthContent(
    state: AuthUiState,
    onEvent: (AuthUiEvent) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .safeDrawingPadding()
                .imePadding(),
    ) {
        IconButton(onClick = onBack, modifier = Modifier.padding(Spacing.xs)) {
            Icon(
                painterResource(Res.drawable.ic_arrow_back),
                contentDescription = stringResource(Res.string.action_back),
            )
        }
        Column(
            modifier =
                Modifier
                    .align(Alignment.Center)
                    .widthIn(max = 480.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = Spacing.xl, vertical = Spacing.xxl),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AppLogo(size = 72.dp)
            Text(
                text =
                    stringResource(
                        if (state.isSignUp) Res.string.auth_sign_up_title else Res.string.auth_sign_in_title,
                    ),
                style = MaterialTheme.typography.headlineSmall,
            )
            OutlinedTextField(
                value = state.email,
                onValueChange = { onEvent(AuthUiEvent.EmailChanged(it)) },
                label = { Text(stringResource(Res.string.auth_email)) },
                isError = state.emailInvalid,
                supportingText =
                    if (state.emailInvalid) {
                        { Text(stringResource(Res.string.auth_email_invalid)) }
                    } else {
                        null
                    },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = state.password,
                onValueChange = { onEvent(AuthUiEvent.PasswordChanged(it)) },
                label = { Text(stringResource(Res.string.auth_password)) },
                isError = state.passwordInvalid,
                supportingText =
                    if (state.passwordInvalid) {
                        { Text(stringResource(Res.string.auth_password_too_short, PASSWORD_MIN_LENGTH)) }
                    } else {
                        null
                    },
                singleLine = true,
                visualTransformation =
                    if (state.passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    val visible = state.passwordVisible
                    IconButton(onClick = { onEvent(AuthUiEvent.TogglePasswordVisibility) }) {
                        Icon(
                            painter =
                                painterResource(
                                    if (visible) Res.drawable.ic_visibility_off else Res.drawable.ic_visibility,
                                ),
                            contentDescription =
                                stringResource(
                                    if (visible) Res.string.auth_hide_password else Res.string.auth_show_password,
                                ),
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { onEvent(AuthUiEvent.Submit) }),
                modifier = Modifier.fillMaxWidth(),
            )
            state.error?.let { error ->
                Text(
                    text = error.message(),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            LearnWallButton(
                text = stringResource(if (state.isSignUp) Res.string.auth_sign_up else Res.string.auth_sign_in),
                onClick = { onEvent(AuthUiEvent.Submit) },
                loading = state.isSubmitting,
            )
            if (state.demoAvailable) {
                TextButton(onClick = { onEvent(AuthUiEvent.UseDemoAccount) }) {
                    Text(stringResource(Res.string.auth_try_demo))
                }
            }
            TextButton(onClick = { onEvent(AuthUiEvent.ToggleMode) }) {
                Text(
                    stringResource(
                        if (state.isSignUp) Res.string.auth_switch_to_sign_in else Res.string.auth_switch_to_sign_up,
                    ),
                )
            }
        }
    }
}

@Preview
@Composable
private fun AuthContentPreview() {
    LearnWallTheme {
        AuthContent(state = AuthUiState(isSignUp = true, email = "lucia@example.com"), onEvent = {}, onBack = {})
    }
}
