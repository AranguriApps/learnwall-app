package com.aranguriapps.learnwall.core

import kotlinx.datetime.LocalDate

private val SHORT_MONTHS = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")

/** Formats a date as "Mar 3, 2026". */
fun LocalDate.formatShort(): String = "${SHORT_MONTHS[month.ordinal]} $day, $year"

/** Formats an integer with thousands separators ("1,240"). */
fun Int.formatThousands(): String {
    val digits = kotlin.math.abs(this).toString()
    val grouped =
        digits
            .reversed()
            .chunked(3)
            .joinToString(",")
            .reversed()
    return if (this < 0) "-$grouped" else grouped
}
