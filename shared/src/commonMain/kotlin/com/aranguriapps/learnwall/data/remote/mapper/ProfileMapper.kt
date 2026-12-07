package com.aranguriapps.learnwall.data.remote.mapper

import com.aranguriapps.learnwall.data.remote.dto.ProfileDto
import com.aranguriapps.learnwall.domain.model.NewProfile
import com.aranguriapps.learnwall.domain.model.UserProfile

internal fun ProfileDto.toDomain(): UserProfile =
    UserProfile(
        id = id,
        username = username,
        displayName = displayName,
        countryCode = countryCode,
        university = university,
        avatarColor = avatarColor,
        timezone = timezone,
    )

internal fun NewProfile.toDto(userId: String): ProfileDto =
    ProfileDto(
        id = userId,
        username = username,
        displayName = displayName,
        countryCode = countryCode,
        university = university,
        avatarColor = avatarColor,
        timezone = timezone,
    )
