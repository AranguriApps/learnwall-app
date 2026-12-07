package com.aranguriapps.learnwall.data.remote.dto

import kotlinx.datetime.LocalDate
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlin.test.Test
import kotlin.test.assertEquals

class NewSubjectDtoTest {
    @Test
    fun bulkInsertObjectsShareTheSameKeysWithAndWithoutExamDate() {
        val json = Json { encodeDefaults = false }
        val encoded =
            json.encodeToString(
                listOf(
                    NewSubjectDto("Operating Systems", SubjectKindDto.Course, 0, "school", LocalDate(2026, 12, 20)),
                    NewSubjectDto("Kotlin", SubjectKindDto.SelfStudy, 1, "menu_book", null),
                ),
            )
        val keys = json.parseToJsonElement(encoded).jsonArray.map { it.jsonObject.keys }
        assertEquals(keys[0], keys[1])
    }
}
