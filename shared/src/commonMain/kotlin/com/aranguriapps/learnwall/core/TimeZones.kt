package com.aranguriapps.learnwall.core

import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import kotlin.time.Clock

/** The profile timezone, falling back to the device one if the stored id is unknown. */
fun timeZoneOrSystem(id: String?): TimeZone =
    id?.let { runCatching { TimeZone.of(it) }.getOrNull() } ?: TimeZone.currentSystemDefault()

fun Clock.today(zone: TimeZone): LocalDate = todayIn(zone)
