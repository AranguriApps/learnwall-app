package com.aranguriapps.learnwall.core

import kotlinx.datetime.LocalDate

private val SHORT_MONTHS = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")

/** Formats a date as "Mar 3, 2026". */
fun LocalDate.formatShort(): String = "${SHORT_MONTHS[month.ordinal]} $day, $year"
