package com.aranguriapps.learnwall.domain.repository

import com.aranguriapps.learnwall.domain.model.Review
import com.aranguriapps.learnwall.domain.model.ReviewResult
import kotlinx.datetime.LocalDate

interface ReviewRepository {
    suspend fun getMyReviews(since: LocalDate): Result<List<Review>>

    /** Records a review for today; the server sets the date in the person's timezone. */
    suspend fun submitReview(
        entryId: String,
        result: ReviewResult,
    ): Result<Unit>
}
