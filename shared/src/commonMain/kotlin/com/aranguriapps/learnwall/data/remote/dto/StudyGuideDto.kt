package com.aranguriapps.learnwall.data.remote.dto

import kotlinx.datetime.LocalDate
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.time.Instant

@Serializable
data class StudyGuideContentDto(
    @SerialName("summary") val summary: String,
    @SerialName("keyConcepts") val keyConcepts: List<KeyConceptDto> = emptyList(),
    @SerialName("glossary") val glossary: List<GlossaryTermDto> = emptyList(),
    @SerialName("quiz") val quiz: List<QuizQuestionDto> = emptyList(),
    @SerialName("openQuestions") val openQuestions: List<GuideOpenQuestionDto> = emptyList(),
)

@Serializable
data class KeyConceptDto(
    @SerialName("title") val title: String,
    @SerialName("explanation") val explanation: String,
)

@Serializable
data class GlossaryTermDto(
    @SerialName("term") val term: String,
    @SerialName("definition") val definition: String,
)

@Serializable
data class QuizQuestionDto(
    @SerialName("question") val question: String,
    @SerialName("answer") val answer: String,
)

@Serializable
data class GuideOpenQuestionDto(
    @SerialName("question") val question: String,
    @SerialName("hint") val hint: String,
)

/** Row of the study_guides table. */
@Serializable
data class StudyGuideRowDto(
    @SerialName("id") val id: String,
    @SerialName("created_at") val createdAt: Instant,
    @SerialName("entry_count") val entryCount: Int,
    @SerialName("from_date") val fromDate: LocalDate,
    @SerialName("to_date") val toDate: LocalDate,
    @SerialName("content") val content: StudyGuideContentDto,
)

/** Response of the generate-study-guide Edge Function. */
@Serializable
data class StudyGuideResponseDto(
    @SerialName("id") val id: String,
    @SerialName("createdAt") val createdAt: Instant,
    @SerialName("entryCount") val entryCount: Int,
    @SerialName("fromDate") val fromDate: LocalDate,
    @SerialName("toDate") val toDate: LocalDate,
    @SerialName("content") val content: StudyGuideContentDto,
)

@Serializable
data class GenerateGuideRequestDto(
    @SerialName("subjectId") val subjectId: String,
)

@Serializable
data class FunctionErrorDto(
    @SerialName("error") val error: String,
)
