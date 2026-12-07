package com.aranguriapps.learnwall.ui.screens.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aranguriapps.learnwall.core.DomainError
import com.aranguriapps.learnwall.core.timeZoneOrSystem
import com.aranguriapps.learnwall.core.today
import com.aranguriapps.learnwall.domain.model.ActivityDay
import com.aranguriapps.learnwall.domain.model.Entry
import com.aranguriapps.learnwall.domain.model.Review
import com.aranguriapps.learnwall.domain.model.Subject
import com.aranguriapps.learnwall.domain.model.UserStats
import com.aranguriapps.learnwall.domain.readiness.ReadinessCalculator
import com.aranguriapps.learnwall.domain.recall.RECALL_ENTRY_WINDOW_DAYS
import com.aranguriapps.learnwall.domain.recall.RecallQueueLoader
import com.aranguriapps.learnwall.domain.repository.EntryRepository
import com.aranguriapps.learnwall.domain.repository.ProfileRepository
import com.aranguriapps.learnwall.domain.repository.StatsRepository
import com.aranguriapps.learnwall.domain.repository.SubjectRepository
import com.aranguriapps.learnwall.domain.scoring.POINTS_PER_ACTIVE_DAY
import com.aranguriapps.learnwall.domain.scoring.STREAK_BONUS_EVERY_DAYS
import com.aranguriapps.learnwall.domain.scoring.STREAK_BONUS_POINTS
import com.aranguriapps.learnwall.domain.scoring.ScoreCalculator
import com.aranguriapps.learnwall.domain.scoring.StreakStatus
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
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

private const val ACTIVITY_WEEKS = 2
private const val DAYS_PER_WEEK = 7
private const val NOON = 12
private const val EVENING = 18

class TodayViewModel(
    private val profileRepository: ProfileRepository,
    private val subjectRepository: SubjectRepository,
    private val entryRepository: EntryRepository,
    private val statsRepository: StatsRepository,
    private val recallQueueLoader: RecallQueueLoader,
    private val clock: Clock = Clock.System,
) : ViewModel() {
    private val _state = MutableStateFlow<TodayUiState>(TodayUiState.Loading)
    val state: StateFlow<TodayUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun onEvent(event: TodayUiEvent) {
        when (event) {
            TodayUiEvent.Refresh -> load()
            TodayUiEvent.OpenNewEntry -> updateContent { it.copy(newEntryOpen = true) }
            TodayUiEvent.CloseNewEntry -> updateContent { it.copy(newEntryOpen = false) }
            TodayUiEvent.EntryPosted -> onEntryPosted()
            TodayUiEvent.CelebrationShown -> updateContent { it.copy(celebration = null) }
        }
    }

    private fun updateContent(transform: (TodayUiState.Content) -> TodayUiState.Content) {
        _state.update { if (it is TodayUiState.Content) transform(it) else it }
    }

    private fun onEntryPosted() {
        val before = (_state.value as? TodayUiState.Content)?.content
        updateContent { it.copy(newEntryOpen = false) }
        load { after ->
            val firstToday = before?.status != StreakStatus.LoggedToday
            val bonus = firstToday && after.streak > 0 && after.streak % STREAK_BONUS_EVERY_DAYS == 0
            Celebration(
                points = if (firstToday) POINTS_PER_ACTIVE_DAY + if (bonus) STREAK_BONUS_POINTS else 0 else 0,
                streak = after.streak,
                weeklyBonus = bonus,
            )
        }
    }

    private fun load(celebrate: ((TodayContent) -> Celebration)? = null) {
        val current = _state.value
        if (current is TodayUiState.Content) {
            _state.value = current.copy(refreshing = true)
        } else {
            _state.value = TodayUiState.Loading
        }
        viewModelScope.launch {
            loadContent()
                .onSuccess { content ->
                    val previous = _state.value as? TodayUiState.Content
                    _state.value =
                        TodayUiState.Content(
                            content = content,
                            newEntryOpen = previous?.newEntryOpen ?: false,
                            celebration = celebrate?.invoke(content),
                        )
                }.onFailure { error ->
                    if (current is TodayUiState.Content) {
                        _state.value = current.copy(refreshing = false)
                    } else {
                        _state.value = TodayUiState.Error(error.toUiError())
                    }
                }
        }
    }

    private suspend fun loadContent(): Result<TodayContent> =
        runCatching {
            coroutineScope {
                val profile = profileRepository.getMyProfile().getOrThrow() ?: throw DomainError.NotFound()
                val zone = timeZoneOrSystem(profile.timezone)
                val today = clock.today(zone)
                val subjectsAsync = async { subjectRepository.getMySubjects().getOrThrow() }
                val entriesAsync =
                    async {
                        entryRepository
                            .getMyEntriesSince(today.minus(RECALL_ENTRY_WINDOW_DAYS, DateTimeUnit.DAY))
                            .getOrThrow()
                    }
                val statsAsync = async { statsRepository.getStats(profile.id).getOrThrow() }
                val activityAsync = async { statsRepository.getActivity(profile.id, ACTIVITY_WEEKS).getOrThrow() }
                val subjects = subjectsAsync.await()
                val entries = entriesAsync.await()
                val recall = recallQueueLoader.load(today, subjects, entries).getOrThrow()
                buildContent(
                    displayName = profile.displayName,
                    zone = zone,
                    today = today,
                    stats = statsAsync.await(),
                    activity = activityAsync.await(),
                    subjects = subjects,
                    entries = entries,
                    reviews = recall.reviews,
                    recall =
                        RecallSummary(
                            dueCount = recall.cards.size,
                            reviewedToday = recall.reviewedToday,
                            rememberedToday = recall.rememberedToday,
                        ),
                )
            }
        }

    private fun buildContent(
        displayName: String,
        zone: TimeZone,
        today: LocalDate,
        stats: UserStats,
        activity: List<ActivityDay>,
        subjects: List<Subject>,
        entries: List<Entry>,
        reviews: List<Review>,
        recall: RecallSummary,
    ): TodayContent {
        val hour = clock.now().toLocalDateTime(zone).hour
        val entriesBySubject = entries.groupBy { it.subjectId }
        return TodayContent(
            displayName = displayName.substringBefore(' '),
            partOfDay =
                when {
                    hour < NOON -> DayOfDay.Morning
                    hour < EVENING -> DayOfDay.Afternoon
                    else -> DayOfDay.Evening
                },
            points = stats.score,
            streak = stats.currentStreak,
            status = ScoreCalculator.statusOf(stats.loggedToday, stats.currentStreak, stats.activeDays),
            week = weekOf(today, activity.filter { it.entryCount > 0 }.map { it.day }.toSet()),
            recall = recall,
            exams =
                subjects
                    .mapNotNull { subject ->
                        val exam = subject.examDate ?: return@mapNotNull null
                        val daysLeft = (exam.toEpochDays() - today.toEpochDays()).toInt()
                        if (daysLeft < 0) return@mapNotNull null
                        val subjectEntries = entriesBySubject[subject.id].orEmpty()
                        UpcomingExam(
                            subject = subject,
                            daysLeft = daysLeft,
                            entryCount = subjectEntries.size,
                            readiness =
                                ReadinessCalculator.calculate(
                                    entries = subjectEntries,
                                    reviews = reviews,
                                    today = today,
                                    subjectCreated = subject.createdAt?.toLocalDateTime(zone)?.date,
                                ),
                        )
                    }.sortedBy { it.daysLeft },
            subjects =
                subjects.map { subject ->
                    val subjectEntries = entriesBySubject[subject.id].orEmpty()
                    SubjectSummary(subject, subjectEntries.size, subjectEntries.maxOfOrNull { it.entryDate })
                },
        )
    }

    /** The last seven days, ending today. */
    private fun weekOf(
        today: LocalDate,
        activeDays: Set<LocalDate>,
    ): List<WeekDay> {
        val first = today.minus(DAYS_PER_WEEK - 1, DateTimeUnit.DAY)
        return (0 until DAYS_PER_WEEK).map { offset ->
            val date = first.plus(offset, DateTimeUnit.DAY)
            val active = date in activeDays
            val state =
                when {
                    date == today -> if (active) WeekDayState.TodayActive else WeekDayState.Today
                    date > today -> WeekDayState.Upcoming
                    active -> WeekDayState.Active
                    else -> WeekDayState.Missed
                }
            WeekDay(date, state)
        }
    }
}
