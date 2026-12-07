package com.aranguriapps.learnwall.ui.screens.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aranguriapps.learnwall.domain.model.Author
import com.aranguriapps.learnwall.domain.repository.FollowRepository
import com.aranguriapps.learnwall.domain.repository.PeopleRepository
import com.aranguriapps.learnwall.domain.repository.ProfileRepository
import com.aranguriapps.learnwall.ui.common.UiError
import com.aranguriapps.learnwall.ui.common.toUiError
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val SEARCH_DEBOUNCE_MS = 300L

data class SearchUiState(
    val query: String = "",
    val results: List<Author> = emptyList(),
    val isSearching: Boolean = false,
    val searched: Boolean = false,
    val following: Set<String> = emptySet(),
    val myId: String? = null,
    val error: UiError? = null,
)

sealed interface SearchUiEvent {
    data class QueryChanged(
        val value: String,
    ) : SearchUiEvent

    data class ToggleFollow(
        val userId: String,
    ) : SearchUiEvent
}

@OptIn(FlowPreview::class)
class SearchViewModel(
    private val peopleRepository: PeopleRepository,
    private val followRepository: FollowRepository,
    private val profileRepository: ProfileRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(SearchUiState())
    val state: StateFlow<SearchUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val following = followRepository.getFollowingIds().getOrDefault(emptySet())
            val me = profileRepository.getMyProfile().getOrNull()?.id
            _state.update { it.copy(following = following, myId = me) }
        }
        viewModelScope.launch {
            _state
                .map { it.query.trim() }
                .distinctUntilChanged()
                .debounce(SEARCH_DEBOUNCE_MS)
                .collect { query -> search(query) }
        }
    }

    fun onEvent(event: SearchUiEvent) {
        when (event) {
            is SearchUiEvent.QueryChanged -> _state.update { it.copy(query = event.value) }
            is SearchUiEvent.ToggleFollow -> toggleFollow(event.userId)
        }
    }

    private suspend fun search(query: String) {
        if (query.isEmpty()) {
            _state.update { it.copy(results = emptyList(), searched = false, isSearching = false) }
            return
        }
        _state.update { it.copy(isSearching = true, error = null) }
        peopleRepository
            .search(query)
            .onSuccess { people ->
                _state.update { it.copy(results = people, isSearching = false, searched = true) }
            }.onFailure { error -> _state.update { it.copy(isSearching = false, error = error.toUiError()) } }
    }

    private fun toggleFollow(userId: String) {
        val wasFollowing = userId in _state.value.following
        _state.update { it.copy(following = if (wasFollowing) it.following - userId else it.following + userId) }
        viewModelScope.launch {
            val result = if (wasFollowing) followRepository.unfollow(userId) else followRepository.follow(userId)
            result.onFailure {
                _state.update {
                    it.copy(
                        following = if (wasFollowing) it.following + userId else it.following - userId,
                    )
                }
            }
        }
    }
}
