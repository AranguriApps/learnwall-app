package com.aranguriapps.learnwall.data.remote.mapper

import com.aranguriapps.learnwall.data.remote.dto.StudyGuideContentDto
import com.aranguriapps.learnwall.data.remote.dto.StudyGuideResponseDto
import com.aranguriapps.learnwall.data.remote.dto.StudyGuideRowDto
import com.aranguriapps.learnwall.domain.model.GlossaryTerm
import com.aranguriapps.learnwall.domain.model.GuideOpenQuestion
import com.aranguriapps.learnwall.domain.model.KeyConcept
import com.aranguriapps.learnwall.domain.model.QuizQuestion
import com.aranguriapps.learnwall.domain.model.StudyGuide
import kotlinx.datetime.LocalDate
import kotlin.time.Instant

private fun StudyGuideContentDto.toDomain(
    id: String,
    createdAt: Instant,
    entryCount: Int,
    fromDate: LocalDate,
    toDate: LocalDate,
): StudyGuide =
    StudyGuide(
        id = id,
        createdAt = createdAt,
        entryCount = entryCount,
        fromDate = fromDate,
        toDate = toDate,
        summary = summary,
        keyConcepts = keyConcepts.map { KeyConcept(it.title, it.explanation) },
        glossary = glossary.map { GlossaryTerm(it.term, it.definition) },
        quiz = quiz.map { QuizQuestion(it.question, it.answer) },
        openQuestions = openQuestions.map { GuideOpenQuestion(it.question, it.hint) },
    )

internal fun StudyGuideRowDto.toDomain(): StudyGuide = content.toDomain(id, createdAt, entryCount, fromDate, toDate)

internal fun StudyGuideResponseDto.toDomain(): StudyGuide =
    content.toDomain(id, createdAt, entryCount, fromDate, toDate)
