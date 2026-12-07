package com.aranguriapps.learnwall.data.repository

import com.aranguriapps.learnwall.core.DomainError
import com.aranguriapps.learnwall.data.remote.dto.EntryDto
import com.aranguriapps.learnwall.data.remote.mapper.toDomain
import com.aranguriapps.learnwall.data.remote.mapper.toDto
import com.aranguriapps.learnwall.data.remote.runCatchingDomain
import com.aranguriapps.learnwall.domain.model.Entry
import com.aranguriapps.learnwall.domain.model.NewEntry
import com.aranguriapps.learnwall.domain.repository.EntryRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.datetime.LocalDate

private const val ENTRIES = "entries"

class EntryRepositoryImpl(
    private val client: SupabaseClient,
) : EntryRepository {
    override suspend fun create(entry: NewEntry): Result<Unit> =
        runCatchingDomain {
            client.from(ENTRIES).insert(entry.toDto())
            Unit
        }

    override suspend fun getMyEntriesSince(since: LocalDate): Result<List<Entry>> =
        runCatchingDomain {
            val userId = client.auth.currentUserOrNull()?.id ?: throw DomainError.Unauthorized()
            client
                .from(ENTRIES)
                .select {
                    filter {
                        eq("user_id", userId)
                        gte("entry_date", since.toString())
                    }
                    order("created_at", Order.DESCENDING)
                }.decodeList<EntryDto>()
                .map { it.toDomain() }
        }

    override suspend fun getSubjectEntries(subjectId: String): Result<List<Entry>> =
        runCatchingDomain {
            client
                .from(ENTRIES)
                .select {
                    filter { eq("subject_id", subjectId) }
                    order("created_at", Order.ASCENDING)
                }.decodeList<EntryDto>()
                .map { it.toDomain() }
        }
}
