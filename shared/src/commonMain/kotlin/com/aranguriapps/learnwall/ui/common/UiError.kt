package com.aranguriapps.learnwall.ui.common

import androidx.compose.runtime.Composable
import com.aranguriapps.learnwall.core.DomainError
import learnwall.shared.generated.resources.Res
import learnwall.shared.generated.resources.error_email_registered
import learnwall.shared.generated.resources.error_generic
import learnwall.shared.generated.resources.error_invalid_credentials
import learnwall.shared.generated.resources.error_network
import learnwall.shared.generated.resources.error_rate_limited
import learnwall.shared.generated.resources.error_unauthorized
import org.jetbrains.compose.resources.stringResource

/** Error kinds the UI knows how to explain to people. */
enum class UiError {
    Network,
    InvalidCredentials,
    EmailAlreadyRegistered,
    RateLimited,
    Unauthorized,
    Generic,
}

fun Throwable.toUiError(): UiError =
    when (this) {
        is DomainError.Network -> UiError.Network
        is DomainError.InvalidCredentials -> UiError.InvalidCredentials
        is DomainError.EmailAlreadyRegistered -> UiError.EmailAlreadyRegistered
        is DomainError.RateLimited -> UiError.RateLimited
        is DomainError.Unauthorized -> UiError.Unauthorized
        else -> UiError.Generic
    }

@Composable
fun UiError.message(): String =
    stringResource(
        when (this) {
            UiError.Network -> Res.string.error_network
            UiError.InvalidCredentials -> Res.string.error_invalid_credentials
            UiError.EmailAlreadyRegistered -> Res.string.error_email_registered
            UiError.RateLimited -> Res.string.error_rate_limited
            UiError.Unauthorized -> Res.string.error_unauthorized
            UiError.Generic -> Res.string.error_generic
        },
    )
