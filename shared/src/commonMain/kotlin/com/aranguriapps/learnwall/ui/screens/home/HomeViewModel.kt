package com.aranguriapps.learnwall.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aranguriapps.learnwall.domain.repository.AuthRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

sealed interface HomeUiEvent {
    data object SignOut : HomeUiEvent
}

sealed interface HomeEffect {
    data object SignedOut : HomeEffect
}

class HomeViewModel(
    private val authRepository: AuthRepository,
) : ViewModel() {
    private val _effects = Channel<HomeEffect>(Channel.BUFFERED)
    val effects: Flow<HomeEffect> = _effects.receiveAsFlow()

    fun onEvent(event: HomeUiEvent) {
        when (event) {
            HomeUiEvent.SignOut -> {
                viewModelScope.launch {
                    authRepository.signOut()
                    _effects.send(HomeEffect.SignedOut)
                }
            }
        }
    }
}
