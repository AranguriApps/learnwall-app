package com.aranguriapps.learnwall.domain.validation

const val USERNAME_MIN_LENGTH = 3
const val USERNAME_MAX_LENGTH = 20

enum class UsernameValidation { Valid, TooShort, TooLong, InvalidCharacters }

/** Usernames are 3–20 characters of lowercase letters, digits and underscores, matching the database check. */
object UsernameValidator {
    private val allowed = Regex("^[a-z0-9_]+$")

    /**
     * Normalizes what the person typed: trims spaces, lowercases and drops a leading "@".
     * Normalization never fixes invalid characters; [validate] reports them.
     */
    fun normalize(input: String): String = input.trim().removePrefix("@").lowercase()

    /** Validates an already normalized [username]. */
    fun validate(username: String): UsernameValidation =
        when {
            username.length < USERNAME_MIN_LENGTH -> UsernameValidation.TooShort
            username.length > USERNAME_MAX_LENGTH -> UsernameValidation.TooLong
            !allowed.matches(username) -> UsernameValidation.InvalidCharacters
            else -> UsernameValidation.Valid
        }
}
