package com.aranguriapps.learnwall.domain.model

data class UserProfile(
    val id: String,
    val username: String,
    val displayName: String,
    val countryCode: String,
    val university: String?,
    val avatarColor: Int,
    val timezone: String,
)

data class NewProfile(
    val username: String,
    val displayName: String,
    val countryCode: String,
    val university: String?,
    val avatarColor: Int,
    val timezone: String,
)
