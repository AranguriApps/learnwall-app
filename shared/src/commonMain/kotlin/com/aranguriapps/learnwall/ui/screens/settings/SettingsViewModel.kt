package com.aranguriapps.learnwall.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aranguriapps.learnwall.domain.model.UserProfile
import com.aranguriapps.learnwall.domain.repository.AuthRepository
import com.aranguriapps.learnwall.domain.repository.ProfileRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SettingsUiState(
    val profile: UserProfile? = null,
    val isSigningOut: Boolean = false,
)

sealed interface SettingsUiEvent {
    data object SignOut : SettingsUiEvent
}

sealed interface SettingsEffect {
    data object SignedOut : SettingsEffect
}

class SettingsViewModel(
    private val authRepository: AuthRepository,
    private val profileRepository: ProfileRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(SettingsUiState())
    val state: StateFlow<SettingsUiState> = _state.asStateFlow()

    private val _effects = Channel<SettingsEffect>(Channel.BUFFERED)
    val effects: Flow<SettingsEffect> = _effects.receiveAsFlow()

    init {
        viewModelScope.launch {
            val profile = profileRepository.getMyProfile().getOrNull()
            _state.update { it.copy(profile = profile) }
        }
    }

    fun onEvent(event: SettingsUiEvent) {
        when (event) {
            SettingsUiEvent.SignOut -> {
                _state.update { it.copy(isSigningOut = true) }
                viewModelScope.launch {
                    authRepository.signOut()
                    _effects.send(SettingsEffect.SignedOut)
                }
            }
        }
    }
}
