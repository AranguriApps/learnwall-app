package com.aranguriapps.learnwall.core

import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

/** How long ago something happened, in the compact form used on cards ("now", "5m", "3h", "2d" or a date). */
sealed interface RelativeTime {
    data object Now : RelativeTime

    data class Minutes(
        val value: Int,
    ) : RelativeTime

    data class Hours(
        val value: Int,
    ) : RelativeTime

    data class Days(
        val value: Int,
    ) : RelativeTime

    data class Date(
        val date: LocalDate,
    ) : RelativeTime
}

object RelativeTimeFormatter {
    private const val DAYS_BEFORE_DATE = 7

    fun format(
        then: Instant,
        now: Instant,
        zone: TimeZone,
    ): RelativeTime {
        val elapsed = now - then
        return when {
            elapsed < 1.minutes -> RelativeTime.Now
            elapsed < 1.hours -> RelativeTime.Minutes(elapsed.inWholeMinutes.toInt())
            elapsed < 1.days -> RelativeTime.Hours(elapsed.inWholeHours.toInt())
            elapsed < DAYS_BEFORE_DATE.days -> RelativeTime.Days(elapsed.inWholeDays.toInt())
            else -> RelativeTime.Date(then.toLocalDateTime(zone).date)
        }
    }
}
