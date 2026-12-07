package com.aranguriapps.learnwall.ui.screens.entry

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aranguriapps.learnwall.domain.model.ENTRY_MAX_LENGTH
import com.aranguriapps.learnwall.domain.model.ENTRY_MIN_LENGTH
import com.aranguriapps.learnwall.domain.model.Subject
import com.aranguriapps.learnwall.domain.model.SubjectIcons
import com.aranguriapps.learnwall.domain.model.SubjectKind
import com.aranguriapps.learnwall.ui.common.isCompactWidth
import com.aranguriapps.learnwall.ui.common.message
import com.aranguriapps.learnwall.ui.components.ConfidencePicker
import com.aranguriapps.learnwall.ui.components.LearnWallButton
import com.aranguriapps.learnwall.ui.theme.LearnWallTheme
import com.aranguriapps.learnwall.ui.theme.Spacing
import learnwall.shared.generated.resources.Res
import learnwall.shared.generated.resources.entry_confidence
import learnwall.shared.generated.resources.entry_counter
import learnwall.shared.generated.resources.entry_min_hint
import learnwall.shared.generated.resources.entry_open_question
import learnwall.shared.generated.resources.entry_placeholder_1
import learnwall.shared.generated.resources.entry_placeholder_2
import learnwall.shared.generated.resources.entry_placeholder_3
import learnwall.shared.generated.resources.entry_post
import learnwall.shared.generated.resources.entry_post_points
import learnwall.shared.generated.resources.entry_private_hint
import learnwall.shared.generated.resources.entry_public
import learnwall.shared.generated.resources.entry_public_hint
import learnwall.shared.generated.resources.entry_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import kotlin.random.Random

private val placeholders =
    listOf(Res.string.entry_placeholder_1, Res.string.entry_placeholder_2, Res.string.entry_placeholder_3)

/** New entry form: a bottom sheet on phones and a 560 dp dialog on larger windows. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewEntrySheet(
    subjects: List<Subject>,
    alreadyLoggedToday: Boolean,
    onPost: () -> Unit,
    onDismiss: () -> Unit,
    viewModel: NewEntryViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val currentOnPost by rememberUpdatedState(onPost)
    LaunchedEffect(viewModel) {
        viewModel.onEvent(NewEntryUiEvent.Start(subjects, alreadyLoggedToday))
        viewModel.effects.collect { effect ->
            when (effect) {
                NewEntryEffect.Posted -> currentOnPost()
            }
        }
    }
    if (isCompactWidth()) {
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        ) {
            NewEntryContent(
                state = state,
                onEvent = viewModel::onEvent,
                modifier = Modifier.navigationBarsPadding().imePadding(),
            )
        }
    } else {
        Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                modifier = Modifier.widthIn(max = 560.dp).padding(Spacing.xl),
            ) {
                NewEntryContent(
                    state = state,
                    onEvent = viewModel::onEvent,
                    modifier = Modifier.padding(top = Spacing.lg),
                )
            }
        }
    }
}

@Composable
private fun NewEntryContent(
    state: NewEntryUiState,
    onEvent: (NewEntryUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val placeholder = remember { placeholders[Random.nextInt(placeholders.size)] }
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.xl)
                .padding(bottom = Spacing.xl),
        verticalArrangement = Arrangement.spacedBy(Spacing.lg),
    ) {
        Text(stringResource(Res.string.entry_title), style = MaterialTheme.typography.titleLarge)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            items(state.subjects, key = { it.id }) { subject ->
                FilterChip(
                    selected = subject.id == state.selectedSubjectId,
                    onClick = { onEvent(NewEntryUiEvent.SubjectSelected(subject.id)) },
                    label = { Text(subject.name) },
                )
            }
        }
        Column {
            OutlinedTextField(
                value = state.content,
                onValueChange = { onEvent(NewEntryUiEvent.ContentChanged(it)) },
                placeholder = { Text(stringResource(placeholder)) },
                minLines = 5,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth().heightIn(min = 140.dp),
            )
            Row(modifier = Modifier.fillMaxWidth().padding(top = Spacing.xs)) {
                if (state.contentLength < ENTRY_MIN_LENGTH) {
                    Text(
                        stringResource(Res.string.entry_min_hint, ENTRY_MIN_LENGTH),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    stringResource(Res.string.entry_counter, state.contentLength, ENTRY_MAX_LENGTH),
                    style = MaterialTheme.typography.bodySmall,
                    color =
                        if (state.contentLength >= ENTRY_MIN_LENGTH) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    modifier = Modifier.weight(1f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.End,
                )
            }
        }
        OutlinedTextField(
            value = state.openQuestion,
            onValueChange = { onEvent(NewEntryUiEvent.OpenQuestionChanged(it)) },
            label = { Text(stringResource(Res.string.entry_open_question)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(stringResource(Res.string.entry_confidence), style = MaterialTheme.typography.labelLarge)
        ConfidencePicker(value = state.confidence, onValueChange = { onEvent(NewEntryUiEvent.ConfidenceSelected(it)) })
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(stringResource(Res.string.entry_public), style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(if (state.isPublic) Res.string.entry_public_hint else Res.string.entry_private_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(checked = state.isPublic, onCheckedChange = { onEvent(NewEntryUiEvent.VisibilityChanged(it)) })
        }
        state.error?.let { Text(it.message(), color = MaterialTheme.colorScheme.error) }
        LearnWallButton(
            text =
                stringResource(
                    if (state.alreadyLoggedToday) Res.string.entry_post else Res.string.entry_post_points,
                ),
            onClick = { onEvent(NewEntryUiEvent.Post) },
            enabled = state.canPost,
            loading = state.isSubmitting,
        )
    }
}

@Preview
@Composable
private fun NewEntryContentPreview() {
    LearnWallTheme {
        NewEntryContent(
            state =
                NewEntryUiState(
                    subjects =
                        listOf(
                            Subject("1", "Operating Systems", SubjectKind.Course, 0, SubjectIcons.COURSE, null, false),
                        ),
                    selectedSubjectId = "1",
                    content = "Today I learned how the scheduler picks the next process with round robin.",
                ),
            onEvent = {},
        )
    }
}
