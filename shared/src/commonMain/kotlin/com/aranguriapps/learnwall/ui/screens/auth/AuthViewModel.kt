package com.aranguriapps.learnwall.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aranguriapps.learnwall.domain.repository.AuthRepository
import com.aranguriapps.learnwall.domain.validation.CredentialsValidator
import com.aranguriapps.learnwall.ui.common.toUiError
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Credentials of the public demo account; blank values disable the demo shortcut. */
data class DemoCredentials(
    val email: String,
    val password: String,
) {
    val isAvailable: Boolean get() = email.isNotBlank() && password.isNotBlank()
}

class AuthViewModel(
    isSignUp: Boolean,
    private val authRepository: AuthRepository,
    private val demoCredentials: DemoCredentials,
) : ViewModel() {
    private val _state = MutableStateFlow(AuthUiState(isSignUp = isSignUp, demoAvailable = demoCredentials.isAvailable))
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    private val _effects = Channel<AuthEffect>(Channel.BUFFERED)
    val effects: Flow<AuthEffect> = _effects.receiveAsFlow()

    fun onEvent(event: AuthUiEvent) {
        when (event) {
            is AuthUiEvent.EmailChanged -> _state.update { it.copy(email = event.value, error = null) }
            is AuthUiEvent.PasswordChanged -> _state.update { it.copy(password = event.value, error = null) }
            AuthUiEvent.TogglePasswordVisibility -> _state.update { it.copy(passwordVisible = !it.passwordVisible) }
            AuthUiEvent.ToggleMode -> _state.update { it.copy(isSignUp = !it.isSignUp, error = null) }
            AuthUiEvent.Submit -> submit()
            AuthUiEvent.UseDemoAccount -> useDemoAccount()
        }
    }

    private fun useDemoAccount() {
        if (!demoCredentials.isAvailable) return
        _state.update {
            it.copy(isSignUp = false, email = demoCredentials.email, password = demoCredentials.password, error = null)
        }
        submit()
    }

    private fun submit() {
        val current = _state.value
        if (current.isSubmitting) return
        val valid =
            CredentialsValidator.isValidEmail(current.email) && CredentialsValidator.isValidPassword(current.password)
        if (!valid) {
            _state.update { it.copy(showValidation = true) }
            return
        }
        _state.update { it.copy(isSubmitting = true, error = null, showValidation = true) }
        viewModelScope.launch {
            val email = current.email.trim()
            val result =
                if (current.isSignUp) {
                    authRepository.signUp(email, current.password)
                } else {
                    authRepository.signIn(email, current.password)
                }
            result
                .onSuccess {
                    _state.update { it.copy(isSubmitting = false) }
                    _effects.send(AuthEffect.SignedIn)
                }.onFailure { error ->
                    _state.update { it.copy(isSubmitting = false, error = error.toUiError()) }
                }
        }
    }
}
