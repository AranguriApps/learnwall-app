package com.aranguriapps.learnwall.ui.screens.compendium

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aranguriapps.learnwall.core.DomainError
import com.aranguriapps.learnwall.domain.compendium.Compendium
import com.aranguriapps.learnwall.domain.compendium.CompendiumBuilder
import com.aranguriapps.learnwall.domain.repository.EntryRepository
import com.aranguriapps.learnwall.domain.repository.SubjectRepository
import com.aranguriapps.learnwall.ui.common.UiError
import com.aranguriapps.learnwall.ui.common.toUiError
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface CompendiumUiState {
    data object Loading : CompendiumUiState

    data class Content(
        val compendium: Compendium,
        val markdown: String,
        val resolved: Set<String> = emptySet(),
    ) : CompendiumUiState

    data class Error(
        val error: UiError,
    ) : CompendiumUiState
}

sealed interface CompendiumUiEvent {
    data object Retry : CompendiumUiEvent

    /** Marks an open question as resolved on this device only. */
    data class ToggleResolved(
        val entryId: String,
    ) : CompendiumUiEvent
}

class CompendiumViewModel(
    private val subjectId: String,
    private val subjectRepository: SubjectRepository,
    private val entryRepository: EntryRepository,
) : ViewModel() {
    private val _state = MutableStateFlow<CompendiumUiState>(CompendiumUiState.Loading)
    val state: StateFlow<CompendiumUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun onEvent(event: CompendiumUiEvent) {
        when (event) {
            CompendiumUiEvent.Retry -> {
                load()
            }

            is CompendiumUiEvent.ToggleResolved -> {
                _state.update { state ->
                    if (state is CompendiumUiState.Content) {
                        val resolved = state.resolved
                        state.copy(
                            resolved =
                                if (event.entryId in
                                    resolved
                                ) {
                                    resolved - event.entryId
                                } else {
                                    resolved + event.entryId
                                },
                        )
                    } else {
                        state
                    }
                }
            }
        }
    }

    private fun load() {
        _state.value = CompendiumUiState.Loading
        viewModelScope.launch {
            runCatching {
                coroutineScope {
                    val subjects = async { subjectRepository.getMySubjects().getOrThrow() }
                    val entries = async { entryRepository.getSubjectEntries(subjectId).getOrThrow() }
                    val subject = subjects.await().firstOrNull { it.id == subjectId } ?: throw DomainError.NotFound()
                    CompendiumBuilder.build(subject.name, entries.await())
                }
            }.onSuccess { compendium ->
                _state.value = CompendiumUiState.Content(compendium, CompendiumBuilder.toMarkdown(compendium))
            }.onFailure { _state.value = CompendiumUiState.Error(it.toUiError()) }
        }
    }
}
