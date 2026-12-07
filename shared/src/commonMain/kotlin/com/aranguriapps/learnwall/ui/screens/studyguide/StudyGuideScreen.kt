package com.aranguriapps.learnwall.ui.screens.studyguide

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aranguriapps.learnwall.core.formatShort
import com.aranguriapps.learnwall.domain.model.GlossaryTerm
import com.aranguriapps.learnwall.domain.model.GuideOpenQuestion
import com.aranguriapps.learnwall.domain.model.KeyConcept
import com.aranguriapps.learnwall.domain.model.QuizQuestion
import com.aranguriapps.learnwall.domain.model.StudyGuide
import com.aranguriapps.learnwall.ui.components.Flashcard
import com.aranguriapps.learnwall.ui.components.LearnWallButton
import com.aranguriapps.learnwall.ui.theme.LearnWallTheme
import com.aranguriapps.learnwall.ui.theme.Spacing
import kotlinx.coroutines.delay
import kotlinx.datetime.LocalDate
import learnwall.shared.generated.resources.Res
import learnwall.shared.generated.resources.action_back
import learnwall.shared.generated.resources.action_try_again
import learnwall.shared.generated.resources.guide_error
import learnwall.shared.generated.resources.guide_footer
import learnwall.shared.generated.resources.guide_generate
import learnwall.shared.generated.resources.guide_glossary
import learnwall.shared.generated.resources.guide_got_it
import learnwall.shared.generated.resources.guide_hint
import learnwall.shared.generated.resources.guide_intro
import learnwall.shared.generated.resources.guide_key_concepts
import learnwall.shared.generated.resources.guide_loading_1
import learnwall.shared.generated.resources.guide_loading_2
import learnwall.shared.generated.resources.guide_loading_3
import learnwall.shared.generated.resources.guide_not_enough
import learnwall.shared.generated.resources.guide_open_compendium
import learnwall.shared.generated.resources.guide_open_questions
import learnwall.shared.generated.resources.guide_quiz
import learnwall.shared.generated.resources.guide_quiz_done
import learnwall.shared.generated.resources.guide_quiz_progress
import learnwall.shared.generated.resources.guide_read_more
import learnwall.shared.generated.resources.guide_regenerate
import learnwall.shared.generated.resources.guide_restart_quiz
import learnwall.shared.generated.resources.guide_review_again
import learnwall.shared.generated.resources.guide_show_less
import learnwall.shared.generated.resources.guide_summary
import learnwall.shared.generated.resources.guide_tap_to_reveal
import learnwall.shared.generated.resources.guide_title
import learnwall.shared.generated.resources.ic_arrow_back
import learnwall.shared.generated.resources.ic_auto_awesome
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import kotlin.time.Instant

private const val LOADING_STEP_MS = 2200L
private const val LOADING_STEPS = 3

@Composable
fun StudyGuideScreen(
    subjectId: String,
    onBack: () -> Unit,
    onOpenCompendium: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: StudyGuideViewModel = koinViewModel(key = "guide-$subjectId") { parametersOf(subjectId) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    StudyGuideContent(
        state = state,
        onEvent = viewModel::onEvent,
        onBack = onBack,
        onOpenCompendium = onOpenCompendium,
        modifier = modifier,
    )
}

@Composable
private fun StudyGuideContent(
    state: StudyGuideUiState,
    onEvent: (StudyGuideUiEvent) -> Unit,
    onBack: () -> Unit,
    onOpenCompendium: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).safeDrawingPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier.widthIn(max = Spacing.maxContentWidth).fillMaxSize(),
            contentPadding = PaddingValues(Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg),
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(
                            painterResource(Res.drawable.ic_arrow_back),
                            contentDescription = stringResource(Res.string.action_back),
                        )
                    }
                    Column {
                        Text(stringResource(Res.string.guide_title), style = MaterialTheme.typography.headlineSmall)
                        if (state.subjectName.isNotEmpty()) {
                            Text(
                                state.subjectName,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
            val guide = state.guide
            when {
                state.isLoading -> {
                    item { CenteredProgress() }
                }

                state.isGenerating -> {
                    item { GeneratingCard(entryCount = state.entryCount) }
                }

                state.failure != null -> {
                    item {
                        FailureCard(failure = state.failure, onRetry = {
                            onEvent(StudyGuideUiEvent.Generate)
                        }, onOpenCompendium = onOpenCompendium)
                    }
                }

                guide == null -> {
                    item {
                        IntroCard(
                            subjectName = state.subjectName,
                            onGenerate = { onEvent(StudyGuideUiEvent.Generate) },
                        )
                    }
                }

                else -> {
                    guideSections(guide = guide, quiz = state.quiz, onEvent = onEvent)
                }
            }
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.guideSections(
    guide: StudyGuide,
    quiz: QuizState,
    onEvent: (StudyGuideUiEvent) -> Unit,
) {
    item { SectionTitle(stringResource(Res.string.guide_summary)) }
    item { SummaryCard(guide.summary) }
    item { SectionTitle(stringResource(Res.string.guide_quiz)) }
    item { QuizSection(questions = guide.quiz, quiz = quiz, onEvent = onEvent) }
    item { SectionTitle(stringResource(Res.string.guide_key_concepts)) }
    items(guide.keyConcepts, key = { "c-${it.title}" }) { concept -> ConceptCard(concept) }
    item { SectionTitle(stringResource(Res.string.guide_glossary)) }
    items(guide.glossary, key = { "g-${it.term}" }) { term -> GlossaryRow(term) }
    if (guide.openQuestions.isNotEmpty()) {
        item { SectionTitle(stringResource(Res.string.guide_open_questions)) }
        items(guide.openQuestions, key = { "q-${it.question}" }) { question -> OpenQuestionCard(question) }
    }
    item {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text(
                stringResource(
                    Res.string.guide_footer,
                    guide.entryCount,
                    guide.fromDate.formatShort(),
                    guide.toDate.formatShort(),
                ),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            TextButton(
                onClick = { onEvent(StudyGuideUiEvent.Generate) },
            ) { Text(stringResource(Res.string.guide_regenerate)) }
        }
    }
}

private const val SUMMARY_COLLAPSED_LINES = 6

@Composable
private fun SummaryCard(
    summary: String,
    modifier: Modifier = Modifier,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    Surface(
        onClick = { expanded = !expanded },
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.tertiaryContainer,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            Modifier.padding(Spacing.lg).animateContentSize(),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            Text(
                summary,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = if (expanded) Int.MAX_VALUE else SUMMARY_COLLAPSED_LINES,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                stringResource(if (expanded) Res.string.guide_show_less else Res.string.guide_read_more),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.tertiary,
            )
        }
    }
}

@Composable
private fun SectionTitle(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.tertiary,
        modifier = modifier.padding(top = Spacing.sm),
    )
}

@Composable
private fun CenteredProgress(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().padding(Spacing.xxl), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.tertiary)
    }
}

@Composable
private fun SparkleBadge(modifier: Modifier = Modifier) {
    Box(
        modifier.size(64.dp).background(MaterialTheme.colorScheme.tertiaryContainer, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painterResource(Res.drawable.ic_auto_awesome),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.size(32.dp),
        )
    }
}

@Composable
private fun IntroCard(
    subjectName: String,
    onGenerate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier.fillMaxWidth().padding(vertical = Spacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.lg),
    ) {
        SparkleBadge()
        Text(
            stringResource(Res.string.guide_intro, subjectName),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
        LearnWallButton(
            text = stringResource(Res.string.guide_generate),
            onClick = onGenerate,
            containerColor = MaterialTheme.colorScheme.tertiary,
            contentColor = MaterialTheme.colorScheme.onTertiary,
            leadingIcon = Res.drawable.ic_auto_awesome,
        )
    }
}

@Composable
private fun GeneratingCard(
    entryCount: Int,
    modifier: Modifier = Modifier,
) {
    var step by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(LOADING_STEP_MS)
            step = (step + 1) % LOADING_STEPS
        }
    }
    Column(
        modifier.fillMaxWidth().padding(vertical = Spacing.xxl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.lg),
    ) {
        Box(contentAlignment = Alignment.Center) {
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.size(88.dp),
                strokeWidth = 3.dp,
            )
            SparkleBadge()
        }
        AnimatedContent(targetState = step, label = "loading-step") { current ->
            Text(
                when (current) {
                    0 -> stringResource(Res.string.guide_loading_1, entryCount)
                    1 -> stringResource(Res.string.guide_loading_2)
                    else -> stringResource(Res.string.guide_loading_3)
                },
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}

@Composable
private fun FailureCard(
    failure: GuideFailure,
    onRetry: () -> Unit,
    onOpenCompendium: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier.fillMaxWidth().padding(vertical = Spacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        SparkleBadge()
        Text(
            stringResource(
                if (failure ==
                    GuideFailure.NotEnoughEntries
                ) {
                    Res.string.guide_not_enough
                } else {
                    Res.string.guide_error
                },
            ),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
        LearnWallButton(text = stringResource(Res.string.guide_open_compendium), onClick = onOpenCompendium)
        if (failure == GuideFailure.Generic) {
            TextButton(onClick = onRetry) { Text(stringResource(Res.string.action_try_again)) }
        }
    }
}

@Composable
private fun ConceptCard(
    concept: KeyConcept,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            Text(concept.title, style = MaterialTheme.typography.titleMedium)
            Text(concept.explanation, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun GlossaryRow(
    term: GlossaryTerm,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth()) {
        Text(term.term, style = MaterialTheme.typography.titleSmall)
        Text(
            term.definition,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun OpenQuestionCard(
    question: GuideOpenQuestion,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            Text(question.question, style = MaterialTheme.typography.titleSmall)
            Text(
                stringResource(Res.string.guide_hint, question.hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun QuizSection(
    questions: List<QuizQuestion>,
    quiz: QuizState,
    onEvent: (StudyGuideUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
        if (quiz.finished(questions.size)) {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    Text(
                        stringResource(Res.string.guide_quiz_done, quiz.gotIt, questions.size),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    TextButton(
                        onClick = { onEvent(StudyGuideUiEvent.RestartQuiz) },
                    ) { Text(stringResource(Res.string.guide_restart_quiz)) }
                }
            }
            return@Column
        }
        val question = questions[quiz.index]
        Text(
            stringResource(Res.string.guide_quiz_progress, quiz.index + 1, questions.size),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Flashcard(
            flipped = quiz.revealed,
            front = {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                    Text(question.question, style = MaterialTheme.typography.titleMedium)
                    Text(
                        stringResource(Res.string.guide_tap_to_reveal),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                }
            },
            back = { Text(question.answer, style = MaterialTheme.typography.bodyLarge) },
            modifier =
                Modifier.heightIn(min = 160.dp).clickable(enabled = !quiz.revealed) {
                    onEvent(StudyGuideUiEvent.RevealAnswer)
                },
        )
        if (quiz.revealed) {
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                LearnWallButton(
                    text = stringResource(Res.string.guide_review_again),
                    onClick = { onEvent(StudyGuideUiEvent.Answer(gotIt = false)) },
                    outlined = true,
                    modifier = Modifier.weight(1f),
                )
                LearnWallButton(
                    text = stringResource(Res.string.guide_got_it),
                    onClick = { onEvent(StudyGuideUiEvent.Answer(gotIt = true)) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Preview
@Composable
private fun StudyGuideContentPreview() {
    val guide =
        StudyGuide(
            id = "g",
            createdAt = Instant.parse("2026-12-07T12:00:00Z"),
            entryCount = 23,
            fromDate = LocalDate(2026, 11, 1),
            toDate = LocalDate(2026, 12, 6),
            summary = "Scheduling decides which process runs next.",
            keyConcepts = listOf(KeyConcept("Round robin", "Each process gets a fixed quantum.")),
            glossary = listOf(GlossaryTerm("Quantum", "Time slice given to a process.")),
            quiz = listOf(QuizQuestion("What happens when the quantum expires?", "The process is preempted.")),
            openQuestions =
                listOf(
                    GuideOpenQuestion("How big should the quantum be?", "Think about context switch cost."),
                ),
        )
    LearnWallTheme {
        StudyGuideContent(
            state = StudyGuideUiState(subjectName = "Operating Systems", isLoading = false, guide = guide),
            onEvent = {},
            onBack = {},
            onOpenCompendium = {},
        )
    }
}
