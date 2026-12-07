package com.aranguriapps.learnwall.ui.screens.recall

import com.aranguriapps.learnwall.domain.model.ReviewResult
import com.aranguriapps.learnwall.domain.recall.RecallCard
import com.aranguriapps.learnwall.ui.common.UiError
import kotlinx.datetime.LocalDate

data class ReviewedCard(
    val card: RecallCard,
    val result: ReviewResult,
)

sealed interface RecallUiState {
    data object Loading : RecallUiState

    data object NothingDue : RecallUiState

    data class Session(
        val today: LocalDate,
        val cards: List<RecallCard>,
        val index: Int = 0,
        val answer: String = "",
        val revealed: Boolean = false,
        val isSubmitting: Boolean = false,
        val reviewed: List<ReviewedCard> = emptyList(),
        val lastPoints: Int = 0,
        val error: UiError? = null,
    ) : RecallUiState {
        val current: RecallCard? get() = cards.getOrNull(index)
        val finished: Boolean get() = index >= cards.size
    }

    data class Error(
        val error: UiError,
    ) : RecallUiState
}

sealed interface RecallUiEvent {
    data object Retry : RecallUiEvent

    data class AnswerChanged(
        val value: String,
    ) : RecallUiEvent

    data object Reveal : RecallUiEvent

    data class Mark(
        val result: ReviewResult,
    ) : RecallUiEvent
}
