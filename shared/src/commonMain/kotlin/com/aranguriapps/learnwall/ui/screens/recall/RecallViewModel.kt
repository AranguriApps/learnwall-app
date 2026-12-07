package com.aranguriapps.learnwall.ui.screens.recall

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aranguriapps.learnwall.core.DomainError
import com.aranguriapps.learnwall.core.timeZoneOrSystem
import com.aranguriapps.learnwall.core.today
import com.aranguriapps.learnwall.domain.model.ReviewResult
import com.aranguriapps.learnwall.domain.recall.RecallQueueLoader
import com.aranguriapps.learnwall.domain.repository.ProfileRepository
import com.aranguriapps.learnwall.domain.repository.ReviewRepository
import com.aranguriapps.learnwall.domain.repository.SubjectRepository
import com.aranguriapps.learnwall.domain.scoring.POINTS_PER_REVIEW
import com.aranguriapps.learnwall.ui.common.toUiError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Clock

class RecallViewModel(
    private val profileRepository: ProfileRepository,
    private val subjectRepository: SubjectRepository,
    private val reviewRepository: ReviewRepository,
    private val recallQueueLoader: RecallQueueLoader,
    private val clock: Clock = Clock.System,
) : ViewModel() {
    private val _state = MutableStateFlow<RecallUiState>(RecallUiState.Loading)
    val state: StateFlow<RecallUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun onEvent(event: RecallUiEvent) {
        when (event) {
            RecallUiEvent.Retry -> load()
            is RecallUiEvent.AnswerChanged -> updateSession { it.copy(answer = event.value) }
            RecallUiEvent.Reveal -> updateSession { it.copy(revealed = true) }
            is RecallUiEvent.Mark -> mark(event.result)
        }
    }

    private fun updateSession(transform: (RecallUiState.Session) -> RecallUiState.Session) {
        _state.update { if (it is RecallUiState.Session) transform(it) else it }
    }

    private fun load() {
        _state.value = RecallUiState.Loading
        viewModelScope.launch {
            runCatching {
                val profile = profileRepository.getMyProfile().getOrThrow() ?: throw DomainError.NotFound()
                val today = clock.today(timeZoneOrSystem(profile.timezone))
                val subjects = subjectRepository.getMySubjects().getOrThrow()
                today to recallQueueLoader.load(today, subjects).getOrThrow()
            }.onSuccess { (today, queue) ->
                _state.value =
                    if (queue.cards.isEmpty()) RecallUiState.NothingDue else RecallUiState.Session(today, queue.cards)
            }.onFailure { _state.value = RecallUiState.Error(it.toUiError()) }
        }
    }

    private fun mark(result: ReviewResult) {
        val session = _state.value as? RecallUiState.Session ?: return
        val card = session.current ?: return
        if (session.isSubmitting || !session.revealed) return
        updateSession { it.copy(isSubmitting = true, error = null) }
        viewModelScope.launch {
            reviewRepository
                .submitReview(card.entry.id, result)
                .onSuccess {
                    updateSession {
                        it.copy(
                            index = it.index + 1,
                            answer = "",
                            revealed = false,
                            isSubmitting = false,
                            reviewed = it.reviewed + ReviewedCard(card, result),
                            lastPoints = it.lastPoints + POINTS_PER_REVIEW,
                        )
                    }
                }.onFailure { error -> updateSession { it.copy(isSubmitting = false, error = error.toUiError()) } }
        }
    }
}
