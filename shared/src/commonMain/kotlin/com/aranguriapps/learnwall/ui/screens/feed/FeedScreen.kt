package com.aranguriapps.learnwall.ui.screens.feed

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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aranguriapps.learnwall.domain.model.Author
import com.aranguriapps.learnwall.domain.model.CountryCatalog
import com.aranguriapps.learnwall.ui.common.message
import com.aranguriapps.learnwall.ui.components.EmptyState
import com.aranguriapps.learnwall.ui.components.EntryCard
import com.aranguriapps.learnwall.ui.components.ErrorState
import com.aranguriapps.learnwall.ui.components.FollowButton
import com.aranguriapps.learnwall.ui.components.PersonRow
import com.aranguriapps.learnwall.ui.components.PopIn
import com.aranguriapps.learnwall.ui.components.SkeletonCard
import com.aranguriapps.learnwall.ui.theme.LearnWallTheme
import com.aranguriapps.learnwall.ui.theme.Spacing
import kotlinx.coroutines.delay
import learnwall.shared.generated.resources.Res
import learnwall.shared.generated.resources.feed_empty_body
import learnwall.shared.generated.resources.feed_empty_title
import learnwall.shared.generated.resources.feed_end
import learnwall.shared.generated.resources.feed_search
import learnwall.shared.generated.resources.feed_suggestions
import learnwall.shared.generated.resources.feed_suggestions_global
import learnwall.shared.generated.resources.feed_title
import learnwall.shared.generated.resources.ic_dynamic_feed
import learnwall.shared.generated.resources.ic_search
import learnwall.shared.generated.resources.load_more_error
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private const val LOAD_MORE_THRESHOLD = 4

@Composable
fun FeedScreen(
    onPersonClick: (String) -> Unit,
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FeedViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    FeedContent(
        state = state,
        onEvent = viewModel::onEvent,
        onPersonClick = onPersonClick,
        onSearchClick = onSearchClick,
        modifier = modifier,
    )
}

/** Screen title row with optional trailing actions, shared by the main tabs. */
@Composable
fun ScreenHeader(
    title: String,
    modifier: Modifier = Modifier,
    actions: @Composable () -> Unit = {},
) {
    Row(
        modifier =
            modifier.fillMaxWidth().padding(
                start = Spacing.lg,
                end = Spacing.xs,
                top = Spacing.md,
                bottom = Spacing.xs,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
        actions()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
private const val FEED_INTRO_MS = 1000L
private const val FEED_STAGGER_MS = 80L

@Composable
private fun FeedContent(
    state: FeedUiState,
    onEvent: (FeedUiEvent) -> Unit,
    onPersonClick: (String) -> Unit,
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val currentOnEvent by rememberUpdatedState(onEvent)
    var introDone by remember { mutableStateOf(false) }
    LaunchedEffect(state.items.isNotEmpty()) {
        if (state.items.isEmpty()) return@LaunchedEffect
        delay(FEED_INTRO_MS)
        introDone = true
    }
    val nearEnd by remember {
        derivedStateOf {
            val last =
                listState.layoutInfo.visibleItemsInfo
                    .lastOrNull()
                    ?.index ?: 0
            last >= listState.layoutInfo.totalItemsCount - LOAD_MORE_THRESHOLD
        }
    }
    LaunchedEffect(nearEnd, state.items.size) {
        if (nearEnd && state.items.isNotEmpty()) currentOnEvent(FeedUiEvent.LoadMore)
    }
    Column(modifier = modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.widthIn(max = Spacing.maxContentWidth)) {
            ScreenHeader(stringResource(Res.string.feed_title)) {
                IconButton(onClick = onSearchClick) {
                    Icon(
                        painterResource(Res.drawable.ic_search),
                        contentDescription = stringResource(Res.string.feed_search),
                    )
                }
            }
        }
        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = { onEvent(FeedUiEvent.Refresh) },
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.widthIn(max = Spacing.maxContentWidth).fillMaxSize(),
                contentPadding = PaddingValues(Spacing.lg),
                verticalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                when {
                    state.isLoading -> {
                        items(3) { SkeletonCard() }
                    }

                    state.error != null && state.items.isEmpty() -> {
                        item { ErrorState(state.error.message(), onRetry = { onEvent(FeedUiEvent.Refresh) }) }
                    }

                    else -> {
                        if (state.suggestions.isNotEmpty()) {
                            item {
                                Suggestions(
                                    state = state,
                                    onEvent = onEvent,
                                    onPersonClick = onPersonClick,
                                    onSearchClick = onSearchClick,
                                )
                            }
                        }
                        itemsIndexed(state.items, key = { _, item -> item.entryId }) { index, item ->
                            PopIn(
                                enabled = !introDone,
                                delayMillis = FEED_STAGGER_MS * index,
                                modifier = Modifier.animateItem(),
                            ) {
                                EntryCard(
                                    item = item,
                                    onAuthorClick = { onPersonClick(item.author.username) },
                                    onReactClick = { onEvent(FeedUiEvent.ToggleReaction(item.entryId)) },
                                )
                            }
                        }
                        item { FeedFooter(state = state, onRetry = { onEvent(FeedUiEvent.LoadMore) }) }
                    }
                }
            }
        }
    }
}

@Composable
private fun Suggestions(
    state: FeedUiState,
    onEvent: (FeedUiEvent) -> Unit,
    onPersonClick: (String) -> Unit,
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(Spacing.lg)) {
            EmptyState(
                icon = Res.drawable.ic_dynamic_feed,
                title = stringResource(Res.string.feed_empty_title),
                body = stringResource(Res.string.feed_empty_body),
            )
            Text(
                text =
                    state.countryCode?.let { code ->
                        stringResource(Res.string.feed_suggestions, CountryCatalog.find(code)?.name ?: code)
                    } ?: stringResource(Res.string.feed_suggestions_global),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(vertical = Spacing.sm),
            )
            state.suggestions.forEach { person: Author ->
                PersonRow(
                    person = person,
                    onClick = { onPersonClick(person.username) },
                    trailing = {
                        FollowButton(
                            following = person.id in state.following,
                            onClick = { onEvent(FeedUiEvent.ToggleFollow(person.id)) },
                        )
                    },
                )
            }
            OutlinedButton(onClick = onSearchClick, modifier = Modifier.fillMaxWidth().padding(top = Spacing.md)) {
                Icon(
                    painterResource(Res.drawable.ic_search),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Text(stringResource(Res.string.feed_search), modifier = Modifier.padding(start = Spacing.sm))
            }
        }
    }
}

@Composable
private fun FeedFooter(
    state: FeedUiState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier.fillMaxWidth().padding(Spacing.lg), contentAlignment = Alignment.Center) {
        when {
            state.isLoadingMore -> {
                CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
            }

            state.loadMoreFailed -> {
                TextButton(onClick = onRetry) { Text(stringResource(Res.string.load_more_error)) }
            }

            state.endReached && state.items.isNotEmpty() -> {
                Text(
                    stringResource(Res.string.feed_end),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Preview
@Composable
private fun FeedContentPreview() {
    LearnWallTheme {
        FeedContent(state = FeedUiState(isLoading = true), onEvent = {}, onPersonClick = {}, onSearchClick = {})
    }
}
