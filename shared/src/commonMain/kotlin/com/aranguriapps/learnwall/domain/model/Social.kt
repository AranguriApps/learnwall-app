package com.aranguriapps.learnwall.domain.model

import kotlinx.datetime.LocalDate
import kotlin.time.Instant

/** Public identity shown next to entries and in lists. */
data class Author(
    val id: String,
    val username: String,
    val displayName: String,
    val countryCode: String,
    val avatarColor: Int,
)

data class SubjectTag(
    val id: String,
    val name: String,
    val color: Int,
)

/** An entry with everything a card needs: author, subject and reactions. */
data class FeedItem(
    val entryId: String,
    val createdAt: Instant,
    val entryDate: LocalDate,
    val content: String,
    val openQuestion: String?,
    val confidence: Int,
    val author: Author,
    val subject: SubjectTag,
    val reactionCount: Int,
    val reactedByMe: Boolean,
    val isPrivate: Boolean = false,
)

data class PublicProfile(
    val author: Author,
    val university: String?,
    val followers: Int,
    val following: Int,
    val isFollowing: Boolean,
)

enum class LeaderboardPeriod { Week, AllTime }

data class LeaderboardEntry(
    val rank: Int,
    val author: Author,
    val points: Int,
    val currentStreak: Int,
)
