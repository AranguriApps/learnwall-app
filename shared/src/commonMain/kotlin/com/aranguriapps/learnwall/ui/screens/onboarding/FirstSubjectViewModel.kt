package com.aranguriapps.learnwall.ui.screens.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aranguriapps.learnwall.domain.model.NewSubject
import com.aranguriapps.learnwall.domain.model.SubjectIcons
import com.aranguriapps.learnwall.domain.repository.SubjectRepository
import com.aranguriapps.learnwall.ui.common.toUiError
import com.aranguriapps.learnwall.ui.theme.SubjectPalette
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class FirstSubjectViewModel(
    private val subjectRepository: SubjectRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(FirstSubjectUiState())
    val state: StateFlow<FirstSubjectUiState> = _state.asStateFlow()

    private val _effects = Channel<FirstSubjectEffect>(Channel.BUFFERED)
    val effects: Flow<FirstSubjectEffect> = _effects.receiveAsFlow()

    fun onEvent(event: FirstSubjectUiEvent) {
        when (event) {
            is FirstSubjectUiEvent.NameChanged -> {
                _state.update { it.copy(name = event.value.take(SUBJECT_NAME_MAX_LENGTH), error = null) }
            }

            is FirstSubjectUiEvent.SuggestionSelected -> {
                _state.update { it.copy(name = event.name, error = null) }
            }

            is FirstSubjectUiEvent.KindSelected -> {
                _state.update { it.copy(kind = event.kind) }
            }

            FirstSubjectUiEvent.OpenDatePicker -> {
                _state.update { it.copy(datePickerOpen = true) }
            }

            FirstSubjectUiEvent.CloseDatePicker -> {
                _state.update { it.copy(datePickerOpen = false) }
            }

            is FirstSubjectUiEvent.ExamDateSelected -> {
                _state.update { it.copy(examDate = event.date, datePickerOpen = false) }
            }

            FirstSubjectUiEvent.AddDraft -> {
                _state.update { it.withCurrentAsDraft() }
            }

            is FirstSubjectUiEvent.RemoveDraft -> {
                _state.update { it.copy(drafts = it.drafts - event.draft) }
            }

            FirstSubjectUiEvent.Submit -> {
                submit()
            }
        }
    }

    /** Moves the subject being edited into the drafts list and resets the form. */
    private fun FirstSubjectUiState.withCurrentAsDraft(): FirstSubjectUiState {
        if (!canAdd) return this
        val draft =
            DraftSubject(
                name = name.trim(),
                kind = kind,
                examDate = examDate,
                color = drafts.size % SubjectPalette.size,
            )
        return copy(drafts = drafts + draft, name = "", examDate = null)
    }

    private fun submit() {
        val current = _state.value.withCurrentAsDraft()
        if (current.drafts.isEmpty() || current.isSubmitting) return
        _state.value = current.copy(isSubmitting = true, error = null)
        viewModelScope.launch {
            val subjects =
                current.drafts.map { draft ->
                    NewSubject(
                        name = draft.name,
                        kind = draft.kind,
                        color = draft.color,
                        icon = SubjectIcons.defaultFor(draft.kind),
                        examDate = draft.examDate,
                    )
                }
            subjectRepository
                .create(subjects)
                .onSuccess {
                    _state.update { it.copy(isSubmitting = false) }
                    _effects.send(FirstSubjectEffect.Saved)
                }.onFailure { error ->
                    _state.update { it.copy(isSubmitting = false, error = error.toUiError()) }
                }
        }
    }
}
