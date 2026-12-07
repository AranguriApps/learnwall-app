package com.aranguriapps.learnwall.domain.recall

import com.aranguriapps.learnwall.domain.model.Review
import com.aranguriapps.learnwall.domain.model.ReviewResult
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ReviewSchedulerTest {
    private val start = LocalDate(2026, 11, 1)

    private fun day(n: Int): LocalDate = start.plus(n, DateTimeUnit.DAY)

    private fun candidate(
        id: String,
        written: Int,
        confidence: Int = 3,
        archived: Boolean = false,
    ) = RecallCandidate(id, day(written), confidence, archived)

    @Test
    fun newEntryIsDueTheNextDay() {
        assertEquals(day(1), ReviewScheduler.nextDue(day(0), emptyList()))
    }

    @Test
    fun twoRememberedMeansNextReviewInSevenDays() {
        val reviews =
            listOf(Review("e", day(1), ReviewResult.Remembered), Review("e", day(4), ReviewResult.Remembered))
        assertEquals(2, ReviewScheduler.stageOf(reviews))
        assertEquals(day(11), ReviewScheduler.nextDue(day(0), reviews))
    }

    @Test
    fun forgotResetsToTomorrow() {
        val reviews =
            listOf(
                Review("e", day(1), ReviewResult.Remembered),
                Review("e", day(4), ReviewResult.Remembered),
                Review("e", day(11), ReviewResult.Forgot),
            )
        assertEquals(0, ReviewScheduler.stageOf(reviews))
        assertEquals(day(12), ReviewScheduler.nextDue(day(0), reviews))
    }

    @Test
    fun queueIsLimitedAndSortedByOverdueThenConfidence() {
        val candidates =
            listOf(
                candidate("recent", written = 8, confidence = 1),
                candidate("old-confident", written = 2, confidence = 5),
                candidate("old-unsure", written = 2, confidence = 2),
                candidate("oldest", written = 0, confidence = 4),
            )
        val queue = ReviewScheduler.dailyQueue(candidates, emptyList(), today = day(10))
        assertEquals(listOf("oldest", "old-unsure", "old-confident"), queue.map { it.entryId })
    }

    @Test
    fun entriesReviewedTodayDoNotReappear() {
        val reviews = listOf(Review("a", day(10), ReviewResult.Forgot))
        val queue = ReviewScheduler.dailyQueue(listOf(candidate("a", written = 0)), reviews, today = day(10))
        assertTrue(queue.isEmpty())
    }

    @Test
    fun archivedSubjectsAreExcluded() {
        val queue =
            ReviewScheduler.dailyQueue(
                listOf(candidate("a", written = 0, archived = true)),
                emptyList(),
                day(10),
            )
        assertTrue(queue.isEmpty())
    }

    @Test
    fun entriesNotDueYetAreSkipped() {
        val queue = ReviewScheduler.dailyQueue(listOf(candidate("today", written = 10)), emptyList(), day(10))
        assertTrue(queue.isEmpty())
    }
}
