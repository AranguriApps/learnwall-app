package com.aranguriapps.learnwall.core

/** Errors that reach the UI. The data layer translates library exceptions into these. */
sealed class DomainError(
    message: String? = null,
    cause: Throwable? = null,
) : Exception(message, cause) {
    class Network(
        cause: Throwable? = null,
    ) : DomainError("Network error", cause)

    class Unauthorized : DomainError("Unauthorized")

    class NotFound : DomainError("Not found")

    class InvalidCredentials : DomainError("Invalid credentials")

    class EmailAlreadyRegistered : DomainError("Email already registered")

    class Conflict : DomainError("Conflict")

    class RateLimited : DomainError("Too many requests")

    class Validation(
        message: String,
    ) : DomainError(message)

    class Unknown(
        cause: Throwable? = null,
    ) : DomainError("Unknown error", cause)
}
