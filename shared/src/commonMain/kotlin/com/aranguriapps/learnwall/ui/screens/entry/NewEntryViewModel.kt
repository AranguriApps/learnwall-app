package com.aranguriapps.learnwall.ui.screens.entry

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aranguriapps.learnwall.data.local.AppPreferences
import com.aranguriapps.learnwall.domain.model.CONFIDENCE_MAX
import com.aranguriapps.learnwall.domain.model.CONFIDENCE_MIN
import com.aranguriapps.learnwall.domain.model.ENTRY_MAX_LENGTH
import com.aranguriapps.learnwall.domain.model.NewEntry
import com.aranguriapps.learnwall.domain.model.OPEN_QUESTION_MAX_LENGTH
import com.aranguriapps.learnwall.domain.repository.EntryRepository
import com.aranguriapps.learnwall.ui.common.toUiError
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class NewEntryViewModel(
    private val entryRepository: EntryRepository,
    private val preferences: AppPreferences,
) : ViewModel() {
    private val _state = MutableStateFlow(NewEntryUiState())
    val state: StateFlow<NewEntryUiState> = _state.asStateFlow()

    private val _effects = Channel<NewEntryEffect>(Channel.BUFFERED)
    val effects: Flow<NewEntryEffect> = _effects.receiveAsFlow()

    fun onEvent(event: NewEntryUiEvent) {
        when (event) {
            is NewEntryUiEvent.Start -> {
                start(event)
            }

            is NewEntryUiEvent.SubjectSelected -> {
                _state.update { it.copy(selectedSubjectId = event.subjectId) }
            }

            is NewEntryUiEvent.ContentChanged -> {
                _state.update { it.copy(content = event.value.take(ENTRY_MAX_LENGTH), error = null) }
            }

            is NewEntryUiEvent.OpenQuestionChanged -> {
                _state.update { it.copy(openQuestion = event.value.take(OPEN_QUESTION_MAX_LENGTH)) }
            }

            is NewEntryUiEvent.ConfidenceSelected -> {
                _state.update { it.copy(confidence = event.value.coerceIn(CONFIDENCE_MIN, CONFIDENCE_MAX)) }
            }

            is NewEntryUiEvent.VisibilityChanged -> {
                _state.update { it.copy(isPublic = event.isPublic) }
            }

            NewEntryUiEvent.Post -> {
                post()
            }
        }
    }

    private fun start(event: NewEntryUiEvent.Start) {
        val remembered = preferences.lastSubjectId?.takeIf { id -> event.subjects.any { it.id == id } }
        _state.value =
            NewEntryUiState(
                subjects = event.subjects,
                selectedSubjectId = remembered ?: event.subjects.firstOrNull()?.id,
                alreadyLoggedToday = event.alreadyLoggedToday,
            )
    }

    private fun post() {
        val current = _state.value
        val subjectId = current.selectedSubjectId
        if (!current.canPost || subjectId == null) return
        _state.update { it.copy(isSubmitting = true, error = null) }
        viewModelScope.launch {
            entryRepository
                .create(
                    NewEntry(
                        subjectId = subjectId,
                        content = current.content.trim(),
                        openQuestion = current.openQuestion.trim().ifEmpty { null },
                        confidence = current.confidence,
                        isPublic = current.isPublic,
                    ),
                ).onSuccess {
                    preferences.lastSubjectId = subjectId
                    _state.update { it.copy(isSubmitting = false) }
                    _effects.send(NewEntryEffect.Posted)
                }.onFailure { error ->
                    _state.update { it.copy(isSubmitting = false, error = error.toUiError()) }
                }
        }
    }
}
