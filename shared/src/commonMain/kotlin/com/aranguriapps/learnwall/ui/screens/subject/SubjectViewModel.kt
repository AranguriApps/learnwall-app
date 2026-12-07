package com.aranguriapps.learnwall.ui.screens.subject

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aranguriapps.learnwall.core.DomainError
import com.aranguriapps.learnwall.core.timeZoneOrSystem
import com.aranguriapps.learnwall.core.today
import com.aranguriapps.learnwall.domain.model.Entry
import com.aranguriapps.learnwall.domain.model.Subject
import com.aranguriapps.learnwall.domain.readiness.Readiness
import com.aranguriapps.learnwall.domain.readiness.ReadinessCalculator
import com.aranguriapps.learnwall.domain.repository.EntryRepository
import com.aranguriapps.learnwall.domain.repository.ProfileRepository
import com.aranguriapps.learnwall.domain.repository.ReviewRepository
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
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

private const val REVIEW_WINDOW_DAYS = 365

data class SubjectContent(
    val subject: Subject,
    val allSubjects: List<Subject>,
    val today: LocalDate,
    val entries: List<Entry>,
    val readiness: Readiness?,
    val daysToExam: Int?,
    val loggedToday: Boolean,
) {
    val activeDays: Int get() = entries.map { it.entryDate }.toSet().size
    val averageConfidence: Double? get() = entries.takeIf { it.isNotEmpty() }?.map { it.confidence }?.average()
}

sealed interface SubjectUiState {
    data object Loading : SubjectUiState

    data class Content(
        val content: SubjectContent,
        val newEntryOpen: Boolean = false,
    ) : SubjectUiState

    data class Error(
        val error: UiError,
    ) : SubjectUiState
}

sealed interface SubjectUiEvent {
    data object Refresh : SubjectUiEvent

    data object OpenNewEntry : SubjectUiEvent

    data object CloseNewEntry : SubjectUiEvent

    data object EntryPosted : SubjectUiEvent
}

class SubjectViewModel(
    private val subjectId: String,
    private val profileRepository: ProfileRepository,
    private val subjectRepository: SubjectRepository,
    private val entryRepository: EntryRepository,
    private val reviewRepository: ReviewRepository,
    private val clock: Clock = Clock.System,
) : ViewModel() {
    private val _state = MutableStateFlow<SubjectUiState>(SubjectUiState.Loading)
    val state: StateFlow<SubjectUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun onEvent(event: SubjectUiEvent) {
        when (event) {
            SubjectUiEvent.Refresh -> {
                load()
            }

            SubjectUiEvent.OpenNewEntry -> {
                updateContent { it.copy(newEntryOpen = true) }
            }

            SubjectUiEvent.CloseNewEntry -> {
                updateContent { it.copy(newEntryOpen = false) }
            }

            SubjectUiEvent.EntryPosted -> {
                updateContent { it.copy(newEntryOpen = false) }
                load()
            }
        }
    }

    private fun updateContent(transform: (SubjectUiState.Content) -> SubjectUiState.Content) {
        _state.update { if (it is SubjectUiState.Content) transform(it) else it }
    }

    private fun load() {
        if (_state.value !is SubjectUiState.Content) _state.value = SubjectUiState.Loading
        viewModelScope.launch {
            runCatching {
                coroutineScope {
                    val profile = profileRepository.getMyProfile().getOrThrow() ?: throw DomainError.NotFound()
                    val zone = timeZoneOrSystem(profile.timezone)
                    val today = clock.today(zone)
                    val subjects = async { subjectRepository.getMySubjects().getOrThrow() }
                    val entries = async { entryRepository.getSubjectEntries(subjectId).getOrThrow() }
                    val reviews =
                        async {
                            reviewRepository
                                .getMyReviews(
                                    today.minus(REVIEW_WINDOW_DAYS, DateTimeUnit.DAY),
                                ).getOrThrow()
                        }
                    val todays = async { entryRepository.getMyEntriesSince(today).getOrThrow() }
                    val all = subjects.await()
                    val subject = all.firstOrNull { it.id == subjectId } ?: throw DomainError.NotFound()
                    val subjectEntries = entries.await()
                    val daysToExam =
                        subject.examDate?.let { (it.toEpochDays() - today.toEpochDays()).toInt() }?.takeIf {
                            it >=
                                0
                        }
                    SubjectContent(
                        subject = subject,
                        allSubjects = all,
                        today = today,
                        entries = subjectEntries.sortedByDescending { it.entryDate },
                        readiness =
                            daysToExam?.let {
                                ReadinessCalculator.calculate(
                                    entries = subjectEntries,
                                    reviews = reviews.await(),
                                    today = today,
                                    subjectCreated = subject.createdAt?.toLocalDateTime(zone)?.date,
                                )
                            },
                        daysToExam = daysToExam,
                        loggedToday = todays.await().isNotEmpty(),
                    )
                }
            }.onSuccess { content ->
                val previous = _state.value as? SubjectUiState.Content
                _state.value = SubjectUiState.Content(content, newEntryOpen = previous?.newEntryOpen ?: false)
            }.onFailure { _state.value = SubjectUiState.Error(it.toUiError()) }
        }
    }
}
