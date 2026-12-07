package com.aranguriapps.learnwall.ui.screens.today

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.aranguriapps.learnwall.domain.model.Subject
import com.aranguriapps.learnwall.domain.model.SubjectIcons
import com.aranguriapps.learnwall.domain.model.SubjectKind
import com.aranguriapps.learnwall.domain.scoring.StreakStatus
import com.aranguriapps.learnwall.ui.common.message
import com.aranguriapps.learnwall.ui.components.CelebrationOverlay
import com.aranguriapps.learnwall.ui.components.CelebrationSpec
import com.aranguriapps.learnwall.ui.components.DayStatusCard
import com.aranguriapps.learnwall.ui.components.ExamCountdownCard
import com.aranguriapps.learnwall.ui.components.FloatingPoints
import com.aranguriapps.learnwall.ui.components.LearnWallButton
import com.aranguriapps.learnwall.ui.components.PointsChip
import com.aranguriapps.learnwall.ui.components.PopIn
import com.aranguriapps.learnwall.ui.components.Skeleton
import com.aranguriapps.learnwall.ui.components.SkeletonCard
import com.aranguriapps.learnwall.ui.components.StreakChip
import com.aranguriapps.learnwall.ui.components.SubjectCard
import com.aranguriapps.learnwall.ui.components.WeekStrip
import com.aranguriapps.learnwall.ui.screens.entry.NewEntrySheet
import com.aranguriapps.learnwall.ui.theme.LearnWallTheme
import com.aranguriapps.learnwall.ui.theme.Spacing
import kotlinx.coroutines.delay
import kotlinx.datetime.LocalDate
import learnwall.shared.generated.resources.Res
import learnwall.shared.generated.resources.action_try_again
import learnwall.shared.generated.resources.celebration_bonus_body
import learnwall.shared.generated.resources.celebration_keep_going
import learnwall.shared.generated.resources.celebration_logged_body
import learnwall.shared.generated.resources.celebration_logged_first
import learnwall.shared.generated.resources.celebration_logged_title
import learnwall.shared.generated.resources.ic_lightbulb_filled
import learnwall.shared.generated.resources.ic_local_fire_department_filled
import learnwall.shared.generated.resources.today_bonus_title
import learnwall.shared.generated.resources.today_exams
import learnwall.shared.generated.resources.today_greeting_afternoon
import learnwall.shared.generated.resources.today_greeting_evening
import learnwall.shared.generated.resources.today_greeting_morning
import learnwall.shared.generated.resources.today_load_error
import learnwall.shared.generated.resources.today_logged_again
import learnwall.shared.generated.resources.today_recall_body
import learnwall.shared.generated.resources.today_recall_cta
import learnwall.shared.generated.resources.today_recall_done
import learnwall.shared.generated.resources.today_recall_title
import learnwall.shared.generated.resources.today_subjects
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun TodayScreen(
    onStartRecall: () -> Unit,
    onSubjectClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    refreshKey: Any? = null,
    viewModel: TodayViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(refreshKey) {
        if (refreshKey != null) viewModel.onEvent(TodayUiEvent.Refresh)
    }
    TodayContent(
        state = state,
        onEvent = viewModel::onEvent,
        onStartRecall = onStartRecall,
        onSubjectClick = onSubjectClick,
        modifier = modifier,
    )
}

@Composable
private fun TodayContent(
    state: TodayUiState,
    onEvent: (TodayUiEvent) -> Unit,
    onStartRecall: () -> Unit,
    onSubjectClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        when (state) {
            TodayUiState.Loading -> {
                TodaySkeleton()
            }

            is TodayUiState.Error -> {
                Column(
                    modifier = Modifier.align(Alignment.Center).padding(Spacing.xl),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(Spacing.md),
                ) {
                    Text(stringResource(Res.string.today_load_error), style = MaterialTheme.typography.titleMedium)
                    Text(state.error.message(), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    TextButton(
                        onClick = { onEvent(TodayUiEvent.Refresh) },
                    ) { Text(stringResource(Res.string.action_try_again)) }
                }
            }

            is TodayUiState.Content -> {
                LoadedToday(
                    state = state,
                    onEvent = onEvent,
                    onStartRecall = onStartRecall,
                    onSubjectClick = onSubjectClick,
                )
            }
        }
    }
}

private const val INTRO_MS = 1200L
private const val STAGGER_MS = 70L

@Composable
private fun LoadedToday(
    state: TodayUiState.Content,
    onEvent: (TodayUiEvent) -> Unit,
    onStartRecall: () -> Unit,
    onSubjectClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val content = state.content
    val currentOnEvent by rememberUpdatedState(onEvent)
    val snackbarHost = remember { SnackbarHostState() }
    var floatingPoints by remember { mutableStateOf<Int?>(null) }
    var celebrationSpec by remember { mutableStateOf<CelebrationSpec?>(null) }
    var pendingPoints by remember { mutableStateOf<Int?>(null) }
    var pulseKey by remember { mutableStateOf<Int?>(null) }
    var introDone by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(INTRO_MS)
        introDone = true
    }
    LaunchedEffect(state.celebration) {
        val celebration = state.celebration ?: return@LaunchedEffect
        currentOnEvent(TodayUiEvent.CelebrationShown)
        if (celebration.points > 0) {
            pendingPoints = celebration.points
            celebrationSpec =
                CelebrationSpec(
                    icon = Res.drawable.ic_local_fire_department_filled,
                    title =
                        when {
                            celebration.weeklyBonus -> getString(Res.string.today_bonus_title)
                            celebration.streak <= 1 -> getString(Res.string.celebration_logged_first)
                            else -> getString(Res.string.celebration_logged_title, celebration.streak)
                        },
                    message =
                        if (celebration.weeklyBonus) {
                            getString(Res.string.celebration_bonus_body, celebration.streak)
                        } else {
                            getString(Res.string.celebration_logged_body)
                        },
                    points = celebration.points,
                )
        } else {
            snackbarHost.showSnackbar(getString(Res.string.today_logged_again))
        }
    }
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = Spacing.maxContentWidth).fillMaxWidth(),
            contentPadding =
                androidx.compose.foundation.layout
                    .PaddingValues(Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg),
        ) {
            item {
                PopIn(enabled = !introDone) {
                    TodayHeader(
                        content = content,
                        floatingPoints = floatingPoints,
                        pulseKey = pulseKey,
                        onFloatingFinish = { floatingPoints = null },
                    )
                }
            }
            item {
                PopIn(enabled = !introDone, delayMillis = STAGGER_MS) {
                    DayStatusCard(
                        status = content.status,
                        streak = content.streak,
                        onLogClick = { onEvent(TodayUiEvent.OpenNewEntry) },
                    )
                }
            }
            item {
                PopIn(enabled = !introDone, delayMillis = STAGGER_MS * 2) {
                    RecallCard(recall = content.recall, onStartRecall = onStartRecall)
                }
            }
            item { PopIn(enabled = !introDone, delayMillis = STAGGER_MS * 3) { WeekStrip(days = content.week) } }
            if (content.exams.isNotEmpty()) {
                item { SectionTitle(stringResource(Res.string.today_exams)) }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                        items(content.exams, key = { it.subject.id }) { exam ->
                            ExamCountdownCard(
                                subject = exam.subject,
                                daysLeft = exam.daysLeft,
                                entryCount = exam.entryCount,
                                readiness = exam.readiness,
                                onClick = { onSubjectClick(exam.subject.id) },
                            )
                        }
                    }
                }
            }
            item { SectionTitle(stringResource(Res.string.today_subjects)) }
            items(content.subjects, key = { it.subject.id }) { summary ->
                SubjectCard(
                    subject = summary.subject,
                    entryCount = summary.entryCount,
                    lastEntry = summary.lastEntry,
                    onClick = { onSubjectClick(summary.subject.id) },
                )
            }
        }
        SnackbarHost(snackbarHost, modifier = Modifier.align(Alignment.BottomCenter))
        CelebrationOverlay(
            spec = celebrationSpec,
            actionText = stringResource(Res.string.celebration_keep_going),
            onDismiss = {
                celebrationSpec = null
                floatingPoints = pendingPoints
                pendingPoints = null
                pulseKey = (pulseKey ?: 0) + 1
            },
        )
    }
    if (state.newEntryOpen) {
        NewEntrySheet(
            subjects = content.subjects.map { it.subject },
            alreadyLoggedToday = content.status == StreakStatus.LoggedToday,
            onPost = { onEvent(TodayUiEvent.EntryPosted) },
            onDismiss = { onEvent(TodayUiEvent.CloseNewEntry) },
        )
    }
}

@Composable
private fun TodayHeader(
    content: TodayContent,
    floatingPoints: Int?,
    pulseKey: Int?,
    onFloatingFinish: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val greeting =
        when (content.partOfDay) {
            DayOfDay.Morning -> Res.string.today_greeting_morning
            DayOfDay.Afternoon -> Res.string.today_greeting_afternoon
            DayOfDay.Evening -> Res.string.today_greeting_evening
        }
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
        Text(stringResource(greeting, content.displayName), style = MaterialTheme.typography.headlineSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalAlignment = Alignment.CenterVertically) {
            Box {
                PointsChip(points = content.points)
                floatingPoints?.let { points ->
                    FloatingPoints(
                        points = points,
                        onFinish = onFloatingFinish,
                        modifier = Modifier.align(Alignment.TopEnd),
                    )
                }
            }
            StreakChip(
                streak = content.streak,
                active = content.status == StreakStatus.LoggedToday,
                pulseKey = pulseKey,
            )
        }
    }
}

@Composable
private fun RecallCard(
    recall: RecallSummary,
    onStartRecall: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (recall.dueCount == 0 && recall.reviewedToday == 0) return
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.tertiaryContainer,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(Spacing.xl), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                Icon(
                    painterResource(Res.drawable.ic_lightbulb_filled),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(24.dp),
                )
                Text(stringResource(Res.string.today_recall_title), style = MaterialTheme.typography.titleMedium)
            }
            if (recall.dueCount > 0) {
                Text(
                    stringResource(Res.string.today_recall_body, recall.dueCount),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(Modifier.size(Spacing.xs))
                LearnWallButton(
                    text = stringResource(Res.string.today_recall_cta),
                    onClick = onStartRecall,
                    containerColor = MaterialTheme.colorScheme.tertiary,
                    contentColor = MaterialTheme.colorScheme.onTertiary,
                )
            } else {
                Text(
                    stringResource(Res.string.today_recall_done, recall.rememberedToday, recall.reviewedToday),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

@Composable
private fun SectionTitle(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(text, style = MaterialTheme.typography.titleMedium, modifier = modifier.padding(top = Spacing.sm))
}

@Preview
@Composable
private fun TodayContentPreview() {
    val subject =
        Subject("1", "Operating Systems", SubjectKind.Course, 1, SubjectIcons.COURSE, LocalDate(2026, 12, 20), false)
    LearnWallTheme {
        TodayContent(
            state =
                TodayUiState.Content(
                    TodayContent(
                        displayName = "Lucía",
                        partOfDay = DayOfDay.Morning,
                        points = 1240,
                        streak = 12,
                        status = StreakStatus.AtRisk,
                        week = emptyList(),
                        recall = RecallSummary(dueCount = 3, reviewedToday = 0, rememberedToday = 0),
                        exams = listOf(UpcomingExam(subject, daysLeft = 12, entryCount = 9)),
                        subjects = listOf(SubjectSummary(subject, entryCount = 9, lastEntry = LocalDate(2026, 12, 6))),
                    ),
                ),
            onEvent = {},
            onStartRecall = {},
            onSubjectClick = {},
        )
    }
}

@Composable
private fun TodaySkeleton(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.widthIn(max = Spacing.maxContentWidth).fillMaxWidth().padding(Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(Spacing.lg),
    ) {
        Skeleton(modifier = Modifier.fillMaxWidth(0.7f), height = 36.dp)
        Skeleton(modifier = Modifier.fillMaxWidth(0.4f), height = 32.dp)
        Skeleton(modifier = Modifier.fillMaxWidth(), height = 200.dp)
        Skeleton(modifier = Modifier.fillMaxWidth(), height = 160.dp)
        SkeletonCard()
    }
}
