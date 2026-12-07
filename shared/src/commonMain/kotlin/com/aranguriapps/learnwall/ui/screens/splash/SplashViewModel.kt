package com.aranguriapps.learnwall.ui.screens.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aranguriapps.learnwall.domain.model.SessionState
import com.aranguriapps.learnwall.domain.repository.AuthRepository
import com.aranguriapps.learnwall.domain.repository.ProfileRepository
import com.aranguriapps.learnwall.ui.common.UiError
import com.aranguriapps.learnwall.ui.common.toUiError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

enum class SplashDestination { Welcome, CreateProfile, Home }

data class SplashUiState(
    val destination: SplashDestination? = null,
    val error: UiError? = null,
)

sealed interface SplashUiEvent {
    data object Retry : SplashUiEvent
}

class SplashViewModel(
    private val authRepository: AuthRepository,
    private val profileRepository: ProfileRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(SplashUiState())
    val state: StateFlow<SplashUiState> = _state.asStateFlow()

    init {
        resolve()
    }

    fun onEvent(event: SplashUiEvent) {
        when (event) {
            SplashUiEvent.Retry -> resolve()
        }
    }

    private fun resolve() {
        _state.value = SplashUiState()
        viewModelScope.launch {
            val session = authRepository.sessionState.first { it != SessionState.Loading }
            if (session !is SessionState.SignedIn) {
                _state.value = SplashUiState(destination = SplashDestination.Welcome)
                return@launch
            }
            profileRepository
                .getMyProfile()
                .onSuccess { profile ->
                    val destination = if (profile == null) SplashDestination.CreateProfile else SplashDestination.Home
                    _state.value = SplashUiState(destination = destination)
                }.onFailure { error ->
                    _state.value = SplashUiState(error = error.toUiError())
                }
        }
    }
}
