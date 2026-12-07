package com.aranguriapps.learnwall.domain.recall

import com.aranguriapps.learnwall.domain.model.Review
import com.aranguriapps.learnwall.domain.model.ReviewResult
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

const val DAILY_RECALL_LIMIT = 3

/** Days until the next review for each Leitner stage; stages past the end reuse the last interval. */
val RECALL_INTERVAL_DAYS = listOf(1, 3, 7, 14, 30)

/** The minimum an entry needs for scheduling. */
data class RecallCandidate(
    val entryId: String,
    val entryDate: LocalDate,
    val confidence: Int,
    val subjectArchived: Boolean,
)

/** An entry due for review today, with how many days late it is. */
data class DueEntry(
    val entryId: String,
    val dueOn: LocalDate,
    val daysOverdue: Int,
    val stage: Int,
)

/**
 * Spaced repetition over the person's own notes, with Leitner style intervals (1, 3, 7, 14, 30 days).
 * The `reviews` table is the only state: the stage is the number of consecutive "remembered" since the last "forgot".
 */
object ReviewScheduler {
    /** Stage of an entry from its reviews in any order. */
    fun stageOf(reviews: List<Review>): Int =
        reviews
            .sortedBy { it.reviewedOn }
            .takeLastWhile { it.result == ReviewResult.Remembered }
            .size

    /** Day the entry should be reviewed next. A never reviewed entry is due the day after it was written. */
    fun nextDue(
        entryDate: LocalDate,
        reviews: List<Review>,
    ): LocalDate {
        val last =
            reviews.maxByOrNull { it.reviewedOn }
                ?: return entryDate.plus(RECALL_INTERVAL_DAYS.first(), DateTimeUnit.DAY)
        val interval = RECALL_INTERVAL_DAYS[minOf(stageOf(reviews), RECALL_INTERVAL_DAYS.lastIndex)]
        return last.reviewedOn.plus(interval, DateTimeUnit.DAY)
    }

    /**
     * Today's queue: entries of active subjects due today or earlier and not reviewed today,
     * most overdue first, then lowest confidence, limited to [limit].
     */
    fun dailyQueue(
        candidates: List<RecallCandidate>,
        reviews: List<Review>,
        today: LocalDate,
        limit: Int = DAILY_RECALL_LIMIT,
    ): List<DueEntry> {
        val reviewsByEntry = reviews.groupBy { it.entryId }
        return candidates
            .asSequence()
            .filter { !it.subjectArchived }
            .mapNotNull { candidate ->
                val entryReviews = reviewsByEntry[candidate.entryId].orEmpty()
                if (entryReviews.any { it.reviewedOn == today }) return@mapNotNull null
                val due = nextDue(candidate.entryDate, entryReviews)
                val overdue = (today.toEpochDays() - due.toEpochDays()).toInt()
                if (overdue < 0) return@mapNotNull null
                candidate to DueEntry(candidate.entryId, due, overdue, stageOf(entryReviews))
            }.sortedWith(
                compareByDescending<Pair<RecallCandidate, DueEntry>> {
                    it.second.daysOverdue
                }.thenBy { it.first.confidence },
            ).take(limit)
            .map { it.second }
            .toList()
    }
}
