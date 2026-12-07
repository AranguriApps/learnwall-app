package com.aranguriapps.learnwall.domain.model

import kotlinx.datetime.LocalDate

const val ENTRY_MIN_LENGTH = 80
const val ENTRY_MAX_LENGTH = 1500
const val OPEN_QUESTION_MAX_LENGTH = 200
const val CONFIDENCE_MIN = 1
const val CONFIDENCE_MAX = 5

data class Entry(
    val id: String,
    val subjectId: String,
    val entryDate: LocalDate,
    val content: String,
    val openQuestion: String?,
    val confidence: Int,
    val isPublic: Boolean,
)

data class NewEntry(
    val subjectId: String,
    val content: String,
    val openQuestion: String?,
    val confidence: Int,
    val isPublic: Boolean,
)
