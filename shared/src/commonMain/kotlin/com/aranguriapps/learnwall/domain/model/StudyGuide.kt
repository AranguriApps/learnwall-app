package com.aranguriapps.learnwall.domain.model

import kotlinx.datetime.LocalDate
import kotlin.time.Instant

/** Minimum number of entries the study guide function accepts. */
const val STUDY_GUIDE_MIN_ENTRIES = 3

data class KeyConcept(
    val title: String,
    val explanation: String,
)

data class GlossaryTerm(
    val term: String,
    val definition: String,
)

data class QuizQuestion(
    val question: String,
    val answer: String,
)

data class GuideOpenQuestion(
    val question: String,
    val hint: String,
)

/** AI study guide built only from the person's own notes on one subject. */
data class StudyGuide(
    val id: String,
    val createdAt: Instant,
    val entryCount: Int,
    val fromDate: LocalDate,
    val toDate: LocalDate,
    val summary: String,
    val keyConcepts: List<KeyConcept>,
    val glossary: List<GlossaryTerm>,
    val quiz: List<QuizQuestion>,
    val openQuestions: List<GuideOpenQuestion>,
)
