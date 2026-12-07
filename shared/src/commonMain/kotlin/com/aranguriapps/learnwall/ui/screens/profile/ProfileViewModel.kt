package com.aranguriapps.learnwall.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aranguriapps.learnwall.core.DomainError
import com.aranguriapps.learnwall.domain.model.FeedItem
import com.aranguriapps.learnwall.domain.model.PublicProfile
import com.aranguriapps.learnwall.domain.model.Subject
import com.aranguriapps.learnwall.domain.model.UserStats
import com.aranguriapps.learnwall.domain.repository.FEED_PAGE_SIZE
import com.aranguriapps.learnwall.domain.repository.FeedRepository
import com.aranguriapps.learnwall.domain.repository.FollowRepository
import com.aranguriapps.learnwall.domain.repository.PeopleRepository
import com.aranguriapps.learnwall.domain.repository.ProfileRepository
import com.aranguriapps.learnwall.domain.repository.StatsRepository
import com.aranguriapps.learnwall.domain.repository.SubjectRepository
import com.aranguriapps.learnwall.ui.common.UiError
import com.aranguriapps.learnwall.ui.common.toUiError
import com.aranguriapps.learnwall.ui.components.HEATMAP_WEEKS
import com.aranguriapps.learnwall.ui.screens.feed.withReactionToggled
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate

data class ProfileContent(
    val profile: PublicProfile,
    val isMe: Boolean,
    val stats: UserStats,
    val activity: Map<LocalDate, Int>,
    val subjects: List<Subject>,
)

data class ProfileUiState(
    val isLoading: Boolean = true,
    val content: ProfileContent? = null,
    val selectedSubjectId: String? = null,
    val entries: List<FeedItem> = emptyList(),
    val entriesLoading: Boolean = false,
    val endReached: Boolean = false,
    val error: UiError? = null,
    val notFound: Boolean = false,
)

sealed interface ProfileUiEvent {
    data object Refresh : ProfileUiEvent

    data class SubjectSelected(
        val subjectId: String?,
    ) : ProfileUiEvent

    data object LoadMore : ProfileUiEvent

    data object ToggleFollow : ProfileUiEvent

    data class ToggleReaction(
        val entryId: String,
    ) : ProfileUiEvent
}

/** Profile of [username], or of the signed in user when it is null. */
class ProfileViewModel(
    private val username: String?,
    private val profileRepository: ProfileRepository,
    private val peopleRepository: PeopleRepository,
    private val statsRepository: StatsRepository,
    private val subjectRepository: SubjectRepository,
    private val feedRepository: FeedRepository,
    private val followRepository: FollowRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(ProfileUiState())
    val state: StateFlow<ProfileUiState> = _state.asStateFlow()
    private var entriesJob: Job? = null

    init {
        load()
    }

    fun onEvent(event: ProfileUiEvent) {
        when (event) {
            ProfileUiEvent.Refresh -> {
                load()
            }

            is ProfileUiEvent.SubjectSelected -> {
                _state.update { it.copy(selectedSubjectId = event.subjectId) }
                loadEntries(reset = true)
            }

            ProfileUiEvent.LoadMore -> {
                loadEntries(reset = false)
            }

            ProfileUiEvent.ToggleFollow -> {
                toggleFollow()
            }

            is ProfileUiEvent.ToggleReaction -> {
                toggleReaction(event.entryId)
            }
        }
    }

    private fun load() {
        _state.update { it.copy(isLoading = it.content == null, error = null, notFound = false) }
        viewModelScope.launch {
            runCatching {
                coroutineScope {
                    val me = profileRepository.getMyProfile().getOrThrow() ?: throw DomainError.NotFound()
                    val profile = peopleRepository.getProfile(username ?: me.username).getOrThrow()
                    val userId = profile.author.id
                    val stats = async { statsRepository.getStats(userId).getOrThrow() }
                    val activity = async { statsRepository.getActivity(userId, HEATMAP_WEEKS).getOrThrow() }
                    val subjects = async { subjectRepository.getSubjectsOf(userId).getOrThrow() }
                    ProfileContent(
                        profile = profile,
                        isMe = userId == me.id,
                        stats = stats.await(),
                        activity = activity.await().associate { it.day to it.entryCount },
                        subjects = subjects.await(),
                    )
                }
            }.onSuccess { content ->
                _state.update { it.copy(isLoading = false, content = content) }
                loadEntries(reset = true)
            }.onFailure { error ->
                _state.update {
                    it.copy(isLoading = false, error = error.toUiError(), notFound = error is DomainError.NotFound)
                }
            }
        }
    }

    private fun loadEntries(reset: Boolean) {
        val current = _state.value
        val content = current.content ?: return
        if (!reset && (current.entriesLoading || current.endReached)) return
        entriesJob?.cancel()
        _state.update {
            it.copy(
                entriesLoading = true,
                entries = if (reset) emptyList() else it.entries,
                endReached = false,
            )
        }
        entriesJob =
            viewModelScope.launch {
                val before = if (reset) null else current.entries.lastOrNull()?.createdAt
                feedRepository
                    .getProfileEntries(content.profile.author.id, current.selectedSubjectId, before)
                    .onSuccess { page ->
                        _state.update {
                            it.copy(
                                entries = it.entries + page,
                                entriesLoading = false,
                                endReached =
                                    page.size < FEED_PAGE_SIZE,
                            )
                        }
                    }.onFailure { _state.update { it.copy(entriesLoading = false) } }
            }
    }

    private fun updateProfile(transform: (PublicProfile) -> PublicProfile) {
        _state.update { state ->
            state.copy(content = state.content?.let { it.copy(profile = transform(it.profile)) })
        }
    }

    private fun toggleFollow() {
        val profile = _state.value.content?.profile ?: return
        val wasFollowing = profile.isFollowing
        val flip: (PublicProfile) -> PublicProfile = {
            it.copy(isFollowing = !it.isFollowing, followers = it.followers + if (it.isFollowing) -1 else 1)
        }
        updateProfile(flip)
        viewModelScope.launch {
            val userId = profile.author.id
            val result = if (wasFollowing) followRepository.unfollow(userId) else followRepository.follow(userId)
            result.onFailure { updateProfile(flip) }
        }
    }

    private fun toggleReaction(entryId: String) {
        val item = _state.value.entries.firstOrNull { it.entryId == entryId } ?: return
        _state.update { it.copy(entries = it.entries.withReactionToggled(entryId)) }
        viewModelScope.launch {
            feedRepository.setReaction(entryId, !item.reactedByMe).onFailure {
                _state.update { it.copy(entries = it.entries.withReactionToggled(entryId)) }
            }
        }
    }
}
