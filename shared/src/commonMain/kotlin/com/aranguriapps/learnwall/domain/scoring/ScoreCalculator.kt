package com.aranguriapps.learnwall.domain.scoring

import kotlinx.datetime.LocalDate

const val POINTS_PER_ACTIVE_DAY = 10
const val POINTS_PER_MISSED_DAY = 5
const val STREAK_BONUS_POINTS = 20
const val STREAK_BONUS_EVERY_DAYS = 7
const val POINTS_PER_REVIEW = 2
const val MAX_REVIEWS_PER_DAY = 3
private const val WEEK_DAYS = 7

/** What the person should do next to keep growing. */
enum class StreakStatus {
    /** Logged today: the streak is safe. */
    LoggedToday,

    /** Has a streak that ends yesterday: logging today keeps it. */
    AtRisk,

    /** Logged before but the streak is broken. */
    StartNew,

    /** Never logged. */
    FirstEntry,
}

/** Points and streaks of one person, following the same rules as the `user_stats` SQL function. */
data class UserScore(
    val score: Int,
    val weeklyScore: Int,
    val currentStreak: Int,
    val longestStreak: Int,
    val activeDays: Int,
    val missedDays: Int,
    val loggedToday: Boolean,
    val status: StreakStatus,
)

/**
 * Computes points and streaks. Kept in sync with the `user_stats` SQL function in the functions migration,
 * which is the source of truth for the leaderboard; this copy powers the app's own UI and is unit tested.
 */
object ScoreCalculator {
    /**
     * @param joined the day the person signed up, in their timezone. It never counts as missed.
     * @param today the current day in the person's timezone. It never counts as missed until it ends.
     * @param activeDays days with at least one entry, public or private.
     * @param reviewsPerDay number of Daily recall reviews per day; at most [MAX_REVIEWS_PER_DAY] count.
     */
    fun calculate(
        joined: LocalDate,
        today: LocalDate,
        activeDays: Set<LocalDate>,
        reviewsPerDay: Map<LocalDate, Int> = emptyMap(),
    ): UserScore {
        val todayN = today.toEpochDays()
        val joinedN = joined.toEpochDays()
        val days =
            activeDays
                .map { it.toEpochDays() }
                .filter { it <= todayN }
                .sorted()
                .toSet()

        val runs = runsOf(days)
        val bonus = runs.sumOf { it.length / STREAK_BONUS_EVERY_DAYS } * STREAK_BONUS_POINTS
        val longest = runs.maxOfOrNull { it.length } ?: 0
        val current = runs.filter { it.lastDay >= todayN - 1 }.maxOfOrNull { it.length } ?: 0

        val missed = missedBetween(fromExclusive = joinedN, toExclusive = todayN, days = days)
        val weekStart = todayN - (WEEK_DAYS - 1)
        val activeWeek = days.count { it >= weekStart }
        val missedWeek =
            missedBetween(fromExclusive = maxOf(weekStart, joinedN + 1) - 1, toExclusive = todayN, days = days)

        val cappedReviews =
            reviewsPerDay
                .filterKeys { it.toEpochDays() <= todayN }
                .mapKeys { it.key.toEpochDays() }
                .mapValues { minOf(it.value, MAX_REVIEWS_PER_DAY) }
        val recallPoints = cappedReviews.values.sum() * POINTS_PER_REVIEW
        val recallPointsWeek = cappedReviews.filterKeys { it >= weekStart }.values.sum() * POINTS_PER_REVIEW

        val loggedToday = todayN in days
        val score = POINTS_PER_ACTIVE_DAY * days.size - POINTS_PER_MISSED_DAY * missed + bonus + recallPoints
        val weekly = POINTS_PER_ACTIVE_DAY * activeWeek - POINTS_PER_MISSED_DAY * missedWeek + recallPointsWeek
        return UserScore(
            score = maxOf(0, score),
            weeklyScore = maxOf(0, weekly),
            currentStreak = current,
            longestStreak = longest,
            activeDays = days.size,
            missedDays = missed,
            loggedToday = loggedToday,
            status = statusOf(loggedToday, current, days.size),
        )
    }

    /** Streak status from already computed stats (for example the server's `user_stats`). */
    fun statusOf(
        loggedToday: Boolean,
        currentStreak: Int,
        activeDays: Int,
    ): StreakStatus =
        when {
            loggedToday -> StreakStatus.LoggedToday
            currentStreak > 0 -> StreakStatus.AtRisk
            activeDays > 0 -> StreakStatus.StartNew
            else -> StreakStatus.FirstEntry
        }

    private data class Run(
        val length: Int,
        val lastDay: Long,
    )

    private fun runsOf(sortedDays: Set<Long>): List<Run> {
        val runs = mutableListOf<Run>()
        var start: Long? = null
        var previous: Long? = null
        for (day in sortedDays) {
            if (previous == null || day != previous + 1) {
                if (start != null && previous != null) runs += Run((previous - start + 1).toInt(), previous)
                start = day
            }
            previous = day
        }
        if (start != null && previous != null) runs += Run((previous - start + 1).toInt(), previous)
        return runs
    }

    /** Days strictly between the two bounds without entries. */
    private fun missedBetween(
        fromExclusive: Long,
        toExclusive: Long,
        days: Set<Long>,
    ): Int {
        val span = toExclusive - fromExclusive - 1
        if (span <= 0) return 0
        val active = days.count { it in (fromExclusive + 1) until toExclusive }
        return maxOf(0, (span - active).toInt())
    }
}
