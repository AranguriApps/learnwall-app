package com.aranguriapps.learnwall.data.repository

import com.aranguriapps.learnwall.core.DomainError
import com.aranguriapps.learnwall.data.remote.dto.GenerateGuideRequestDto
import com.aranguriapps.learnwall.data.remote.dto.StudyGuideResponseDto
import com.aranguriapps.learnwall.data.remote.dto.StudyGuideRowDto
import com.aranguriapps.learnwall.data.remote.mapper.toDomain
import com.aranguriapps.learnwall.data.remote.runCatchingDomain
import com.aranguriapps.learnwall.domain.model.StudyGuide
import com.aranguriapps.learnwall.domain.repository.StudyGuideRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.exceptions.RestException
import io.github.jan.supabase.functions.functions
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import io.ktor.client.call.body

private const val FUNCTION_NAME = "generate-study-guide"
private const val STATUS_NOT_ENOUGH_ENTRIES = 422
private const val STATUS_RATE_LIMITED = 429

class StudyGuideRepositoryImpl(
    private val client: SupabaseClient,
) : StudyGuideRepository {
    override suspend fun getLatest(subjectId: String): Result<StudyGuide?> =
        runCatchingDomain {
            client
                .from("study_guides")
                .select {
                    filter { eq("subject_id", subjectId) }
                    order("created_at", Order.DESCENDING)
                    limit(1)
                }.decodeList<StudyGuideRowDto>()
                .firstOrNull()
                ?.toDomain()
        }

    override suspend fun generate(subjectId: String): Result<StudyGuide> =
        runCatchingDomain {
            try {
                client.functions
                    .invoke(FUNCTION_NAME, body = GenerateGuideRequestDto(subjectId))
                    .body<StudyGuideResponseDto>()
                    .toDomain()
            } catch (e: RestException) {
                throw when (e.statusCode) {
                    STATUS_NOT_ENOUGH_ENTRIES -> DomainError.Validation(e.error)
                    STATUS_RATE_LIMITED -> DomainError.RateLimited()
                    else -> DomainError.Unknown(e)
                }
            }
        }
}
