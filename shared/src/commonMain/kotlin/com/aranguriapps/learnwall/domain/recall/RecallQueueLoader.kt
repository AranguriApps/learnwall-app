package com.aranguriapps.learnwall.domain.recall

import com.aranguriapps.learnwall.domain.model.Entry
import com.aranguriapps.learnwall.domain.model.Review
import com.aranguriapps.learnwall.domain.model.ReviewResult
import com.aranguriapps.learnwall.domain.model.Subject
import com.aranguriapps.learnwall.domain.repository.EntryRepository
import com.aranguriapps.learnwall.domain.repository.ReviewRepository
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus

/** Days of history considered for recall. */
const val RECALL_ENTRY_WINDOW_DAYS = 90
private const val RECALL_REVIEW_WINDOW_DAYS = 180

data class RecallCard(
    val entry: Entry,
    val subject: Subject,
    val due: DueEntry,
)

data class RecallQueue(
    val cards: List<RecallCard>,
    val reviews: List<Review>,
    val reviewedToday: Int,
    val rememberedToday: Int,
)

/** Loads the person's recent entries and reviews and builds today's recall queue with [ReviewScheduler]. */
class RecallQueueLoader(
    private val entryRepository: EntryRepository,
    private val reviewRepository: ReviewRepository,
) {
    /**
     * @param subjects the person's subjects; entries of subjects not in this list count as archived.
     */
    suspend fun load(
        today: LocalDate,
        subjects: List<Subject>,
        entries: List<Entry>? = null,
    ): Result<RecallQueue> {
        val recentEntries =
            entries
                ?: entryRepository
                    .getMyEntriesSince(today.minus(RECALL_ENTRY_WINDOW_DAYS, DateTimeUnit.DAY))
                    .getOrElse { return Result.failure(it) }
        val reviews =
            reviewRepository
                .getMyReviews(today.minus(RECALL_REVIEW_WINDOW_DAYS, DateTimeUnit.DAY))
                .getOrElse { return Result.failure(it) }
        val subjectsById = subjects.associateBy { it.id }
        val candidates =
            recentEntries.map {
                RecallCandidate(
                    entryId = it.id,
                    entryDate = it.entryDate,
                    confidence = it.confidence,
                    subjectArchived = subjectsById[it.subjectId]?.archived ?: true,
                )
            }
        val entriesById = recentEntries.associateBy { it.id }
        val todays = reviews.filter { it.reviewedOn == today }
        val remaining = (DAILY_RECALL_LIMIT - todays.size).coerceAtLeast(0)
        val cards =
            ReviewScheduler.dailyQueue(candidates, reviews, today, remaining).mapNotNull { due ->
                val entry = entriesById[due.entryId] ?: return@mapNotNull null
                val subject = subjectsById[entry.subjectId] ?: return@mapNotNull null
                RecallCard(entry, subject, due)
            }
        return Result.success(
            RecallQueue(
                cards = cards,
                reviews = reviews,
                reviewedToday = todays.size,
                rememberedToday = todays.count { it.result == ReviewResult.Remembered },
            ),
        )
    }
}
