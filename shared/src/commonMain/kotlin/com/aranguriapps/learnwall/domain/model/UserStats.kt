package com.aranguriapps.learnwall.domain.model

import kotlinx.datetime.LocalDate

/** Server computed stats (see the `user_stats` SQL function). */
data class UserStats(
    val score: Int,
    val weeklyScore: Int,
    val currentStreak: Int,
    val longestStreak: Int,
    val activeDays: Int,
    val loggedToday: Boolean,
)

data class ActivityDay(
    val day: LocalDate,
    val entryCount: Int,
)
