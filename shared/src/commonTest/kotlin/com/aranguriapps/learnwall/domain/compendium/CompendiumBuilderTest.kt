package com.aranguriapps.learnwall.domain.compendium

import com.aranguriapps.learnwall.domain.model.Entry
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class CompendiumBuilderTest {
    private fun entry(
        id: String,
        date: LocalDate,
        question: String? = null,
    ) = Entry(id, "s", date, "Note $id", question, 3, true)

    // Mon Nov 30, Wed Dec 2, Mon Dec 7 2026.
    private val entries =
        listOf(
            entry("c", LocalDate(2026, 12, 7)),
            entry("a", LocalDate(2026, 11, 30), question = "Why?"),
            entry("b", LocalDate(2026, 12, 2)),
        )

    @Test
    fun groupsByIsoWeekInChronologicalOrder() {
        val compendium = CompendiumBuilder.build("OS", entries)
        assertEquals(listOf(LocalDate(2026, 11, 30), LocalDate(2026, 12, 7)), compendium.weeks.map { it.weekStart })
        assertEquals(
            listOf("a", "b"),
            compendium.weeks
                .first()
                .entries
                .map { it.id },
        )
        assertEquals(3, compendium.entryCount)
    }

    @Test
    fun sundayBelongsToThePreviousMonday() {
        assertEquals(LocalDate(2026, 11, 30), CompendiumBuilder.weekStartOf(LocalDate(2026, 12, 6)))
    }

    @Test
    fun exportsMarkdown() {
        val expected =
            """
            # OS · Compendium

            _3 entries · Nov 30, 2026 – Dec 7, 2026_

            ## Week of Nov 30, 2026

            - **Nov 30, 2026** (confidence 3/5): Note a
            - **Dec 2, 2026** (confidence 3/5): Note b

            ## Week of Dec 7, 2026

            - **Dec 7, 2026** (confidence 3/5): Note c

            ## Open questions

            - [ ] Why? _(Nov 30, 2026)_

            """.trimIndent()
        assertEquals(expected, CompendiumBuilder.toMarkdown(CompendiumBuilder.build("OS", entries)))
    }
}
