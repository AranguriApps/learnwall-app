package com.aranguriapps.learnwall.domain.repository

import com.aranguriapps.learnwall.domain.model.ActivityDay
import com.aranguriapps.learnwall.domain.model.UserStats

interface StatsRepository {
    suspend fun getStats(userId: String): Result<UserStats>

    suspend fun getActivity(
        userId: String,
        weeks: Int,
    ): Result<List<ActivityDay>>
}
