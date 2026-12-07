package com.aranguriapps.learnwall.ui.screens.ranking

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aranguriapps.learnwall.core.currentPlatform
import com.aranguriapps.learnwall.core.formatThousands
import com.aranguriapps.learnwall.domain.model.Author
import com.aranguriapps.learnwall.domain.model.CountryCatalog
import com.aranguriapps.learnwall.domain.model.LeaderboardEntry
import com.aranguriapps.learnwall.domain.model.LeaderboardPeriod
import com.aranguriapps.learnwall.ui.common.message
import com.aranguriapps.learnwall.ui.components.Avatar
import com.aranguriapps.learnwall.ui.components.EmptyState
import com.aranguriapps.learnwall.ui.components.ErrorState
import com.aranguriapps.learnwall.ui.components.LeaderboardRow
import com.aranguriapps.learnwall.ui.components.Podium
import com.aranguriapps.learnwall.ui.components.Skeleton
import com.aranguriapps.learnwall.ui.components.flagEmoji
import com.aranguriapps.learnwall.ui.screens.feed.ScreenHeader
import com.aranguriapps.learnwall.ui.screens.settings.HowPointsWorkDialog
import com.aranguriapps.learnwall.ui.theme.LearnWallTheme
import com.aranguriapps.learnwall.ui.theme.Spacing
import learnwall.shared.generated.resources.Res
import learnwall.shared.generated.resources.ic_help
import learnwall.shared.generated.resources.ic_leaderboard
import learnwall.shared.generated.resources.ranking_all_time
import learnwall.shared.generated.resources.ranking_empty
import learnwall.shared.generated.resources.ranking_global
import learnwall.shared.generated.resources.ranking_title
import learnwall.shared.generated.resources.ranking_week
import learnwall.shared.generated.resources.ranking_you
import learnwall.shared.generated.resources.settings_how_points
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun RankingScreen(
    onPersonClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RankingViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    RankingContent(state = state, onEvent = viewModel::onEvent, onPersonClick = onPersonClick, modifier = modifier)
}

@Composable
private fun RankingContent(
    state: RankingUiState,
    onEvent: (RankingUiEvent) -> Unit,
    onPersonClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showRules by remember { mutableStateOf(false) }
    Column(modifier = modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Column(Modifier.widthIn(max = Spacing.maxContentWidth).weight(1f)) {
            ScreenHeader(stringResource(Res.string.ranking_title))
            RankingFilters(state = state, onEvent = onEvent, modifier = Modifier.padding(horizontal = Spacing.lg))
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(Spacing.lg),
                verticalArrangement = Arrangement.spacedBy(Spacing.xs),
            ) {
                when {
                    state.isLoading -> {
                        items(6) { Skeleton(height = 40.dp, modifier = Modifier.padding(vertical = Spacing.xs)) }
                    }

                    state.error != null -> {
                        item { ErrorState(state.error.message(), onRetry = { onEvent(RankingUiEvent.Retry) }) }
                    }

                    state.entries.isEmpty() -> {
                        item {
                            EmptyState(
                                Res.drawable.ic_leaderboard,
                                stringResource(Res.string.ranking_title),
                                stringResource(Res.string.ranking_empty),
                            )
                        }
                    }

                    else -> {
                        item {
                            Podium(
                                top = state.podium,
                                currentUserId = state.myId,
                                onPersonClick = { onPersonClick(it.username) },
                                modifier = Modifier.padding(bottom = Spacing.lg),
                            )
                        }
                        items(state.rest, key = { it.author.id }) { entry ->
                            LeaderboardRow(
                                entry = entry,
                                isMe = entry.author.id == state.myId,
                                onClick = { onPersonClick(entry.author.username) },
                            )
                        }
                    }
                }
                item {
                    TextButton(onClick = { showRules = true }, modifier = Modifier.fillMaxWidth()) {
                        Icon(painterResource(Res.drawable.ic_help), contentDescription = null)
                        Text(
                            stringResource(Res.string.settings_how_points),
                            modifier = Modifier.padding(start = Spacing.sm),
                        )
                    }
                }
            }
        }
        state.me?.takeIf { !state.isLoading }?.let { me -> MyPositionBar(me) }
    }
    if (showRules) HowPointsWorkDialog(onDismiss = { showRules = false })
}

@Composable
private fun RankingFilters(
    state: RankingUiState,
    onEvent: (RankingUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(
                selected = !state.countryScope,
                onClick = { onEvent(RankingUiEvent.ScopeChanged(country = false)) },
                shape = SegmentedButtonDefaults.itemShape(0, 2),
            ) { Text(stringResource(Res.string.ranking_global)) }
            val code = state.myCountry
            if (code != null) {
                val name = CountryCatalog.find(code)?.name ?: code
                SegmentedButton(
                    selected = state.countryScope,
                    onClick = { onEvent(RankingUiEvent.ScopeChanged(country = true)) },
                    shape = SegmentedButtonDefaults.itemShape(1, 2),
                ) { Text(if (currentPlatform.supportsFlagEmoji) "${flagEmoji(code)} $name" else name, maxLines = 1) }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            FilterChip(
                selected = state.period == LeaderboardPeriod.AllTime,
                onClick = { onEvent(RankingUiEvent.PeriodChanged(LeaderboardPeriod.AllTime)) },
                label = { Text(stringResource(Res.string.ranking_all_time)) },
            )
            FilterChip(
                selected = state.period == LeaderboardPeriod.Week,
                onClick = { onEvent(RankingUiEvent.PeriodChanged(LeaderboardPeriod.Week)) },
                label = { Text(stringResource(Res.string.ranking_week)) },
            )
        }
    }
}

@Composable
private fun MyPositionBar(
    me: LeaderboardEntry,
    modifier: Modifier = Modifier,
) {
    Surface(color = MaterialTheme.colorScheme.primaryContainer, modifier = modifier.fillMaxWidth()) {
        Box(contentAlignment = Alignment.Center) {
            Row(
                modifier =
                    Modifier
                        .widthIn(
                            max = Spacing.maxContentWidth,
                        ).fillMaxWidth()
                        .padding(horizontal = Spacing.xl, vertical = Spacing.md),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                Avatar(name = me.author.displayName, colorIndex = me.author.avatarColor, size = 32.dp)
                Text(
                    stringResource(Res.string.ranking_you, me.rank, me.points.formatThousands()),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }
    }
}

@Preview
@Composable
private fun RankingContentPreview() {
    val people =
        (1..6).map {
            LeaderboardEntry(
                it,
                Author("$it", "user$it", "Learner $it", "AR", it),
                600 - it * 40,
                10 - it,
            )
        }
    LearnWallTheme {
        RankingContent(
            state = RankingUiState(myId = "5", myCountry = "AR", isLoading = false, entries = people),
            onEvent = {},
            onPersonClick = {},
        )
    }
}
