package com.aranguriapps.learnwall.ui.screens.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aranguriapps.learnwall.domain.model.SessionState
import com.aranguriapps.learnwall.domain.repository.AuthRepository
import com.aranguriapps.learnwall.domain.repository.ProfileRepository
import com.aranguriapps.learnwall.domain.repository.SubjectRepository
import com.aranguriapps.learnwall.ui.common.UiError
import com.aranguriapps.learnwall.ui.common.toUiError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

enum class SplashDestination { Welcome, CreateProfile, FirstSubject, Home }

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
    private val subjectRepository: SubjectRepository,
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

    /** Signed in people finish onboarding (profile, then at least one subject) before reaching home. */
    private suspend fun resolveOnboarding(): Result<SplashDestination> {
        val profile = profileRepository.getMyProfile().getOrElse { return Result.failure(it) }
        if (profile == null) return Result.success(SplashDestination.CreateProfile)
        val subjects = subjectRepository.getMySubjects().getOrElse { return Result.failure(it) }
        return Result.success(if (subjects.isEmpty()) SplashDestination.FirstSubject else SplashDestination.Home)
    }

    private fun resolve() {
        _state.value = SplashUiState()
        viewModelScope.launch {
            val session = authRepository.sessionState.first { it != SessionState.Loading }
            if (session !is SessionState.SignedIn) {
                _state.value = SplashUiState(destination = SplashDestination.Welcome)
                return@launch
            }
            _state.value =
                resolveOnboarding().fold(
                    onSuccess = { SplashUiState(destination = it) },
                    onFailure = { SplashUiState(error = it.toUiError()) },
                )
        }
    }
}
