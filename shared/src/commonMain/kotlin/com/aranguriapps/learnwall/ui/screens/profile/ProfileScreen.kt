package com.aranguriapps.learnwall.ui.screens.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aranguriapps.learnwall.core.formatThousands
import com.aranguriapps.learnwall.domain.model.Author
import com.aranguriapps.learnwall.domain.model.CountryCatalog
import com.aranguriapps.learnwall.domain.model.PublicProfile
import com.aranguriapps.learnwall.domain.model.UserStats
import com.aranguriapps.learnwall.ui.common.message
import com.aranguriapps.learnwall.ui.components.ActivityHeatmap
import com.aranguriapps.learnwall.ui.components.Avatar
import com.aranguriapps.learnwall.ui.components.CountryFlag
import com.aranguriapps.learnwall.ui.components.EmptyState
import com.aranguriapps.learnwall.ui.components.EntryCard
import com.aranguriapps.learnwall.ui.components.ErrorState
import com.aranguriapps.learnwall.ui.components.FollowButton
import com.aranguriapps.learnwall.ui.components.SkeletonCard
import com.aranguriapps.learnwall.ui.components.StatTile
import com.aranguriapps.learnwall.ui.components.rememberCountUp
import com.aranguriapps.learnwall.ui.theme.LearnWallTheme
import com.aranguriapps.learnwall.ui.theme.Spacing
import com.aranguriapps.learnwall.ui.theme.paletteColor
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import learnwall.shared.generated.resources.Res
import learnwall.shared.generated.resources.action_back
import learnwall.shared.generated.resources.followers_count
import learnwall.shared.generated.resources.following_count
import learnwall.shared.generated.resources.ic_arrow_back
import learnwall.shared.generated.resources.ic_auto_awesome
import learnwall.shared.generated.resources.ic_check_circle_filled
import learnwall.shared.generated.resources.ic_local_fire_department_filled
import learnwall.shared.generated.resources.ic_menu_book
import learnwall.shared.generated.resources.ic_settings
import learnwall.shared.generated.resources.profile_active_days
import learnwall.shared.generated.resources.profile_activity
import learnwall.shared.generated.resources.profile_all
import learnwall.shared.generated.resources.profile_not_found
import learnwall.shared.generated.resources.profile_points
import learnwall.shared.generated.resources.profile_settings
import learnwall.shared.generated.resources.profile_streak
import learnwall.shared.generated.resources.profile_wall
import learnwall.shared.generated.resources.profile_wall_empty
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import kotlin.time.Clock

private const val LOAD_MORE_THRESHOLD = 3
private val HEADER_BAND_HEIGHT = 112.dp

/** Own profile when [username] is null (with settings), someone else's otherwise (with follow and back). */
@Composable
fun ProfileScreen(
    username: String?,
    onPersonClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    onSettingsClick: () -> Unit = {},
    onSubjectClick: (String) -> Unit = {},
    viewModel: ProfileViewModel = koinViewModel(key = "profile-$username") { parametersOf(username) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ProfileContent(
        state = state,
        onEvent = viewModel::onEvent,
        onPersonClick = onPersonClick,
        onBack = onBack,
        onSettingsClick = onSettingsClick,
        onSubjectClick = onSubjectClick,
        modifier = modifier,
    )
}

@Composable
private fun ProfileContent(
    state: ProfileUiState,
    onEvent: (ProfileUiEvent) -> Unit,
    onPersonClick: (String) -> Unit,
    onBack: (() -> Unit)?,
    onSettingsClick: () -> Unit,
    onSubjectClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val content = state.content
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = Spacing.maxContentWidth).fillMaxSize(),
            contentPadding = PaddingValues(Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg),
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (onBack != null) {
                        IconButton(onClick = onBack) {
                            Icon(
                                painterResource(Res.drawable.ic_arrow_back),
                                contentDescription = stringResource(Res.string.action_back),
                            )
                        }
                    }
                    Box(Modifier.weight(1f))
                    if (content?.isMe == true) {
                        IconButton(onClick = onSettingsClick) {
                            Icon(
                                painterResource(Res.drawable.ic_settings),
                                contentDescription = stringResource(Res.string.profile_settings),
                            )
                        }
                    }
                }
            }
            when {
                state.isLoading -> {
                    items(3) { SkeletonCard() }
                }

                content == null -> {
                    item {
                        ErrorState(
                            message =
                                if (state.notFound) {
                                    stringResource(
                                        Res.string.profile_not_found,
                                    )
                                } else {
                                    state.error?.message().orEmpty()
                                },
                            onRetry = { onEvent(ProfileUiEvent.Refresh) },
                        )
                    }
                }

                else -> {
                    item {
                        ProfileHeader(
                            profile = content.profile,
                            isMe = content.isMe,
                            onFollowClick = { onEvent(ProfileUiEvent.ToggleFollow) },
                        )
                    }
                    item { StatsRow(content.stats) }
                    item {
                        Surface(
                            shape = MaterialTheme.shapes.large,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            color = MaterialTheme.colorScheme.surface,
                        ) {
                            Column(
                                Modifier.padding(Spacing.lg),
                                verticalArrangement = Arrangement.spacedBy(Spacing.md),
                            ) {
                                Text(
                                    stringResource(Res.string.profile_activity),
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                ActivityHeatmap(
                                    counts = content.activity,
                                    today = Clock.System.todayIn(TimeZone.currentSystemDefault()),
                                )
                            }
                        }
                    }
                    item { Text(stringResource(Res.string.profile_wall), style = MaterialTheme.typography.titleMedium) }
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                            item {
                                FilterChip(
                                    selected = state.selectedSubjectId == null,
                                    onClick = { onEvent(ProfileUiEvent.SubjectSelected(null)) },
                                    label = { Text(stringResource(Res.string.profile_all)) },
                                )
                            }
                            items(content.subjects, key = { it.id }) { subject ->
                                FilterChip(
                                    selected = state.selectedSubjectId == subject.id,
                                    onClick = {
                                        if (content.isMe && state.selectedSubjectId == subject.id) {
                                            onSubjectClick(subject.id)
                                        } else {
                                            onEvent(ProfileUiEvent.SubjectSelected(subject.id))
                                        }
                                    },
                                    label = { Text(subject.name) },
                                    leadingIcon = {
                                        Box(Modifier.size(8.dp).background(paletteColor(subject.color), CircleShape))
                                    },
                                )
                            }
                        }
                    }
                    if (state.entries.isEmpty() && !state.entriesLoading) {
                        item {
                            EmptyState(
                                icon = Res.drawable.ic_menu_book,
                                title = stringResource(Res.string.profile_wall),
                                body = stringResource(Res.string.profile_wall_empty),
                            )
                        }
                    }
                    items(state.entries, key = { it.entryId }) { item ->
                        val index = state.entries.indexOf(item)
                        if (index >=
                            state.entries.size - LOAD_MORE_THRESHOLD
                        ) {
                            LoadMoreTrigger { onEvent(ProfileUiEvent.LoadMore) }
                        }
                        EntryCard(
                            item = item,
                            onAuthorClick = {
                                if (item.author.username !=
                                    content.profile.author.username
                                ) {
                                    onPersonClick(item.author.username)
                                }
                            },
                            onReactClick = { onEvent(ProfileUiEvent.ToggleReaction(item.entryId)) },
                        )
                    }
                    if (state.entriesLoading) {
                        item {
                            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LoadMoreTrigger(onTrigger: () -> Unit) {
    val current by rememberUpdatedState(onTrigger)
    LaunchedEffect(Unit) { current() }
}

@Composable
private fun ProfileHeader(
    profile: PublicProfile,
    isMe: Boolean,
    onFollowClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val author = profile.author
    val accent = paletteColor(author.avatarColor)
    val country = CountryCatalog.find(author.countryCode)?.name
    val location = listOfNotNull(country, profile.university).joinToString(" · ")
    Box(modifier = modifier.fillMaxWidth()) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(HEADER_BAND_HEIGHT)
                .clip(MaterialTheme.shapes.extraLarge)
                .background(
                    Brush.verticalGradient(listOf(accent.copy(alpha = 0.42f), accent.copy(alpha = 0.06f))),
                ),
        )
        Column(
            modifier = Modifier.fillMaxWidth().padding(top = HEADER_BAND_HEIGHT - 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.xs),
        ) {
            Avatar(
                name = author.displayName,
                colorIndex = author.avatarColor,
                size = 96.dp,
                textStyle = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.border(4.dp, MaterialTheme.colorScheme.background, CircleShape),
            )
            Text(
                author.displayName,
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(top = Spacing.sm),
            )
            Text(
                "@${author.username}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
            ) {
                CountryFlag(author.countryCode)
                Text(
                    location,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                "${stringResource(
                    Res.string.followers_count,
                    profile.followers,
                )} · ${stringResource(Res.string.following_count, profile.following)}",
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(top = Spacing.xs),
            )
            if (!isMe) {
                FollowButton(
                    following = profile.isFollowing,
                    onClick = onFollowClick,
                    modifier = Modifier.padding(top = Spacing.sm).widthIn(min = 140.dp),
                )
            }
        }
    }
}

@Composable
private fun StatsRow(
    stats: UserStats,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        StatTile(
            value = rememberCountUp(stats.score).formatThousands(),
            label = stringResource(Res.string.profile_points),
            icon = Res.drawable.ic_auto_awesome,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.weight(1f),
        )
        StatTile(
            value = rememberCountUp(stats.currentStreak).toString(),
            label = stringResource(Res.string.profile_streak),
            icon = Res.drawable.ic_local_fire_department_filled,
            tint = if (stats.loggedToday) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline,
            modifier = Modifier.weight(1f),
        )
        StatTile(
            value = rememberCountUp(stats.activeDays).toString(),
            label = stringResource(Res.string.profile_active_days),
            icon = Res.drawable.ic_check_circle_filled,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f),
        )
    }
}

@Preview
@Composable
private fun ProfileHeaderPreview() {
    LearnWallTheme {
        ProfileHeader(
            profile = PublicProfile(Author("1", "lucia_learns", "Lucía Fernández", "AR", 0), "UBA", 12, 8, false),
            isMe = false,
            onFollowClick = {},
        )
    }
}
