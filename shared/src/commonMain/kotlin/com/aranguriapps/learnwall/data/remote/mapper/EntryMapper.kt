package com.aranguriapps.learnwall.data.remote.mapper

import com.aranguriapps.learnwall.data.remote.dto.ActivityDayDto
import com.aranguriapps.learnwall.data.remote.dto.EntryDto
import com.aranguriapps.learnwall.data.remote.dto.NewEntryDto
import com.aranguriapps.learnwall.data.remote.dto.ReviewDto
import com.aranguriapps.learnwall.data.remote.dto.UserStatsDto
import com.aranguriapps.learnwall.data.remote.dto.VISIBILITY_PRIVATE
import com.aranguriapps.learnwall.data.remote.dto.VISIBILITY_PUBLIC
import com.aranguriapps.learnwall.domain.model.ActivityDay
import com.aranguriapps.learnwall.domain.model.Entry
import com.aranguriapps.learnwall.domain.model.NewEntry
import com.aranguriapps.learnwall.domain.model.Review
import com.aranguriapps.learnwall.domain.model.ReviewResult
import com.aranguriapps.learnwall.domain.model.UserStats

private const val RESULT_REMEMBERED = "remembered"
private const val RESULT_FORGOT = "forgot"

internal fun EntryDto.toDomain(): Entry =
    Entry(
        id = id,
        subjectId = subjectId,
        entryDate = entryDate,
        content = content,
        openQuestion = openQuestion,
        confidence = confidence,
        isPublic = visibility == VISIBILITY_PUBLIC,
    )

internal fun NewEntry.toDto(): NewEntryDto =
    NewEntryDto(
        subjectId = subjectId,
        content = content,
        openQuestion = openQuestion,
        confidence = confidence,
        visibility = if (isPublic) VISIBILITY_PUBLIC else VISIBILITY_PRIVATE,
    )

internal fun UserStatsDto.toDomain(): UserStats =
    UserStats(
        score = score,
        weeklyScore = weeklyScore,
        currentStreak = currentStreak,
        longestStreak = longestStreak,
        activeDays = activeDays,
        loggedToday = loggedToday,
    )

internal fun ActivityDayDto.toDomain(): ActivityDay = ActivityDay(day = day, entryCount = entryCount)

internal fun ReviewDto.toDomain(): Review =
    Review(
        entryId = entryId,
        reviewedOn = reviewedOn,
        result = if (result == RESULT_REMEMBERED) ReviewResult.Remembered else ReviewResult.Forgot,
    )

internal fun ReviewResult.toDto(): String =
    when (this) {
        ReviewResult.Remembered -> RESULT_REMEMBERED
        ReviewResult.Forgot -> RESULT_FORGOT
    }
