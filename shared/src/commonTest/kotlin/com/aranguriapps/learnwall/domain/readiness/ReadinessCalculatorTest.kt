package com.aranguriapps.learnwall.domain.readiness

import com.aranguriapps.learnwall.domain.model.Entry
import com.aranguriapps.learnwall.domain.model.Review
import com.aranguriapps.learnwall.domain.model.ReviewResult
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlin.test.Test
import kotlin.test.assertEquals

class ReadinessCalculatorTest {
    private val today = LocalDate(2026, 12, 7)

    private fun entry(
        daysAgo: Int,
        confidence: Int,
    ) = Entry("e$daysAgo", "s", today.minus(daysAgo, DateTimeUnit.DAY), "content", null, confidence, true)

    @Test
    fun noDataScoresOnlyTheNeutralRecall() {
        val readiness = ReadinessCalculator.calculate(emptyList(), emptyList(), today)
        assertEquals(15, readiness.score)
        assertEquals(ReadinessLevel.NeedsWork, readiness.level)
        assertEquals(ReadinessTip.LogMore, readiness.tip)
    }

    @Test
    fun perfectSubjectIsOneHundred() {
        val entries = (0 until 28 step 2).map { entry(it, confidence = 5) }
        val reviews = entries.map { Review(it.id, today, ReviewResult.Remembered) }
        val readiness = ReadinessCalculator.calculate(entries, reviews, today)
        assertEquals(100, readiness.score)
        assertEquals(ReadinessLevel.ExamReady, readiness.level)
    }

    @Test
    fun withoutReviewsRecallIsHalf() {
        val entries = (0 until 28 step 2).map { entry(it, confidence = 5) }
        val readiness = ReadinessCalculator.calculate(entries, emptyList(), today)
        assertEquals(0.5, readiness.recall)
        assertEquals(85, readiness.score)
        assertEquals(ReadinessTip.DoRecall, readiness.tip)
    }

    @Test
    fun lowConfidenceSuggestsAStudyGuide() {
        val entries = (0 until 28 step 2).map { entry(it, confidence = 1) }
        val reviews = entries.map { Review(it.id, today, ReviewResult.Remembered) }
        val readiness = ReadinessCalculator.calculate(entries, reviews, today)
        assertEquals(ReadinessTip.GenerateGuide, readiness.tip)
        assertEquals(76, readiness.score)
    }

    @Test
    fun youngSubjectUsesAShorterWindow() {
        val entries = listOf(entry(0, 3), entry(1, 3), entry(2, 3))
        val readiness =
            ReadinessCalculator.calculate(
                entries,
                emptyList(),
                today,
                subjectCreated = today.minus(6, DateTimeUnit.DAY),
            )
        assertEquals(1.0, readiness.coverage)
    }
}
