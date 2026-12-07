package com.aranguriapps.learnwall.data.repository

import com.aranguriapps.learnwall.data.remote.runCatchingDomain
import com.aranguriapps.learnwall.domain.model.SessionState
import com.aranguriapps.learnwall.domain.repository.AuthRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

class AuthRepositoryImpl(
    private val client: SupabaseClient,
) : AuthRepository {
    private val auth get() = client.auth

    override val sessionState: Flow<SessionState> =
        auth.sessionStatus
            .map { status ->
                when (status) {
                    is SessionStatus.Initializing -> {
                        SessionState.Loading
                    }

                    is SessionStatus.NotAuthenticated -> {
                        SessionState.SignedOut
                    }

                    // A failed refresh (e.g. offline start) keeps the stored session: screens show their own errors.
                    is SessionStatus.Authenticated, is SessionStatus.RefreshFailure -> {
                        currentUserId()?.let(SessionState::SignedIn) ?: SessionState.SignedOut
                    }
                }
            }.distinctUntilChanged()

    override suspend fun signUp(
        email: String,
        password: String,
    ): Result<Unit> =
        runCatchingDomain {
            auth.signUpWith(Email) {
                this.email = email
                this.password = password
            }
            Unit
        }

    override suspend fun signIn(
        email: String,
        password: String,
    ): Result<Unit> =
        runCatchingDomain {
            auth.signInWith(Email) {
                this.email = email
                this.password = password
            }
        }

    override suspend fun signOut(): Result<Unit> = runCatchingDomain { auth.signOut() }

    override fun currentUserId(): String? = auth.currentUserOrNull()?.id
}
