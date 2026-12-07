package com.aranguriapps.learnwall.domain.repository

import com.aranguriapps.learnwall.domain.model.Author
import com.aranguriapps.learnwall.domain.model.FeedItem
import com.aranguriapps.learnwall.domain.model.LeaderboardEntry
import com.aranguriapps.learnwall.domain.model.LeaderboardPeriod
import com.aranguriapps.learnwall.domain.model.PublicProfile
import kotlin.time.Instant

const val FEED_PAGE_SIZE = 20

interface FeedRepository {
    /** Own entries plus public entries of followed people, newest first, older than [before]. */
    suspend fun getFeed(before: Instant?): Result<List<FeedItem>>

    /** Entries of one person (private ones only for the owner), optionally for one subject. */
    suspend fun getProfileEntries(
        userId: String,
        subjectId: String?,
        before: Instant?,
    ): Result<List<FeedItem>>

    suspend fun setReaction(
        entryId: String,
        reacted: Boolean,
    ): Result<Unit>
}

interface FollowRepository {
    suspend fun follow(userId: String): Result<Unit>

    suspend fun unfollow(userId: String): Result<Unit>

    /** Ids of the people the signed in user follows. */
    suspend fun getFollowingIds(): Result<Set<String>>
}

interface PeopleRepository {
    suspend fun getProfile(username: String): Result<PublicProfile>

    suspend fun search(query: String): Result<List<Author>>

    suspend fun getLeaderboard(
        countryCode: String?,
        period: LeaderboardPeriod,
    ): Result<List<LeaderboardEntry>>
}
