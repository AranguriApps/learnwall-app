package com.aranguriapps.learnwall.ui.screens.auth

import com.aranguriapps.learnwall.domain.validation.CredentialsValidator
import com.aranguriapps.learnwall.ui.common.UiError

data class AuthUiState(
    val isSignUp: Boolean,
    val email: String = "",
    val password: String = "",
    val passwordVisible: Boolean = false,
    val showValidation: Boolean = false,
    val isSubmitting: Boolean = false,
    val error: UiError? = null,
    val demoAvailable: Boolean = false,
) {
    val emailInvalid: Boolean get() = showValidation && !CredentialsValidator.isValidEmail(email)
    val passwordInvalid: Boolean get() = showValidation && !CredentialsValidator.isValidPassword(password)
}

sealed interface AuthUiEvent {
    data class EmailChanged(
        val value: String,
    ) : AuthUiEvent

    data class PasswordChanged(
        val value: String,
    ) : AuthUiEvent

    data object TogglePasswordVisibility : AuthUiEvent

    data object ToggleMode : AuthUiEvent

    data object Submit : AuthUiEvent

    data object UseDemoAccount : AuthUiEvent
}

sealed interface AuthEffect {
    data object SignedIn : AuthEffect
}
