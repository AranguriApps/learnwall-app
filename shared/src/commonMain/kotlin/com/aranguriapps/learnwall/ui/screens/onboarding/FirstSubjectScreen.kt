package com.aranguriapps.learnwall.ui.screens.onboarding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aranguriapps.learnwall.core.formatShort
import com.aranguriapps.learnwall.domain.model.SubjectKind
import com.aranguriapps.learnwall.ui.common.message
import com.aranguriapps.learnwall.ui.components.LearnWallButton
import com.aranguriapps.learnwall.ui.components.PopIn
import com.aranguriapps.learnwall.ui.theme.LearnWallTheme
import com.aranguriapps.learnwall.ui.theme.Spacing
import com.aranguriapps.learnwall.ui.theme.paletteColor
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import learnwall.shared.generated.resources.Res
import learnwall.shared.generated.resources.action_cancel
import learnwall.shared.generated.resources.action_clear
import learnwall.shared.generated.resources.action_ok
import learnwall.shared.generated.resources.ic_add
import learnwall.shared.generated.resources.ic_close
import learnwall.shared.generated.resources.ic_event
import learnwall.shared.generated.resources.subject_add
import learnwall.shared.generated.resources.subject_exam_date
import learnwall.shared.generated.resources.subject_exam_on
import learnwall.shared.generated.resources.subject_kind_course
import learnwall.shared.generated.resources.subject_kind_self_study
import learnwall.shared.generated.resources.subject_name
import learnwall.shared.generated.resources.subject_remove
import learnwall.shared.generated.resources.subject_start
import learnwall.shared.generated.resources.subject_subtitle
import learnwall.shared.generated.resources.subject_suggestion_1
import learnwall.shared.generated.resources.subject_suggestion_2
import learnwall.shared.generated.resources.subject_suggestion_3
import learnwall.shared.generated.resources.subject_suggestion_4
import learnwall.shared.generated.resources.subject_suggestion_5
import learnwall.shared.generated.resources.subject_title
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import kotlin.time.Clock

private const val MILLIS_PER_DAY = 86_400_000L

private val suggestions =
    listOf(
        Res.string.subject_suggestion_1,
        Res.string.subject_suggestion_2,
        Res.string.subject_suggestion_3,
        Res.string.subject_suggestion_4,
        Res.string.subject_suggestion_5,
    )

@Composable
fun FirstSubjectScreen(
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FirstSubjectViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val currentOnContinue by rememberUpdatedState(onContinue)
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                FirstSubjectEffect.Saved -> currentOnContinue()
            }
        }
    }
    FirstSubjectContent(state = state, onEvent = viewModel::onEvent, modifier = modifier)
    if (state.datePickerOpen) {
        ExamDatePickerDialog(
            initial = state.examDate,
            onConfirm = { viewModel.onEvent(FirstSubjectUiEvent.ExamDateSelected(it)) },
            onDismiss = { viewModel.onEvent(FirstSubjectUiEvent.CloseDatePicker) },
        )
    }
}

@Composable
private fun FirstSubjectContent(
    state: FirstSubjectUiState,
    onEvent: (FirstSubjectUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .safeDrawingPadding()
                .imePadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier =
                Modifier
                    .widthIn(max = 480.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(Spacing.xl),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg),
        ) {
            OnboardingStepHeader(step = 2)
            Text(stringResource(Res.string.subject_title), style = MaterialTheme.typography.headlineSmall)
            Text(
                stringResource(Res.string.subject_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                suggestions.forEach { suggestion ->
                    val label = stringResource(suggestion)
                    SuggestionChip(
                        onClick = { onEvent(FirstSubjectUiEvent.SuggestionSelected(label)) },
                        label = { Text(label) },
                    )
                }
            }
            OutlinedTextField(
                value = state.name,
                onValueChange = { onEvent(FirstSubjectUiEvent.NameChanged(it)) },
                label = { Text(stringResource(Res.string.subject_name)) },
                singleLine = true,
                keyboardOptions =
                    KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { onEvent(FirstSubjectUiEvent.AddDraft) }),
                modifier = Modifier.fillMaxWidth(),
            )
            KindSelector(selected = state.kind, onSelect = { onEvent(FirstSubjectUiEvent.KindSelected(it)) })
            ExamDateField(
                date = state.examDate,
                onClick = { onEvent(FirstSubjectUiEvent.OpenDatePicker) },
                onClear = { onEvent(FirstSubjectUiEvent.ExamDateSelected(null)) },
            )
            LearnWallButton(
                text = stringResource(Res.string.subject_add),
                onClick = { onEvent(FirstSubjectUiEvent.AddDraft) },
                enabled = state.canAdd,
                outlined = true,
            )
            state.drafts.forEach { draft ->
                key(draft) {
                    PopIn {
                        DraftSubjectRow(draft = draft, onRemove = { onEvent(FirstSubjectUiEvent.RemoveDraft(draft)) })
                    }
                }
            }
            state.error?.let { Text(it.message(), color = MaterialTheme.colorScheme.error) }
            LearnWallButton(
                text = stringResource(Res.string.subject_start),
                onClick = { onEvent(FirstSubjectUiEvent.Submit) },
                enabled = state.canSubmit,
                loading = state.isSubmitting,
            )
        }
    }
}

@Composable
private fun KindSelector(
    selected: SubjectKind,
    onSelect: (SubjectKind) -> Unit,
    modifier: Modifier = Modifier,
) {
    val options =
        listOf(
            SubjectKind.Course to stringResource(Res.string.subject_kind_course),
            SubjectKind.SelfStudy to stringResource(Res.string.subject_kind_self_study),
        )
    SingleChoiceSegmentedButtonRow(modifier = modifier.fillMaxWidth()) {
        options.forEachIndexed { index, (kind, label) ->
            SegmentedButton(
                selected = kind == selected,
                onClick = { onSelect(kind) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
                label = { Text(label) },
            )
        }
    }
}

@Composable
private fun ExamDateField(
    date: LocalDate?,
    onClick: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(start = Spacing.lg, end = Spacing.xs, top = Spacing.xs, bottom = Spacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Icon(painterResource(Res.drawable.ic_event), contentDescription = null)
            Text(
                text =
                    date?.let { stringResource(Res.string.subject_exam_on, it.formatShort()) }
                        ?: stringResource(Res.string.subject_exam_date),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f).padding(vertical = Spacing.md),
            )
            if (date != null) {
                IconButton(onClick = onClear) {
                    Icon(
                        painterResource(Res.drawable.ic_close),
                        contentDescription = stringResource(Res.string.action_clear),
                    )
                }
            }
        }
    }
}

@Composable
private fun DraftSubjectRow(
    draft: DraftSubject,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(start = Spacing.lg, end = Spacing.xs, top = Spacing.xs, bottom = Spacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Box(Modifier.size(12.dp).clip(CircleShape).background(paletteColor(draft.color)))
            Column(modifier = Modifier.weight(1f)) {
                Text(draft.name, style = MaterialTheme.typography.titleMedium)
                val kindLabel =
                    stringResource(
                        if (draft.kind ==
                            SubjectKind.Course
                        ) {
                            Res.string.subject_kind_course
                        } else {
                            Res.string.subject_kind_self_study
                        },
                    )
                val detail =
                    draft.examDate?.let {
                        "$kindLabel · ${stringResource(
                            Res.string.subject_exam_on,
                            it.formatShort(),
                        )}"
                    }
                        ?: kindLabel
                Text(
                    detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onRemove) {
                Icon(
                    painterResource(Res.drawable.ic_close),
                    contentDescription = stringResource(Res.string.subject_remove, draft.name),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExamDatePickerDialog(
    initial: LocalDate?,
    onConfirm: (LocalDate?) -> Unit,
    onDismiss: () -> Unit,
) {
    val todayEpochDay = remember { Clock.System.todayIn(TimeZone.currentSystemDefault()).toEpochDays() }
    val selectable =
        remember(todayEpochDay) {
            object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    utcTimeMillis / MILLIS_PER_DAY >= todayEpochDay
            }
        }
    val pickerState =
        rememberDatePickerState(
            initialSelectedDateMillis = initial?.let { it.toEpochDays() * MILLIS_PER_DAY },
            selectableDates = selectable,
        )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                onConfirm(pickerState.selectedDateMillis?.let { LocalDate.fromEpochDays(it / MILLIS_PER_DAY) })
            }) { Text(stringResource(Res.string.action_ok)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(Res.string.action_cancel)) } },
    ) {
        DatePicker(state = pickerState)
    }
}

@Preview
@Composable
private fun FirstSubjectContentPreview() {
    LearnWallTheme {
        FirstSubjectContent(
            state =
                FirstSubjectUiState(
                    drafts = listOf(DraftSubject("Operating Systems", SubjectKind.Course, null, 0)),
                ),
            onEvent = {},
        )
    }
}
