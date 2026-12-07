package com.aranguriapps.learnwall.ui.screens.recall

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aranguriapps.learnwall.core.formatShort
import com.aranguriapps.learnwall.domain.model.Entry
import com.aranguriapps.learnwall.domain.model.ReviewResult
import com.aranguriapps.learnwall.domain.model.Subject
import com.aranguriapps.learnwall.domain.model.SubjectIcons
import com.aranguriapps.learnwall.domain.model.SubjectKind
import com.aranguriapps.learnwall.domain.recall.DueEntry
import com.aranguriapps.learnwall.domain.recall.RecallCard
import com.aranguriapps.learnwall.domain.scoring.POINTS_PER_REVIEW
import com.aranguriapps.learnwall.ui.common.message
import com.aranguriapps.learnwall.ui.components.ConfettiBurst
import com.aranguriapps.learnwall.ui.components.Flashcard
import com.aranguriapps.learnwall.ui.components.FloatingPoints
import com.aranguriapps.learnwall.ui.components.LearnWallButton
import com.aranguriapps.learnwall.ui.theme.LearnWallTheme
import com.aranguriapps.learnwall.ui.theme.PillShape
import com.aranguriapps.learnwall.ui.theme.Spacing
import com.aranguriapps.learnwall.ui.theme.amberContainer
import com.aranguriapps.learnwall.ui.theme.onAmberContainer
import com.aranguriapps.learnwall.ui.theme.paletteColor
import kotlinx.datetime.LocalDate
import learnwall.shared.generated.resources.Res
import learnwall.shared.generated.resources.action_close
import learnwall.shared.generated.resources.action_try_again
import learnwall.shared.generated.resources.celebration_points
import learnwall.shared.generated.resources.celebration_recall_body
import learnwall.shared.generated.resources.celebration_recall_title
import learnwall.shared.generated.resources.ic_close
import learnwall.shared.generated.resources.ic_lightbulb_filled
import learnwall.shared.generated.resources.recall_answer_hint
import learnwall.shared.generated.resources.recall_back_to_today
import learnwall.shared.generated.resources.recall_forgot
import learnwall.shared.generated.resources.recall_from_days_ago
import learnwall.shared.generated.resources.recall_from_yesterday
import learnwall.shared.generated.resources.recall_nothing_due
import learnwall.shared.generated.resources.recall_progress
import learnwall.shared.generated.resources.recall_question
import learnwall.shared.generated.resources.recall_remembered
import learnwall.shared.generated.resources.recall_reveal
import learnwall.shared.generated.resources.recall_still_unclear
import learnwall.shared.generated.resources.recall_summary_forgotten
import learnwall.shared.generated.resources.recall_summary_perfect
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun RecallScreen(
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RecallViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    RecallContent(state = state, onEvent = viewModel::onEvent, onClose = onClose, modifier = modifier)
}

@Composable
private fun RecallContent(
    state: RecallUiState,
    onEvent: (RecallUiEvent) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .imePadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier =
                Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg),
        ) {
            IconButton(onClick = onClose) {
                Icon(
                    painterResource(Res.drawable.ic_close),
                    contentDescription = stringResource(Res.string.action_close),
                )
            }
            when (state) {
                RecallUiState.Loading -> {
                    CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally))
                }

                RecallUiState.NothingDue -> {
                    Text(stringResource(Res.string.recall_nothing_due), style = MaterialTheme.typography.titleMedium)
                    LearnWallButton(text = stringResource(Res.string.recall_back_to_today), onClick = onClose)
                }

                is RecallUiState.Error -> {
                    Text(state.error.message(), color = MaterialTheme.colorScheme.error)
                    TextButton(
                        onClick = { onEvent(RecallUiEvent.Retry) },
                    ) { Text(stringResource(Res.string.action_try_again)) }
                }

                is RecallUiState.Session -> {
                    if (state.finished) {
                        RecallSummary(state, onClose)
                    } else {
                        RecallSession(state, onEvent)
                    }
                }
            }
        }
        if (state is RecallUiState.Session && state.finished && state.reviewed.isNotEmpty()) {
            ConfettiBurst(
                modifier = Modifier.matchParentSize(),
                key = state.reviewed.size,
                origin = Offset(0.5f, 0.25f),
            )
        }
    }
}

@Composable
private fun RecallSession(
    state: RecallUiState.Session,
    onEvent: (RecallUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val card = state.current ?: return
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Spacing.lg)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            LinearProgressIndicator(
                progress = { (state.index + 1f) / state.cards.size },
                color = MaterialTheme.colorScheme.tertiary,
                trackColor = MaterialTheme.colorScheme.tertiaryContainer,
                strokeCap = StrokeCap.Round,
                modifier = Modifier.weight(1f).height(8.dp),
            )
            Text(
                stringResource(Res.string.recall_progress, state.index + 1, state.cards.size),
                style = MaterialTheme.typography.labelLarge,
            )
            Box {
                key(state.reviewed.size) {
                    if (state.reviewed.isNotEmpty()) {
                        FloatingPoints(
                            points = POINTS_PER_REVIEW,
                            onFinish = {},
                            modifier = Modifier.padding(start = Spacing.xs),
                        )
                    }
                }
            }
        }
        Flashcard(
            flipped = state.revealed,
            front = { RecallFront(card = card, today = state.today, answer = state.answer, onEvent = onEvent) },
            back = { RecallBack(card = card) },
            modifier = Modifier.heightIn(min = 280.dp),
        )
        state.error?.let { Text(it.message(), color = MaterialTheme.colorScheme.error) }
        if (state.revealed) {
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                OutlinedButton(
                    onClick = { onEvent(RecallUiEvent.Mark(ReviewResult.Forgot)) },
                    enabled = !state.isSubmitting,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f)),
                    modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                ) {
                    Text(stringResource(Res.string.recall_forgot), color = MaterialTheme.colorScheme.error)
                }
                LearnWallButton(
                    text = stringResource(Res.string.recall_remembered),
                    onClick = { onEvent(RecallUiEvent.Mark(ReviewResult.Remembered)) },
                    loading = state.isSubmitting,
                    modifier = Modifier.weight(1f),
                )
            }
        } else {
            LearnWallButton(
                text = stringResource(Res.string.recall_reveal),
                onClick = { onEvent(RecallUiEvent.Reveal) },
            )
        }
    }
}

@Composable
private fun SubjectLabel(
    subject: Subject,
    modifier: Modifier = Modifier,
) {
    AssistChip(
        onClick = {},
        label = { Text(subject.name) },
        leadingIcon = {
            Box(
                Modifier.padding(2.dp).widthIn(min = 8.dp),
            ) { Text("●", color = paletteColor(subject.color)) }
        },
        modifier = modifier,
    )
}

@Composable
private fun RecallFront(
    card: RecallCard,
    today: LocalDate,
    answer: String,
    onEvent: (RecallUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val daysAgo = (today.toEpochDays() - card.entry.entryDate.toEpochDays()).toInt()
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
        SubjectLabel(card.subject)
        Text(
            text =
                if (daysAgo <= 1) {
                    stringResource(Res.string.recall_from_yesterday, card.entry.entryDate.formatShort())
                } else {
                    stringResource(Res.string.recall_from_days_ago, daysAgo, card.entry.entryDate.formatShort())
                },
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(stringResource(Res.string.recall_question), style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(
            value = answer,
            onValueChange = { onEvent(RecallUiEvent.AnswerChanged(it)) },
            placeholder = { Text(stringResource(Res.string.recall_answer_hint)) },
            minLines = 3,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun RecallBack(
    card: RecallCard,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
        SubjectLabel(card.subject)
        Text(card.entry.content, style = MaterialTheme.typography.bodyLarge)
        card.entry.openQuestion?.let {
            Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surfaceContainer) {
                Text(
                    stringResource(Res.string.recall_still_unclear, it),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(Spacing.md),
                )
            }
        }
    }
}

@Composable
private fun RecallSummary(
    state: RecallUiState.Session,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val remembered = state.reviewed.count { it.result == ReviewResult.Remembered }
    val forgotten = state.reviewed.filter { it.result == ReviewResult.Forgot }
    val badgeScale = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        badgeScale.animateTo(1f, spring(dampingRatio = 0.4f, stiffness = Spring.StiffnessMediumLow))
    }
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.lg),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier =
                Modifier
                    .padding(top = Spacing.xl)
                    .size(120.dp)
                    .scale(badgeScale.value)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.tertiaryContainer),
        ) {
            Icon(
                painterResource(Res.drawable.ic_lightbulb_filled),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.size(60.dp),
            )
        }
        Text(
            stringResource(Res.string.celebration_recall_title),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Text(
            stringResource(Res.string.celebration_recall_body, remembered, state.reviewed.size),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        val points by animateIntAsState(if (badgeScale.value > 0.5f) state.lastPoints else 0, tween(800))
        Surface(shape = PillShape, color = MaterialTheme.colorScheme.amberContainer) {
            Text(
                stringResource(Res.string.celebration_points, points),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onAmberContainer,
                modifier = Modifier.padding(horizontal = Spacing.xl, vertical = Spacing.sm),
            )
        }
        if (forgotten.isEmpty()) {
            Text(
                stringResource(Res.string.recall_summary_perfect),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
            )
        }
        forgotten.forEach { item ->
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    Text(item.card.entry.content, maxLines = 2, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        "${item.card.subject.name} · ${stringResource(Res.string.recall_summary_forgotten)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        LearnWallButton(text = stringResource(Res.string.recall_back_to_today), onClick = onClose)
    }
}

@Preview
@Composable
private fun RecallContentPreview() {
    val subject = Subject("1", "Operating Systems", SubjectKind.Course, 1, SubjectIcons.COURSE, null, false)
    val entry =
        Entry("e", "1", LocalDate(2026, 11, 30), "Round robin gives each process a fixed quantum.", null, 3, true)
    LearnWallTheme {
        RecallContent(
            state =
                RecallUiState.Session(
                    today = LocalDate(2026, 12, 7),
                    cards = listOf(RecallCard(entry, subject, DueEntry("e", LocalDate(2026, 12, 7), 0, 0))),
                ),
            onEvent = {},
            onClose = {},
        )
    }
}
