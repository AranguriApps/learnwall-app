package com.aranguriapps.learnwall.data.remote.mapper

import com.aranguriapps.learnwall.data.remote.dto.NewSubjectDto
import com.aranguriapps.learnwall.data.remote.dto.SubjectDto
import com.aranguriapps.learnwall.data.remote.dto.SubjectKindDto
import com.aranguriapps.learnwall.domain.model.NewSubject
import com.aranguriapps.learnwall.domain.model.Subject
import com.aranguriapps.learnwall.domain.model.SubjectKind

internal fun SubjectKindDto.toDomain(): SubjectKind =
    when (this) {
        SubjectKindDto.Course -> SubjectKind.Course
        SubjectKindDto.SelfStudy -> SubjectKind.SelfStudy
    }

internal fun SubjectKind.toDto(): SubjectKindDto =
    when (this) {
        SubjectKind.Course -> SubjectKindDto.Course
        SubjectKind.SelfStudy -> SubjectKindDto.SelfStudy
    }

internal fun SubjectDto.toDomain(): Subject =
    Subject(
        id = id,
        name = name,
        kind = kind.toDomain(),
        color = color,
        icon = icon,
        examDate = examDate,
        archived = archived,
        createdAt = createdAt,
    )

internal fun NewSubject.toDto(): NewSubjectDto =
    NewSubjectDto(name = name, kind = kind.toDto(), color = color, icon = icon, examDate = examDate)
