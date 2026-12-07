package com.aranguriapps.learnwall.ui.screens.ranking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aranguriapps.learnwall.domain.model.LeaderboardEntry
import com.aranguriapps.learnwall.domain.model.LeaderboardPeriod
import com.aranguriapps.learnwall.domain.repository.PeopleRepository
import com.aranguriapps.learnwall.domain.repository.ProfileRepository
import com.aranguriapps.learnwall.ui.common.UiError
import com.aranguriapps.learnwall.ui.common.toUiError
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val PODIUM_SIZE = 3

data class RankingUiState(
    val myId: String? = null,
    val myCountry: String? = null,
    val countryScope: Boolean = false,
    val period: LeaderboardPeriod = LeaderboardPeriod.AllTime,
    val isLoading: Boolean = true,
    val entries: List<LeaderboardEntry> = emptyList(),
    val error: UiError? = null,
) {
    val podium: List<LeaderboardEntry> get() = entries.take(PODIUM_SIZE)
    val rest: List<LeaderboardEntry> get() = entries.drop(PODIUM_SIZE)
    val me: LeaderboardEntry? get() = entries.firstOrNull { it.author.id == myId }
}

sealed interface RankingUiEvent {
    data class ScopeChanged(
        val country: Boolean,
    ) : RankingUiEvent

    data class PeriodChanged(
        val period: LeaderboardPeriod,
    ) : RankingUiEvent

    data object Retry : RankingUiEvent
}

class RankingViewModel(
    private val peopleRepository: PeopleRepository,
    private val profileRepository: ProfileRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(RankingUiState())
    val state: StateFlow<RankingUiState> = _state.asStateFlow()
    private var loadJob: Job? = null

    init {
        viewModelScope.launch {
            val me = profileRepository.getMyProfile().getOrNull()
            _state.update { it.copy(myId = me?.id, myCountry = me?.countryCode) }
            load()
        }
    }

    fun onEvent(event: RankingUiEvent) {
        when (event) {
            is RankingUiEvent.ScopeChanged -> _state.update { it.copy(countryScope = event.country) }
            is RankingUiEvent.PeriodChanged -> _state.update { it.copy(period = event.period) }
            RankingUiEvent.Retry -> Unit
        }
        load()
    }

    private fun load() {
        val current = _state.value
        _state.update { it.copy(isLoading = true, error = null) }
        loadJob?.cancel()
        loadJob =
            viewModelScope.launch {
                peopleRepository
                    .getLeaderboard(if (current.countryScope) current.myCountry else null, current.period)
                    .onSuccess { entries -> _state.update { it.copy(isLoading = false, entries = entries) } }
                    .onFailure { error -> _state.update { it.copy(isLoading = false, error = error.toUiError()) } }
            }
    }
}
