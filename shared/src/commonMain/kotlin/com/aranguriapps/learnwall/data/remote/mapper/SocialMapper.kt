package com.aranguriapps.learnwall.data.remote.mapper

import com.aranguriapps.learnwall.data.remote.dto.AuthorDto
import com.aranguriapps.learnwall.data.remote.dto.FeedItemDto
import com.aranguriapps.learnwall.data.remote.dto.LeaderboardRowDto
import com.aranguriapps.learnwall.data.remote.dto.PublicProfileDto
import com.aranguriapps.learnwall.domain.model.Author
import com.aranguriapps.learnwall.domain.model.FeedItem
import com.aranguriapps.learnwall.domain.model.LeaderboardEntry
import com.aranguriapps.learnwall.domain.model.PublicProfile
import com.aranguriapps.learnwall.domain.model.SubjectTag

internal fun FeedItemDto.toDomain(): FeedItem =
    FeedItem(
        entryId = entryId,
        createdAt = createdAt,
        entryDate = entryDate,
        content = content,
        openQuestion = openQuestion,
        confidence = confidence,
        author = Author(authorId, username, displayName, countryCode, avatarColor),
        subject = SubjectTag(subjectId, subjectName, subjectColor),
        reactionCount = reactionCount,
        reactedByMe = reactedByMe,
        isPrivate = isPrivate,
    )

internal fun PublicProfileDto.toDomain(): PublicProfile =
    PublicProfile(
        author = Author(id, username, displayName, countryCode, avatarColor),
        university = university,
        followers = followers,
        following = following,
        isFollowing = isFollowing,
    )

internal fun AuthorDto.toDomain(): Author = Author(id, username, displayName, countryCode, avatarColor)

internal fun LeaderboardRowDto.toDomain(): LeaderboardEntry =
    LeaderboardEntry(
        rank = rank,
        author = Author(userId, username, displayName, countryCode, avatarColor),
        points = points,
        currentStreak = currentStreak,
    )
