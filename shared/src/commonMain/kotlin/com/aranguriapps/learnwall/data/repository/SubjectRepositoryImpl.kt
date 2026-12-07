package com.aranguriapps.learnwall.data.repository

import com.aranguriapps.learnwall.core.DomainError
import com.aranguriapps.learnwall.data.remote.dto.SubjectDto
import com.aranguriapps.learnwall.data.remote.mapper.toDomain
import com.aranguriapps.learnwall.data.remote.mapper.toDto
import com.aranguriapps.learnwall.data.remote.runCatchingDomain
import com.aranguriapps.learnwall.domain.model.NewSubject
import com.aranguriapps.learnwall.domain.model.Subject
import com.aranguriapps.learnwall.domain.repository.SubjectRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order

private const val SUBJECTS = "subjects"

class SubjectRepositoryImpl(
    private val client: SupabaseClient,
) : SubjectRepository {
    override suspend fun getMySubjects(): Result<List<Subject>> {
        val userId = client.auth.currentUserOrNull()?.id ?: return Result.failure(DomainError.Unauthorized())
        return getSubjectsOf(userId)
    }

    override suspend fun getSubjectsOf(userId: String): Result<List<Subject>> =
        runCatchingDomain {
            client
                .from(SUBJECTS)
                .select {
                    filter {
                        eq("user_id", userId)
                        eq("archived", false)
                    }
                    order("created_at", Order.ASCENDING)
                }.decodeList<SubjectDto>()
                .map { it.toDomain() }
        }

    override suspend fun create(subjects: List<NewSubject>): Result<List<Subject>> =
        runCatchingDomain {
            client
                .from(SUBJECTS)
                .insert(subjects.map { it.toDto() }) { select() }
                .decodeList<SubjectDto>()
                .map { it.toDomain() }
        }
}
