package com.aranguriapps.learnwall.domain.repository

import com.aranguriapps.learnwall.domain.model.NewProfile
import com.aranguriapps.learnwall.domain.model.UserProfile

interface ProfileRepository {
    /** The signed in user's profile, or null when onboarding has not created it yet. */
    suspend fun getMyProfile(): Result<UserProfile?>

    suspend fun isUsernameAvailable(username: String): Result<Boolean>

    suspend fun createProfile(profile: NewProfile): Result<UserProfile>
}
