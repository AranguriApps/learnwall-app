package com.aranguriapps.learnwall.core

import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

class RelativeTimeFormatterTest {
    private val now = Instant.parse("2026-12-07T15:00:00Z")

    private fun ago(duration: kotlin.time.Duration) = RelativeTimeFormatter.format(now - duration, now, TimeZone.UTC)

    @Test
    fun underAMinuteIsNow() = assertEquals(RelativeTime.Now, ago(30.seconds))

    @Test
    fun minutes() = assertEquals(RelativeTime.Minutes(5), ago(5.minutes))

    @Test
    fun hours() = assertEquals(RelativeTime.Hours(3), ago(3.hours + 20.minutes))

    @Test
    fun days() = assertEquals(RelativeTime.Days(2), ago(2.days + 1.hours))

    @Test
    fun aWeekOrMoreShowsTheDate() = assertEquals(RelativeTime.Date(LocalDate(2026, 11, 27)), ago(10.days))
}
