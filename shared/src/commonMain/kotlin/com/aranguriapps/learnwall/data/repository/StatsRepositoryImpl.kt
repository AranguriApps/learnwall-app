package com.aranguriapps.learnwall.data.repository

import com.aranguriapps.learnwall.core.DomainError
import com.aranguriapps.learnwall.data.remote.dto.ActivityDayDto
import com.aranguriapps.learnwall.data.remote.dto.UserStatsDto
import com.aranguriapps.learnwall.data.remote.mapper.toDomain
import com.aranguriapps.learnwall.data.remote.runCatchingDomain
import com.aranguriapps.learnwall.domain.model.ActivityDay
import com.aranguriapps.learnwall.domain.model.UserStats
import com.aranguriapps.learnwall.domain.repository.StatsRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class StatsRepositoryImpl(
    private val client: SupabaseClient,
) : StatsRepository {
    override suspend fun getStats(userId: String): Result<UserStats> =
        runCatchingDomain {
            client.postgrest
                .rpc("user_stats", buildJsonObject { put("p_user_id", userId) })
                .decodeList<UserStatsDto>()
                .firstOrNull()
                ?.toDomain() ?: throw DomainError.NotFound()
        }

    override suspend fun getActivity(
        userId: String,
        weeks: Int,
    ): Result<List<ActivityDay>> =
        runCatchingDomain {
            client.postgrest
                .rpc(
                    "get_activity",
                    buildJsonObject {
                        put("p_user_id", userId)
                        put("p_weeks", weeks)
                    },
                ).decodeList<ActivityDayDto>()
                .map { it.toDomain() }
        }
}
