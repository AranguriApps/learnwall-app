package com.aranguriapps.learnwall.ui.screens.today

import com.aranguriapps.learnwall.domain.model.Subject
import com.aranguriapps.learnwall.domain.readiness.Readiness
import com.aranguriapps.learnwall.domain.scoring.StreakStatus
import com.aranguriapps.learnwall.ui.common.UiError
import kotlinx.datetime.LocalDate

enum class DayOfDay { Morning, Afternoon, Evening }

enum class WeekDayState { Active, Today, TodayActive, Missed, Upcoming }

data class WeekDay(
    val date: LocalDate,
    val state: WeekDayState,
)

data class SubjectSummary(
    val subject: Subject,
    val entryCount: Int,
    val lastEntry: LocalDate?,
)

data class UpcomingExam(
    val subject: Subject,
    val daysLeft: Int,
    val entryCount: Int,
    val readiness: Readiness? = null,
)

data class RecallSummary(
    val dueCount: Int,
    val reviewedToday: Int,
    val rememberedToday: Int,
)

/** Feedback after posting: floating points, snackbar and, on weekly milestones, a dialog. */
data class Celebration(
    val points: Int,
    val streak: Int,
    val weeklyBonus: Boolean,
)

data class TodayContent(
    val displayName: String,
    val partOfDay: DayOfDay,
    val points: Int,
    val streak: Int,
    val status: StreakStatus,
    val week: List<WeekDay>,
    val recall: RecallSummary,
    val exams: List<UpcomingExam>,
    val subjects: List<SubjectSummary>,
)

sealed interface TodayUiState {
    data object Loading : TodayUiState

    data class Content(
        val content: TodayContent,
        val refreshing: Boolean = false,
        val newEntryOpen: Boolean = false,
        val celebration: Celebration? = null,
    ) : TodayUiState

    data class Error(
        val error: UiError,
    ) : TodayUiState
}

sealed interface TodayUiEvent {
    data object Refresh : TodayUiEvent

    data object OpenNewEntry : TodayUiEvent

    data object CloseNewEntry : TodayUiEvent

    data object EntryPosted : TodayUiEvent

    data object CelebrationShown : TodayUiEvent
}
