package com.aranguriapps.learnwall.domain.validation

/** Minimum password length, kept in sync with the Supabase Auth setting. */
const val PASSWORD_MIN_LENGTH = 6

private val EMAIL_REGEX = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]{2,}$")

/** Validates email and password before calling the backend. */
object CredentialsValidator {
    /** Returns true when [email] looks like a valid address (trimmed). */
    fun isValidEmail(email: String): Boolean = EMAIL_REGEX.matches(email.trim())

    /** Returns true when [password] meets the minimum length. */
    fun isValidPassword(password: String): Boolean = password.length >= PASSWORD_MIN_LENGTH
}
