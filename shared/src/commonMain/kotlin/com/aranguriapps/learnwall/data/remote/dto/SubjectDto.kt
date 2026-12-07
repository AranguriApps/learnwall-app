package com.aranguriapps.learnwall.data.remote.dto

import kotlinx.datetime.LocalDate
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.time.Instant

@Serializable
enum class SubjectKindDto {
    @SerialName("course")
    Course,

    @SerialName("self_study")
    SelfStudy,
}

@Serializable
data class SubjectDto(
    @SerialName("id") val id: String,
    @SerialName("name") val name: String,
    @SerialName("kind") val kind: SubjectKindDto,
    @SerialName("color") val color: Int,
    @SerialName("icon") val icon: String,
    @SerialName("exam_date") val examDate: LocalDate? = null,
    @SerialName("archived") val archived: Boolean = false,
    @SerialName("created_at") val createdAt: Instant? = null,
)

@Serializable
data class NewSubjectDto(
    @SerialName("name") val name: String,
    @SerialName("kind") val kind: SubjectKindDto,
    @SerialName("color") val color: Int,
    @SerialName("icon") val icon: String,
    // No default: bulk inserts need every object to carry the same keys, so null is always encoded.
    @SerialName("exam_date") val examDate: LocalDate?,
)
