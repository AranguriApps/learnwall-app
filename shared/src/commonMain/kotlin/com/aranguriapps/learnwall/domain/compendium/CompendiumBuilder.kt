package com.aranguriapps.learnwall.domain.compendium

import com.aranguriapps.learnwall.core.formatShort
import com.aranguriapps.learnwall.domain.model.Entry
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus

data class CompendiumWeek(
    val weekStart: LocalDate,
    val entries: List<Entry>,
)

data class OpenQuestion(
    val entryId: String,
    val date: LocalDate,
    val question: String,
)

data class Compendium(
    val subjectName: String,
    val from: LocalDate?,
    val to: LocalDate?,
    val weeks: List<CompendiumWeek>,
    val openQuestions: List<OpenQuestion>,
) {
    val entryCount: Int get() = weeks.sumOf { it.entries.size }
}

/** Turns a subject's entries into a study compendium, without any AI. */
object CompendiumBuilder {
    /** Monday of the ISO week that contains [date]. */
    fun weekStartOf(date: LocalDate): LocalDate = date.minus(date.dayOfWeek.isoDayNumber - 1, DateTimeUnit.DAY)

    /** Groups [entries] by ISO week (oldest first) in chronological order and collects open questions. */
    fun build(
        subjectName: String,
        entries: List<Entry>,
    ): Compendium {
        val sorted = entries.sortedBy { it.entryDate }
        return Compendium(
            subjectName = subjectName,
            from = sorted.firstOrNull()?.entryDate,
            to = sorted.lastOrNull()?.entryDate,
            weeks =
                sorted
                    .groupBy { weekStartOf(it.entryDate) }
                    .map { (start, weekEntries) -> CompendiumWeek(start, weekEntries) },
            openQuestions =
                sorted.mapNotNull { entry ->
                    entry.openQuestion?.takeIf { it.isNotBlank() }?.let { OpenQuestion(entry.id, entry.entryDate, it) }
                },
        )
    }

    /** Markdown export: a heading per week, one bullet per entry, then the open questions as a checklist. */
    fun toMarkdown(compendium: Compendium): String =
        buildString {
            appendLine("# ${compendium.subjectName} · Compendium")
            if (compendium.from != null && compendium.to != null) {
                appendLine()
                appendLine(
                    "_${compendium.entryCount} entries · " +
                        "${compendium.from.formatShort()} – ${compendium.to.formatShort()}_",
                )
            }
            compendium.weeks.forEach { week ->
                appendLine()
                appendLine("## Week of ${week.weekStart.formatShort()}")
                appendLine()
                week.entries.forEach { entry ->
                    appendLine(
                        "- **${entry.entryDate.formatShort()}** (confidence ${entry.confidence}/5): ${entry.content}",
                    )
                }
            }
            if (compendium.openQuestions.isNotEmpty()) {
                appendLine()
                appendLine("## Open questions")
                appendLine()
                compendium.openQuestions.forEach { appendLine("- [ ] ${it.question} _(${it.date.formatShort()})_") }
            }
        }.trimEnd() + "\n"
}
