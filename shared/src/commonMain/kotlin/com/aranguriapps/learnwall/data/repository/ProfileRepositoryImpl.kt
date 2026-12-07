package com.aranguriapps.learnwall.data.repository

import com.aranguriapps.learnwall.core.DomainError
import com.aranguriapps.learnwall.data.remote.dto.IdDto
import com.aranguriapps.learnwall.data.remote.dto.ProfileDto
import com.aranguriapps.learnwall.data.remote.mapper.toDomain
import com.aranguriapps.learnwall.data.remote.mapper.toDto
import com.aranguriapps.learnwall.data.remote.runCatchingDomain
import com.aranguriapps.learnwall.domain.model.NewProfile
import com.aranguriapps.learnwall.domain.model.UserProfile
import com.aranguriapps.learnwall.domain.repository.ProfileRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns

private const val PROFILES = "profiles"

class ProfileRepositoryImpl(
    private val client: SupabaseClient,
) : ProfileRepository {
    private fun requireUserId(): String = client.auth.currentUserOrNull()?.id ?: throw DomainError.Unauthorized()

    override suspend fun getMyProfile(): Result<UserProfile?> =
        runCatchingDomain {
            client
                .from(PROFILES)
                .select { filter { eq("id", requireUserId()) } }
                .decodeSingleOrNull<ProfileDto>()
                ?.toDomain()
        }

    override suspend fun isUsernameAvailable(username: String): Result<Boolean> =
        runCatchingDomain {
            client
                .from(PROFILES)
                .select(Columns.list("id")) {
                    filter { eq("username", username) }
                    limit(1)
                }.decodeList<IdDto>()
                .isEmpty()
        }

    override suspend fun createProfile(profile: NewProfile): Result<UserProfile> =
        runCatchingDomain {
            client
                .from(PROFILES)
                .insert(profile.toDto(requireUserId())) { select() }
                .decodeSingle<ProfileDto>()
                .toDomain()
        }
}
