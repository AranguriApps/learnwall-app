package com.aranguriapps.learnwall.ui.screens.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aranguriapps.learnwall.core.currentPlatform
import com.aranguriapps.learnwall.domain.model.UserProfile
import com.aranguriapps.learnwall.ui.components.AppLogo
import com.aranguriapps.learnwall.ui.components.Avatar
import com.aranguriapps.learnwall.ui.components.CountryFlag
import com.aranguriapps.learnwall.ui.components.LearnWallButton
import com.aranguriapps.learnwall.ui.theme.LearnWallTheme
import com.aranguriapps.learnwall.ui.theme.PillShape
import com.aranguriapps.learnwall.ui.theme.Spacing
import learnwall.shared.generated.resources.Res
import learnwall.shared.generated.resources.about_contest_body
import learnwall.shared.generated.resources.about_contest_title
import learnwall.shared.generated.resources.about_github
import learnwall.shared.generated.resources.about_linkedin
import learnwall.shared.generated.resources.about_stack_title
import learnwall.shared.generated.resources.about_tagline
import learnwall.shared.generated.resources.about_version
import learnwall.shared.generated.resources.action_back
import learnwall.shared.generated.resources.action_cancel
import learnwall.shared.generated.resources.action_sign_out
import learnwall.shared.generated.resources.app_name
import learnwall.shared.generated.resources.ic_arrow_back
import learnwall.shared.generated.resources.ic_auto_awesome
import learnwall.shared.generated.resources.ic_check_circle_filled
import learnwall.shared.generated.resources.ic_chevron_right
import learnwall.shared.generated.resources.ic_close
import learnwall.shared.generated.resources.ic_edit
import learnwall.shared.generated.resources.ic_help
import learnwall.shared.generated.resources.ic_lightbulb_filled
import learnwall.shared.generated.resources.ic_local_fire_department_filled
import learnwall.shared.generated.resources.ic_logout
import learnwall.shared.generated.resources.ic_menu_book
import learnwall.shared.generated.resources.ic_psychiatry
import learnwall.shared.generated.resources.ic_school
import learnwall.shared.generated.resources.points_rule_bonus_body
import learnwall.shared.generated.resources.points_rule_bonus_title
import learnwall.shared.generated.resources.points_rule_daily_body
import learnwall.shared.generated.resources.points_rule_daily_title
import learnwall.shared.generated.resources.points_rule_footer
import learnwall.shared.generated.resources.points_rule_missed_body
import learnwall.shared.generated.resources.points_rule_missed_title
import learnwall.shared.generated.resources.points_rule_recall_body
import learnwall.shared.generated.resources.points_rule_recall_title
import learnwall.shared.generated.resources.science_generation_body
import learnwall.shared.generated.resources.science_generation_title
import learnwall.shared.generated.resources.science_metacognition_body
import learnwall.shared.generated.resources.science_metacognition_title
import learnwall.shared.generated.resources.science_retrieval_body
import learnwall.shared.generated.resources.science_retrieval_title
import learnwall.shared.generated.resources.science_spacing_body
import learnwall.shared.generated.resources.science_spacing_title
import learnwall.shared.generated.resources.settings_about
import learnwall.shared.generated.resources.settings_about_subtitle
import learnwall.shared.generated.resources.settings_footer
import learnwall.shared.generated.resources.settings_how_points
import learnwall.shared.generated.resources.settings_how_points_subtitle
import learnwall.shared.generated.resources.settings_made_with
import learnwall.shared.generated.resources.settings_science
import learnwall.shared.generated.resources.settings_science_subtitle
import learnwall.shared.generated.resources.settings_section_about
import learnwall.shared.generated.resources.settings_section_account
import learnwall.shared.generated.resources.settings_section_learning
import learnwall.shared.generated.resources.settings_sign_out_confirm_body
import learnwall.shared.generated.resources.settings_sign_out_confirm_title
import learnwall.shared.generated.resources.settings_sign_out_subtitle
import learnwall.shared.generated.resources.settings_title
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private const val APP_VERSION = "1.0.0"
private const val LINKEDIN_URL = "https://www.linkedin.com/in/jonathan-aranguri/"
private const val GITHUB_URL = "https://github.com/AranguriApps/learnwall-app"
private val techStack =
    listOf(
        "Kotlin Multiplatform",
        "Compose Multiplatform",
        "Koin",
        "Ktor",
        "kotlinx.serialization",
        "Supabase",
        "Gemini",
    )

private enum class SettingsSheet { Points, Science, About }

@Composable
fun SettingsScreen(
    onSignedOut: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val currentOnSignedOut by rememberUpdatedState(onSignedOut)
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                SettingsEffect.SignedOut -> currentOnSignedOut()
            }
        }
    }
    SettingsContent(state = state, onEvent = viewModel::onEvent, onBack = onBack, modifier = modifier)
}

/** How points work, as a sheet. Shared with the ranking screen. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HowPointsWorkDialog(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    InfoSheet(title = Res.string.settings_how_points, onDismiss = onDismiss, modifier = modifier) {
        RuleRow(
            Res.drawable.ic_check_circle_filled,
            "+10",
            Res.string.points_rule_daily_title,
            Res.string.points_rule_daily_body,
            MaterialTheme.colorScheme.primary,
        )
        RuleRow(
            Res.drawable.ic_close,
            "−5",
            Res.string.points_rule_missed_title,
            Res.string.points_rule_missed_body,
            MaterialTheme.colorScheme.error,
        )
        RuleRow(
            Res.drawable.ic_local_fire_department_filled,
            "+20",
            Res.string.points_rule_bonus_title,
            Res.string.points_rule_bonus_body,
            MaterialTheme.colorScheme.secondary,
        )
        RuleRow(
            Res.drawable.ic_lightbulb_filled,
            "+2",
            Res.string.points_rule_recall_title,
            Res.string.points_rule_recall_body,
            MaterialTheme.colorScheme.tertiary,
        )
        Text(
            stringResource(Res.string.points_rule_footer),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SettingsContent(
    state: SettingsUiState,
    onEvent: (SettingsUiEvent) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var sheet by remember { mutableStateOf<SettingsSheet?>(null) }
    var confirmSignOut by remember { mutableStateOf(false) }
    Box(modifier = modifier.fillMaxSize().safeDrawingPadding(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier =
                Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(
                        painterResource(Res.drawable.ic_arrow_back),
                        contentDescription = stringResource(Res.string.action_back),
                    )
                }
                Text(stringResource(Res.string.settings_title), style = MaterialTheme.typography.headlineSmall)
            }
            state.profile?.let { ProfileCard(it) }
            SettingsSection(Res.string.settings_section_learning) {
                SettingsRow(
                    icon = Res.drawable.ic_help,
                    tint = MaterialTheme.colorScheme.secondary,
                    title = Res.string.settings_how_points,
                    subtitle = Res.string.settings_how_points_subtitle,
                    onClick = { sheet = SettingsSheet.Points },
                )
                RowDivider()
                SettingsRow(
                    icon = Res.drawable.ic_psychiatry,
                    tint = MaterialTheme.colorScheme.tertiary,
                    title = Res.string.settings_science,
                    subtitle = Res.string.settings_science_subtitle,
                    onClick = { sheet = SettingsSheet.Science },
                )
            }
            SettingsSection(Res.string.settings_section_about) {
                SettingsRow(
                    icon = Res.drawable.ic_school,
                    tint = MaterialTheme.colorScheme.primary,
                    title = Res.string.settings_about,
                    subtitle = Res.string.settings_about_subtitle,
                    onClick = { sheet = SettingsSheet.About },
                )
            }
            SettingsSection(Res.string.settings_section_account) {
                SettingsRow(
                    icon = Res.drawable.ic_logout,
                    tint = MaterialTheme.colorScheme.error,
                    title = Res.string.action_sign_out,
                    subtitle = Res.string.settings_sign_out_subtitle,
                    onClick = { confirmSignOut = true },
                    destructive = true,
                )
            }
            SettingsFooter(modifier = Modifier.fillMaxWidth().padding(top = Spacing.sm))
        }
    }
    when (sheet) {
        SettingsSheet.Points -> HowPointsWorkDialog(onDismiss = { sheet = null })
        SettingsSheet.Science -> ScienceSheet(onDismiss = { sheet = null })
        SettingsSheet.About -> AboutSheet(onDismiss = { sheet = null })
        null -> Unit
    }
    if (confirmSignOut) {
        AlertDialog(
            onDismissRequest = { confirmSignOut = false },
            title = { Text(stringResource(Res.string.settings_sign_out_confirm_title)) },
            text = { Text(stringResource(Res.string.settings_sign_out_confirm_body)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmSignOut = false
                        onEvent(SettingsUiEvent.SignOut)
                    },
                ) {
                    Text(stringResource(Res.string.action_sign_out), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmSignOut = false }) { Text(stringResource(Res.string.action_cancel)) }
            },
        )
    }
}

@Composable
private fun ProfileCard(
    profile: UserProfile,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(Spacing.lg),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.lg),
        ) {
            Avatar(name = profile.displayName, colorIndex = profile.avatarColor, size = 56.dp)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(profile.displayName, style = MaterialTheme.typography.titleMedium)
                Text(
                    "@${profile.username}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                profile.university?.let {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
                    ) {
                        CountryFlag(profile.countryCode)
                        Text(
                            it,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSection(
    title: StringResource,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Text(
            stringResource(title).uppercase(),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = Spacing.xs),
        )
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column { content() }
        }
    }
}

@Composable
private fun RowDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(modifier = modifier.padding(start = 72.dp), color = MaterialTheme.colorScheme.outlineVariant)
}

@Composable
private fun SettingsRow(
    icon: DrawableResource,
    tint: Color,
    title: StringResource,
    subtitle: StringResource,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    destructive: Boolean = false,
) {
    Row(
        modifier = modifier.fillMaxWidth().clickable(onClick = onClick).padding(Spacing.lg),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.lg),
    ) {
        IconBadge(icon = icon, tint = tint)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                stringResource(title),
                style = MaterialTheme.typography.titleMedium,
                color = if (destructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
            )
            Text(
                stringResource(subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (!destructive) {
            Icon(
                painterResource(Res.drawable.ic_chevron_right),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun IconBadge(
    icon: DrawableResource,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(40.dp).background(tint.copy(alpha = 0.14f), RoundedCornerShape(12.dp)),
    ) {
        Icon(painterResource(icon), contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
    }
}

@Composable
private fun SettingsFooter(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.xs),
    ) {
        AppLogo(size = 28.dp)
        Text(
            stringResource(Res.string.settings_footer, APP_VERSION, currentPlatform.name),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            stringResource(Res.string.settings_made_with),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InfoSheet(
    title: StringResource,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = modifier,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = Spacing.xl)
                    .padding(bottom = Spacing.xl)
                    .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg),
        ) {
            Text(stringResource(title), style = MaterialTheme.typography.headlineSmall)
            content()
        }
    }
}

@Composable
private fun RuleRow(
    icon: DrawableResource,
    value: String,
    title: StringResource,
    body: StringResource,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Spacing.lg),
        verticalAlignment = Alignment.Top,
    ) {
        IconBadge(icon = icon, tint = tint)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(title),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = tint)
            }
            Text(
                stringResource(body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ScienceSheet(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    InfoSheet(title = Res.string.settings_science, onDismiss = onDismiss, modifier = modifier) {
        ScienceRow(
            Res.drawable.ic_local_fire_department_filled,
            Res.string.science_spacing_title,
            Res.string.science_spacing_body,
            MaterialTheme.colorScheme.secondary,
        )
        ScienceRow(
            Res.drawable.ic_lightbulb_filled,
            Res.string.science_retrieval_title,
            Res.string.science_retrieval_body,
            MaterialTheme.colorScheme.tertiary,
        )
        ScienceRow(
            Res.drawable.ic_edit,
            Res.string.science_generation_title,
            Res.string.science_generation_body,
            MaterialTheme.colorScheme.primary,
        )
        ScienceRow(
            Res.drawable.ic_menu_book,
            Res.string.science_metacognition_title,
            Res.string.science_metacognition_body,
            MaterialTheme.colorScheme.error,
        )
    }
}

@Composable
private fun ScienceRow(
    icon: DrawableResource,
    title: StringResource,
    body: StringResource,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.lg)) {
        IconBadge(icon = icon, tint = tint)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(stringResource(title), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AboutSheet(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uriHandler = LocalUriHandler.current
    InfoSheet(title = Res.string.settings_about, onDismiss = onDismiss, modifier = modifier) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            AppLogo(size = 72.dp)
            Text(
                stringResource(Res.string.app_name),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = Spacing.md),
            )
            Text(
                stringResource(Res.string.about_tagline),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                stringResource(Res.string.about_version, APP_VERSION, currentPlatform.name),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = Spacing.xs),
            )
        }
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.tertiaryContainer,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                ) {
                    Icon(
                        painterResource(Res.drawable.ic_auto_awesome),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        stringResource(Res.string.about_contest_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                }
                Text(
                    stringResource(Res.string.about_contest_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                )
            }
        }
        LearnWallButton(
            text = stringResource(Res.string.about_linkedin),
            onClick = { uriHandler.openUri(LINKEDIN_URL) },
            containerColor = LinkedInBlue,
            contentColor = Color.White,
        )
        LearnWallButton(
            text = stringResource(Res.string.about_github),
            onClick = { uriHandler.openUri(GITHUB_URL) },
            outlined = true,
        )
        Text(stringResource(Res.string.about_stack_title), style = MaterialTheme.typography.titleSmall)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            techStack.forEach { tech ->
                Text(
                    tech,
                    style = MaterialTheme.typography.labelMedium,
                    modifier =
                        Modifier
                            .background(MaterialTheme.colorScheme.surfaceContainer, PillShape)
                            .padding(horizontal = Spacing.md, vertical = Spacing.xs),
                )
            }
        }
    }
}

private val LinkedInBlue = Color(0xFF0A66C2)

@Preview
@Composable
private fun SettingsContentPreview() {
    LearnWallTheme { SettingsContent(state = SettingsUiState(), onEvent = {}, onBack = {}) }
}
