package com.aranguriapps.learnwall.data.remote

import com.aranguriapps.learnwall.core.DomainError
import io.github.jan.supabase.auth.exception.AuthErrorCode
import io.github.jan.supabase.auth.exception.AuthRestException
import io.github.jan.supabase.exceptions.HttpRequestException
import io.github.jan.supabase.exceptions.NotFoundRestException
import io.github.jan.supabase.exceptions.UnauthorizedRestException
import io.github.jan.supabase.postgrest.exception.PostgrestRestException
import io.ktor.client.plugins.HttpRequestTimeoutException
import kotlin.coroutines.cancellation.CancellationException

private const val UNIQUE_VIOLATION = "23505"
private const val INSUFFICIENT_PRIVILEGE = "42501"

internal fun Throwable.toDomainError(): DomainError =
    when (this) {
        is DomainError -> {
            this
        }

        is AuthRestException -> {
            toDomainError()
        }

        is PostgrestRestException -> {
            when (code) {
                UNIQUE_VIOLATION -> DomainError.Conflict()
                INSUFFICIENT_PRIVILEGE -> DomainError.Unauthorized()
                else -> DomainError.Unknown(this)
            }
        }

        is UnauthorizedRestException -> {
            DomainError.Unauthorized()
        }

        is NotFoundRestException -> {
            DomainError.NotFound()
        }

        is HttpRequestException, is HttpRequestTimeoutException -> {
            DomainError.Network(this)
        }

        else -> {
            DomainError.Unknown(this)
        }
    }

private fun AuthRestException.toDomainError(): DomainError =
    when (errorCode) {
        AuthErrorCode.InvalidCredentials -> DomainError.InvalidCredentials()

        AuthErrorCode.UserAlreadyExists, AuthErrorCode.EmailExists -> DomainError.EmailAlreadyRegistered()

        AuthErrorCode.OverRequestRateLimit -> DomainError.RateLimited()

        AuthErrorCode.WeakPassword,
        AuthErrorCode.EmailAddressInvalid,
        AuthErrorCode.ValidationFailed,
        -> DomainError.Validation(errorDescription)

        else -> DomainError.Unknown(this)
    }

/** Runs [block] and wraps the outcome in a [Result] whose failures are always [DomainError]s. */
internal suspend fun <T> runCatchingDomain(block: suspend () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Throwable) {
        Result.failure(e.toDomainError())
    }
