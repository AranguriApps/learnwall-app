package com.aranguriapps.learnwall.ui.screens.onboarding

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aranguriapps.learnwall.domain.model.CountryCatalog
import com.aranguriapps.learnwall.ui.common.message
import com.aranguriapps.learnwall.ui.components.Avatar
import com.aranguriapps.learnwall.ui.components.CountryFlag
import com.aranguriapps.learnwall.ui.components.LearnWallButton
import com.aranguriapps.learnwall.ui.theme.LearnWallTheme
import com.aranguriapps.learnwall.ui.theme.Spacing
import com.aranguriapps.learnwall.ui.theme.paletteColor
import learnwall.shared.generated.resources.Res
import learnwall.shared.generated.resources.action_continue
import learnwall.shared.generated.resources.ic_cancel_filled
import learnwall.shared.generated.resources.ic_check
import learnwall.shared.generated.resources.ic_check_circle_filled
import learnwall.shared.generated.resources.ic_expand_more
import learnwall.shared.generated.resources.profile_avatar_color
import learnwall.shared.generated.resources.profile_avatar_color_option
import learnwall.shared.generated.resources.profile_country
import learnwall.shared.generated.resources.profile_country_choose
import learnwall.shared.generated.resources.profile_display_name
import learnwall.shared.generated.resources.profile_subtitle
import learnwall.shared.generated.resources.profile_title
import learnwall.shared.generated.resources.profile_university
import learnwall.shared.generated.resources.profile_username
import learnwall.shared.generated.resources.profile_username_available
import learnwall.shared.generated.resources.profile_username_check_failed
import learnwall.shared.generated.resources.profile_username_checking
import learnwall.shared.generated.resources.profile_username_invalid
import learnwall.shared.generated.resources.profile_username_taken
import learnwall.shared.generated.resources.profile_username_too_long
import learnwall.shared.generated.resources.profile_username_too_short
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CreateProfileScreen(
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CreateProfileViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val currentOnContinue by rememberUpdatedState(onContinue)
    LaunchedEffect(viewModel) {
        viewModel.onEvent(CreateProfileUiEvent.CountryDetected(Locale.current.region))
        viewModel.effects.collect { effect ->
            when (effect) {
                CreateProfileEffect.Created -> currentOnContinue()
            }
        }
    }
    CreateProfileContent(state = state, onEvent = viewModel::onEvent, modifier = modifier)
    if (state.countryPickerOpen) {
        CountryPickerDialog(
            query = state.countryQuery,
            onQueryChange = { viewModel.onEvent(CreateProfileUiEvent.CountryQueryChanged(it)) },
            onSelect = { viewModel.onEvent(CreateProfileUiEvent.CountrySelected(it)) },
            onDismiss = { viewModel.onEvent(CreateProfileUiEvent.CloseCountryPicker) },
        )
    }
}

@Composable
private fun CreateProfileContent(
    state: CreateProfileUiState,
    onEvent: (CreateProfileUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .safeDrawingPadding()
                .imePadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier =
                Modifier
                    .widthIn(max = 480.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(Spacing.xl),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            OnboardingStepHeader(step = 1)
            AnimatedAvatar(name = state.displayName, colorIndex = state.avatarColor)
            Text(stringResource(Res.string.profile_title), style = MaterialTheme.typography.headlineSmall)
            Text(
                stringResource(Res.string.profile_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedTextField(
                value = state.displayName,
                onValueChange = { onEvent(CreateProfileUiEvent.DisplayNameChanged(it)) },
                label = { Text(stringResource(Res.string.profile_display_name)) },
                singleLine = true,
                keyboardOptions =
                    KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth(),
            )
            UsernameField(state = state, onEvent = onEvent)
            CountryField(state = state, onClick = { onEvent(CreateProfileUiEvent.OpenCountryPicker) })
            OutlinedTextField(
                value = state.university,
                onValueChange = { onEvent(CreateProfileUiEvent.UniversityChanged(it)) },
                label = { Text(stringResource(Res.string.profile_university)) },
                singleLine = true,
                keyboardOptions =
                    KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
                modifier = Modifier.fillMaxWidth(),
            )
            AvatarColorPicker(
                selected = state.avatarColor,
                onSelect = { onEvent(CreateProfileUiEvent.AvatarColorSelected(it)) },
            )
            state.error?.let { Text(it.message(), color = MaterialTheme.colorScheme.error) }
            LearnWallButton(
                text = stringResource(Res.string.action_continue),
                onClick = { onEvent(CreateProfileUiEvent.Submit) },
                enabled = state.canSubmit,
                loading = state.isSubmitting,
            )
        }
    }
}

@Composable
private fun UsernameField(
    state: CreateProfileUiState,
    onEvent: (CreateProfileUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val status = state.usernameStatus
    val isError =
        status in setOf(UsernameStatus.TooLong, UsernameStatus.InvalidCharacters, UsernameStatus.Taken)
    OutlinedTextField(
        value = state.username,
        onValueChange = { onEvent(CreateProfileUiEvent.UsernameChanged(it)) },
        label = { Text(stringResource(Res.string.profile_username)) },
        prefix = { Text("@") },
        singleLine = true,
        isError = isError,
        supportingText = usernameMessage(status)?.let { message -> { Text(stringResource(message)) } },
        trailingIcon =
            when (status) {
                UsernameStatus.Available -> {
                    {
                        Icon(
                            painterResource(Res.drawable.ic_check_circle_filled),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }

                UsernameStatus.Taken -> {
                    {
                        Icon(
                            painterResource(Res.drawable.ic_cancel_filled),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                        )
                    }
                }

                else -> {
                    null
                }
            },
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.None, imeAction = ImeAction.Next),
        modifier = modifier.fillMaxWidth(),
    )
}

private fun usernameMessage(status: UsernameStatus): StringResource? =
    when (status) {
        UsernameStatus.Empty -> null
        UsernameStatus.TooShort -> Res.string.profile_username_too_short
        UsernameStatus.TooLong -> Res.string.profile_username_too_long
        UsernameStatus.InvalidCharacters -> Res.string.profile_username_invalid
        UsernameStatus.Checking -> Res.string.profile_username_checking
        UsernameStatus.Available -> Res.string.profile_username_available
        UsernameStatus.Taken -> Res.string.profile_username_taken
        UsernameStatus.CheckFailed -> Res.string.profile_username_check_failed
    }

@Composable
private fun CountryField(
    state: CreateProfileUiState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.extraSmall,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        color = Color.Transparent,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = Spacing.lg, vertical = Spacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            val country = state.country
            if (country != null) CountryFlag(countryCode = country.code)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    stringResource(Res.string.profile_country),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    country?.name ?: stringResource(Res.string.profile_country_choose),
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
            Icon(painterResource(Res.drawable.ic_expand_more), contentDescription = null)
        }
    }
}

@Composable
private fun AvatarColorPicker(
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Text(stringResource(Res.string.profile_avatar_color), style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            repeat(AVATAR_COLOR_COUNT) { index ->
                val description = stringResource(Res.string.profile_avatar_color_option, index + 1)
                Box(
                    modifier =
                        Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(paletteColor(index))
                            .border(
                                width = if (index == selected) 3.dp else 0.dp,
                                color = MaterialTheme.colorScheme.onSurface,
                                shape = CircleShape,
                            ).clickable { onSelect(index) }
                            .semantics {
                                contentDescription = description
                                this.selected = index == selected
                            },
                    contentAlignment = Alignment.Center,
                ) {
                    if (index == selected) {
                        Icon(painterResource(Res.drawable.ic_check), contentDescription = null, tint = Color.White)
                    }
                }
            }
        }
    }
}

/** The avatar preview bounces whenever the color or the initials change. */
@Composable
private fun AnimatedAvatar(
    name: String,
    colorIndex: Int,
    modifier: Modifier = Modifier,
) {
    val scale = remember { Animatable(1f) }
    val initials =
        name
            .trim()
            .split(" ")
            .filter { it.isNotEmpty() }
            .take(2)
            .joinToString("") { it.take(1) }
    LaunchedEffect(colorIndex, initials) {
        scale.snapTo(AVATAR_SQUASH)
        scale.animateTo(1f, spring(dampingRatio = 0.35f, stiffness = Spring.StiffnessMedium))
    }
    val ring by animateColorAsState(paletteColor(colorIndex).copy(alpha = 0.25f))
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(112.dp).clip(CircleShape).background(ring),
    ) {
        Avatar(
            name = name,
            colorIndex = colorIndex,
            size = 92.dp,
            textStyle = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.scale(scale.value),
        )
    }
}

private const val AVATAR_SQUASH = 0.85f

@Preview
@Composable
private fun CreateProfileContentPreview() {
    LearnWallTheme {
        CreateProfileContent(
            state =
                CreateProfileUiState(
                    displayName = "Lucía Pérez",
                    username = "lucia",
                    usernameStatus = UsernameStatus.Available,
                    country = CountryCatalog.find("AR"),
                ),
            onEvent = {},
        )
    }
}
