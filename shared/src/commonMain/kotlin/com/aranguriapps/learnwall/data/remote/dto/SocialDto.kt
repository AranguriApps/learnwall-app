package com.aranguriapps.learnwall.data.remote.dto

import kotlinx.datetime.LocalDate
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.time.Instant

@Serializable
data class FeedItemDto(
    @SerialName("entry_id") val entryId: String,
    @SerialName("created_at") val createdAt: Instant,
    @SerialName("entry_date") val entryDate: LocalDate,
    @SerialName("content") val content: String,
    @SerialName("open_question") val openQuestion: String? = null,
    @SerialName("confidence") val confidence: Int,
    @SerialName("author_id") val authorId: String,
    @SerialName("username") val username: String,
    @SerialName("display_name") val displayName: String,
    @SerialName("country_code") val countryCode: String,
    @SerialName("avatar_color") val avatarColor: Int,
    @SerialName("subject_id") val subjectId: String,
    @SerialName("subject_name") val subjectName: String,
    @SerialName("subject_color") val subjectColor: Int,
    @SerialName("reaction_count") val reactionCount: Int,
    @SerialName("reacted_by_me") val reactedByMe: Boolean,
    @SerialName("is_private") val isPrivate: Boolean = false,
)

@Serializable
data class PublicProfileDto(
    @SerialName("id") val id: String,
    @SerialName("username") val username: String,
    @SerialName("display_name") val displayName: String,
    @SerialName("country_code") val countryCode: String,
    @SerialName("university") val university: String? = null,
    @SerialName("avatar_color") val avatarColor: Int,
    @SerialName("followers") val followers: Int,
    @SerialName("following") val following: Int,
    @SerialName("is_following") val isFollowing: Boolean,
)

@Serializable
data class AuthorDto(
    @SerialName("id") val id: String,
    @SerialName("username") val username: String,
    @SerialName("display_name") val displayName: String,
    @SerialName("country_code") val countryCode: String,
    @SerialName("avatar_color") val avatarColor: Int,
)

@Serializable
data class LeaderboardRowDto(
    @SerialName("rank") val rank: Int,
    @SerialName("user_id") val userId: String,
    @SerialName("username") val username: String,
    @SerialName("display_name") val displayName: String,
    @SerialName("country_code") val countryCode: String,
    @SerialName("avatar_color") val avatarColor: Int,
    @SerialName("points") val points: Int,
    @SerialName("current_streak") val currentStreak: Int,
)

@Serializable
data class FollowDto(
    @SerialName("follower_id") val followerId: String? = null,
    @SerialName("followee_id") val followeeId: String,
)

@Serializable
data class ReactionDto(
    @SerialName("entry_id") val entryId: String,
)
