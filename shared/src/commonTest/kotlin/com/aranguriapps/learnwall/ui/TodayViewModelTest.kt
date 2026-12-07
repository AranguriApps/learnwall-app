package com.aranguriapps.learnwall.ui

import com.aranguriapps.learnwall.domain.model.Entry
import com.aranguriapps.learnwall.domain.model.Subject
import com.aranguriapps.learnwall.domain.model.SubjectIcons
import com.aranguriapps.learnwall.domain.model.SubjectKind
import com.aranguriapps.learnwall.domain.model.UserProfile
import com.aranguriapps.learnwall.domain.model.UserStats
import com.aranguriapps.learnwall.domain.recall.RecallQueueLoader
import com.aranguriapps.learnwall.domain.scoring.StreakStatus
import com.aranguriapps.learnwall.ui.screens.today.Celebration
import com.aranguriapps.learnwall.ui.screens.today.TodayUiEvent
import com.aranguriapps.learnwall.ui.screens.today.TodayUiState
import com.aranguriapps.learnwall.ui.screens.today.TodayViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class TodayViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val clock = FixedClock(Instant.parse("2026-12-07T15:00:00Z"))
    private val profile = UserProfile("u1", "lucia", "Lucía", "AR", null, 0, "UTC")
    private val subject =
        Subject("s1", "Operating Systems", SubjectKind.Course, 0, SubjectIcons.COURSE, LocalDate(2026, 12, 19), false)
    private val entries =
        listOf(
            Entry(
                "e1",
                "s1",
                LocalDate(2026, 12, 6),
                "Round robin gives every process a fixed quantum.",
                null,
                2,
                true,
            ),
            Entry(
                "e2",
                "s1",
                LocalDate(2026, 11, 30),
                "Virtual memory maps pages to frames with a page table.",
                null,
                4,
                true,
            ),
        )
    private val atRisk =
        UserStats(
            score = 120,
            weeklyScore = 50,
            currentStreak = 6,
            longestStreak = 6,
            activeDays = 12,
            loggedToday = false,
        )

    private val profiles = FakeProfileRepository(profile)
    private val stats = FakeStatsRepository(atRisk)
    private val entryRepository = FakeEntryRepository(entries)

    private fun viewModel(): TodayViewModel =
        TodayViewModel(
            profileRepository = profiles,
            subjectRepository = FakeSubjectRepository(listOf(subject)),
            entryRepository = entryRepository,
            statsRepository = stats,
            recallQueueLoader = RecallQueueLoader(entryRepository, FakeReviewRepository()),
            clock = clock,
        )

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun loadsStreakExamsAndDueRecallCards() =
        runTest(dispatcher) {
            val viewModel = viewModel()
            advanceUntilIdle()

            val content = assertIs<TodayUiState.Content>(viewModel.state.value).content
            assertEquals(StreakStatus.AtRisk, content.status)
            assertEquals(120, content.points)
            assertEquals(6, content.streak)
            assertEquals(12, content.exams.single().daysLeft)
            assertEquals(2, content.recall.dueCount)
        }

    @Test
    fun firstEntryOfTheDayThatReachesAWeekCelebratesTheBonus() =
        runTest(dispatcher) {
            val viewModel = viewModel()
            advanceUntilIdle()

            stats.stats = atRisk.copy(score = 150, currentStreak = 7, loggedToday = true)
            viewModel.onEvent(TodayUiEvent.EntryPosted)
            advanceUntilIdle()

            val state = assertIs<TodayUiState.Content>(viewModel.state.value)
            assertEquals(Celebration(points = 30, streak = 7, weeklyBonus = true), state.celebration)
            assertEquals(StreakStatus.LoggedToday, state.content.status)
        }

    @Test
    fun anotherEntryOnTheSameDayEarnsNoPoints() =
        runTest(dispatcher) {
            stats.stats = atRisk.copy(currentStreak = 7, loggedToday = true)
            val viewModel = viewModel()
            advanceUntilIdle()

            viewModel.onEvent(TodayUiEvent.EntryPosted)
            advanceUntilIdle()

            val state = assertIs<TodayUiState.Content>(viewModel.state.value)
            assertEquals(Celebration(points = 0, streak = 7, weeklyBonus = false), state.celebration)
        }

    @Test
    fun missingProfileShowsAnError() =
        runTest(dispatcher) {
            profiles.profile = null
            val viewModel = viewModel()
            advanceUntilIdle()

            assertIs<TodayUiState.Error>(viewModel.state.value)
        }
}
