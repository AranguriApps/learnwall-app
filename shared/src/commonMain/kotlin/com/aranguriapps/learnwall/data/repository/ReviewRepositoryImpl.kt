package com.aranguriapps.learnwall.data.repository

import com.aranguriapps.learnwall.data.remote.dto.NewReviewDto
import com.aranguriapps.learnwall.data.remote.dto.ReviewDto
import com.aranguriapps.learnwall.data.remote.mapper.toDomain
import com.aranguriapps.learnwall.data.remote.mapper.toDto
import com.aranguriapps.learnwall.data.remote.runCatchingDomain
import com.aranguriapps.learnwall.domain.model.Review
import com.aranguriapps.learnwall.domain.model.ReviewResult
import com.aranguriapps.learnwall.domain.repository.ReviewRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.datetime.LocalDate

private const val REVIEWS = "reviews"

class ReviewRepositoryImpl(
    private val client: SupabaseClient,
) : ReviewRepository {
    // RLS only returns the signed in user's reviews.
    override suspend fun getMyReviews(since: LocalDate): Result<List<Review>> =
        runCatchingDomain {
            client
                .from(REVIEWS)
                .select { filter { gte("reviewed_on", since.toString()) } }
                .decodeList<ReviewDto>()
                .map { it.toDomain() }
        }

    override suspend fun submitReview(
        entryId: String,
        result: ReviewResult,
    ): Result<Unit> =
        runCatchingDomain {
            client.from(REVIEWS).insert(NewReviewDto(entryId = entryId, result = result.toDto()))
            Unit
        }
}
