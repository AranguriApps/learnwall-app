package com.aranguriapps.learnwall.domain.readiness

import com.aranguriapps.learnwall.domain.model.CONFIDENCE_MAX
import com.aranguriapps.learnwall.domain.model.Entry
import com.aranguriapps.learnwall.domain.model.Review
import com.aranguriapps.learnwall.domain.model.ReviewResult
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlin.math.roundToInt

const val READINESS_WINDOW_DAYS = 28
const val TARGET_DAYS_PER_WEEK = 3
const val RECENT_ENTRIES_FOR_CONFIDENCE = 10
private const val COVERAGE_WEIGHT = 0.4
private const val CONFIDENCE_WEIGHT = 0.3
private const val RECALL_WEIGHT = 0.3
private const val RECALL_WITHOUT_REVIEWS = 0.5
private const val ON_TRACK_FROM = 40
private const val EXAM_READY_FROM = 70
private const val DAYS_PER_WEEK = 7.0
private const val PERCENT = 100

enum class ReadinessLevel { NeedsWork, OnTrack, ExamReady }

/** The component that holds the score back the most, which decides the tip shown to the person. */
enum class ReadinessTip { LogMore, GenerateGuide, DoRecall }

data class Readiness(
    val score: Int,
    val coverage: Double,
    val confidence: Double,
    val recall: Double,
    val level: ReadinessLevel,
    val tip: ReadinessTip,
)

/**
 * Exam readiness from 0 to 100 for one subject:
 * 40% coverage (days with entries in the last 28 days against a goal of 3 per week),
 * 30% average confidence of the last 10 entries and 30% share of "remembered" reviews (0.5 without reviews).
 */
object ReadinessCalculator {
    /**
     * @param entries the subject's entries, any order.
     * @param reviews reviews of those entries.
     * @param subjectCreated day the subject was created; a younger subject gets a shorter window.
     */
    fun calculate(
        entries: List<Entry>,
        reviews: List<Review>,
        today: LocalDate,
        subjectCreated: LocalDate? = null,
    ): Readiness {
        val defaultStart = today.minus(READINESS_WINDOW_DAYS - 1, DateTimeUnit.DAY)
        val windowStart = subjectCreated?.takeIf { it > defaultStart } ?: defaultStart
        val windowDays = (today.toEpochDays() - windowStart.toEpochDays() + 1).toInt().coerceAtLeast(1)
        val targetDays = (TARGET_DAYS_PER_WEEK * windowDays / DAYS_PER_WEEK).coerceAtLeast(1.0)
        val activeDays =
            entries
                .map { it.entryDate }
                .filter { it in windowStart..today }
                .toSet()
                .size
        val coverage = (activeDays / targetDays).coerceAtMost(1.0)

        val recent = entries.sortedByDescending { it.entryDate }.take(RECENT_ENTRIES_FOR_CONFIDENCE)
        val confidence = if (recent.isEmpty()) 0.0 else recent.map { it.confidence }.average() / CONFIDENCE_MAX

        val entryIds = entries.map { it.id }.toSet()
        val subjectReviews = reviews.filter { it.entryId in entryIds }
        val recall =
            if (subjectReviews.isEmpty()) {
                RECALL_WITHOUT_REVIEWS
            } else {
                subjectReviews.count { it.result == ReviewResult.Remembered }.toDouble() / subjectReviews.size
            }

        val score =
            (PERCENT * (COVERAGE_WEIGHT * coverage + CONFIDENCE_WEIGHT * confidence + RECALL_WEIGHT * recall))
                .roundToInt()
        return Readiness(
            score = score,
            coverage = coverage,
            confidence = confidence,
            recall = recall,
            level =
                when {
                    score >= EXAM_READY_FROM -> ReadinessLevel.ExamReady
                    score >= ON_TRACK_FROM -> ReadinessLevel.OnTrack
                    else -> ReadinessLevel.NeedsWork
                },
            tip =
                when (minOf(coverage, confidence, recall)) {
                    coverage -> ReadinessTip.LogMore
                    confidence -> ReadinessTip.GenerateGuide
                    else -> ReadinessTip.DoRecall
                },
        )
    }
}
