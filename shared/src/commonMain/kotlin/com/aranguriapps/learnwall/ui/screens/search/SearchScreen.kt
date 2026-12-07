package com.aranguriapps.learnwall.ui.screens.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aranguriapps.learnwall.domain.model.Author
import com.aranguriapps.learnwall.ui.common.message
import com.aranguriapps.learnwall.ui.components.EmptyState
import com.aranguriapps.learnwall.ui.components.FollowButton
import com.aranguriapps.learnwall.ui.components.PersonRow
import com.aranguriapps.learnwall.ui.theme.LearnWallTheme
import com.aranguriapps.learnwall.ui.theme.PillShape
import com.aranguriapps.learnwall.ui.theme.Spacing
import learnwall.shared.generated.resources.Res
import learnwall.shared.generated.resources.action_back
import learnwall.shared.generated.resources.feed_search
import learnwall.shared.generated.resources.ic_arrow_back
import learnwall.shared.generated.resources.ic_search
import learnwall.shared.generated.resources.search_empty
import learnwall.shared.generated.resources.search_hint
import learnwall.shared.generated.resources.search_prompt
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SearchScreen(
    onPersonClick: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    SearchContent(
        state = state,
        onEvent = viewModel::onEvent,
        onPersonClick = onPersonClick,
        onBack = onBack,
        modifier = modifier,
    )
}

@Composable
private fun SearchContent(
    state: SearchUiState,
    onEvent: (SearchUiEvent) -> Unit,
    onPersonClick: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    Column(
        modifier = modifier.fillMaxSize().safeDrawingPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier.widthIn(max = Spacing.maxContentWidth).fillMaxWidth().padding(Spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    painterResource(Res.drawable.ic_arrow_back),
                    contentDescription = stringResource(Res.string.action_back),
                )
            }
            OutlinedTextField(
                value = state.query,
                onValueChange = { onEvent(SearchUiEvent.QueryChanged(it)) },
                placeholder = { Text(stringResource(Res.string.search_hint)) },
                leadingIcon = { Icon(painterResource(Res.drawable.ic_search), contentDescription = null) },
                trailingIcon = {
                    if (state.isSearching) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                },
                singleLine = true,
                shape = PillShape,
                modifier = Modifier.weight(1f).focusRequester(focus),
            )
        }
        LazyColumn(
            modifier = Modifier.widthIn(max = Spacing.maxContentWidth).fillMaxSize(),
            contentPadding = PaddingValues(horizontal = Spacing.lg, vertical = Spacing.sm),
            verticalArrangement = Arrangement.spacedBy(Spacing.xs),
        ) {
            when {
                state.error != null -> {
                    item { Text(state.error.message(), color = MaterialTheme.colorScheme.error) }
                }

                state.query.isBlank() -> {
                    item {
                        EmptyState(
                            icon = Res.drawable.ic_search,
                            title = stringResource(Res.string.feed_search),
                            body = stringResource(Res.string.search_prompt),
                        )
                    }
                }

                state.searched && state.results.isEmpty() && !state.isSearching -> {
                    item {
                        Text(
                            stringResource(Res.string.search_empty, state.query.trim()),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(Spacing.lg),
                        )
                    }
                }

                else -> {
                    items(state.results, key = { it.id }) { person: Author ->
                        PersonRow(
                            person = person,
                            onClick = { onPersonClick(person.username) },
                            trailing = {
                                if (person.id != state.myId) {
                                    FollowButton(
                                        following = person.id in state.following,
                                        onClick = { onEvent(SearchUiEvent.ToggleFollow(person.id)) },
                                    )
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun SearchContentPreview() {
    LearnWallTheme {
        SearchContent(
            state =
                SearchUiState(
                    query = "ma",
                    results = listOf(Author("1", "mateo_dev", "Mateo Gómez", "AR", 1)),
                    searched = true,
                ),
            onEvent = {},
            onPersonClick = {},
            onBack = {},
        )
    }
}
