package com.aranguriapps.learnwall.ui.screens.compendium

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aranguriapps.learnwall.core.formatShort
import com.aranguriapps.learnwall.domain.compendium.CompendiumBuilder
import com.aranguriapps.learnwall.domain.model.Entry
import com.aranguriapps.learnwall.ui.common.message
import com.aranguriapps.learnwall.ui.components.EmptyState
import com.aranguriapps.learnwall.ui.components.ErrorState
import com.aranguriapps.learnwall.ui.screens.subject.NoteCard
import com.aranguriapps.learnwall.ui.theme.LearnWallTheme
import com.aranguriapps.learnwall.ui.theme.Spacing
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import learnwall.shared.generated.resources.Res
import learnwall.shared.generated.resources.action_back
import learnwall.shared.generated.resources.compendium_copied
import learnwall.shared.generated.resources.compendium_copy
import learnwall.shared.generated.resources.compendium_empty
import learnwall.shared.generated.resources.compendium_open_questions
import learnwall.shared.generated.resources.compendium_range
import learnwall.shared.generated.resources.compendium_title
import learnwall.shared.generated.resources.compendium_week_of
import learnwall.shared.generated.resources.ic_arrow_back
import learnwall.shared.generated.resources.ic_content_copy
import learnwall.shared.generated.resources.ic_menu_book
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun CompendiumScreen(
    subjectId: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CompendiumViewModel = koinViewModel(key = "compendium-$subjectId") { parametersOf(subjectId) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    CompendiumContent(state = state, onEvent = viewModel::onEvent, onBack = onBack, modifier = modifier)
}

@Suppress("DEPRECATION") // The suspend LocalClipboard needs platform specific ClipEntry builders.
@Composable
private fun CompendiumContent(
    state: CompendiumUiState,
    onEvent: (CompendiumUiEvent) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val clipboard = LocalClipboardManager.current
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    Box(modifier = modifier.fillMaxSize().safeDrawingPadding(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = Spacing.maxContentWidth).fillMaxSize(),
            contentPadding =
                PaddingValues(start = Spacing.lg, end = Spacing.lg, top = Spacing.lg, bottom = Spacing.xxl * 3),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(
                            painterResource(Res.drawable.ic_arrow_back),
                            contentDescription = stringResource(Res.string.action_back),
                        )
                    }
                    Text(stringResource(Res.string.compendium_title), style = MaterialTheme.typography.headlineSmall)
                }
            }
            when (state) {
                CompendiumUiState.Loading -> {
                    item {
                        Box(Modifier.fillMaxWidth().padding(Spacing.xxl), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                }

                is CompendiumUiState.Error -> {
                    item { ErrorState(state.error.message(), onRetry = { onEvent(CompendiumUiEvent.Retry) }) }
                }

                is CompendiumUiState.Content -> {
                    val compendium = state.compendium
                    item {
                        Column {
                            Text(compendium.subjectName, style = MaterialTheme.typography.titleLarge)
                            if (compendium.from != null && compendium.to != null) {
                                Text(
                                    stringResource(
                                        Res.string.compendium_range,
                                        compendium.entryCount,
                                        compendium.from.formatShort(),
                                        compendium.to.formatShort(),
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                    if (compendium.weeks.isEmpty()) {
                        item {
                            EmptyState(
                                Res.drawable.ic_menu_book,
                                stringResource(Res.string.compendium_title),
                                stringResource(Res.string.compendium_empty),
                            )
                        }
                    }
                    compendium.weeks.forEach { week ->
                        item(key = "week-${week.weekStart}") {
                            Text(
                                stringResource(Res.string.compendium_week_of, week.weekStart.formatShort()),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(top = Spacing.sm),
                            )
                        }
                        items(week.entries, key = { it.id }) { entry: Entry -> NoteCard(entry) }
                    }
                    if (compendium.openQuestions.isNotEmpty()) {
                        item {
                            Text(
                                stringResource(Res.string.compendium_open_questions),
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(top = Spacing.md),
                            )
                        }
                        items(compendium.openQuestions, key = { "q-${it.entryId}" }) { question ->
                            val resolved = question.entryId in state.resolved
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = resolved,
                                    onCheckedChange = { onEvent(CompendiumUiEvent.ToggleResolved(question.entryId)) },
                                )
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        question.question,
                                        style = MaterialTheme.typography.bodyLarge,
                                        textDecoration = if (resolved) TextDecoration.LineThrough else null,
                                        color =
                                            if (resolved) {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            },
                                    )
                                    Text(
                                        question.date.formatShort(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        if (state is CompendiumUiState.Content && state.compendium.entryCount > 0) {
            ExtendedFloatingActionButton(
                onClick = {
                    clipboard.setText(AnnotatedString(state.markdown))
                    scope.launch { snackbar.showSnackbar(getString(Res.string.compendium_copied)) }
                },
                icon = { Icon(painterResource(Res.drawable.ic_content_copy), contentDescription = null) },
                text = { Text(stringResource(Res.string.compendium_copy)) },
                modifier = Modifier.align(Alignment.BottomEnd).padding(Spacing.lg),
            )
        }
        SnackbarHost(snackbar, modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = Spacing.xxl * 2))
    }
}

@Preview
@Composable
private fun CompendiumContentPreview() {
    val entries = listOf(Entry("a", "s", LocalDate(2026, 12, 1), "Round robin uses a quantum.", "How big?", 3, true))
    val compendium = CompendiumBuilder.build("Operating Systems", entries)
    LearnWallTheme {
        CompendiumContent(
            state = CompendiumUiState.Content(compendium, CompendiumBuilder.toMarkdown(compendium)),
            onEvent = {},
            onBack = {},
        )
    }
}
