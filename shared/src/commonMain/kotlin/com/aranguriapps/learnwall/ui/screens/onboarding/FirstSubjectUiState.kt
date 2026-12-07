package com.aranguriapps.learnwall.ui.screens.onboarding

import com.aranguriapps.learnwall.domain.model.SubjectKind
import com.aranguriapps.learnwall.ui.common.UiError
import kotlinx.datetime.LocalDate

const val SUBJECT_NAME_MAX_LENGTH = 60

/** A subject the person added on this screen but that is not saved yet. */
data class DraftSubject(
    val name: String,
    val kind: SubjectKind,
    val examDate: LocalDate?,
    val color: Int,
)

data class FirstSubjectUiState(
    val name: String = "",
    val kind: SubjectKind = SubjectKind.Course,
    val examDate: LocalDate? = null,
    val datePickerOpen: Boolean = false,
    val drafts: List<DraftSubject> = emptyList(),
    val isSubmitting: Boolean = false,
    val error: UiError? = null,
) {
    val canAdd: Boolean get() = name.isNotBlank() && drafts.none { it.name.equals(name.trim(), ignoreCase = true) }
    val canSubmit: Boolean get() = (drafts.isNotEmpty() || name.isNotBlank()) && !isSubmitting
}

sealed interface FirstSubjectUiEvent {
    data class NameChanged(
        val value: String,
    ) : FirstSubjectUiEvent

    data class SuggestionSelected(
        val name: String,
    ) : FirstSubjectUiEvent

    data class KindSelected(
        val kind: SubjectKind,
    ) : FirstSubjectUiEvent

    data object OpenDatePicker : FirstSubjectUiEvent

    data object CloseDatePicker : FirstSubjectUiEvent

    data class ExamDateSelected(
        val date: LocalDate?,
    ) : FirstSubjectUiEvent

    data object AddDraft : FirstSubjectUiEvent

    data class RemoveDraft(
        val draft: DraftSubject,
    ) : FirstSubjectUiEvent

    data object Submit : FirstSubjectUiEvent
}

sealed interface FirstSubjectEffect {
    data object Saved : FirstSubjectEffect
}
