package com.aranguriapps.learnwall.domain.repository

import com.aranguriapps.learnwall.domain.model.Entry
import com.aranguriapps.learnwall.domain.model.NewEntry
import kotlinx.datetime.LocalDate

interface EntryRepository {
    /** Publishes an entry. The server sets the author and the date in the author's timezone. */
    suspend fun create(entry: NewEntry): Result<Unit>

    /** The signed in user's entries written on or after [since], newest first. */
    suspend fun getMyEntriesSince(since: LocalDate): Result<List<Entry>>

    /** Every entry of one of the user's subjects, oldest first. */
    suspend fun getSubjectEntries(subjectId: String): Result<List<Entry>>
}
