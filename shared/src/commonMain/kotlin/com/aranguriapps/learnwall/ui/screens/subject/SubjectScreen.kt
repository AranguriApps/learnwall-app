package com.aranguriapps.learnwall.ui.screens.subject

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aranguriapps.learnwall.core.formatShort
import com.aranguriapps.learnwall.domain.model.Entry
import com.aranguriapps.learnwall.domain.model.Subject
import com.aranguriapps.learnwall.domain.model.SubjectIcons
import com.aranguriapps.learnwall.domain.model.SubjectKind
import com.aranguriapps.learnwall.domain.readiness.Readiness
import com.aranguriapps.learnwall.domain.readiness.ReadinessLevel
import com.aranguriapps.learnwall.domain.readiness.ReadinessTip
import com.aranguriapps.learnwall.ui.common.message
import com.aranguriapps.learnwall.ui.components.ConfidenceIndicator
import com.aranguriapps.learnwall.ui.components.EmptyState
import com.aranguriapps.learnwall.ui.components.ErrorState
import com.aranguriapps.learnwall.ui.components.LearnWallButton
import com.aranguriapps.learnwall.ui.components.ReadinessBreakdown
import com.aranguriapps.learnwall.ui.components.ReadinessRing
import com.aranguriapps.learnwall.ui.components.SubjectBadge
import com.aranguriapps.learnwall.ui.components.readinessColor
import com.aranguriapps.learnwall.ui.components.readinessLabel
import com.aranguriapps.learnwall.ui.screens.entry.NewEntrySheet
import com.aranguriapps.learnwall.ui.theme.LearnWallTheme
import com.aranguriapps.learnwall.ui.theme.Spacing
import com.aranguriapps.learnwall.ui.theme.paletteColor
import kotlinx.datetime.LocalDate
import learnwall.shared.generated.resources.Res
import learnwall.shared.generated.resources.action_back
import learnwall.shared.generated.resources.entry_still_unclear
import learnwall.shared.generated.resources.ic_arrow_back
import learnwall.shared.generated.resources.ic_auto_awesome
import learnwall.shared.generated.resources.ic_menu_book
import learnwall.shared.generated.resources.readiness_cta_log
import learnwall.shared.generated.resources.readiness_cta_recall
import learnwall.shared.generated.resources.readiness_tip_guide
import learnwall.shared.generated.resources.readiness_tip_log
import learnwall.shared.generated.resources.readiness_tip_recall
import learnwall.shared.generated.resources.readiness_title
import learnwall.shared.generated.resources.subject_active_days
import learnwall.shared.generated.resources.subject_avg_confidence
import learnwall.shared.generated.resources.subject_compendium
import learnwall.shared.generated.resources.subject_course
import learnwall.shared.generated.resources.subject_entries
import learnwall.shared.generated.resources.subject_exam_in
import learnwall.shared.generated.resources.subject_exam_today
import learnwall.shared.generated.resources.subject_generate_guide
import learnwall.shared.generated.resources.subject_no_entries
import learnwall.shared.generated.resources.subject_self_study
import learnwall.shared.generated.resources.subject_timeline
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun SubjectScreen(
    subjectId: String,
    onBack: () -> Unit,
    onCompendiumClick: () -> Unit,
    onStudyGuideClick: () -> Unit,
    onStartRecall: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SubjectViewModel = koinViewModel(key = "subject-$subjectId") { parametersOf(subjectId) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    SubjectContent(
        state = state,
        onEvent = viewModel::onEvent,
        onBack = onBack,
        onCompendiumClick = onCompendiumClick,
        onStudyGuideClick = onStudyGuideClick,
        onStartRecall = onStartRecall,
        modifier = modifier,
    )
}

@Composable
private fun SubjectContent(
    state: SubjectUiState,
    onEvent: (SubjectUiEvent) -> Unit,
    onBack: () -> Unit,
    onCompendiumClick: () -> Unit,
    onStudyGuideClick: () -> Unit,
    onStartRecall: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize().safeDrawingPadding(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = Spacing.maxContentWidth).fillMaxSize(),
            contentPadding = PaddingValues(Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg),
        ) {
            item {
                IconButton(onClick = onBack) {
                    Icon(
                        painterResource(Res.drawable.ic_arrow_back),
                        contentDescription = stringResource(Res.string.action_back),
                    )
                }
            }
            when (state) {
                SubjectUiState.Loading -> {
                    item {
                        Box(Modifier.fillMaxWidth().padding(Spacing.xxl), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                }

                is SubjectUiState.Error -> {
                    item { ErrorState(state.error.message(), onRetry = { onEvent(SubjectUiEvent.Refresh) }) }
                }

                is SubjectUiState.Content -> {
                    val content = state.content
                    item { SubjectHeader(content) }
                    content.readiness?.let { readiness ->
                        item {
                            ReadinessCard(
                                readiness = readiness,
                                onTipAction = {
                                    when (readiness.tip) {
                                        ReadinessTip.LogMore -> onEvent(SubjectUiEvent.OpenNewEntry)
                                        ReadinessTip.GenerateGuide -> onStudyGuideClick()
                                        ReadinessTip.DoRecall -> onStartRecall()
                                    }
                                },
                            )
                        }
                    }
                    item { SubjectStats(content) }
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                            LearnWallButton(
                                text = stringResource(Res.string.subject_generate_guide),
                                onClick = onStudyGuideClick,
                                containerColor = MaterialTheme.colorScheme.tertiary,
                                contentColor = MaterialTheme.colorScheme.onTertiary,
                                leadingIcon = Res.drawable.ic_auto_awesome,
                            )
                            LearnWallButton(
                                text = stringResource(Res.string.subject_compendium),
                                onClick = onCompendiumClick,
                                outlined = true,
                            )
                        }
                    }
                    item {
                        Text(stringResource(Res.string.subject_timeline), style = MaterialTheme.typography.titleMedium)
                    }
                    if (content.entries.isEmpty()) {
                        item {
                            EmptyState(
                                icon = Res.drawable.ic_menu_book,
                                title = content.subject.name,
                                body = stringResource(Res.string.subject_no_entries),
                            )
                        }
                    }
                    items(content.entries, key = { it.id }) { entry -> NoteCard(entry) }
                }
            }
        }
    }
    if (state is SubjectUiState.Content && state.newEntryOpen) {
        NewEntrySheet(
            subjects = state.content.allSubjects.sortedByDescending { it.id == state.content.subject.id },
            alreadyLoggedToday = state.content.loggedToday,
            onPost = { onEvent(SubjectUiEvent.EntryPosted) },
            onDismiss = { onEvent(SubjectUiEvent.CloseNewEntry) },
        )
    }
}

@Composable
private fun SubjectHeader(
    content: SubjectContent,
    modifier: Modifier = Modifier,
) {
    val subject = content.subject
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        SubjectBadge(subject, modifier = Modifier.size(56.dp))
        Column(Modifier.weight(1f)) {
            Text(subject.name, style = MaterialTheme.typography.headlineSmall)
            val kind =
                stringResource(
                    if (subject.kind ==
                        SubjectKind.Course
                    ) {
                        Res.string.subject_course
                    } else {
                        Res.string.subject_self_study
                    },
                )
            val exam =
                content.daysToExam?.let {
                    if (it == 0) {
                        stringResource(Res.string.subject_exam_today)
                    } else {
                        stringResource(Res.string.subject_exam_in, it)
                    }
                }
            Text(
                listOfNotNull(kind, exam).joinToString(" · "),
                style = MaterialTheme.typography.bodyMedium,
                color = if (exam != null) paletteColor(subject.color) else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ReadinessCard(
    readiness: Readiness,
    onTipAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.lg)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.lg),
            ) {
                ReadinessRing(
                    readiness,
                    size = 96.dp,
                    strokeWidth = 10.dp,
                    textStyle = MaterialTheme.typography.titleLarge,
                )
                Column(Modifier.weight(1f)) {
                    Text(stringResource(Res.string.readiness_title), style = MaterialTheme.typography.labelLarge)
                    Text(
                        readinessLabel(readiness.level),
                        style = MaterialTheme.typography.titleLarge,
                        color = readinessColor(readiness.level),
                    )
                }
            }
            ReadinessBreakdown(readiness)
            Text(
                stringResource(
                    when (readiness.tip) {
                        ReadinessTip.LogMore -> Res.string.readiness_tip_log
                        ReadinessTip.GenerateGuide -> Res.string.readiness_tip_guide
                        ReadinessTip.DoRecall -> Res.string.readiness_tip_recall
                    },
                ),
                style = MaterialTheme.typography.bodyMedium,
            )
            // The study guide already has its own button right below this card.
            if (readiness.tip != ReadinessTip.GenerateGuide) {
                LearnWallButton(
                    text =
                        stringResource(
                            if (readiness.tip == ReadinessTip.LogMore) {
                                Res.string.readiness_cta_log
                            } else {
                                Res.string.readiness_cta_recall
                            },
                        ),
                    onClick = onTipAction,
                    outlined = true,
                )
            }
        }
    }
}

@Composable
private fun SubjectStats(
    content: SubjectContent,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        StatBox(content.entries.size.toString(), stringResource(Res.string.subject_entries), Modifier.weight(1f))
        StatBox(content.activeDays.toString(), stringResource(Res.string.subject_active_days), Modifier.weight(1f))
        StatBox(
            content.averageConfidence?.let { ((it * 10).toInt() / 10.0).toString() + "/5" } ?: "–",
            stringResource(Res.string.subject_avg_confidence),
            Modifier.weight(1f),
        )
    }
}

@Composable
private fun StatBox(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier,
    ) {
        Column(Modifier.padding(Spacing.md)) {
            Text(value, style = MaterialTheme.typography.titleLarge)
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

/** An own entry without author information, for subject timelines. */
@Composable
fun NoteCard(
    entry: Entry,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    entry.entryDate.formatShort(),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                ConfidenceIndicator(entry.confidence)
            }
            Text(entry.content, style = MaterialTheme.typography.bodyLarge)
            entry.openQuestion?.let {
                Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surfaceContainer) {
                    Text(
                        stringResource(Res.string.entry_still_unclear, it),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(Spacing.md),
                    )
                }
            }
        }
    }
}

private val previewEntries =
    listOf(Entry("e", "1", LocalDate(2026, 12, 6), "Round robin uses a quantum.", "Size?", 3, true))
private val previewReadiness = Readiness(55, 0.6, 0.5, 0.55, ReadinessLevel.OnTrack, ReadinessTip.GenerateGuide)

@Preview
@Composable
private fun SubjectContentPreview() {
    val subject =
        Subject("1", "Operating Systems", SubjectKind.Course, 1, SubjectIcons.COURSE, LocalDate(2026, 12, 19), false)
    LearnWallTheme {
        SubjectContent(
            state =
                SubjectUiState.Content(
                    SubjectContent(
                        subject = subject,
                        allSubjects = listOf(subject),
                        today = LocalDate(2026, 12, 7),
                        entries = previewEntries,
                        readiness = previewReadiness,
                        daysToExam = 12,
                        loggedToday = false,
                    ),
                ),
            onEvent = {},
            onBack = {},
            onCompendiumClick = {},
            onStudyGuideClick = {},
            onStartRecall = {},
        )
    }
}
