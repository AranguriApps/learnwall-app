package com.aranguriapps.learnwall.domain.scoring

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import kotlin.test.Test
import kotlin.test.assertEquals

class ScoreCalculatorTest {
    private val day1 = LocalDate(2026, 11, 1)

    private fun day(n: Int): LocalDate = day1.plus(n - 1, DateTimeUnit.DAY)

    private fun days(range: IntRange): Set<LocalDate> = range.map(::day).toSet()

    @Test
    fun weekStreakThenGapThenLoggedToday() {
        val score = ScoreCalculator.calculate(joined = day(1), today = day(11), activeDays = days(2..8) + day(11))
        assertEquals(90, score.score)
        assertEquals(8, score.activeDays)
        assertEquals(2, score.missedDays)
        assertEquals(1, score.currentStreak)
        assertEquals(7, score.longestStreak)
        assertEquals(StreakStatus.LoggedToday, score.status)
    }

    @Test
    fun weekStreakThenGapAndNotLoggedToday() {
        val score = ScoreCalculator.calculate(joined = day(1), today = day(11), activeDays = days(2..8))
        assertEquals(80, score.score)
        assertEquals(0, score.currentStreak)
        assertEquals(StreakStatus.StartNew, score.status)
    }

    @Test
    fun joinedTodayWithoutEntries() {
        val score = ScoreCalculator.calculate(joined = day(1), today = day(1), activeDays = emptySet())
        assertEquals(0, score.score)
        assertEquals(0, score.missedDays)
        assertEquals(StreakStatus.FirstEntry, score.status)
    }

    @Test
    fun neverPostedInThirtyDaysIsFloorZero() {
        val score = ScoreCalculator.calculate(joined = day(1), today = day(31), activeDays = emptySet())
        assertEquals(29, score.missedDays)
        assertEquals(0, score.score)
    }

    @Test
    fun streakEndingYesterdayIsAtRisk() {
        val score = ScoreCalculator.calculate(joined = day(1), today = day(6), activeDays = days(2..5))
        assertEquals(4, score.currentStreak)
        assertEquals(StreakStatus.AtRisk, score.status)
    }

    @Test
    fun reviewsAddTwoPointsCappedAtThreePerDay() {
        val reviews = mapOf(day(2) to 5, day(3) to 1)
        val score =
            ScoreCalculator.calculate(
                joined = day(1),
                today = day(3),
                activeDays = days(2..3),
                reviewsPerDay = reviews,
            )
        // 2 active days (20) + reviews capped at 3 + 1 (8).
        assertEquals(28, score.score)
        assertEquals(2, score.currentStreak)
    }

    @Test
    fun weeklyScoreOnlyCountsTheLastSevenDays() {
        val score = ScoreCalculator.calculate(joined = day(1), today = day(14), activeDays = days(2..14))
        // Last 7 days (8..14) all active: 70, without streak bonus.
        assertEquals(70, score.weeklyScore)
        // 13 active days (130) + bonus for reaching 7 (20).
        assertEquals(150, score.score)
    }
}
