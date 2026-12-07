package com.aranguriapps.learnwall.data.repository

import com.aranguriapps.learnwall.core.DomainError
import com.aranguriapps.learnwall.data.remote.dto.AuthorDto
import com.aranguriapps.learnwall.data.remote.dto.FeedItemDto
import com.aranguriapps.learnwall.data.remote.dto.FollowDto
import com.aranguriapps.learnwall.data.remote.dto.LeaderboardRowDto
import com.aranguriapps.learnwall.data.remote.dto.PublicProfileDto
import com.aranguriapps.learnwall.data.remote.dto.ReactionDto
import com.aranguriapps.learnwall.data.remote.mapper.toDomain
import com.aranguriapps.learnwall.data.remote.runCatchingDomain
import com.aranguriapps.learnwall.domain.model.Author
import com.aranguriapps.learnwall.domain.model.FeedItem
import com.aranguriapps.learnwall.domain.model.LeaderboardEntry
import com.aranguriapps.learnwall.domain.model.LeaderboardPeriod
import com.aranguriapps.learnwall.domain.model.PublicProfile
import com.aranguriapps.learnwall.domain.repository.FEED_PAGE_SIZE
import com.aranguriapps.learnwall.domain.repository.FeedRepository
import com.aranguriapps.learnwall.domain.repository.FollowRepository
import com.aranguriapps.learnwall.domain.repository.PeopleRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.serialization.json.JsonObjectBuilder
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlin.time.Instant

private const val SEARCH_LIMIT = 20

private fun SupabaseClient.requireUserId(): String = auth.currentUserOrNull()?.id ?: throw DomainError.Unauthorized()

private fun JsonObjectBuilder.putBefore(before: Instant?) {
    if (before != null) put("p_before", before.toString())
}

class FeedRepositoryImpl(
    private val client: SupabaseClient,
) : FeedRepository {
    override suspend fun getFeed(before: Instant?): Result<List<FeedItem>> =
        runCatchingDomain {
            client.postgrest
                .rpc(
                    "get_feed",
                    buildJsonObject {
                        putBefore(before)
                        put("p_limit", FEED_PAGE_SIZE)
                    },
                ).decodeList<FeedItemDto>()
                .map { it.toDomain() }
        }

    override suspend fun getProfileEntries(
        userId: String,
        subjectId: String?,
        before: Instant?,
    ): Result<List<FeedItem>> =
        runCatchingDomain {
            client.postgrest
                .rpc(
                    "get_profile_entries",
                    buildJsonObject {
                        put("p_user_id", userId)
                        if (subjectId != null) put("p_subject_id", subjectId)
                        putBefore(before)
                        put("p_limit", FEED_PAGE_SIZE)
                    },
                ).decodeList<FeedItemDto>()
                .map { it.toDomain() }
        }

    override suspend fun setReaction(
        entryId: String,
        reacted: Boolean,
    ): Result<Unit> =
        runCatchingDomain {
            if (reacted) {
                client.from("reactions").upsert(ReactionDto(entryId)) { ignoreDuplicates = true }
            } else {
                val userId = client.requireUserId()
                client.from("reactions").delete {
                    filter {
                        eq("entry_id", entryId)
                        eq("user_id", userId)
                    }
                }
            }
            Unit
        }
}

class FollowRepositoryImpl(
    private val client: SupabaseClient,
) : FollowRepository {
    override suspend fun follow(userId: String): Result<Unit> =
        runCatchingDomain {
            val me = client.requireUserId()
            client.from("follows").upsert(FollowDto(me, userId)) { ignoreDuplicates = true }
            Unit
        }

    override suspend fun unfollow(userId: String): Result<Unit> =
        runCatchingDomain {
            val me = client.requireUserId()
            client.from("follows").delete {
                filter {
                    eq("follower_id", me)
                    eq("followee_id", userId)
                }
            }
            Unit
        }

    override suspend fun getFollowingIds(): Result<Set<String>> =
        runCatchingDomain {
            val me = client.requireUserId()
            client
                .from("follows")
                .select(Columns.list("followee_id")) { filter { eq("follower_id", me) } }
                .decodeList<FollowDto>()
                .map { it.followeeId }
                .toSet()
        }
}

class PeopleRepositoryImpl(
    private val client: SupabaseClient,
) : PeopleRepository {
    override suspend fun getProfile(username: String): Result<PublicProfile> =
        runCatchingDomain {
            client.postgrest
                .rpc("get_profile", buildJsonObject { put("p_username", username) })
                .decodeList<PublicProfileDto>()
                .firstOrNull()
                ?.toDomain() ?: throw DomainError.NotFound()
        }

    override suspend fun search(query: String): Result<List<Author>> =
        runCatchingDomain {
            // PostgREST filter syntax uses commas, parentheses and wildcards; keep only safe characters.
            val safe = query.trim().filter { it.isLetterOrDigit() || it == '_' || it == ' ' }
            if (safe.isBlank()) return@runCatchingDomain emptyList()
            client
                .from("profiles")
                .select(Columns.list("id", "username", "display_name", "country_code", "avatar_color")) {
                    filter {
                        or {
                            ilike("username", "${safe.lowercase()}%")
                            ilike("display_name", "%$safe%")
                        }
                    }
                    limit(SEARCH_LIMIT.toLong())
                }.decodeList<AuthorDto>()
                .map { it.toDomain() }
        }

    override suspend fun getLeaderboard(
        countryCode: String?,
        period: LeaderboardPeriod,
    ): Result<List<LeaderboardEntry>> =
        runCatchingDomain {
            client.postgrest
                .rpc(
                    "get_leaderboard",
                    buildJsonObject {
                        if (countryCode != null) put("p_country", countryCode)
                        put("p_period", if (period == LeaderboardPeriod.Week) "week" else "all_time")
                    },
                ).decodeList<LeaderboardRowDto>()
                .map { it.toDomain() }
        }
}
