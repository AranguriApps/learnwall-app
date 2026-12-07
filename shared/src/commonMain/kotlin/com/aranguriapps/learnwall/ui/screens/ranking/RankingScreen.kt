package com.aranguriapps.learnwall.ui.screens.ranking

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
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
import com.aranguriapps.learnwall.ui.components.CelebrationOverlay
import com.aranguriapps.learnwall.ui.components.CelebrationSpec
import com.aranguriapps.learnwall.ui.components.ConfettiBurst
import com.aranguriapps.learnwall.ui.components.EmptyState
import com.aranguriapps.learnwall.ui.components.ErrorState
import com.aranguriapps.learnwall.ui.components.LeaderboardRow
import com.aranguriapps.learnwall.ui.components.Podium
import com.aranguriapps.learnwall.ui.components.PopIn
import com.aranguriapps.learnwall.ui.components.Skeleton
import com.aranguriapps.learnwall.ui.components.flagEmoji
import com.aranguriapps.learnwall.ui.screens.feed.ScreenHeader
import com.aranguriapps.learnwall.ui.screens.settings.HowPointsWorkDialog
import com.aranguriapps.learnwall.ui.theme.LearnWallTheme
import com.aranguriapps.learnwall.ui.theme.PillShape
import com.aranguriapps.learnwall.ui.theme.Spacing
import com.aranguriapps.learnwall.ui.theme.amberContainer
import com.aranguriapps.learnwall.ui.theme.onAmberContainer
import kotlinx.coroutines.delay
import learnwall.shared.generated.resources.Res
import learnwall.shared.generated.resources.celebration_first_country
import learnwall.shared.generated.resources.celebration_first_global
import learnwall.shared.generated.resources.celebration_first_title
import learnwall.shared.generated.resources.celebration_keep_going
import learnwall.shared.generated.resources.ic_help
import learnwall.shared.generated.resources.ic_leaderboard
import learnwall.shared.generated.resources.ic_leaderboard_filled
import learnwall.shared.generated.resources.ranking_all_time
import learnwall.shared.generated.resources.ranking_empty
import learnwall.shared.generated.resources.ranking_global
import learnwall.shared.generated.resources.ranking_podium_banner
import learnwall.shared.generated.resources.ranking_title
import learnwall.shared.generated.resources.ranking_week
import learnwall.shared.generated.resources.ranking_you
import learnwall.shared.generated.resources.settings_how_points
import org.jetbrains.compose.resources.getString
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

private const val PODIUM_RANKS = 3
private const val RANK_STAGGER_MS = 45L
private const val RANK_STAGGER_ROWS = 10
private const val RANK_INTRO_MS = 900L

@Composable
private fun RankingContent(
    state: RankingUiState,
    onEvent: (RankingUiEvent) -> Unit,
    onPersonClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showRules by remember { mutableStateOf(false) }
    var celebrated by remember { mutableStateOf(emptySet<Pair<Boolean, LeaderboardPeriod>>()) }
    var celebration by remember { mutableStateOf<CelebrationSpec?>(null) }
    var podiumBurst by remember { mutableStateOf<Pair<Boolean, LeaderboardPeriod>?>(null) }
    val myRank = state.me?.rank?.takeIf { !state.isLoading }
    var introView by remember { mutableStateOf<Pair<Boolean, LeaderboardPeriod>?>(null) }
    LaunchedEffect(state.countryScope, state.period, state.isLoading) {
        if (state.isLoading) return@LaunchedEffect
        delay(RANK_INTRO_MS)
        introView = state.countryScope to state.period
    }
    val countryName = state.myCountry?.let { CountryCatalog.find(it)?.name ?: it }
    LaunchedEffect(myRank, state.countryScope, state.period) {
        val view = state.countryScope to state.period
        if (myRank == null || myRank > PODIUM_RANKS || view in celebrated) return@LaunchedEffect
        celebrated = celebrated + view
        if (myRank == 1) {
            celebration =
                CelebrationSpec(
                    icon = Res.drawable.ic_leaderboard_filled,
                    title = getString(Res.string.celebration_first_title),
                    message =
                        if (state.countryScope && countryName != null) {
                            getString(Res.string.celebration_first_country, countryName)
                        } else {
                            getString(Res.string.celebration_first_global)
                        },
                )
        } else {
            podiumBurst = view
        }
    }
    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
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
                            if (myRank != null && myRank <= PODIUM_RANKS) {
                                item { PodiumBanner(rank = myRank) }
                            }
                            item {
                                Podium(
                                    top = state.podium,
                                    currentUserId = state.myId,
                                    onPersonClick = { onPersonClick(it.username) },
                                    modifier = Modifier.padding(bottom = Spacing.lg),
                                )
                            }
                            itemsIndexed(
                                state.rest,
                                key = { _, entry -> "${state.countryScope}-${state.period}-${entry.author.id}" },
                            ) { index, entry ->
                                PopIn(
                                    enabled = introView != (state.countryScope to state.period),
                                    delayMillis = RANK_STAGGER_MS * index.coerceAtMost(RANK_STAGGER_ROWS),
                                ) {
                                    LeaderboardRow(
                                        entry = entry,
                                        isMe = entry.author.id == state.myId,
                                        onClick = { onPersonClick(entry.author.username) },
                                    )
                                }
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
        podiumBurst?.let {
            ConfettiBurst(
                modifier = Modifier.matchParentSize(),
                key = it,
                origin = Offset(0.5f, 0.35f),
            )
        }
        CelebrationOverlay(
            spec = celebration,
            actionText = stringResource(Res.string.celebration_keep_going),
            onDismiss = { celebration = null },
        )
    }
    if (showRules) HowPointsWorkDialog(onDismiss = { showRules = false })
}

@Composable
private fun PodiumBanner(
    rank: Int,
    modifier: Modifier = Modifier,
) {
    val scale = remember { Animatable(0.4f) }
    LaunchedEffect(rank) {
        scale.snapTo(0.4f)
        scale.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMediumLow))
    }
    Box(modifier = modifier.fillMaxWidth().padding(bottom = Spacing.sm), contentAlignment = Alignment.Center) {
        Surface(
            shape = PillShape,
            color = MaterialTheme.colorScheme.amberContainer,
            modifier = Modifier.scale(scale.value),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                modifier = Modifier.padding(horizontal = Spacing.lg, vertical = Spacing.sm),
            ) {
                Icon(
                    painterResource(Res.drawable.ic_leaderboard_filled),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    stringResource(Res.string.ranking_podium_banner, rank),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onAmberContainer,
                )
            }
        }
    }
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
