package com.aranguriapps.learnwall.ui

import com.aranguriapps.learnwall.domain.model.ActivityDay
import com.aranguriapps.learnwall.domain.model.Entry
import com.aranguriapps.learnwall.domain.model.NewEntry
import com.aranguriapps.learnwall.domain.model.NewProfile
import com.aranguriapps.learnwall.domain.model.NewSubject
import com.aranguriapps.learnwall.domain.model.Review
import com.aranguriapps.learnwall.domain.model.ReviewResult
import com.aranguriapps.learnwall.domain.model.Subject
import com.aranguriapps.learnwall.domain.model.UserProfile
import com.aranguriapps.learnwall.domain.model.UserStats
import com.aranguriapps.learnwall.domain.repository.EntryRepository
import com.aranguriapps.learnwall.domain.repository.ProfileRepository
import com.aranguriapps.learnwall.domain.repository.ReviewRepository
import com.aranguriapps.learnwall.domain.repository.StatsRepository
import com.aranguriapps.learnwall.domain.repository.SubjectRepository
import kotlinx.datetime.LocalDate
import kotlin.time.Clock
import kotlin.time.Instant

class FixedClock(
    private val instant: Instant,
) : Clock {
    override fun now(): Instant = instant
}

class FakeProfileRepository(
    var profile: UserProfile?,
) : ProfileRepository {
    override suspend fun getMyProfile(): Result<UserProfile?> = Result.success(profile)

    override suspend fun isUsernameAvailable(username: String): Result<Boolean> = Result.success(true)

    override suspend fun createProfile(profile: NewProfile): Result<UserProfile> = error("Not used")
}

class FakeSubjectRepository(
    var subjects: List<Subject>,
) : SubjectRepository {
    override suspend fun getMySubjects(): Result<List<Subject>> = Result.success(subjects)

    override suspend fun getSubjectsOf(userId: String): Result<List<Subject>> = Result.success(subjects)

    override suspend fun create(subjects: List<NewSubject>): Result<List<Subject>> = error("Not used")
}

class FakeEntryRepository(
    var entries: List<Entry> = emptyList(),
    var failure: Throwable? = null,
) : EntryRepository {
    val created = mutableListOf<NewEntry>()

    override suspend fun create(entry: NewEntry): Result<Unit> {
        failure?.let { return Result.failure(it) }
        created += entry
        return Result.success(Unit)
    }

    override suspend fun getMyEntriesSince(since: LocalDate): Result<List<Entry>> =
        Result.success(entries.filter { it.entryDate >= since })

    override suspend fun getSubjectEntries(subjectId: String): Result<List<Entry>> =
        Result.success(entries.filter { it.subjectId == subjectId })
}

class FakeStatsRepository(
    var stats: UserStats,
) : StatsRepository {
    override suspend fun getStats(userId: String): Result<UserStats> = Result.success(stats)

    override suspend fun getActivity(
        userId: String,
        weeks: Int,
    ): Result<List<ActivityDay>> = Result.success(emptyList())
}

class FakeReviewRepository(
    var reviews: List<Review> = emptyList(),
) : ReviewRepository {
    override suspend fun getMyReviews(since: LocalDate): Result<List<Review>> =
        Result.success(reviews.filter { it.reviewedOn >= since })

    override suspend fun submitReview(
        entryId: String,
        result: ReviewResult,
    ): Result<Unit> = Result.success(Unit)
}
