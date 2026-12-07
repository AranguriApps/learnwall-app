package com.aranguriapps.learnwall.domain.model

import kotlinx.datetime.LocalDate
import kotlin.time.Instant

enum class SubjectKind { Course, SelfStudy }

data class Subject(
    val id: String,
    val name: String,
    val kind: SubjectKind,
    val color: Int,
    val icon: String,
    val examDate: LocalDate?,
    val archived: Boolean,
    val createdAt: Instant? = null,
)

data class NewSubject(
    val name: String,
    val kind: SubjectKind,
    val color: Int,
    val icon: String,
    val examDate: LocalDate?,
)

/** Icon names stored in the database; they map to drawables in the UI. */
object SubjectIcons {
    const val COURSE = "school"
    const val SELF_STUDY = "menu_book"

    fun defaultFor(kind: SubjectKind): String = if (kind == SubjectKind.Course) COURSE else SELF_STUDY
}
