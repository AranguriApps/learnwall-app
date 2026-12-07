package com.aranguriapps.learnwall.ui.screens.entry

import com.aranguriapps.learnwall.domain.model.ENTRY_MAX_LENGTH
import com.aranguriapps.learnwall.domain.model.ENTRY_MIN_LENGTH
import com.aranguriapps.learnwall.domain.model.Subject
import com.aranguriapps.learnwall.ui.common.UiError

const val DEFAULT_CONFIDENCE = 3

data class NewEntryUiState(
    val subjects: List<Subject> = emptyList(),
    val selectedSubjectId: String? = null,
    val content: String = "",
    val openQuestion: String = "",
    val confidence: Int = DEFAULT_CONFIDENCE,
    val isPublic: Boolean = true,
    val alreadyLoggedToday: Boolean = false,
    val isSubmitting: Boolean = false,
    val error: UiError? = null,
) {
    val contentLength: Int get() = content.trim().length
    val canPost: Boolean
        get() = selectedSubjectId != null && contentLength in ENTRY_MIN_LENGTH..ENTRY_MAX_LENGTH && !isSubmitting
}

sealed interface NewEntryUiEvent {
    data class Start(
        val subjects: List<Subject>,
        val alreadyLoggedToday: Boolean,
    ) : NewEntryUiEvent

    data class SubjectSelected(
        val subjectId: String,
    ) : NewEntryUiEvent

    data class ContentChanged(
        val value: String,
    ) : NewEntryUiEvent

    data class OpenQuestionChanged(
        val value: String,
    ) : NewEntryUiEvent

    data class ConfidenceSelected(
        val value: Int,
    ) : NewEntryUiEvent

    data class VisibilityChanged(
        val isPublic: Boolean,
    ) : NewEntryUiEvent

    data object Post : NewEntryUiEvent
}

sealed interface NewEntryEffect {
    data object Posted : NewEntryEffect
}
