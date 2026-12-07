package com.aranguriapps.learnwall.ui.screens.studyguide

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aranguriapps.learnwall.core.DomainError
import com.aranguriapps.learnwall.domain.model.STUDY_GUIDE_MIN_ENTRIES
import com.aranguriapps.learnwall.domain.model.StudyGuide
import com.aranguriapps.learnwall.domain.repository.EntryRepository
import com.aranguriapps.learnwall.domain.repository.StudyGuideRepository
import com.aranguriapps.learnwall.domain.repository.SubjectRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class GuideFailure { NotEnoughEntries, Generic }

/** Flashcard quiz progress over the guide's questions. */
data class QuizState(
    val index: Int = 0,
    val revealed: Boolean = false,
    val gotIt: Int = 0,
) {
    fun finished(total: Int): Boolean = index >= total
}

data class StudyGuideUiState(
    val subjectName: String = "",
    val entryCount: Int = 0,
    val isLoading: Boolean = true,
    val isGenerating: Boolean = false,
    val guide: StudyGuide? = null,
    val quiz: QuizState = QuizState(),
    val failure: GuideFailure? = null,
)

sealed interface StudyGuideUiEvent {
    data object Generate : StudyGuideUiEvent

    data object RevealAnswer : StudyGuideUiEvent

    data class Answer(
        val gotIt: Boolean,
    ) : StudyGuideUiEvent

    data object RestartQuiz : StudyGuideUiEvent
}

class StudyGuideViewModel(
    private val subjectId: String,
    private val subjectRepository: SubjectRepository,
    private val entryRepository: EntryRepository,
    private val studyGuideRepository: StudyGuideRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(StudyGuideUiState())
    val state: StateFlow<StudyGuideUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun onEvent(event: StudyGuideUiEvent) {
        when (event) {
            StudyGuideUiEvent.Generate -> {
                generate()
            }

            StudyGuideUiEvent.RevealAnswer -> {
                _state.update { it.copy(quiz = it.quiz.copy(revealed = true)) }
            }

            is StudyGuideUiEvent.Answer -> {
                _state.update {
                    it.copy(
                        quiz =
                            it.quiz.copy(
                                index = it.quiz.index + 1,
                                revealed = false,
                                gotIt = it.quiz.gotIt + if (event.gotIt) 1 else 0,
                            ),
                    )
                }
            }

            StudyGuideUiEvent.RestartQuiz -> {
                _state.update { it.copy(quiz = QuizState()) }
            }
        }
    }

    private fun load() {
        viewModelScope.launch {
            runCatching {
                coroutineScope {
                    val subjects = async { subjectRepository.getMySubjects().getOrThrow() }
                    val entries = async { entryRepository.getSubjectEntries(subjectId).getOrThrow() }
                    val latest = async { studyGuideRepository.getLatest(subjectId).getOrThrow() }
                    val subject =
                        subjects.await().firstOrNull { it.id == subjectId } ?: throw DomainError.NotFound()
                    Triple(subject.name, entries.await().size, latest.await())
                }
            }.onSuccess { (name, count, latest) ->
                _state.update {
                    it.copy(subjectName = name, entryCount = count, guide = latest, isLoading = false)
                }
            }.onFailure { _state.update { it.copy(isLoading = false, failure = GuideFailure.Generic) } }
        }
    }

    private fun generate() {
        val current = _state.value
        if (current.isGenerating) return
        if (current.entryCount < STUDY_GUIDE_MIN_ENTRIES) {
            _state.update { it.copy(failure = GuideFailure.NotEnoughEntries) }
            return
        }
        _state.update { it.copy(isGenerating = true, failure = null) }
        viewModelScope.launch {
            studyGuideRepository
                .generate(subjectId)
                .onSuccess { guide ->
                    _state.update { it.copy(isGenerating = false, guide = guide, quiz = QuizState()) }
                }.onFailure { error ->
                    val notEnough = error is DomainError.Validation
                    val failure = if (notEnough) GuideFailure.NotEnoughEntries else GuideFailure.Generic
                    _state.update { it.copy(isGenerating = false, failure = failure) }
                }
        }
    }
}
