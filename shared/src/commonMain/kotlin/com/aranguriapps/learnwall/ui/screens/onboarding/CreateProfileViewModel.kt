package com.aranguriapps.learnwall.ui.screens.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aranguriapps.learnwall.core.DomainError
import com.aranguriapps.learnwall.domain.model.CountryCatalog
import com.aranguriapps.learnwall.domain.model.NewProfile
import com.aranguriapps.learnwall.domain.repository.ProfileRepository
import com.aranguriapps.learnwall.domain.validation.UsernameValidation
import com.aranguriapps.learnwall.domain.validation.UsernameValidator
import com.aranguriapps.learnwall.ui.common.toUiError
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone

const val USERNAME_CHECK_DEBOUNCE_MS = 400L

class CreateProfileViewModel(
    private val profileRepository: ProfileRepository,
    private val timeZoneProvider: () -> TimeZone = { TimeZone.currentSystemDefault() },
) : ViewModel() {
    private val _state = MutableStateFlow(CreateProfileUiState())
    val state: StateFlow<CreateProfileUiState> = _state.asStateFlow()

    private val _effects = Channel<CreateProfileEffect>(Channel.BUFFERED)
    val effects: Flow<CreateProfileEffect> = _effects.receiveAsFlow()

    private var usernameCheck: Job? = null

    fun onEvent(event: CreateProfileUiEvent) {
        when (event) {
            is CreateProfileUiEvent.DisplayNameChanged -> {
                _state.update { it.copy(displayName = event.value.take(DISPLAY_NAME_MAX_LENGTH), error = null) }
            }

            is CreateProfileUiEvent.UsernameChanged -> {
                onUsernameChanged(event.value)
            }

            is CreateProfileUiEvent.CountryDetected -> {
                _state.update { it.copy(country = it.country ?: CountryCatalog.find(event.code)) }
            }

            CreateProfileUiEvent.OpenCountryPicker -> {
                _state.update { it.copy(countryPickerOpen = true, countryQuery = "") }
            }

            CreateProfileUiEvent.CloseCountryPicker -> {
                _state.update { it.copy(countryPickerOpen = false) }
            }

            is CreateProfileUiEvent.CountryQueryChanged -> {
                _state.update { it.copy(countryQuery = event.value) }
            }

            is CreateProfileUiEvent.CountrySelected -> {
                _state.update { it.copy(country = event.country, countryPickerOpen = false) }
            }

            is CreateProfileUiEvent.UniversityChanged -> {
                _state.update { it.copy(university = event.value.take(UNIVERSITY_MAX_LENGTH)) }
            }

            is CreateProfileUiEvent.AvatarColorSelected -> {
                _state.update { it.copy(avatarColor = event.index) }
            }

            CreateProfileUiEvent.Submit -> {
                submit()
            }
        }
    }

    private fun onUsernameChanged(input: String) {
        val username = UsernameValidator.normalize(input)
        usernameCheck?.cancel()
        val status =
            if (username.isEmpty()) {
                UsernameStatus.Empty
            } else {
                when (UsernameValidator.validate(username)) {
                    UsernameValidation.TooShort -> UsernameStatus.TooShort
                    UsernameValidation.TooLong -> UsernameStatus.TooLong
                    UsernameValidation.InvalidCharacters -> UsernameStatus.InvalidCharacters
                    UsernameValidation.Valid -> UsernameStatus.Checking
                }
            }
        _state.update { it.copy(username = username, usernameStatus = status, error = null) }
        if (status != UsernameStatus.Checking) return
        usernameCheck =
            viewModelScope.launch {
                delay(USERNAME_CHECK_DEBOUNCE_MS)
                val result = profileRepository.isUsernameAvailable(username)
                val checked =
                    result.fold(
                        onSuccess = { available -> if (available) UsernameStatus.Available else UsernameStatus.Taken },
                        onFailure = { UsernameStatus.CheckFailed },
                    )
                _state.update { if (it.username == username) it.copy(usernameStatus = checked) else it }
            }
    }

    private fun submit() {
        val current = _state.value
        val country = current.country
        if (!current.canSubmit || country == null) return
        _state.update { it.copy(isSubmitting = true, error = null) }
        viewModelScope.launch {
            val profile =
                NewProfile(
                    username = current.username,
                    displayName = current.displayName.trim(),
                    countryCode = country.code,
                    university = current.university.trim().ifEmpty { null },
                    avatarColor = current.avatarColor,
                    timezone = timeZoneProvider().id,
                )
            profileRepository
                .createProfile(profile)
                .onSuccess {
                    _state.update { it.copy(isSubmitting = false) }
                    _effects.send(CreateProfileEffect.Created)
                }.onFailure { error ->
                    _state.update {
                        if (error is DomainError.Conflict) {
                            it.copy(isSubmitting = false, usernameStatus = UsernameStatus.Taken)
                        } else {
                            it.copy(isSubmitting = false, error = error.toUiError())
                        }
                    }
                }
        }
    }
}
