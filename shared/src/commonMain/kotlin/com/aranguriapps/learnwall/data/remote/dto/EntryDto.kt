package com.aranguriapps.learnwall.data.remote.dto

import kotlinx.datetime.LocalDate
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

const val VISIBILITY_PUBLIC = "public"
const val VISIBILITY_PRIVATE = "private"

@Serializable
data class EntryDto(
    @SerialName("id") val id: String,
    @SerialName("subject_id") val subjectId: String,
    @SerialName("entry_date") val entryDate: LocalDate,
    @SerialName("content") val content: String,
    @SerialName("open_question") val openQuestion: String? = null,
    @SerialName("confidence") val confidence: Int,
    @SerialName("visibility") val visibility: String,
)

@Serializable
data class NewEntryDto(
    @SerialName("subject_id") val subjectId: String,
    @SerialName("content") val content: String,
    @SerialName("open_question") val openQuestion: String?,
    @SerialName("confidence") val confidence: Int,
    @SerialName("visibility") val visibility: String,
)

@Serializable
data class UserStatsDto(
    @SerialName("score") val score: Int,
    @SerialName("weekly_score") val weeklyScore: Int,
    @SerialName("current_streak") val currentStreak: Int,
    @SerialName("longest_streak") val longestStreak: Int,
    @SerialName("active_days") val activeDays: Int,
    @SerialName("logged_today") val loggedToday: Boolean,
)

@Serializable
data class ActivityDayDto(
    @SerialName("day") val day: LocalDate,
    @SerialName("entry_count") val entryCount: Int,
)

@Serializable
data class ReviewDto(
    @SerialName("entry_id") val entryId: String,
    @SerialName("reviewed_on") val reviewedOn: LocalDate,
    @SerialName("result") val result: String,
)

@Serializable
data class NewReviewDto(
    @SerialName("entry_id") val entryId: String,
    @SerialName("result") val result: String,
)
