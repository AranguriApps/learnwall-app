package com.aranguriapps.learnwall.ui.screens.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aranguriapps.learnwall.domain.model.Author
import com.aranguriapps.learnwall.domain.model.FeedItem
import com.aranguriapps.learnwall.domain.model.LeaderboardPeriod
import com.aranguriapps.learnwall.domain.repository.FEED_PAGE_SIZE
import com.aranguriapps.learnwall.domain.repository.FeedRepository
import com.aranguriapps.learnwall.domain.repository.FollowRepository
import com.aranguriapps.learnwall.domain.repository.PeopleRepository
import com.aranguriapps.learnwall.domain.repository.ProfileRepository
import com.aranguriapps.learnwall.ui.common.UiError
import com.aranguriapps.learnwall.ui.common.toUiError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val SUGGESTION_COUNT = 5

/** Flips the reaction of one entry, adjusting its counter. */
fun List<FeedItem>.withReactionToggled(entryId: String): List<FeedItem> =
    map {
        if (it.entryId != entryId) {
            it
        } else {
            it.copy(reactedByMe = !it.reactedByMe, reactionCount = it.reactionCount + if (it.reactedByMe) -1 else 1)
        }
    }

data class FeedUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val items: List<FeedItem> = emptyList(),
    val isLoadingMore: Boolean = false,
    val endReached: Boolean = false,
    val loadMoreFailed: Boolean = false,
    val countryCode: String? = null,
    val suggestions: List<Author> = emptyList(),
    val following: Set<String> = emptySet(),
    val error: UiError? = null,
)

sealed interface FeedUiEvent {
    data object Refresh : FeedUiEvent

    data object LoadMore : FeedUiEvent

    data class ToggleReaction(
        val entryId: String,
    ) : FeedUiEvent

    data class ToggleFollow(
        val userId: String,
    ) : FeedUiEvent
}

class FeedViewModel(
    private val feedRepository: FeedRepository,
    private val followRepository: FollowRepository,
    private val peopleRepository: PeopleRepository,
    private val profileRepository: ProfileRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(FeedUiState())
    val state: StateFlow<FeedUiState> = _state.asStateFlow()

    init {
        load(initial = true)
    }

    fun onEvent(event: FeedUiEvent) {
        when (event) {
            FeedUiEvent.Refresh -> load(initial = false)
            FeedUiEvent.LoadMore -> loadMore()
            is FeedUiEvent.ToggleReaction -> toggleReaction(event.entryId)
            is FeedUiEvent.ToggleFollow -> toggleFollow(event.userId)
        }
    }

    private fun load(initial: Boolean) {
        _state.update { it.copy(isLoading = initial && it.items.isEmpty(), isRefreshing = !initial, error = null) }
        viewModelScope.launch {
            feedRepository
                .getFeed(before = null)
                .onSuccess { items ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            items = items,
                            endReached = items.size < FEED_PAGE_SIZE,
                            loadMoreFailed = false,
                        )
                    }
                    val myId = profileRepository.getMyProfile().getOrNull()?.id
                    // Only my own entries (or nothing): suggest people to follow.
                    if (items.all { item -> item.author.id == myId }) loadSuggestions()
                }.onFailure { error ->
                    _state.update { it.copy(isLoading = false, isRefreshing = false, error = error.toUiError()) }
                }
        }
    }

    private suspend fun loadSuggestions() {
        val me = profileRepository.getMyProfile().getOrNull() ?: return
        val following = followRepository.getFollowingIds().getOrDefault(emptySet())
        var people =
            peopleRepository
                .getLeaderboard(me.countryCode, LeaderboardPeriod.AllTime)
                .getOrDefault(emptyList())
                .filter { it.author.id != me.id }
        var country: String? = me.countryCode
        if (people.isEmpty()) {
            country = null
            people =
                peopleRepository
                    .getLeaderboard(null, LeaderboardPeriod.AllTime)
                    .getOrDefault(emptyList())
                    .filter { it.author.id != me.id }
        }
        _state.update {
            it.copy(
                countryCode = country,
                suggestions = people.take(SUGGESTION_COUNT).map { entry -> entry.author },
                following = following,
            )
        }
    }

    private fun loadMore() {
        val current = _state.value
        if (current.isLoadingMore || current.endReached || current.items.isEmpty()) return
        _state.update { it.copy(isLoadingMore = true, loadMoreFailed = false) }
        viewModelScope.launch {
            feedRepository
                .getFeed(before = current.items.last().createdAt)
                .onSuccess { page ->
                    _state.update {
                        it.copy(
                            isLoadingMore = false,
                            items =
                                it.items + page.filter { item -> it.items.none { old -> old.entryId == item.entryId } },
                            endReached = page.size < FEED_PAGE_SIZE,
                        )
                    }
                }.onFailure { _state.update { it.copy(isLoadingMore = false, loadMoreFailed = true) } }
        }
    }

    private fun toggleReaction(entryId: String) {
        val item = _state.value.items.firstOrNull { it.entryId == entryId } ?: return
        _state.update { it.copy(items = it.items.withReactionToggled(entryId)) }
        viewModelScope.launch {
            feedRepository.setReaction(entryId, !item.reactedByMe).onFailure {
                _state.update { it.copy(items = it.items.withReactionToggled(entryId)) }
            }
        }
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
