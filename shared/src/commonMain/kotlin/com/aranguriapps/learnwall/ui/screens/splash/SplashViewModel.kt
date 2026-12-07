package com.aranguriapps.learnwall.ui.screens.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aranguriapps.learnwall.domain.model.SessionState
import com.aranguriapps.learnwall.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

enum class SplashDestination { Welcome, Home }

data class SplashUiState(
    val destination: SplashDestination? = null,
)

class SplashViewModel(
    private val authRepository: AuthRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(SplashUiState())
    val state: StateFlow<SplashUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val session = authRepository.sessionState.first { it != SessionState.Loading }
            val destination =
                when (session) {
                    is SessionState.SignedIn -> SplashDestination.Home
                    else -> SplashDestination.Welcome
                }
            _state.value = SplashUiState(destination = destination)
        }
    }
}
