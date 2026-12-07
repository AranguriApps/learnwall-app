package com.aranguriapps.learnwall.domain.model

sealed interface SessionState {
    data object Loading : SessionState

    data class SignedIn(
        val userId: String,
    ) : SessionState

    data object SignedOut : SessionState
}
