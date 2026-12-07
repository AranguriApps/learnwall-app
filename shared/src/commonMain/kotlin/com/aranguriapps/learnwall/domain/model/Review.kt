package com.aranguriapps.learnwall.domain.model

import kotlinx.datetime.LocalDate

enum class ReviewResult { Remembered, Forgot }

data class Review(
    val entryId: String,
    val reviewedOn: LocalDate,
    val result: ReviewResult,
)
