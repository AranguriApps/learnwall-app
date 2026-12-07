package com.aranguriapps.learnwall.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProfileDto(
    @SerialName("id") val id: String,
    @SerialName("username") val username: String,
    @SerialName("display_name") val displayName: String,
    @SerialName("country_code") val countryCode: String,
    @SerialName("university") val university: String? = null,
    @SerialName("avatar_color") val avatarColor: Int = 0,
    @SerialName("timezone") val timezone: String = "UTC",
)

@Serializable
data class IdDto(
    @SerialName("id") val id: String,
)
